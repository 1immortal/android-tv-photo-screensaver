package com.zeldin.tvscreensaver.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlideshowPlaylistTest {
    private fun photos(n: Int) = (1..n).map {
        PhotoRef(id = "$it", uriString = "file:///p$it.jpg", displayName = "p$it.jpg")
    }

    @Test
    fun emptyPlaylistReturnsNull() {
        val p = SlideshowPlaylist(emptyList(), shuffle = false)
        assertTrue(p.isEmpty())
        assertNull(p.next())
    }

    @Test
    fun sequentialOrderWithoutShuffle() {
        val p = SlideshowPlaylist(photos(3), shuffle = false)
        assertEquals("1", p.next()?.id)
        assertEquals("2", p.next()?.id)
        assertEquals("3", p.next()?.id)
        assertEquals("1", p.next()?.id)
    }

    @Test
    fun shuffleUsesAllItems() {
        val seq = mutableListOf(0) // first random call returns 0 often; use deterministic
        var i = 0
        val random = { max: Int ->
            // cycle through values
            val v = (i++ % max)
            v
        }
        val p = SlideshowPlaylist(photos(4), shuffle = true, random = random)
        val seen = mutableSetOf<String>()
        repeat(4) { seen += p.next()!!.id }
        assertEquals(setOf("1", "2", "3", "4"), seen)
        assertNotNull(p.current())
    }

    @Test
    fun updateItemsResets() {
        val p = SlideshowPlaylist(photos(2), shuffle = false)
        p.next()
        p.updateItems(photos(1))
        assertEquals(1, p.size())
        assertEquals("1", p.next()?.id)
    }
}
