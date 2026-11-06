package com.zeldin.tvscreensaver.util

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.zeldin.tvscreensaver.domain.AppLanguage
import java.util.Locale

object LocaleHelper {
    fun wrap(base: Context, language: AppLanguage): Context {
        if (language == AppLanguage.SYSTEM) return base
        val locale = when (language) {
            AppLanguage.HEBREW -> Locale("iw")
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.SYSTEM -> return base
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }
}
