package com.zeldin.tvscreensaver.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.zeldin.tvscreensaver.R

class ImportActivity : BaseTvActivity() {
    private val openDocuments = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@registerForActivityResult
        val count = app.library.importFromUris(uris)
        findViewById<TextView>(R.id.importStatus).text = getString(R.string.imported_ok, count)
        Toast.makeText(this, getString(R.string.imported_ok, count), Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_import)
        val status = findViewById<TextView>(R.id.importStatus)
        val btnPick = findViewById<Button>(R.id.btnPickFiles)

        if (!app.library.isOpenDocumentAvailable() && !app.library.isSafPickerAvailable()) {
            status.text = getString(R.string.saf_unavailable)
        }

        btnPick.setOnClickListener {
            if (app.library.isOpenDocumentAvailable()) {
                openDocuments.launch(arrayOf("image/*"))
            } else {
                // Last-resort: still try; some TVs resolve late.
                try {
                    openDocuments.launch(arrayOf("image/*"))
                } catch (_: Exception) {
                    Toast.makeText(this, R.string.saf_unavailable, Toast.LENGTH_LONG).show()
                }
            }
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        btnPick.requestFocus()
    }
}
