package com.maxrave.tunova.quiz

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import okhttp3.OkHttpClient
import org.koin.mp.KoinPlatform.getKoin

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
actual class QuizClipPlayer(
    private val context: Context,
) {
    private var player: ExoPlayer? = null
    private val httpFactory =
        OkHttpDataSource.Factory(
            OkHttpClient
                .Builder()
                // googlevideo is picky about a real browser-ish user agent.
                .addInterceptor { chain ->
                    chain.proceed(
                        chain
                            .request()
                            .newBuilder()
                            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36")
                            .build(),
                    )
                }.build(),
        )

    private fun obtain(): ExoPlayer =
        player ?: ExoPlayer
            .Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .also { player = it }

    actual fun play(
        url: String,
        startMs: Long,
    ) {
        val p = obtain()
        p.addListener(
            object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    com.maxrave.logger.Logger.e("QuizClipPlayer", "Snippet playback error: ${error.message}")
                }
            },
        )
        p.stop()
        p.clearMediaItems()
        p.setMediaItem(MediaItem.fromUri(url))
        p.prepare()
        p.seekTo(startMs.coerceAtLeast(0L))
        p.repeatMode = Player.REPEAT_MODE_OFF
        p.playWhenReady = true
        p.play()
    }

    actual fun stop() {
        player?.stop()
        player?.clearMediaItems()
    }

    actual fun release() {
        player?.release()
        player = null
    }
}

actual fun quizClipPlayer(): QuizClipPlayer = QuizClipPlayer(getKoin().get<Context>())
