package com.maxrave.tunova.quiz

/**
 * Lightweight audio player for Music Quiz snippets. Plays a short clip of a stream URL
 * starting at an offset, without touching the main playback service.
 */
expect class QuizClipPlayer {
    /** Prepare [url] and start playing from [startMs]. Safe to call repeatedly for new clips. */
    fun play(url: String, startMs: Long)

    fun stop()

    fun release()
}

/** Creates the platform snippet player (real audio on Android, silent stub elsewhere). */
expect fun quizClipPlayer(): QuizClipPlayer
