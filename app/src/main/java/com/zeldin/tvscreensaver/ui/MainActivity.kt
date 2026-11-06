package com.zeldin.tvscreensaver.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.zeldin.tvscreensaver.R
import com.zeldin.tvscreensaver.domain.SourceStatus
import com.zeldin.tvscreensaver.util.DreamSettingsLauncher

class MainActivity : BaseTvActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.btnPreview).setOnClickListener {
            // Launch dream settings / instruct; true dream preview requires system.
            // Provide in-app preview via ImportActivity-less simple dream-like activity:
            startActivity(Intent(this, PreviewActivity::class.java))
        }
        findViewById<Button>(R.id.btnSystemDream).setOnClickListener {
            DreamSettingsLauncher.open(this)
        }
        findViewById<Button>(R.id.btnSettings).requestFocus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val statusView = findViewById<TextView>(R.id.status)
        val (_, status) = app.library.listPhotos()
        statusView.text = when (status) {
            is SourceStatus.Ready -> getString(R.string.status_photos, status.count)
            is SourceStatus.PermissionLost -> getString(R.string.status_permission_lost)
            is SourceStatus.HttpError -> getString(R.string.status_http_error)
            SourceStatus.Empty -> getString(R.string.status_no_source)
        }
        statusView.setTextColor(
            getColor(
                when (status) {
                    is SourceStatus.Ready -> R.color.ok
                    SourceStatus.Empty -> R.color.muted
                    else -> R.color.danger
                },
            ),
        )
    }
}
