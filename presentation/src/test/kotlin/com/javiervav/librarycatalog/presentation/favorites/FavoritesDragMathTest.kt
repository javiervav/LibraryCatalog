package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FavoritesDragMathTest {
    // a: 0-100 (centre 50), b: 100-300 (centre 200, several copies), c: 300-400 (centre 350)
    private val visible = listOf(
        DragItemBounds("a", 0f, 100f),
        DragItemBounds("b", 100f, 300f),
        DragItemBounds("c", 300f, 400f),
    )

    @Test
    fun `no swap down before the centre is crossed`() {
        // dragged a, height 100, centre 199 < 200
        assertNull(swapTarget("a", 149f, 249f, movingDown = true, visible))
    }

    @Test
    fun `no swap down when centres are exactly equal`() {
        assertNull(swapTarget("a", 150f, 250f, movingDown = true, visible))
    }

    @Test
    fun `swap down once the centre is crossed`() {
        assertEquals("b", swapTarget("a", 151f, 251f, movingDown = true, visible))
    }

    @Test
    fun `swap up once the centre is crossed`() {
        // dragged c (height 100), centre 199 < 200
        assertEquals("b", swapTarget("c", 149f, 249f, movingDown = false, visible))
    }

    @Test
    fun `no swap up before the centre is crossed or when equal`() {
        assertNull(swapTarget("c", 150f, 250f, movingDown = false, visible))
        assertNull(swapTarget("c", 200f, 300f, movingDown = false, visible))
    }

    @Test
    fun `taller neighbour uses its own centre`() {
        // dragged a centre 200 equals b centre: no swap; 201 swaps
        assertNull(swapTarget("a", 150f, 250f, movingDown = true, visible))
        assertEquals("b", swapTarget("a", 151f, 251f, movingDown = true, visible))
        // taller dragged card b (200 high) moving down towards c: centre must exceed 350
        assertNull(swapTarget("b", 250f, 450f, movingDown = true, visible))
        assertEquals("c", swapTarget("b", 251f, 451f, movingDown = true, visible))
    }

    @Test
    fun `only the nearest neighbour is returned even if several are crossed`() {
        assertEquals("b", swapTarget("a", 500f, 600f, movingDown = true, visible))
        assertEquals("b", swapTarget("c", -300f, -200f, movingDown = false, visible))
    }

    @Test
    fun `first item has no neighbour above`() {
        assertNull(swapTarget("a", -500f, -400f, movingDown = false, visible))
    }

    @Test
    fun `last item has no neighbour below`() {
        assertNull(swapTarget("c", 900f, 1000f, movingDown = true, visible))
    }

    @Test
    fun `single item has no neighbour`() {
        val single = listOf(DragItemBounds("a", 0f, 100f))
        assertNull(swapTarget("a", 500f, 600f, movingDown = true, single))
        assertNull(swapTarget("a", -500f, -400f, movingDown = false, single))
    }

    @Test
    fun `dragged item is not its own neighbour`() {
        assertNull(swapTarget("a", 0f, 100f, movingDown = true, listOf(DragItemBounds("a", 0f, 100f))))
    }

    @Test
    fun `dragged item not visible gives null`() {
        assertNull(swapTarget("x", 150f, 250f, movingDown = true, visible))
    }

    @Test
    fun `empty visible list gives null`() {
        assertNull(swapTarget("a", 0f, 100f, movingDown = true, emptyList()))
    }

    // Viewport 0..1000, band 72, max 10.
    private fun scroll(top: Float, bottom: Float) = autoscrollDelta(top, bottom, 0f, 1000f, 72f, 10f)

    @Test
    fun `no autoscroll outside the bands`() {
        assertEquals(0f, scroll(200f, 300f))
    }

    @Test
    fun `band limits are exclusive`() {
        assertEquals(0f, scroll(72f, 172f))
        assertEquals(0f, scroll(800f, 928f))
    }

    @Test
    fun `top band scrolls up proportionally`() {
        assertEquals(-5f, scroll(36f, 136f))
        assertEquals(-2.5f, scroll(54f, 154f))
    }

    @Test
    fun `bottom band scrolls down proportionally`() {
        assertEquals(5f, scroll(800f, 964f))
        assertEquals(2.5f, scroll(800f, 946f))
    }

    @Test
    fun `maximum at the edge`() {
        assertEquals(-10f, scroll(0f, 100f))
        assertEquals(10f, scroll(900f, 1000f))
    }

    @Test
    fun `maximum is capped past the edge`() {
        assertEquals(-10f, scroll(-50f, 50f))
        assertEquals(10f, scroll(950f, 1050f))
    }

    @Test
    fun `viewport not starting at zero`() {
        assertEquals(-10f, autoscrollDelta(100f, 200f, 100f, 900f, 72f, 10f))
        assertEquals(10f, autoscrollDelta(700f, 900f, 100f, 900f, 72f, 10f))
        assertEquals(0f, autoscrollDelta(300f, 400f, 100f, 900f, 72f, 10f))
    }

    @Test
    fun `card taller than the viewport follows the closest edge`() {
        assertEquals(-10f, scroll(0f, 990f))
        assertEquals(10f, scroll(30f, 1000f))
        assertEquals(-7.5f, scroll(18f, 964f))
        assertEquals(10f, scroll(36f, 1050f))
    }

    @Test
    fun `card taller than the viewport with equal distances gives zero`() {
        assertEquals(0f, scroll(20f, 980f))
    }

    @Test
    fun `degenerate band or maximum gives zero`() {
        assertEquals(0f, autoscrollDelta(0f, 100f, 0f, 1000f, 0f, 10f))
        assertEquals(0f, autoscrollDelta(0f, 100f, 0f, 1000f, 72f, 0f))
    }
}
