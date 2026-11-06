package com.zeldin.tvscreensaver.source

import com.zeldin.tvscreensaver.domain.SourceStatus
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import com.zeldin.tvscreensaver.data.PrefsRepository

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PhotoLibraryStatusTest {
    @Test
    fun noSourceWhenEmpty() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = PrefsRepository(context)
        prefs.safTreeUri = null
        prefs.httpManifestUrl = null
        val library = PhotoLibrary(context, prefs)
        library.clearInternal()
        val (list, status) = library.listPhotos()
        assertTrue(list.isEmpty())
        assertTrue(status is SourceStatus.Empty)
    }

    @Test
    fun internalImportAppearsInList() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = PrefsRepository(context)
        val library = PhotoLibrary(context, prefs)
        library.clearInternal()
        val dir = library.internalPhotosDir()
        val file = java.io.File(dir, "sample.jpg")
        // Minimal JPEG SOI/EOI markers — decode bounds may fail; name still counts as image.
        file.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
        val (list, status) = library.listPhotos()
        assertTrue(list.any { it.displayName == "sample.jpg" })
        assertTrue(status is SourceStatus.Ready)
    }
}
