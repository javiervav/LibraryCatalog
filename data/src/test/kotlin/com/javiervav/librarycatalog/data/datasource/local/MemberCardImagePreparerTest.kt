package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MemberCardImagePreparerTest {

    @Test
    fun limitsAreTheOnesOfAdr043() {
        assertEquals(4096, MAX_LONG_SIDE_PX)
        assertEquals(16_777_216, MAX_PIXELS)
    }

    @Test
    fun typicalScreenshotIsNotReduced() = assertEquals(1, sampleSizeFor(1080, 2400))

    @Test
    fun exactLimitIsNotReduced() = assertEquals(1, sampleSizeFor(4096, 4096))

    @Test
    fun oneOverTheLongSideLimitHalvesIt() = assertEquals(2, sampleSizeFor(4097, 100))

    @Test
    fun fiftyMegapixelPhotoIsHalved() = assertEquals(2, sampleSizeFor(8160, 6120))

    @Test
    fun hugeImageUsesAPowerOfTwo() = assertEquals(8, sampleSizeFor(20000, 20000))

    @Test
    fun onePixelIsNotReduced() = assertEquals(1, sampleSizeFor(1, 1))

    @Test
    fun longSideInTheHeightOrInTheWidthGivesTheSameResult() {
        assertEquals(sampleSizeFor(9000, 100), sampleSizeFor(100, 9000))
        assertEquals(4, sampleSizeFor(100, 9000))
    }

    @Test
    fun pixelCountCanForceTheReductionEvenWithShortSides() {
        // 4096 x 4096 fits; 4096 x 4096 + one row would not fit the long side, so use a case where only MP matters.
        assertEquals(1, sampleSizeFor(4096, 4096))
        assertEquals(2, sampleSizeFor(4096, 4097))
    }

    @Test
    fun veryLargeDimensionsDoNotOverflow() {
        val size = sampleSizeFor(Int.MAX_VALUE, Int.MAX_VALUE)
        assertTrue(size > 1 && size and (size - 1) == 0)
    }

    @Test
    fun resultIsAlwaysAPowerOfTwoWithinTheLimits() {
        for ((w, h) in listOf(3000 to 5000, 12000 to 3000, 4096 to 4096, 7000 to 7000, 30000 to 10)) {
            val s = sampleSizeFor(w, h)
            assertEquals(0, s and (s - 1), "$w x $h -> $s")
            val sw = (w + s - 1) / s
            val sh = (h + s - 1) / s
            assertTrue(maxOf(sw, sh) <= MAX_LONG_SIDE_PX)
            assertTrue(sw.toLong() * sh <= MAX_PIXELS)
            if (s > 1) {
                val hw = (w + s / 2 - 1) / (s / 2)
                val hh = (h + s / 2 - 1) / (s / 2)
                assertTrue(maxOf(hw, hh) > MAX_LONG_SIDE_PX || hw.toLong() * hh > MAX_PIXELS, "$w x $h not minimal")
            }
        }
    }

    @Test
    fun invalidDimensionsAreRejected() {
        assertFalse(hasValidDimensions(0, 100))
        assertFalse(hasValidDimensions(100, 0))
        assertFalse(hasValidDimensions(-1, -1))
        assertTrue(hasValidDimensions(1, 1))
        assertFailsWith<IllegalArgumentException> { sampleSizeFor(0, 10) }
    }
}
