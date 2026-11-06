package com.zeldin.tvscreensaver.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BitmapDecoderTest {
    @Test
    fun sampleSizePowerOfTwo() {
        assertEquals(1, BitmapDecoder.calculateInSampleSize(100, 100, 200, 200))
        assertEquals(1, BitmapDecoder.calculateInSampleSize(800, 600, 800, 600))
        val s = BitmapDecoder.calculateInSampleSize(4000, 3000, 1280, 720)
        assertTrue(s >= 2)
        // power of two
        assertEquals(s, Integer.highestOneBit(s))
    }

    @Test
    fun invalidDimensionsDefaultToOne() {
        assertEquals(1, BitmapDecoder.calculateInSampleSize(0, 0, 100, 100))
        assertEquals(1, BitmapDecoder.calculateInSampleSize(100, 100, 0, 0))
    }
}
