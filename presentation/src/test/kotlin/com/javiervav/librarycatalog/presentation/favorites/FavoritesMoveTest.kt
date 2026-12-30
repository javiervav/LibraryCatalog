package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoritesMoveTest {
    private val order = listOf("a", "b", "c", "d", "e", "f", "g")

    @Test
    fun `movedBy moves up one`() = assertEquals(listOf("a", "c", "b"), listOf("a", "b", "c").movedBy("c", -1))

    @Test
    fun `movedBy moves down one`() = assertEquals(listOf("b", "a", "c"), listOf("a", "b", "c").movedBy("a", 1))

    @Test
    fun `movedBy moves down five`() =
        assertEquals(listOf("b", "c", "d", "e", "f", "a", "g"), order.movedBy("a", 5))

    @Test
    fun `movedBy past the end stays last`() = assertEquals(listOf("b", "c", "a"), listOf("a", "b", "c").movedBy("a", 10))

    @Test
    fun `movedBy past the start goes first`() = assertEquals(listOf("c", "a", "b"), listOf("a", "b", "c").movedBy("c", -10))

    @Test
    fun `movedBy at the limit returns the same list`() {
        val list = listOf("a", "b", "c")
        assertEquals(list, list.movedBy("c", 1))
        assertEquals(list, list.movedBy("a", -1))
    }

    @Test
    fun `movedBy with a missing id returns the same list`() =
        assertEquals(order, order.movedBy("z", 2))

    @Test
    fun `movedBy in a list of two swaps them`() {
        assertEquals(listOf("b", "a"), listOf("a", "b").movedBy("a", 1))
        assertEquals(listOf("b", "a"), listOf("a", "b").movedBy("b", -1))
    }

    @Test
    fun `movedTo goes to the first and the last index`() {
        assertEquals(listOf("d", "a", "b", "c", "e", "f", "g"), order.movedTo("d", 0))
        assertEquals(listOf("a", "b", "c", "e", "f", "g", "d"), order.movedTo("d", order.lastIndex))
    }

    @Test
    fun `movedTo clamps an index out of range`() {
        assertEquals(order.movedTo("d", 0), order.movedTo("d", -4))
        assertEquals(order.movedTo("d", order.lastIndex), order.movedTo("d", 99))
    }

    @Test
    fun `movedTo where it already is returns the same list`() {
        assertEquals(order, order.movedTo("c", 2))
        assertEquals(order, order.movedTo("z", 2))
    }

    @Test
    fun `moved applies the four steps`() {
        val list = listOf("a", "b", "c", "d")
        assertEquals(listOf("c", "a", "b", "d"), list.moved("c", MoveStep.TOP))
        assertEquals(listOf("a", "c", "b", "d"), list.moved("c", MoveStep.UP))
        assertEquals(listOf("a", "b", "d", "c"), list.moved("c", MoveStep.DOWN))
        assertEquals(listOf("a", "b", "d", "c"), list.moved("c", MoveStep.BOTTOM))
    }

    @Test
    fun `availableSteps of the first, last and a middle card`() {
        val list = listOf("a", "b", "c")
        assertEquals(setOf(MoveStep.DOWN, MoveStep.BOTTOM), availableSteps(list, "a"))
        assertEquals(setOf(MoveStep.TOP, MoveStep.UP), availableSteps(list, "c"))
        assertEquals(MoveStep.entries.toSet(), availableSteps(list, "b"))
    }

    @Test
    fun `availableSteps of a card that is not in the list is empty`() {
        assertEquals(emptySet(), availableSteps(listOf("a", "b"), "z"))
        assertEquals(emptySet(), availableSteps(listOf("a"), "a"))
    }

    @Test
    fun `availableSteps offers exactly the steps that change the order`() {
        val list = listOf("a", "b", "c", "d")

        for ((index, id) in list.withIndex()) {
            val changing = MoveStep.entries.filter { list.moved(id, it) != list }.toSet()
            assertEquals(changing, availableStepsAt(index, list.size), "index=$index")
        }
    }

    @Test
    fun `availableSteps in a list of two`() {
        val list = listOf("a", "b")
        assertEquals(setOf(MoveStep.DOWN, MoveStep.BOTTOM), availableSteps(list, "a"))
        assertEquals(setOf(MoveStep.TOP, MoveStep.UP), availableSteps(list, "b"))
    }

    @Test
    fun `canEnterMoveMode needs two favorites, no pending order and no mode`() {
        assertTrue(canEnterMoveMode(2, hasPendingOrder = false, inMoveMode = false))
        assertTrue(canEnterMoveMode(5, hasPendingOrder = false, inMoveMode = false))
        assertFalse(canEnterMoveMode(1, hasPendingOrder = false, inMoveMode = false))
        assertFalse(canEnterMoveMode(0, hasPendingOrder = false, inMoveMode = false))
        assertFalse(canEnterMoveMode(2, hasPendingOrder = true, inMoveMode = false))
        assertFalse(canEnterMoveMode(2, hasPendingOrder = false, inMoveMode = true))
        assertFalse(canEnterMoveMode(1, hasPendingOrder = true, inMoveMode = true))
    }

    @Test
    fun `nextRepeatDelayMillis at the boundaries`() {
        assertEquals(400L, nextRepeatDelayMillis(0))
        assertEquals(1L, nextRepeatDelayMillis(399))
        assertEquals(333L, nextRepeatDelayMillis(400))
        assertEquals(333L, nextRepeatDelayMillis(999))
        assertEquals(125L, nextRepeatDelayMillis(1000))
        assertEquals(125L, nextRepeatDelayMillis(5000))
    }

    @Test
    fun `simulated hold repeats at 400 ms then about 3 and about 8 per second`() {
        var held = 0L
        val repeatTimes = mutableListOf<Long>()
        while (held < 3_000) {
            held += nextRepeatDelayMillis(held)
            repeatTimes += held
        }
        assertEquals(400L, repeatTimes.first())
        // Up to 1 s there are 2 repeats (400 and 733 ms, about 3 per second); between 1 s and 2 s, 8.
        assertEquals(8, repeatTimes.count { it in 1_001..2_000 })
        assertEquals(listOf(400L, 733L), repeatTimes.filter { it <= 1_000 })
    }

    @Test
    fun `keepVisibleDelta is zero when the card is inside`() =
        assertEquals(0f, keepVisibleDelta(100f, 300f, 0f, 1000f, 16f))

    @Test
    fun `keepVisibleDelta is negative when the card sticks out at the top`() =
        assertEquals(-26f, keepVisibleDelta(-10f, 190f, 0f, 1000f, 16f))

    @Test
    fun `keepVisibleDelta is positive when the card sticks out at the bottom`() =
        assertEquals(36f, keepVisibleDelta(800f, 1020f, 0f, 1000f, 16f))

    @Test
    fun `keepVisibleDelta is zero exactly at the margin`() {
        assertEquals(0f, keepVisibleDelta(16f, 216f, 0f, 1000f, 16f))
        assertEquals(0f, keepVisibleDelta(784f, 984f, 0f, 1000f, 16f))
    }

    @Test
    fun `keepVisibleDelta aligns a card taller than the viewport to the top`() =
        assertEquals(84f, keepVisibleDelta(100f, 1500f, 0f, 1000f, 16f))

    @Test
    fun `shouldAnnounceMove on a tap, while repeating and on release`() {
        assertTrue(shouldAnnounceMove(repeating = false, released = false, millisSinceLastAnnouncement = 0))
        assertFalse(shouldAnnounceMove(repeating = true, released = false, millisSinceLastAnnouncement = 300))
        assertTrue(shouldAnnounceMove(repeating = true, released = false, millisSinceLastAnnouncement = 1000))
        assertTrue(shouldAnnounceMove(repeating = true, released = true, millisSinceLastAnnouncement = 10))
    }
}
