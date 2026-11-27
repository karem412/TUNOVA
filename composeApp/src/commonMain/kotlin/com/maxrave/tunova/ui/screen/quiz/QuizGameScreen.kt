package com.maxrave.tunova.ui.screen.quiz

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.tunova.ui.icon.ArrowBackIosNew
import com.maxrave.tunova.ui.icon.Check
import com.maxrave.tunova.ui.icon.Close
import com.maxrave.tunova.ui.icon.SimpIcons
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.tunova.ui.theme.typo
import com.maxrave.tunova.quiz.QuizLeaderboardConfig
import com.maxrave.tunova.quiz.QuizLeaderboardEntry
import com.maxrave.tunova.viewModel.QuizPhase
import com.maxrave.tunova.viewModel.QuizGameViewModel
import com.maxrave.tunova.viewModel.QuizSongOption
import org.koin.compose.viewmodel.koinViewModel

private val CorrectGreen = Color(0xFF22C55E)
private val WrongRed = Color(0xFFEF4444)
private val ReadyGreen = Color(0xFF16A34A)

/** Artist quiz flow: intro -> get ready -> guess rounds -> result. */
@Composable
fun QuizGameScreen(
    artistId: String,
    artistName: String,
    thumbnail: String,
    navController: NavController,
    viewModel: QuizGameViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(artistId) {
        viewModel.initQuiz(artistId, artistName, thumbnail)
    }
    // Leaving the screen (back) stops clips.
    DisposableEffect(Unit) {
        onDispose { viewModel.close() }
    }

    when (val phase = state.phase) {
        is QuizPhase.Loading -> QuizLoading()

        is QuizPhase.Intro -> QuizIntro(
            state = state,
            bestRecord = phase.bestRecord,
            onStart = { viewModel.startGame() },
            onBack = { navController.popBackStack() },
        )

        QuizPhase.GetReady -> QuizGetReady(state = state)

        QuizPhase.Guessing -> QuizGuessing(
            state = state,
            onAnswer = { viewModel.answer(it) },
            onClose = { navController.popBackStack() },
        )

        is QuizPhase.Feedback -> QuizFeedback(
            state = state,
            pickedIndex = phase.pickedIndex,
            correct = phase.correct,
        )

        is QuizPhase.Done -> QuizResult(
            state = state,
            score = phase.score,
            total = phase.total,
            timeMs = phase.timeMs,
            percentile = phase.percentile,
            bestRecord = phase.bestRecord,
            leaderboard = phase.leaderboard,
            playerName = phase.playerName,
            submitted = phase.submitted,
            onJoinLeaderboard = { viewModel.joinLeaderboard(it) },
            onPlayAgain = { viewModel.playAgain() },
            onBack = { navController.popBackStack() },
        )
    }
}

// ---------------------------------------------------------------------------
// Loading
// ---------------------------------------------------------------------------

@Composable
private fun QuizLoading() {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

// ---------------------------------------------------------------------------
// Intro
// ---------------------------------------------------------------------------

@Composable
private fun QuizIntro(
    state: com.maxrave.tunova.viewModel.QuizGamePhase,
    bestRecord: com.maxrave.tunova.viewModel.QuizRecord?,
    onStart: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            IconButton(onClick = onBack) {
                Icon(imageVector = SimpIcons.ArrowBackIosNew, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        // (nav-bar clearance handled below)
        AsyncImage(
            model = state.artistThumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(190.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = state.artistName,
            style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Guess the song and compete\nwith your music friends",
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🏅 Your best record",
                    style = typo().labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bestRecord?.let { "${formatClock(it.timeMs)} (${it.score}/${it.total})" } ?: "No record yet",
                    style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.onBackground,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
                    .clickable { onStart() },
        ) {
            Text(
                text = "Start now  →",
                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(vertical = 14.dp),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = "10 songs · pick the right title from a short clip",
            style = typo().labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            modifier = Modifier.padding(top = 10.dp, bottom = 16.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Get ready
// ---------------------------------------------------------------------------

@Composable
private fun QuizGetReady(state: com.maxrave.tunova.viewModel.QuizGamePhase) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black,
                            ReadyGreen,
                            ReadyGreen,
                            Color(0xFF065F46),
                            Color.Black,
                        ),
                    ),
                ),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp),
        ) {
            Text(
                text = formatClock(0L),
                style = typo().titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AsyncImage(
                model = state.artistThumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(110.dp).clip(CircleShape),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${state.artistName}'s Quiz",
                style = typo().bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Get ready",
                style = typo().headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Guessing / Feedback (shared layout)
// ---------------------------------------------------------------------------

@Composable
private fun QuizGuessing(
    state: com.maxrave.tunova.viewModel.QuizGamePhase,
    onAnswer: (Int) -> Unit,
    onClose: () -> Unit,
) {
    QuizPlayLayout(
        state = state,
        timerMs = state.elapsedMs,
        pickedIndex = null,
        correctIndex = null,
        onAnswer = onAnswer,
        onClose = onClose,
    )
}

@Composable
private fun QuizFeedback(
    state: com.maxrave.tunova.viewModel.QuizGamePhase,
    pickedIndex: Int,
    correct: Boolean,
) {
    val round = state.round
    val correctIndex = round?.options?.indexOfFirst { it.videoId == round.correct.videoId } ?: -1
    QuizPlayLayout(
        state = state,
        timerMs = state.elapsedMs,
        pickedIndex = pickedIndex,
        correctIndex = correctIndex,
        onAnswer = {},
        onClose = {},
    )
}

@Composable
private fun QuizPlayLayout(
    state: com.maxrave.tunova.viewModel.QuizGamePhase,
    timerMs: Long,
    pickedIndex: Int?,
    correctIndex: Int?,
    onAnswer: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val answered = pickedIndex != null
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(bottom = 110.dp),
    ) {
        // Header: X | ≡ EQUALS | timer pill
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(imageVector = SimpIcons.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "≡ EQUALS",
                    style = typo().titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 3.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
                Text(
                    text = formatClock(timerMs),
                    style = typo().titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                    color = Color.Black,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        // Artist
        Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = state.artistThumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(96.dp).clip(CircleShape),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.artistName,
                style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Pick the right song name",
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Clip loading hint
        androidx.compose.animation.AnimatedVisibility(visible = state.clipLoading && state.phase == QuizPhase.Guessing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Loading clip…",
                    style = typo().labelMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                )
            }
        }

        // Options
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val round = state.round
            if (round == null) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                itemsIndexed(round.options) { index, option ->
                    val isCorrect = correctIndex != null && index == correctIndex
                    val isPicked = pickedIndex != null && index == pickedIndex
                    val bgColor =
                        when {
                            isCorrect -> CorrectGreen
                            isPicked && !isCorrect -> WrongRed
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    val contentColor =
                        if (isCorrect || (isPicked && !isCorrect)) Color.White else MaterialTheme.colorScheme.onSurface
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clickable(enabled = !answered) { onAnswer(index) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = option.thumbnail,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = option.title,
                                style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = contentColor,
                                modifier = Modifier.weight(1f),
                            )
                            if (isCorrect) {
                                Icon(imageVector = SimpIcons.Check, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "${state.songsLeft} songs left",
                        style = typo().labelMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Result
// ---------------------------------------------------------------------------

@Composable
private fun QuizResult(
    state: com.maxrave.tunova.viewModel.QuizGamePhase,
    score: Int,
    total: Int,
    timeMs: Long,
    percentile: String,
    bestRecord: com.maxrave.tunova.viewModel.QuizRecord?,
    leaderboard: List<QuizLeaderboardEntry>,
    playerName: String,
    submitted: Boolean,
    onJoinLeaderboard: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF451A03), Color.Black)),
                ).statusBarsPadding()
                .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            IconButton(onClick = onBack) {
                Icon(imageVector = SimpIcons.ArrowBackIosNew, contentDescription = "Back", tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        AsyncImage(
            model = state.artistThumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(110.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$percentile fan of\n${state.artistName}",
            style = typo().headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "This run  ${score}/${total}  ·  ${formatClock(timeMs)}",
                    style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bestRecord?.let { "🏅 Best record  ${formatClock(it.timeMs)} (${it.score}/${it.total})" } ?: "",
                    style = typo().labelMedium,
                    color = Color.White.copy(alpha = 0.75f),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Global leaderboard (visible once a server is configured)
        if (QuizLeaderboardConfig.enabled()) {
            val nameInput = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(playerName) }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                        text = "🏆 Top fans in the world",
                        style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (leaderboard.isEmpty()) {
                        Text(
                            text = "Be the first on the board — fastest perfect run wins.",
                            style = typo().labelMedium,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    } else {
                        leaderboard.take(10).forEachIndexed { i, e ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = (i + 1).toString() + ".",
                                    style = typo().labelMedium,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.width(24.dp),
                                )
                                Text(
                                    text = e.name,
                                    style = typo().bodySmall.copy(fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = e.score.toString() + "/" + e.total.toString(),
                                    style = typo().labelMedium,
                                    color = Color.White,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatClock(e.time_ms),
                                    style = typo().labelMedium,
                                    color = Color.White.copy(alpha = 0.75f),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (!submitted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.OutlinedTextField(
                                value = nameInput.value,
                                onValueChange = { nameInput.value = it },
                                singleLine = true,
                                placeholder = { Text("Your name", style = typo().bodySmall, color = Color.White.copy(alpha = 0.6f)) },
                                textStyle = typo().bodySmall.copy(color = Color.White),
                                modifier = Modifier.width(190.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier.clickable { onJoinLeaderboard(nameInput.value) },
                            ) {
                                Text(
                                    text = "Submit",
                                    style = typo().labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "✅ Your run is on the world board",
                            style = typo().labelMedium,
                            color = CorrectGreen,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.5f),
                modifier = Modifier.weight(0.7f).clickable { onPlayAgain() },
            ) {
                Text(
                    text = "Play again",
                    style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 14.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                modifier = Modifier.weight(1.2f).clickable {
                    onShareResult(state.artistName, score, total, timeMs, percentile)
                },
            ) {
                Text(
                    text = "↗ Share",
                    style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 14.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

expect fun shareQuizResult(text: String)

private fun onShareResult(
    artistName: String,
    score: Int,
    total: Int,
    timeMs: Long,
    percentile: String,
) {
    shareQuizResult(
        "🎵 I'm a $percentile fan of $artistName! Scored $score/$total in ${formatClock(timeMs)} on Tunova Music Quiz.",
    )
}

internal fun formatClock(ms: Long): String {
    val minutes = ms / 60_000
    val seconds = (ms / 1000) % 60
    val millis = ms % 1000
    return java.lang.String.format("%02d:%02d.%03d", minutes, seconds, millis)
}
