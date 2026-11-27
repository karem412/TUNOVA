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
        OkHttpDataSource.Factory(OkHttpClient.Builder().build())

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
