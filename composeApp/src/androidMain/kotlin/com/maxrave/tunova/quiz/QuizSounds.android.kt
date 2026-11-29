package com.maxrave.tunova.quiz

import android.media.AudioManager
import android.media.ToneGenerator
import com.maxrave.logger.Logger

actual object QuizSounds {
    actual fun beep() {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            // ToneGenerator keeps an audio device open — release it shortly after.
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ tone.release() }, 300)
        }.onFailure {
            Logger.e("QuizSounds", "beep failed: ${it.message}")
        }
    }
}
