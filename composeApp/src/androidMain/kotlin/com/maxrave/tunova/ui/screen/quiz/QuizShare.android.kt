package com.maxrave.tunova.ui.screen.quiz

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import org.koin.mp.KoinPlatform.getKoin

actual fun shareQuizResult(text: String) {
    val context: Context = getKoin().get()
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching { ContextCompat.startActivity(context, Intent.createChooser(send, null), null) }
}
