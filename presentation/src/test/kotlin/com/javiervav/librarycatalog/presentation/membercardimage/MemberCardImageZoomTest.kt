package com.javiervav.librarycatalog.presentation.membercardimage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class MemberCardImageZoomTest {
    // Phone in portrait and a tall screenshot (9:19.5) that fits by height.
    private val container = Size(400f, 800f)
    private val image = Size(900f, 1950f)
    private val fitted = fittedImageSize(image, container)

    @Test
    fun `fitted size keeps the aspect ratio and touches one side of the container`() {
        assertEquals(800f, fitted.height, 0.01f)
        assertEquals(800f * 900f / 1950f, fitted.width, 0.01f)
        val wide = fittedImageSize(Size(2000f, 1000f), container)
        assertEquals(Size(400f, 200f), wide)
    }

    @Test
    fun `fitted size falls back to the container when a size is unknown`() {
        assertEquals(container, fittedImageSize(Size.Zero, container))
        assertEquals(Size.Zero, fittedImageSize(image, Size.Zero))
    }

    @Test
    fun `max offset is zero at 1x and when the scaled image is smaller than the container`() {
        assertEquals(Offset.Zero, maxImageOffset(1f, fitted, container))
        // Fitted width is 369 px: even at 1.05x it is narrower than the 400 px container.
        assertEquals(0f, maxImageOffset(1.05f, fitted, container).x)
    }

    @Test
    fun `max offset grows with the scale on the axis that overflows`() {
        val offset = maxImageOffset(4f, fitted, container)
        assertEquals((fitted.width * 4f - 400f) / 2f, offset.x, 0.01f)
        assertEquals((800f * 4f - 800f) / 2f, offset.y, 0.01f)
    }

    @Test
    fun `coerced clamps the scale to 1x and 4x`() {
        assertEquals(1f, ImageTransform(0.3f).coerced(fitted, container).scale)
        assertEquals(4f, ImageTransform(9f).coerced(fitted, container).scale)
        assertEquals(2.5f, ImageTransform(2.5f).coerced(fitted, container).scale)
    }

    @Test
    fun `coerced clamps the offset to the bounds of the scaled image`() {
        val result = ImageTransform(2f, Offset(10_000f, -10_000f)).coerced(fitted, container)
        val limit = maxImageOffset(2f, fitted, container)
        assertEquals(Offset(limit.x, -limit.y), result.offset)
        // Offsets inside the bounds do not change.
        val inside = ImageTransform(2f, Offset(5f, -7f))
        assertEquals(inside, inside.coerced(fitted, container))
    }

    @Test
    fun `at 1x any offset collapses to the centre`() {
        assertEquals(Offset.Zero, ImageTransform(1f, Offset(50f, 50f)).coerced(fitted, container).offset)
    }

    @Test
    fun `pinch is limited to the zoom range`() {
        val zoomedIn = ImageTransform().transformedBy(100f, Offset.Zero, Offset.Zero, fitted, container)
        assertEquals(4f, zoomedIn.scale)
        val zoomedOut = zoomedIn.transformedBy(0.001f, Offset.Zero, Offset.Zero, fitted, container)
        assertEquals(1f, zoomedOut.scale)
        assertEquals(Offset.Zero, zoomedOut.offset)
    }

    @Test
    fun `dragging at 1x does not move the image`() {
        val result = ImageTransform().transformedBy(1f, Offset(80f, 120f), Offset.Zero, fitted, container)
        assertEquals(ImageTransform(), result)
    }

    @Test
    fun `dragging a zoomed image moves it and stops at the edge`() {
        val zoomed = ImageTransform(3f)
        val moved = zoomed.transformedBy(1f, Offset(10f, 20f), Offset.Zero, fitted, container)
        assertEquals(Offset(10f, 20f), moved.offset)
        val limit = maxImageOffset(3f, fitted, container)
        val atEdge = zoomed.transformedBy(1f, Offset(10_000f, 10_000f), Offset.Zero, fitted, container)
        assertEquals(limit, atEdge.offset)
    }

    @Test
    fun `zooming around a focus keeps the point under the focus`() {
        // A point right of the centre: at 2x the image shifts left by the focus distance.
        val focus = Offset(100f, 0f)
        val result = ImageTransform().transformedBy(2f, Offset.Zero, focus, fitted, container)
        assertEquals(2f, result.scale)
        assertTrue(maxImageOffset(2f, fitted, container).x > 100f)
        assertEquals(-100f, result.offset.x, 0.01f)
    }

    @Test
    fun `zooming out back to 1x returns to the centre`() {
        val result = ImageTransform(2f, Offset(30f, 40f)).transformedBy(0.5f, Offset.Zero, Offset(50f, 50f), fitted, container)
        assertEquals(ImageTransform(), result)
    }

    @Test
    fun `double tap on the fitted image zooms to 2x`() {
        val result = ImageTransform().afterDoubleTap(Offset.Zero, fitted, container)
        assertEquals(DoubleTapImageScale, result.scale)
        assertEquals(Offset.Zero, result.offset)
        assertTrue(result.isZoomed)
    }

    @Test
    fun `double tap off centre zooms around the tap within the bounds`() {
        val result = ImageTransform().afterDoubleTap(Offset(0f, -300f), fitted, container)
        val limit = maxImageOffset(DoubleTapImageScale, fitted, container)
        assertEquals(DoubleTapImageScale, result.scale)
        // The point 300 px above the centre stays under the finger: the image moves 300 px down.
        assertEquals(300f, result.offset.y, 0.01f)
        assertTrue(result.offset.y <= limit.y)
    }

    @Test
    fun `double tap on a zoomed image goes back to the fitted one`() {
        assertEquals(ImageTransform(), ImageTransform(3f, Offset(20f, 20f)).afterDoubleTap(Offset(10f, 10f), fitted, container))
        assertEquals(ImageTransform(), ImageTransform(4f).afterDoubleTap(Offset.Zero, fitted, container))
    }

    @Test
    fun `a double tap sequence alternates between fitted and zoomed`() {
        var transform = ImageTransform()
        val states = List(4) {
            transform = transform.afterDoubleTap(Offset.Zero, fitted, container)
            transform.isZoomed
        }
        assertEquals(listOf(true, false, true, false), states)
    }

    @Test
    fun `a saved transform is re-coerced to a new container after rotation`() {
        val landscape = Size(800f, 400f)
        val landscapeFitted = fittedImageSize(image, landscape)
        val saved = ImageTransform(4f, maxImageOffset(4f, fitted, container))
        val result = saved.coerced(landscapeFitted, landscape)
        val limit = maxImageOffset(4f, landscapeFitted, landscape)
        assertEquals(limit.x, result.offset.x, 0.01f)
        assertEquals(limit.y, result.offset.y, 0.01f)
        assertFalse(result.offset.x > limit.x)
    }
}
