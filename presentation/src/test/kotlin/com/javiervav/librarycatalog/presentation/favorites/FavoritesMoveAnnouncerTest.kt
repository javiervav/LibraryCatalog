package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoritesMoveAnnouncerTest {
    private var now = 10_000L
    private val announcer = MoveAnnouncer { now }

    private fun step(position: Int, repeating: Boolean = false, released: Boolean = false) =
        announcer.announce("Book", position, 12, repeating, released)

    @Test
    fun `every single step announces, even in quick succession`() {
        assertTrue(step(5))
        now += 10
        assertTrue(step(6))
        assertEquals(6, announcer.current?.position)
    }

    @Test
    fun `while repeating it announces at most once per second`() {
        assertTrue(step(5, repeating = true))
        now += 125
        assertFalse(step(6, repeating = true))
        now += 800
        assertFalse(step(7, repeating = true))
        now += 100
        assertTrue(step(8, repeating = true))
        assertEquals(8, announcer.current?.position)
    }

    @Test
    fun `release announces the final position once`() {
        assertTrue(step(5, repeating = true))
        now += 125
        assertFalse(step(6, repeating = true))
        now += 50
        assertTrue(step(6, repeating = true, released = true))
        assertEquals(6, announcer.current?.position)
    }

    @Test
    fun `release does not repeat the announcement already made`() {
        assertTrue(step(5, repeating = true))
        now += 50
        assertFalse(step(5, repeating = true, released = true))
    }

    @Test
    fun `each announcement has a new sequence`() {
        step(5)
        val first = announcer.current!!.sequence
        step(5)
        assertTrue(announcer.current!!.sequence != first)
    }

    @Test
    fun `reset clears the announcement and the throttle`() {
        step(5, repeating = true)
        announcer.reset()
        assertNull(announcer.current)
        assertTrue(step(6, repeating = true))
    }
}
