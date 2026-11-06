package com.zeldin.tvscreensaver.domain

enum class ScaleMode { FIT, CROP }

enum class AppLanguage { SYSTEM, HEBREW, ENGLISH }

data class SlideshowConfig(
    val intervalSeconds: Int = 8,
    val shuffle: Boolean = true,
    val scaleMode: ScaleMode = ScaleMode.FIT,
)

data class PhotoRef(
    val id: String,
    val uriString: String,
    val displayName: String = "",
)

sealed class SourceStatus {
    data class Ready(val count: Int) : SourceStatus()
    data object Empty : SourceStatus()
    data object PermissionLost : SourceStatus()
    data class HttpError(val message: String) : SourceStatus()
}
