package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoritesReorderTest {
    private fun card(id: String) =
        FavoriteUIModel(id = id, title = id, shelfMarks = emptyList(), check = AvailabilityCheckUIModel.NotChecked)

    private val cards = listOf(card("1"), card("2"), card("3"))

    @Test
    fun `can drag with two or more favorites and nothing else going on`() {
        assertTrue(canDrag(favoritesCount = 2, hasPendingOrder = false, draggedId = null, cardId = "1"))
        assertTrue(canDrag(favoritesCount = 5, hasPendingOrder = false, draggedId = null, cardId = "1"))
    }

    @Test
    fun `cannot drag with a single favorite or none`() {
        assertFalse(canDrag(favoritesCount = 1, hasPendingOrder = false, draggedId = null, cardId = "1"))
        assertFalse(canDrag(favoritesCount = 0, hasPendingOrder = false, draggedId = null, cardId = "1"))
    }

    @Test
    fun `cannot start a second drag while an order is pending`() {
        assertFalse(canDrag(favoritesCount = 3, hasPendingOrder = true, draggedId = null, cardId = "1"))
    }

    @Test
    fun `while a card is dragged only that card keeps the gesture`() {
        assertTrue(canDrag(favoritesCount = 3, hasPendingOrder = false, draggedId = "1", cardId = "1"))
        assertFalse(canDrag(favoritesCount = 3, hasPendingOrder = false, draggedId = "1", cardId = "2"))
    }

    @Test
    fun `pending order is reached when the state has that order`() {
        assertTrue(pendingOrderReached(listOf(card("3"), card("1"), card("2")), listOf("3", "1", "2")))
    }

    @Test
    fun `pending order is not reached while the state keeps the old order`() {
        assertFalse(pendingOrderReached(cards, listOf("3", "1", "2")))
    }

    @Test
    fun `pending order is reached when only the missing ids go first and already are`() {
        // "1" is missing from the pending order, so it goes first: [1, 3, 2].
        assertTrue(pendingOrderReached(listOf(card("1"), card("3"), card("2")), listOf("3", "2")))
        assertFalse(pendingOrderReached(cards, listOf("3", "2")))
    }

    @Test
    fun `swapped exchanges two positions`() {
        assertEquals(listOf("2", "1", "3"), swapped(listOf("1", "2", "3"), "1", "2"))
        assertEquals(listOf("1", "3", "2"), swapped(listOf("1", "2", "3"), "3", "2"))
    }

    @Test
    fun `swapped with an unknown id keeps the order`() {
        assertEquals(listOf("1", "2"), swapped(listOf("1", "2"), "1", "9"))
    }

    @Test
    fun `layout matches the order when the visible ids are a consecutive run`() {
        val order = listOf("a", "b", "c", "d")
        assertTrue(layoutMatchesOrder(listOf("a", "b", "c", "d"), order))
        assertTrue(layoutMatchesOrder(listOf("b", "c"), order))
    }

    @Test
    fun `layout does not match right after a swap`() {
        val order = listOf("b", "a", "c")
        assertFalse(layoutMatchesOrder(listOf("a", "b", "c"), order))
    }

    @Test
    fun `layout does not match with no visible items or unknown ids`() {
        assertFalse(layoutMatchesOrder(emptyList(), listOf("a")))
        assertFalse(layoutMatchesOrder(listOf("z"), listOf("a")))
        assertFalse(layoutMatchesOrder(listOf("a", "b", "c"), listOf("a", "b")))
    }

    @Test
    fun `layout top after moving down is below the neighbour that took the slot`() {
        val dragged = DragItemBounds("a", top = 0f, bottom = 100f)
        val neighbour = DragItemBounds("b", top = 108f, bottom = 148f)
        assertEquals(48f, layoutTopAfterSwap(dragged, neighbour, spacing = 8f, movingDown = true))
    }

    @Test
    fun `layout top after moving up is the old top of the neighbour`() {
        val neighbour = DragItemBounds("a", top = 20f, bottom = 60f)
        val dragged = DragItemBounds("b", top = 68f, bottom = 168f)
        assertEquals(20f, layoutTopAfterSwap(dragged, neighbour, spacing = 8f, movingDown = false))
    }

    @Test
    fun `offset after a swap keeps the card where it was on screen`() {
        // Moving down: layout top 0 -> 48, offset 70 -> 22: same screen top (70) before and after.
        assertEquals(22f, offsetAfterSwap(offset = 70f, oldLayoutTop = 0f, newLayoutTop = 48f))
        // Moving up: layout top 68 -> 20, offset -50 -> -2: same screen top (18).
        assertEquals(-2f, offsetAfterSwap(offset = -50f, oldLayoutTop = 68f, newLayoutTop = 20f))
    }

    @Test
    fun `scroll is pinned when the swap involves the first visible item`() {
        assertTrue(shouldPinScroll(firstVisibleIndex = 0, draggedIndex = 0, targetIndex = 1))
        assertTrue(shouldPinScroll(firstVisibleIndex = 4, draggedIndex = 5, targetIndex = 4))
        assertFalse(shouldPinScroll(firstVisibleIndex = 0, draggedIndex = 1, targetIndex = 2))
    }

    @Test
    fun `taps are enabled only with no drag and no pending order`() {
        assertTrue(tapsEnabled(isDragActive = false, hasPendingOrder = false))
        assertFalse(tapsEnabled(isDragActive = true, hasPendingOrder = false))
        assertFalse(tapsEnabled(isDragActive = false, hasPendingOrder = true))
        assertFalse(tapsEnabled(isDragActive = true, hasPendingOrder = true))
    }
}
