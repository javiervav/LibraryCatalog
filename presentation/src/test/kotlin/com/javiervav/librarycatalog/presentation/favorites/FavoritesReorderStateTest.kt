package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoritesReorderStateTest {
    private fun card(id: String) =
        FavoriteUIModel(id = id, title = id, shelfMarks = emptyList(), check = AvailabilityCheckUIModel.NotChecked)

    private val order = listOf("a", "b", "c")
    private val cards = order.map(::card)

    private fun started(): FavoritesReorderState =
        FavoritesReorderState().also { assertTrue(it.start("a", order, liftEffects = true)) }

    @Test
    fun `start lifts the card and shows the provisional order`() {
        val state = started()
        assertEquals("a", state.draggedId)
        assertTrue(state.isDragging)
        assertEquals(1f, state.lift)
        assertEquals(order, state.displayOrder)
    }

    @Test
    fun `start is ignored while another drag is active or the id is unknown`() {
        val state = started()
        assertFalse(state.start("b", order, liftEffects = true))
        assertEquals("a", state.draggedId)
        assertFalse(FavoritesReorderState().start("z", order, liftEffects = true))
    }

    @Test
    fun `reduced motion is remembered per drag`() {
        val state = FavoritesReorderState()
        state.start("a", order, liftEffects = false)
        assertFalse(state.liftEffects)
    }

    @Test
    fun `drag accumulates the offset and a swap replaces it`() {
        val state = started()
        state.dragBy(30f)
        state.dragBy(25f)
        assertEquals(55f, state.offset)
        state.applySwap(listOf("b", "a", "c"), newOffset = 7f)
        assertEquals(7f, state.offset)
        assertEquals(listOf("b", "a", "c"), state.displayOrder)
    }

    @Test
    fun `drop on another place returns the order and keeps it pending`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        assertEquals(listOf("b", "a", "c"), state.release())
        assertEquals(listOf("b", "a", "c"), state.pendingOrder)
        assertEquals(listOf("b", "a", "c"), state.displayOrder)
        assertNull(state.provisionalOrder)
        // The card is still "active" while it settles: taps stay ignored.
        assertTrue(state.isDragActive)
        assertFalse(state.isDragging)
    }

    @Test
    fun `drop in the original slot sends nothing`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.applySwap(order, newOffset = 0f)
        assertNull(state.release())
        assertNull(state.pendingOrder)
        assertNull(state.displayOrder)
        assertTrue(state.isDragActive)
    }

    @Test
    fun `drop without moving sends nothing`() {
        val state = started()
        assertNull(state.release())
        assertNull(state.pendingOrder)
    }

    @Test
    fun `release twice returns the order only once`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        assertEquals(listOf("b", "a", "c"), state.release())
        assertNull(state.release())
    }

    @Test
    fun `settling goes down to the slot and then the drag is over`() {
        val state = started()
        state.dragBy(40f)
        state.release()
        state.settleTo(0.5f)
        assertEquals(0.5f, state.lift)
        state.finishSettle()
        assertNull(state.draggedId)
        assertEquals(0f, state.offset)
        assertEquals(0f, state.lift)
        assertFalse(state.isDragActive)
    }

    @Test
    fun `settle value is ignored while the finger is still down`() {
        val state = started()
        state.settleTo(0f)
        assertEquals(1f, state.lift)
        state.finishSettle()
        assertEquals("a", state.draggedId)
    }

    @Test
    fun `cancel discards the drag without a pending order`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.cancel()
        assertNull(state.draggedId)
        assertNull(state.pendingOrder)
        assertNull(state.displayOrder)
        assertEquals(0f, state.offset)
    }

    @Test
    fun `pending order stays until the state has it, then goes`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.release()
        state.finishSettle()
        state.onFavoritesChanged(cards)
        assertEquals(listOf("b", "a", "c"), state.pendingOrder)
        state.onFavoritesChanged(listOf(card("b"), card("a"), card("c")))
        assertNull(state.pendingOrder)
        assertNull(state.displayOrder)
    }

    @Test
    fun `a second drag is not possible while the order is pending`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.release()
        state.finishSettle()
        assertFalse(canDrag(3, state.pendingOrder != null, state.draggedId, "b"))
    }

    @Test
    fun `the dragged id vanishing from the state cancels the drag`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.onFavoritesChanged(listOf(card("b"), card("c")))
        assertNull(state.draggedId)
        assertNull(state.displayOrder)
    }

    @Test
    fun `new emissions that keep the dragged card do not touch the drag`() {
        val state = started()
        state.onFavoritesChanged(cards)
        assertEquals("a", state.draggedId)
        assertTrue(state.isDragging)
    }

    @Test
    fun `taps are ignored while dragging, settling and with a pending order`() {
        val state = started()
        assertFalse(state.tapsEnabled)
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.release()
        assertFalse(state.tapsEnabled)
        state.finishSettle()
        assertFalse(state.tapsEnabled)
        state.onFavoritesChanged(listOf("b", "a", "c").map(::card))
        assertTrue(state.tapsEnabled)
    }

    @Test
    fun `pending order is dropped when the state already has it as it is set`() {
        val state = started()
        state.applySwap(listOf("b", "a", "c"), newOffset = 0f)
        state.release()
        state.finishSettle()
        // The effect runs again when pendingOrder is set: the state already holds that order.
        state.onFavoritesChanged(listOf("b", "a", "c").map(::card))
        assertNull(state.pendingOrder)
    }

    @Test
    fun `the drag is cancelled when fewer than two favorites are left`() {
        val state = started()
        state.onFavoritesChanged(listOf(card("a")))
        assertNull(state.draggedId)
        assertNull(state.displayOrder)
    }
}
