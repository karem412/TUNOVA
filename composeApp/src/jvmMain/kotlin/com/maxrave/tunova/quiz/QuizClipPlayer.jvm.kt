package com.maxrave.tunova.quiz

/**
 * Desktop stub: the quiz entry is Android-only, so the shared code compiles with a
 * silent player here.
 */
actual class QuizClipPlayer {
    actual fun play(
        url: String,
        startMs: Long,
    ) {
    }

    actual fun stop() {
    }

    actual fun release() {
    }
}

actual fun quizClipPlayer(): QuizClipPlayer = QuizClipPlayer()
