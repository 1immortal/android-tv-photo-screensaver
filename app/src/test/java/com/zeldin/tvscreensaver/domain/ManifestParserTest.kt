package com.zeldin.tvscreensaver.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestParserTest {
    @Test
    fun parsesNewlineUrlsAndSkipsComments() {
        val body = """
            # comment
            https://example.com/a.jpg
            http://example.com/b.png

            javascript:alert(1)
            ftp://nope/c.jpg
            https://example.com/a.jpg
        """.trimIndent()
        val urls = ManifestParser.parseHttpManifest(body)
        assertEquals(
            listOf("https://example.com/a.jpg", "http://example.com/b.png"),
            urls,
        )
    }

    @Test
    fun parsesJsonArray() {
        val body = """["https://cdn.example/x.webp", "https://cdn.example/y.jpg"]"""
        val urls = ManifestParser.parseHttpManifest(body)
        assertEquals(2, urls.size)
        assertTrue(urls[0].endsWith("x.webp"))
    }

    @Test
    fun emptyAndCorruptProduceEmpty() {
        assertTrue(ManifestParser.parseHttpManifest("").isEmpty())
        assertTrue(ManifestParser.parseHttpManifest("not a url").isEmpty())
        assertTrue(ManifestParser.parseHttpManifest("[]").isEmpty())
    }

    @Test
    fun imageNameDetection() {
        assertTrue(ManifestParser.isLikelyImageName("Photo.JPG"))
        assertTrue(ManifestParser.isLikelyImageName("a.webp"))
        assertFalse(ManifestParser.isLikelyImageName("notes.txt"))
        assertFalse(ManifestParser.isLikelyImageName("noext"))
    }
}
