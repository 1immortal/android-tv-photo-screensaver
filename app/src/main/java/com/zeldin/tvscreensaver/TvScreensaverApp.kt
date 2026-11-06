package com.zeldin.tvscreensaver

import android.app.Application
import com.zeldin.tvscreensaver.data.PrefsRepository
import com.zeldin.tvscreensaver.source.PhotoLibrary

class TvScreensaverApp : Application() {
    lateinit var prefs: PrefsRepository
        private set
    lateinit var library: PhotoLibrary
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = PrefsRepository(this)
        library = PhotoLibrary(this, prefs)
    }
}
