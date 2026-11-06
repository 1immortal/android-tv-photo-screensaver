package com.zeldin.tvscreensaver.source

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

object BitmapDecoder {
    fun decode(
        context: Context,
        uriString: String,
        maxWidth: Int,
        maxHeight: Int,
    ): Bitmap? {
        return try {
            if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
                decodeHttp(uriString, maxWidth, maxHeight)
            } else {
                decodeContent(context, Uri.parse(uriString), maxWidth, maxHeight)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeContent(
        context: Context,
        uri: Uri,
        maxWidth: Int,
        maxHeight: Int,
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: return null
        val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxWidth, maxHeight)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }

    private fun decodeHttp(urlString: String, maxWidth: Int, maxHeight: Int): Bitmap? {
        val bytes = fetchBytes(urlString) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxWidth, maxHeight)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun fetchBytes(urlString: String): ByteArray? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }

    fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        if (width <= 0 || height <= 0 || reqWidth <= 0 || reqHeight <= 0) return 1
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    fun openStream(context: Context, uriString: String): InputStream? {
        return if (uriString.startsWith("http")) {
            val conn = URL(uriString).openConnection() as HttpURLConnection
            conn.connectTimeout = 8_000
            conn.readTimeout = 12_000
            conn.inputStream
        } else {
            context.contentResolver.openInputStream(Uri.parse(uriString))
        }
    }
}
