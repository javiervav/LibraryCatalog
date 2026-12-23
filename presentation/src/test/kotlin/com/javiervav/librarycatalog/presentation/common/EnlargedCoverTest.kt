package com.javiervav.librarycatalog.presentation.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EnlargedCoverTest {

    @Test
    fun `closes by itself when it failed before painting anything`() {
        assertTrue(shouldCloseEnlargedCover(failed = true, anythingPainted = false))
    }

    @Test
    fun `does not close when it failed after painting something`() {
        assertFalse(shouldCloseEnlargedCover(failed = true, anythingPainted = true))
    }

    @Test
    fun `does not close without a failure`() {
        assertFalse(shouldCloseEnlargedCover(failed = false, anythingPainted = false))
        assertFalse(shouldCloseEnlargedCover(failed = false, anythingPainted = true))
    }

    @Test
    fun `fade lasts 200 ms with animations`() {
        assertEquals(200, enlargedCoverFadeMillis(animationsEnabled = true))
    }

    @Test
    fun `no fade without animations`() {
        assertEquals(0, enlargedCoverFadeMillis(animationsEnabled = false))
    }

    @Test
    fun `cover is enlargeable only with a callback and a painted image`() {
        assertTrue(isCoverEnlargeable(hasOnEnlarge = true, imagePainted = true))
        assertFalse(isCoverEnlargeable(hasOnEnlarge = true, imagePainted = false))
        assertFalse(isCoverEnlargeable(hasOnEnlarge = false, imagePainted = true))
        assertFalse(isCoverEnlargeable(hasOnEnlarge = false, imagePainted = false))
    }
}
