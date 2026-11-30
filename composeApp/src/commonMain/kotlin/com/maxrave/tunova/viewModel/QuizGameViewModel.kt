package com.maxrave.tunova.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.logger.Logger
import com.maxrave.tunova.quiz.QuizClipPlayer
import com.maxrave.tunova.quiz.QuizLeaderboardClient
import com.maxrave.tunova.quiz.QuizLeaderboardEntry
import com.maxrave.tunova.quiz.QuizLeaderboardConfig
import com.maxrave.tunova.quiz.QuizSounds
import com.maxrave.tunova.quiz.quizClipPlayer
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/** One selectable answer: the right song or one of the two decoys. */
data class QuizSongOption(
    val videoId: String,
    val title: String,
    val thumbnail: String,
    val isExplicit: Boolean,
    val durationMs: Long,
)

sealed interface QuizPhase {
    /** Loading the artist's songs. */
    data object Loading : QuizPhase

    /** The pre-game screen with the artist picture and best record. */
    data class Intro(
        val bestRecord: QuizRecord?,
    ) : QuizPhase

    /** Full-screen countdown before the first round. */
    data object GetReady : QuizPhase

    /** A clip is playing; guess which of [QuizGamePhase.round.options] it is. */
    data object Guessing : QuizPhase

    /** Brief green/red highlight after an answer. */
    data class Feedback(
        val pickedIndex: Int,
        val correct: Boolean,
    ) : QuizPhase

    /** All rounds played. */
    data class Done(
        val score: Int,
        val total: Int,
        val timeMs: Long,
        val percentile: String,
        val bestRecord: QuizRecord?,
        val leaderboard: List<QuizLeaderboardEntry> = emptyList(),
        val playerName: String = "",
        val submitted: Boolean = false,
    ) : QuizPhase
}

data class QuizRecord(
    val score: Int,
    val total: Int,
    val timeMs: Long,
) {
    override fun toString(): String = "$score/$total"
}

data class QuizGamePhase(
    val phase: QuizPhase = QuizPhase.Loading,
    val artistName: String = "",
    val artistThumbnail: String = "",
    val round: QuizRound? = null,
    val songsLeft: Int = 0,
    /** True while the snippet URL is being fetched / buffered. */
    val clipLoading: Boolean = false,
    /** 3..2..1 during "Get ready" — shown next to the timer and beeped. */
    val countdown: Int = 0,
    /** Running clock, only ticks while a clip is playing (guessing time). */
    val elapsedMs: Long = 0L,
) {
    data class QuizRound(
        val correct: QuizSongOption,
        val options: List<QuizSongOption>,
    )
}

class QuizGameViewModel(
    private val artistRepository: ArtistRepository,
    private val searchRepository: SearchRepository,
    private val streamRepository: StreamRepository,
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizGamePhase())
    val state: StateFlow<QuizGamePhase> = _state.asStateFlow()

    private val clipPlayer: QuizClipPlayer = quizClipPlayer()
    private val leaderboard = QuizLeaderboardClient(HttpClient(CIO))

    private var pool: List<QuizSongOption> = emptyList()
    private var roundIndex = 0
    private var score = 0
    private var elapsedMs = 0L
    private var timerRunning = false
    private var timerJob: Job? = null
    private var clipTimeoutJob: Job? = null
    private var lastTick = 0L
    private var artistId = ""
    private val streamCache = mutableMapOf<String, String?>()

    companion object {
        /** How much of a song plays as a clip, milliseconds — the first 20 seconds. */
        const val CLIP_MS = 20_000L

        /** Feedback flash before the next round. */
        const val FEEDBACK_MS = 500L

        const val MAX_ROUNDS = 10

        private const val BEST_PREFIX = "quiz_best_"
        private const val PLAYER_NAME_KEY = "quiz_player_name"
    }

    fun initQuiz(
        artistId: String,
        artistName: String,
        thumbnail: String,
    ) {
        if (_state.value.artistName == artistName && _state.value.phase != QuizPhase.Loading) return
        this.artistId = artistId
        _state.update { it.copy(artistName = artistName, artistThumbnail = thumbnail, phase = QuizPhase.Loading) }
        viewModelScope.launch {
            val best = loadBestRecord(artistId)
            artistRepository.getArtistData(artistId).collect { resource ->
                when (resource) {
                    // The repository emits placeholder Successes with null data before the real
                    // browse lands; only a non-null payload counts.
                    is Resource.Success -> {
                        val songs =
                            resource.data?.songs?.results
                                .orEmpty()
                                // NOTE: shelf rows have no duration text, so durationSeconds is
                                // unreliable — never filter on it here.
                                .filter { it.isAvailable && it.videoId.isNotBlank() }
                                .distinctBy { it.title.trim().lowercase() }
                                .take(MAX_ROUNDS)
                        Logger.i("QuizGame", "Artist $artistId: ${songs.size} usable songs")
                        if (songs.size < 3) {
                            // Wait for a later emission before giving up — the first one is often empty.
                            return@collect
                        }
                        pool =
                            songs.shuffled().map {
                                QuizSongOption(
                                    videoId = it.videoId,
                                    title = it.title ?: "",
                                    thumbnail = it.thumbnails?.lastOrNull()?.url.orEmpty(),
                                    isExplicit = false,
                                    durationMs = it.durationSeconds * 1000L,
                                )
                            }
                        _state.update { it.copy(phase = QuizPhase.Intro(best)) }
                        // The browse shelf only carries ~5 songs; top up from a song search
                        // so the game can run the full 10 rounds.
                        if (songs.size < MAX_ROUNDS) {
                            launch {
                                searchRepository.getSearchDataSong(artistName).collect { res ->
                                    if (res is Resource.Success) {
                                        val extra =
                                            res.data
                                                ?.filter { song ->
                                                    song.videoId.isNotBlank() &&
                                                        (song.title ?: "").isNotBlank() &&
                                                        song.artists.orEmpty().any { it.name.contains(artistName, ignoreCase = true) }
                                                }
                                                ?.distinctBy { it.videoId }
                                                ?.filter { song -> pool.none { it.videoId == song.videoId } }
                                                ?.take(MAX_ROUNDS - songs.size + 6)
                                                ?.map {
                                                    QuizSongOption(
                                                        videoId = it.videoId,
                                                        title = it.title ?: "",
                                                        thumbnail = it.thumbnails?.lastOrNull()?.url.orEmpty(),
                                                        isExplicit = false,
                                                        durationMs = (it.durationSeconds ?: 0) * 1000L,
                                                    )
                                                }
                                                .orEmpty()
                                        if (extra.isNotEmpty()) {
                                            pool = (pool + extra).distinctBy { it.videoId }.take(MAX_ROUNDS)
                                            Logger.i("QuizGame", "Pool topped up to ${pool.size} songs")
                                        }
                                    }
                                }
                            }
                        }
                        return@collect
                    }

                    else -> {
                        Logger.e("QuizGame", "Failed to load artist: ${resource.message}")
                        _state.update { it.copy(phase = QuizPhase.Intro(best)) }
                        return@collect
                    }
                }
            }
        }
    }

    fun startGame() {
        roundIndex = 0
        score = 0
        elapsedMs = 0L
        streamCache.clear()
        clipPlayer.stop()
        // Pre-fetch every snippet URL in the background: rounds then switch in <1s.
        viewModelScope.launch {
            pool.forEach { song ->
                launch {
                    if (!streamCache.containsKey(song.videoId)) {
                        val url =
                            streamRepository.getStream(dataStoreManager, song.videoId, false, false).first()
                                ?: streamRepository.getStream(dataStoreManager, song.videoId, false, true).first()
                        streamCache[song.videoId] = url
                    }
                }
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(phase = QuizPhase.GetReady, elapsedMs = 0L, round = null) }
            // "Get ready" — 3..2..1 with a pip each step, shown next to the timer.
            for (i in 3 downTo 1) {
                _state.update { it.copy(countdown = i) }
                QuizSounds.beep()
                delay(700)
            }
            _state.update { it.copy(countdown = 0) }
            nextRound()
        }
    }

    fun playAgain() {
        if (_state.value.artistName.isNotBlank()) startGame()
    }

    fun close() {
        clipTimeoutJob?.cancel()
        timerJob?.cancel()
        clipPlayer.stop()
        viewModelScope.launch {
            _state.update { it.copy(phase = QuizPhase.Intro(loadBestRecord(artistId)), round = null) }
        }
    }

    /** Answer picked at [index] into [QuizGamePhase.round.options]. */
    fun answer(index: Int) {
        val s = _state.value
        if (s.phase !is QuizPhase.Guessing) return
        val round = s.round ?: return
        stopTimer()
        clipTimeoutJob?.cancel()
        clipPlayer.stop()
        val correct = round.options.getOrNull(index)?.videoId == round.correct.videoId
        if (correct) score++
        _state.update { it.copy(phase = QuizPhase.Feedback(index, correct)) }
        viewModelScope.launch {
            delay(FEEDBACK_MS)
            nextRound()
        }
    }

    private fun nextRound() {
        if (roundIndex >= MAX_ROUNDS || roundIndex >= pool.size) {
            finish()
            return
        }
        val songs = pool.shuffled()
        val correctIdx = Random.nextInt(0, minOf(3, songs.size))
        val correct = songs[correctIdx]
        val decoys = songs.filter { it.videoId != correct.videoId }.shuffled().take(2)
        val options = (listOf(correct) + decoys).shuffled()
        roundIndex++
        _state.update {
            it.copy(
                phase = QuizPhase.Guessing,
                round = QuizGamePhase.QuizRound(correct, options),
                songsLeft = pool.size - roundIndex,
            )
        }
        _state.update { it.copy(clipLoading = true) }
        viewModelScope.launch {
            var url = streamCache[correct.videoId]
            if (url == null) {
                // Audio-only first; some uploads only serve the muxed track.
                url =
                    streamRepository.getStream(dataStoreManager, correct.videoId, false, false).first()
                        ?: streamRepository.getStream(dataStoreManager, correct.videoId, false, true).first()
                streamCache[correct.videoId] = url
            }
            Logger.i("QuizGame", "Clip url for ${correct.videoId}: ${url != null}")
            if (url.isNullOrBlank()) {
                // Clip unavailable: drop the song and try the next.
                pool = pool.filter { it.videoId != correct.videoId }
                _state.update { it.copy(clipLoading = false) }
                nextRound()
                return@launch
            }
            // Always from the start of the song — quicker to load, easier to recognise.
            clipPlayer.play(url, 0)
            _state.update { it.copy(clipLoading = false) }
            startTimer()
            // No answer yet when the snippet ends? Play it again from the start.
            // The clock keeps counting the whole time.
            clipTimeoutJob =
                launch {
                    while (_state.value.phase is QuizPhase.Guessing) {
                        delay(CLIP_MS)
                        if (_state.value.phase is QuizPhase.Guessing) {
                            clipPlayer.play(url, 0)
                        }
                    }
                }
        }
    }

    private fun finish() {
        viewModelScope.launch {
            val total = minOf(MAX_ROUNDS, pool.size)
            val best = loadBestRecord(artistId)
            val thisRun = QuizRecord(score, total, elapsedMs)
            var newBest = betterRecord(best, thisRun)
            if (newBest != best) {
                saveBestRecord(newBest)
            }
            clipPlayer.stop()
            // The player's display name is their signed-in YouTube channel name —
            // no typing required.
            val savedName =
                (dataStoreManager.getString("AccountName").first().orEmpty().ifBlank {
                    dataStoreManager.getString(PLAYER_NAME_KEY).first().orEmpty()
                }).trim()
            _state.update {
                it.copy(
                    phase = QuizPhase.Done(score, total, elapsedMs, percentile(score), newBest, playerName = savedName),
                )
            }
            // Global board (only when a server is configured): post the run only when it
            // beats this player's previous record — the board then shows their best time
            // and their position rises with it.
            if (QuizLeaderboardConfig.enabled() && savedName.isNotBlank()) {
                val board = leaderboard.top(artistId)
                // The world board is the source of truth: adopt the server's own entry when
                // it beats what this device has stored.
                board.firstOrNull { it.name.equals(savedName, ignoreCase = true) }?.let { mine ->
                    val serverRecord = QuizRecord(mine.score, mine.total, mine.time_ms)
                    val merged = betterRecord(newBest, serverRecord)
                    if (merged != newBest) {
                        newBest = merged
                        saveBestRecord(merged)
                    }
                }
                _state.update { it.copy(phase = (it.phase as QuizPhase.Done).copy(leaderboard = board)) }
                val mine = board.firstOrNull { it.name.equals(savedName, ignoreCase = true) }
                val better =
                    mine == null ||
                        score > mine.score ||
                        (score == mine.score && elapsedMs < mine.time_ms)
                if (better) {
                    leaderboard.submit(artistId, savedName, score, total, elapsedMs)
                    val fresh = leaderboard.top(artistId)
                    _state.update { it.copy(phase = (it.phase as QuizPhase.Done).copy(leaderboard = fresh, submitted = true)) }
                } else {
                    _state.update { it.copy(phase = (it.phase as QuizPhase.Done).copy(submitted = true)) }
                }
            }
        }
    }

    private suspend fun refreshLeaderboard() {
        val board = leaderboard.top(artistId)
        _state.update {
            val done = it.phase as? QuizPhase.Done
            if (done != null) it.copy(phase = done.copy(leaderboard = board)) else it
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        clipTimeoutJob?.cancel()
        clipPlayer.release()
        super.onCleared()
    }

    // --- timer ---

    private fun startTimer() {
        stopTimer()
        timerRunning = true
        lastTick = System.nanoTime()
        timerJob =
            viewModelScope.launch {
                while (isActive && timerRunning) {
                    delay(50)
                    val now = System.nanoTime()
                    elapsedMs += (now - lastTick) / 1_000_000
                    _state.update { it.copy(elapsedMs = elapsedMs) }
                    lastTick = now
                }
            }
    }

    private fun stopTimer() {
        timerRunning = false
        timerJob?.cancel()
    }

    // --- persistence ---

    private suspend fun loadBestRecord(id: String): QuizRecord? {
        val raw = dataStoreManager.getString(BEST_PREFIX + id).first()
        if (raw.isNullOrBlank()) return null
        val parts = raw.split("|")
        if (parts.size < 3) return null
        return runCatching {
            QuizRecord(parts[0].toInt(), parts[1].toInt(), parts[2].toLong())
        }.getOrNull()
    }

    private suspend fun saveBestRecord(r: QuizRecord) {
        dataStoreManager.putString(BEST_PREFIX + artistId, "${r.score}|${r.total}|${r.timeMs}")
    }

    // --- helpers ---

    /** Ranking rule: best score first, then the fastest time. */
    private fun betterRecord(a: QuizRecord?, b: QuizRecord): QuizRecord {
        if (a == null) return b
        return if (b.score > a.score || (b.score == a.score && b.timeMs < a.timeMs)) b else a
    }

    /** Local stand-in for YouTube's global fan percentile. */
    private fun percentile(score: Int): String =
        when (score) {
            10 -> "Top 1%"
            9 -> "Top 5%"
            8 -> "Top 15%"
            7 -> "Top 35%"
            6 -> "Top 55%"
            5 -> "Top 70%"
            4 -> "Top 80%"
            3 -> "Top 88%"
            2 -> "Top 93%"
            1 -> "Top 97%"
            else -> "Top 99%"
        }
}
