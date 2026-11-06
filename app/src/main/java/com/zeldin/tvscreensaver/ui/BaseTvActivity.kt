package com.zeldin.tvscreensaver.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.zeldin.tvscreensaver.TvScreensaverApp
import com.zeldin.tvscreensaver.util.LocaleHelper

abstract class BaseTvActivity : AppCompatActivity() {
    protected val app: TvScreensaverApp
        get() = application as TvScreensaverApp

    override fun attachBaseContext(newBase: Context) {
        val prefsLang = try {
            // Application may not be ready in attachBaseContext on first launch;
            // fall back to system.
            val appCtx = newBase.applicationContext
            if (appCtx is TvScreensaverApp) appCtx.prefs.language
            else com.zeldin.tvscreensaver.domain.AppLanguage.SYSTEM
        } catch (_: Exception) {
            com.zeldin.tvscreensaver.domain.AppLanguage.SYSTEM
        }
        super.attachBaseContext(LocaleHelper.wrap(newBase, prefsLang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
