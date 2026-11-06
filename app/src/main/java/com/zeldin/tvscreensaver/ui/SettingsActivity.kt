package com.zeldin.tvscreensaver.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.zeldin.tvscreensaver.R
import com.zeldin.tvscreensaver.domain.AppLanguage
import com.zeldin.tvscreensaver.domain.ScaleMode
import com.zeldin.tvscreensaver.domain.SourceStatus
import com.zeldin.tvscreensaver.util.DreamSettingsLauncher

class SettingsActivity : BaseTvActivity() {
    private val openTree = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) {
            app.library.persistSafTree(uri)
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            refreshStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<Button>(R.id.btnImport).setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }

        val safHint = findViewById<TextView>(R.id.safHint)
        val btnSaf = findViewById<Button>(R.id.btnSaf)
        if (!app.library.isSafPickerAvailable()) {
            btnSaf.isEnabled = false
            safHint.visibility = View.VISIBLE
            safHint.text = getString(R.string.saf_unavailable)
        }
        btnSaf.setOnClickListener {
            if (app.library.isSafPickerAvailable()) {
                openTree.launch(null)
            } else {
                Toast.makeText(this, R.string.saf_unavailable, Toast.LENGTH_LONG).show()
            }
        }

        findViewById<Button>(R.id.btnClearSaf).setOnClickListener {
            app.library.clearSaf()
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            refreshStatus()
        }
        findViewById<Button>(R.id.btnClearInternal).setOnClickListener {
            app.library.clearInternal()
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            refreshStatus()
        }

        val httpUrl = findViewById<EditText>(R.id.httpUrl)
        httpUrl.setText(app.prefs.httpManifestUrl.orEmpty())
        findViewById<Button>(R.id.btnSaveHttp).setOnClickListener {
            val value = httpUrl.text?.toString()?.trim().orEmpty()
            if (value.isNotEmpty() &&
                !value.startsWith("https://") &&
                !value.startsWith("http://")
            ) {
                Toast.makeText(this, R.string.status_http_error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            app.prefs.httpManifestUrl = value.ifBlank { null }
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            refreshStatus()
        }
        findViewById<Button>(R.id.btnClearHttp).setOnClickListener {
            app.prefs.httpManifestUrl = null
            httpUrl.setText("")
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            refreshStatus()
        }

        val intervalSeek = findViewById<SeekBar>(R.id.intervalSeek)
        val intervalValue = findViewById<TextView>(R.id.intervalValue)
        // SeekBar 0..55 maps to 5..60
        intervalSeek.progress = (app.prefs.intervalSeconds - 5).coerceIn(0, 55)
        fun updateIntervalLabel() {
            val seconds = intervalSeek.progress + 5
            intervalValue.text = seconds.toString()
            app.prefs.intervalSeconds = seconds
        }
        updateIntervalLabel()
        intervalSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateIntervalLabel()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        val shuffle = findViewById<CheckBox>(R.id.shuffle)
        shuffle.isChecked = app.prefs.shuffle
        shuffle.setOnCheckedChangeListener { _, checked -> app.prefs.shuffle = checked }

        val scaleFit = findViewById<RadioButton>(R.id.scaleFit)
        val scaleCrop = findViewById<RadioButton>(R.id.scaleCrop)
        if (app.prefs.scaleMode == ScaleMode.CROP) scaleCrop.isChecked = true else scaleFit.isChecked = true
        scaleFit.setOnClickListener { app.prefs.scaleMode = ScaleMode.FIT }
        scaleCrop.setOnClickListener { app.prefs.scaleMode = ScaleMode.CROP }

        val langSystem = findViewById<RadioButton>(R.id.langSystem)
        val langHe = findViewById<RadioButton>(R.id.langHe)
        val langEn = findViewById<RadioButton>(R.id.langEn)
        when (app.prefs.language) {
            AppLanguage.HEBREW -> langHe.isChecked = true
            AppLanguage.ENGLISH -> langEn.isChecked = true
            AppLanguage.SYSTEM -> langSystem.isChecked = true
        }
        langSystem.setOnClickListener {
            app.prefs.language = AppLanguage.SYSTEM
            recreate()
        }
        langHe.setOnClickListener {
            app.prefs.language = AppLanguage.HEBREW
            recreate()
        }
        langEn.setOnClickListener {
            app.prefs.language = AppLanguage.ENGLISH
            recreate()
        }

        findViewById<Button>(R.id.btnSystemDream).setOnClickListener {
            DreamSettingsLauncher.open(this)
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnImport).requestFocus()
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
    }
}
