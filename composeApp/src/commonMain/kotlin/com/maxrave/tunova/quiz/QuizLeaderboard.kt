package com.maxrave.tunova.quiz

import com.maxrave.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Global Music Quiz leaderboard settings.
 *
 * The leaderboard needs a tiny shared database. Point [BASE_URL] and [API_KEY] at a
 * Supabase project (PostgREST) and scores sync worldwide automatically; while they are
 * empty the quiz runs local-only and hides the global board.
 */
object QuizLeaderboardConfig {
    var BASE_URL: String = "https://ilxupcyfiozknpnttsmi.supabase.co"
    var API_KEY: String = "sb_publishable_4hm2nwDQ70ftRY5wB_3OQg_OxZl17LQ"
    const val TABLE = "quiz_scores"

    fun enabled(): Boolean = BASE_URL.isNotBlank() && API_KEY.isNotBlank()
}

@Serializable
data class QuizLeaderboardEntry(
    val name: String,
    val score: Int,
    val total: Int,
    val time_ms: Long,
    val artist_id: String,
    val created_at: String = "",
)

/** Payload sent on submit — created_at is left to the database default. */
@Serializable
private data class SubmitBody(
    val name: String,
    val score: Int,
    val total: Int,
    val time_ms: Long,
    val artist_id: String,
)

/**
 * Submits a finished run and reads the artist's global top list.
 *
 * Ranking rule: highest score first; ties broken by FASTEST time. The client sorts the
 * same way the database view does, so results are stable even without a server-side view.
 */
class QuizLeaderboardClient(private val http: HttpClient) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun url(artistId: String, limit: Int): String =
        "${QuizLeaderboardConfig.BASE_URL}/rest/v1/${QuizLeaderboardConfig.TABLE}" +
            "?artist_id=eq.$artistId&order=score.desc&order=time_ms.asc&limit=$limit"

    private fun authHeaders(): Map<String, String> =
        mapOf(
            "apikey" to QuizLeaderboardConfig.API_KEY,
            "Authorization" to "Bearer ${QuizLeaderboardConfig.API_KEY}",
        )

    suspend fun top(artistId: String, limit: Int = 20): List<QuizLeaderboardEntry> {
        if (!QuizLeaderboardConfig.enabled() || artistId.isBlank()) return emptyList()
        return runCatching {
            val res = http.get(url(artistId, limit)) { authHeaders().forEach { (k, v) -> header(k, v) } }
            if (res.status.isSuccess()) json.decodeFromString<List<QuizLeaderboardEntry>>(res.bodyAsText()) else emptyList()
        }.onFailure {
            Logger.e("QuizLeaderboard", "top() failed: ${it.message}")
        }.getOrDefault(emptyList())
    }

    /**
     * Saves a finished run. If this player already has a row for the artist, the row is
     * UPDATED with the new time (their position then rises); otherwise a row is inserted.
     */
    suspend fun submit(
        artistId: String,
        name: String,
        score: Int,
        total: Int,
        timeMs: Long,
    ): Boolean {
        if (!QuizLeaderboardConfig.enabled() || artistId.isBlank()) return false
        return runCatching {
            // 1) Update the existing row, if any.
            val patchRes =
                http.patch("${QuizLeaderboardConfig.BASE_URL}/rest/v1/${QuizLeaderboardConfig.TABLE}?artist_id=eq.$artistId&name=eq.$name") {
                    authHeaders().forEach { (k, v) -> header(k, v) }
                    header(HttpHeaders.ContentType, "application/json")
                    header("Prefer", "return=representation")
                    setBody(
                        json.encodeToString(
                            SubmitBody.serializer(),
                            SubmitBody(name = name, score = score, total = total, time_ms = timeMs, artist_id = artistId),
                        ),
                    )
                }
            val updated =
                if (patchRes.status.isSuccess()) {
                    json.decodeFromString<List<QuizLeaderboardEntry>>(patchRes.bodyAsText())
                } else {
                    emptyList()
                }
            if (updated.isNotEmpty()) return@runCatching true

            // 2) No row yet — insert one.
            val res =
                http.post("${QuizLeaderboardConfig.BASE_URL}/rest/v1/${QuizLeaderboardConfig.TABLE}") {
                    authHeaders().forEach { (k, v) -> header(k, v) }
                    header(HttpHeaders.ContentType, "application/json")
                    header("Prefer", "return=minimal")
                    setBody(
                        json.encodeToString(
                            SubmitBody.serializer(),
                            SubmitBody(name = name, score = score, total = total, time_ms = timeMs, artist_id = artistId),
                        ),
                    )
                }
            res.status.isSuccess()
        }.onFailure {
            Logger.e("QuizLeaderboard", "submit() failed: ${it.message}")
        }.getOrDefault(false)
    }
}
