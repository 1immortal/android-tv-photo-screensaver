package com.zeldin.tvscreensaver.dream

import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.service.dreams.DreamService
import com.zeldin.tvscreensaver.R
import com.zeldin.tvscreensaver.TvScreensaverApp
import com.zeldin.tvscreensaver.domain.ScaleMode
import com.zeldin.tvscreensaver.domain.SlideshowPlaylist
import com.zeldin.tvscreensaver.domain.SourceStatus
import com.zeldin.tvscreensaver.source.BitmapDecoder
import com.zeldin.tvscreensaver.util.LocaleHelper
import kotlin.concurrent.thread

class PhotoDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private var photoView: ImageView? = null
    private var messageView: TextView? = null
    private var playlist: SlideshowPlaylist? = null
    private var intervalMs: Long = 8_000L
    private var scaleMode: ScaleMode = ScaleMode.FIT
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            showNext()
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val app = application as TvScreensaverApp
        val localized = LocaleHelper.wrap(this, app.prefs.language)
        setInteractive(false) // any remote input dismisses dream
        setFullscreen(true)
        setContentView(R.layout.dream_slideshow)
        photoView = findViewById(R.id.photo)
        messageView = findViewById(R.id.message)

        val config = app.prefs.slideshowConfig()
        intervalMs = config.intervalSeconds * 1000L
        scaleMode = config.scaleMode
        photoView?.scaleType = if (scaleMode == ScaleMode.CROP) {
            ImageView.ScaleType.CENTER_CROP
        } else {
            ImageView.ScaleType.FIT_CENTER
        }

        val (photos, status) = app.library.listPhotos()
        if (photos.isEmpty()) {
            val msg = when (status) {
                is SourceStatus.PermissionLost -> localized.getString(R.string.status_permission_lost)
                is SourceStatus.HttpError -> localized.getString(R.string.status_http_error)
                else -> localized.getString(R.string.dream_no_source)
            }
            messageView?.visibility = View.VISIBLE
            messageView?.text = msg
            photoView?.setImageDrawable(null)
            return
        }
        messageView?.visibility = View.GONE
        playlist = SlideshowPlaylist(photos, shuffle = config.shuffle)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        running = true
        if (playlist?.isEmpty() == false) {
            handler.post(tick)
        }
    }

    override fun onDreamingStopped() {
        running = false
        handler.removeCallbacks(tick)
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        running = false
        handler.removeCallbacks(tick)
        photoView?.setImageDrawable(null)
        photoView = null
        messageView = null
        playlist = null
        super.onDetachedFromWindow()
    }

    private fun showNext() {
        val ref = playlist?.next() ?: return
        val view = photoView ?: return
        val w = resources.displayMetrics.widthPixels.coerceAtLeast(1280)
        val h = resources.displayMetrics.heightPixels.coerceAtLeast(720)
        thread(name = "dream-decode") {
            val bmp = BitmapDecoder.decode(this, ref.uriString, w, h)
            handler.post {
                if (!running) {
                    bmp?.recycle()
                    return@post
                }
                if (bmp == null) {
                    messageView?.visibility = View.VISIBLE
                    messageView?.text = getString(R.string.dream_error)
                } else {
                    messageView?.visibility = View.GONE
                    view.setImageBitmap(bmp)
                }
            }
        }
    }
}
