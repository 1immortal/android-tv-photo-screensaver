package com.zeldin.tvscreensaver.source

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.zeldin.tvscreensaver.data.PrefsRepository
import com.zeldin.tvscreensaver.domain.ManifestParser
import com.zeldin.tvscreensaver.domain.PhotoRef
import com.zeldin.tvscreensaver.domain.SourceStatus
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class PhotoLibrary(
    private val context: Context,
    private val prefs: PrefsRepository,
) {
    fun internalPhotosDir(): File {
        val dir = File(context.filesDir, "photos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listPhotos(): Pair<List<PhotoRef>, SourceStatus> {
        val combined = LinkedHashMap<String, PhotoRef>()

        // 1) Internal imported files — always usable without SAF
        for (file in internalPhotosDir().listFiles().orEmpty()) {
            if (file.isFile && ManifestParser.isLikelyImageName(file.name)) {
                val uri = Uri.fromFile(file).toString()
                combined[uri] = PhotoRef(id = uri, uriString = uri, displayName = file.name)
            }
        }

        // 2) SAF tree (may fail if USB gone / permission revoked)
        var permissionLost = false
        val tree = prefs.safTreeUri
        if (!tree.isNullOrBlank()) {
            try {
                val treeUri = Uri.parse(tree)
                val doc = DocumentFile.fromTreeUri(context, treeUri)
                if (doc == null || !doc.canRead()) {
                    permissionLost = true
                } else {
                    collectDocumentImages(doc, combined)
                }
            } catch (_: SecurityException) {
                permissionLost = true
            } catch (_: Exception) {
                permissionLost = true
            }
        }

        // 3) Optional explicit HTTP manifest
        var httpError: String? = null
        val httpUrl = prefs.httpManifestUrl
        if (!httpUrl.isNullOrBlank()) {
            try {
                val body = fetchText(httpUrl)
                val urls = ManifestParser.parseHttpManifest(body)
                for (u in urls) {
                    combined[u] = PhotoRef(id = u, uriString = u, displayName = u.substringAfterLast('/'))
                }
                if (urls.isEmpty()) httpError = "empty"
            } catch (e: Exception) {
                httpError = e.message ?: "error"
            }
        }

        val list = combined.values.toList()
        val status = when {
            list.isNotEmpty() -> SourceStatus.Ready(list.size)
            permissionLost && tree != null -> SourceStatus.PermissionLost
            httpError != null && combined.isEmpty() -> SourceStatus.HttpError(httpError)
            else -> SourceStatus.Empty
        }
        return list to status
    }

    fun importFromUris(uris: List<Uri>): Int {
        val dir = internalPhotosDir()
        var count = 0
        for (uri in uris) {
            try {
                val name = queryDisplayName(uri) ?: "photo_${UUID.randomUUID()}.jpg"
                val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
                val target = uniqueFile(dir, safe)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                } ?: continue
                if (ManifestParser.isLikelyImageName(target.name) || looksLikeImage(target)) {
                    count++
                } else {
                    target.delete()
                }
            } catch (_: Exception) {
                // skip bad file
            }
        }
        return count
    }

    fun clearInternal() {
        internalPhotosDir().listFiles()?.forEach { it.delete() }
    }

    fun persistSafTree(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Some providers grant only temporary permission; still store URI.
        }
        prefs.safTreeUri = uri.toString()
    }

    fun clearSaf() {
        val existing = prefs.safTreeUri
        if (!existing.isNullOrBlank()) {
            try {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(existing),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: Exception) {
            }
        }
        prefs.safTreeUri = null
    }

    fun isSafPickerAvailable(): Boolean {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        return intent.resolveActivity(context.packageManager) != null
    }

    fun isOpenDocumentAvailable(): Boolean {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        return intent.resolveActivity(context.packageManager) != null
    }

    private fun collectDocumentImages(root: DocumentFile, out: MutableMap<String, PhotoRef>) {
        val children = root.listFiles()
        for (child in children) {
            if (child.isDirectory) {
                collectDocumentImages(child, out)
            } else if (child.isFile) {
                val name = child.name ?: continue
                val mime = child.type.orEmpty()
                if (mime.startsWith("image/") || ManifestParser.isLikelyImageName(name)) {
                    val uri = child.uri.toString()
                    out[uri] = PhotoRef(id = uri, uriString = uri, displayName = name)
                }
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null) ?: return null
        cursor.use {
            if (!it.moveToFirst()) return null
            val idx = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            return if (idx >= 0) it.getString(idx) else null
        }
    }

    private fun uniqueFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        var i = 1
        val base = name.substringBeforeLast('.', name)
        val ext = name.substringAfterLast('.', "")
        while (candidate.exists()) {
            candidate = File(dir, if (ext.isEmpty()) "${base}_$i" else "${base}_$i.$ext")
            i++
        }
        return candidate
    }

    private fun looksLikeImage(file: File): Boolean {
        return try {
            val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(file.absolutePath, opts)
            opts.outWidth > 0 && opts.outHeight > 0
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchText(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            requestMethod = "GET"
            instanceFollowRedirects = true
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
