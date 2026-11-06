package com.zeldin.tvscreensaver.data

import android.content.Context
import com.zeldin.tvscreensaver.domain.AppLanguage
import com.zeldin.tvscreensaver.domain.ScaleMode
import com.zeldin.tvscreensaver.domain.SlideshowConfig

class PrefsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var safTreeUri: String?
        get() = prefs.getString(KEY_SAF, null)
        set(value) = prefs.edit().putString(KEY_SAF, value).apply()

    var httpManifestUrl: String?
        get() = prefs.getString(KEY_HTTP, null)?.takeIf { it.isNotBlank() }
        set(value) = prefs.edit().putString(KEY_HTTP, value).apply()

    var intervalSeconds: Int
        get() = prefs.getInt(KEY_INTERVAL, 8).coerceIn(5, 60)
        set(value) = prefs.edit().putInt(KEY_INTERVAL, value.coerceIn(5, 60)).apply()

    var shuffle: Boolean
        get() = prefs.getBoolean(KEY_SHUFFLE, true)
        set(value) = prefs.edit().putBoolean(KEY_SHUFFLE, value).apply()

    var scaleMode: ScaleMode
        get() = if (prefs.getString(KEY_SCALE, ScaleMode.FIT.name) == ScaleMode.CROP.name) {
            ScaleMode.CROP
        } else {
            ScaleMode.FIT
        }
        set(value) = prefs.edit().putString(KEY_SCALE, value.name).apply()

    var language: AppLanguage
        get() = when (prefs.getString(KEY_LANG, AppLanguage.SYSTEM.name)) {
            AppLanguage.HEBREW.name -> AppLanguage.HEBREW
            AppLanguage.ENGLISH.name -> AppLanguage.ENGLISH
            else -> AppLanguage.SYSTEM
        }
        set(value) = prefs.edit().putString(KEY_LANG, value.name).apply()

    fun slideshowConfig(): SlideshowConfig = SlideshowConfig(
        intervalSeconds = intervalSeconds,
        shuffle = shuffle,
        scaleMode = scaleMode,
    )

    companion object {
        private const val PREFS = "tv_screensaver"
        private const val KEY_SAF = "saf_tree_uri"
        private const val KEY_HTTP = "http_manifest_url"
        private const val KEY_INTERVAL = "interval_seconds"
        private const val KEY_SHUFFLE = "shuffle"
        private const val KEY_SCALE = "scale_mode"
        private const val KEY_LANG = "language"
    }
}
