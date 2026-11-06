package com.zeldin.tvscreensaver.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.zeldin.tvscreensaver.R
import com.zeldin.tvscreensaver.domain.ScaleMode
import com.zeldin.tvscreensaver.domain.SlideshowPlaylist
import com.zeldin.tvscreensaver.domain.SourceStatus
import com.zeldin.tvscreensaver.source.BitmapDecoder
import kotlin.concurrent.thread

/**
 * In-app preview (not the system Dream). Any key finishes, mirroring dream exit.
 */
class PreviewActivity : BaseTvActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private var playlist: SlideshowPlaylist? = null
    private var intervalMs = 8_000L
    private var photoView: ImageView? = null
    private var messageView: TextView? = null

    private val tick = object : Runnable {
        override fun run() {
            showNext()
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dream_slideshow)
        photoView = findViewById(R.id.photo)
        messageView = findViewById(R.id.message)
        val config = app.prefs.slideshowConfig()
        intervalMs = config.intervalSeconds * 1000L
        photoView?.scaleType = if (config.scaleMode == ScaleMode.CROP) {
            ImageView.ScaleType.CENTER_CROP
        } else {
            ImageView.ScaleType.FIT_CENTER
        }
        val (photos, status) = app.library.listPhotos()
        if (photos.isEmpty()) {
            messageView?.visibility = View.VISIBLE
            messageView?.text = when (status) {
                is SourceStatus.PermissionLost -> getString(R.string.status_permission_lost)
                is SourceStatus.HttpError -> getString(R.string.status_http_error)
                else -> getString(R.string.dream_no_source)
            }
        } else {
            playlist = SlideshowPlaylist(photos, config.shuffle)
            handler.post(tick)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        finish()
        return true
    }

    private fun showNext() {
        val ref = playlist?.next() ?: return
        val w = resources.displayMetrics.widthPixels.coerceAtLeast(1280)
        val h = resources.displayMetrics.heightPixels.coerceAtLeast(720)
        thread {
            val bmp = BitmapDecoder.decode(this, ref.uriString, w, h)
            handler.post {
                if (isFinishing) {
                    bmp?.recycle()
                    return@post
                }
                if (bmp == null) {
                    messageView?.visibility = View.VISIBLE
                    messageView?.text = getString(R.string.dream_error)
                } else {
                    messageView?.visibility = View.GONE
                    photoView?.setImageBitmap(bmp)
                }
            }
        }
    }
}
