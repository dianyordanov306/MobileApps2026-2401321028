package com.mobileapps.calisthenicstracker.share

import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareHelper {

    fun share(context: Context, subject: String, text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
    }

    fun todayLabel(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
}
