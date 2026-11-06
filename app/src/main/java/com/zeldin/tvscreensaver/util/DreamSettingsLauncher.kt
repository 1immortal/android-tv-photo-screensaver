package com.zeldin.tvscreensaver.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import com.zeldin.tvscreensaver.R

object DreamSettingsLauncher {
    fun open(context: Context) {
        val candidates = listOf(
            Intent("android.settings.DREAM_SETTINGS"),
            Intent(Settings.ACTION_DISPLAY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) != null) {
                try {
                    context.startActivity(intent)
                    if (intent.action != "android.settings.DREAM_SETTINGS") {
                        Toast.makeText(
                            context,
                            R.string.system_dream_fallback,
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                    return
                } catch (_: Exception) {
                    // try next
                }
            }
        }
        Toast.makeText(context, R.string.system_dream_fallback, Toast.LENGTH_LONG).show()
    }
}
