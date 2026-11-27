package com.maxrave.tunova.ui.screen.quiz

actual fun shareQuizResult(text: String) {
    // Desktop stub: copy the text instead.
    // (No system share sheet on JVM.)
    println("Quiz share: $text")
}
