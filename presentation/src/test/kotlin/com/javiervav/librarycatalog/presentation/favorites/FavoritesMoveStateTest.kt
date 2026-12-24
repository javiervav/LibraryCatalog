package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.runtime.saveable.SaverScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoritesMoveStateTest {
    private val order = listOf("a", "b", "c")
    private val cards = order.map(::aSingleBlockCard)

    private fun entered(id: String = "b"): FavoritesMoveState =
        FavoritesMoveState().also { assertTrue(it.enter(id, order)) }

    @Test
    fun `enter marks the card and starts the draft from the painted order`() {
        val state = entered()
        assertTrue(state.isActive)
        assertEquals("b", state.movingId)
        assertEquals(order, state.draftOrder)
        assertEquals(order, state.displayOrder)
        assertFalse(state.tapsEnabled)
    }

    @Test
    fun `enter is ignored with a mode on, an unknown id or a pending order`() {
        val state = entered()
        assertFalse(state.enter("c", order))
        assertEquals("b", state.movingId)
        assertFalse(FavoritesMoveState().enter("z", order))
        val pending = entered()
        pending.step(MoveStep.TOP)
        pending.done(order)
        assertFalse(pending.enter("a", order))
    }

    @Test
    fun `step changes the draft and reports it`() {
        val state = entered()
        assertTrue(state.step(MoveStep.DOWN))
        assertEquals(listOf("a", "c", "b"), state.draftOrder)
    }

    @Test
    fun `step at the limit returns false and keeps the draft`() {
        val state = entered()
        state.step(MoveStep.BOTTOM)
        assertFalse(state.step(MoveStep.DOWN))
        assertFalse(state.step(MoveStep.BOTTOM))
        assertEquals(listOf("a", "c", "b"), state.draftOrder)
    }

    @Test
    fun `step outside the mode does nothing`() = assertFalse(FavoritesMoveState().step(MoveStep.UP))

    @Test
    fun `done with a changed order returns the draft and makes it pending`() {
        val state = entered()
        state.step(MoveStep.TOP)
        assertEquals(listOf("b", "a", "c"), state.done(order))
        assertFalse(state.isActive)
        assertNull(state.draftOrder)
        assertEquals(listOf("b", "a", "c"), state.pendingOrder)
        assertEquals(listOf("b", "a", "c"), state.displayOrder)
        assertFalse(state.tapsEnabled)
    }

    @Test
    fun `done without changes returns null and sets nothing pending`() {
        val state = entered()
        state.step(MoveStep.DOWN)
        state.step(MoveStep.UP)
        assertNull(state.done(order))
        assertFalse(state.isActive)
        assertNull(state.pendingOrder)
        assertTrue(state.tapsEnabled)
    }

    @Test
    fun `cancel discards the draft and sets nothing pending`() {
        val state = entered()
        state.step(MoveStep.TOP)
        state.cancel()
        assertFalse(state.isActive)
        assertNull(state.draftOrder)
        assertNull(state.pendingOrder)
        assertNull(state.displayOrder)
    }

    @Test
    fun `pending order ends when the favorites reach it`() {
        val state = entered()
        state.step(MoveStep.TOP)
        state.done(order)
        state.onFavoritesChanged(cards)
        assertNotNull(state.pendingOrder)
        state.onFavoritesChanged(listOf(cards[1], cards[0], cards[2]))
        assertNull(state.pendingOrder)
    }

    @Test
    fun `favorites change without the marked card leaves the mode without saving`() {
        val state = entered("b")
        state.step(MoveStep.TOP)
        state.onFavoritesChanged(listOf(cards[0], cards[2]))
        assertFalse(state.isActive)
        assertNull(state.draftOrder)
        assertNull(state.pendingOrder)
    }

    @Test
    fun `fewer than two favorites or an empty list leave the mode without saving`() {
        val one = entered()
        one.onFavoritesChanged(listOf(cards[1]))
        assertFalse(one.isActive)
        assertNull(one.pendingOrder)
        val none = entered()
        none.onFavoritesChanged(emptyList())
        assertFalse(none.isActive)
        assertNull(none.pendingOrder)
    }

    @Test
    fun `favorites change with the marked card keeps the mode`() {
        val state = entered()
        state.onFavoritesChanged(cards)
        assertTrue(state.isActive)
    }

    @Test
    fun `a TalkBack action moves outside the mode and sets the pending order`() {
        val state = FavoritesMoveState()
        assertEquals(listOf("a", "c", "b"), state.moveOutsideMode("b", MoveStep.DOWN, order))
        assertEquals(listOf("a", "c", "b"), state.pendingOrder)
        assertFalse(state.isActive)
        assertEquals(listOf("a", "c", "b"), state.displayOrder)
    }

    @Test
    fun `a TalkBack action does nothing in the mode, with a pending order or without a change`() {
        assertNull(entered().moveOutsideMode("b", MoveStep.UP, order))
        val pending = FavoritesMoveState()
        pending.moveOutsideMode("b", MoveStep.TOP, order)
        assertEquals(listOf("b", "a", "c"), pending.pendingOrder)
        assertNull(pending.moveOutsideMode("c", MoveStep.TOP, order))
        assertEquals(listOf("b", "a", "c"), pending.pendingOrder)
        val fresh = FavoritesMoveState()
        assertNull(fresh.moveOutsideMode("a", MoveStep.UP, order))
        assertNull(fresh.moveOutsideMode("a", MoveStep.TOP, listOf("a")))
        assertNull(fresh.pendingOrder)
    }

    @Test
    fun `the pending order of a TalkBack action ends when the list reaches it`() {
        val state = FavoritesMoveState()
        state.moveOutsideMode("a", MoveStep.BOTTOM, order)
        state.onFavoritesChanged(listOf("b", "c", "a").map(::aSingleBlockCard))
        assertNull(state.pendingOrder)
    }

    @Test
    fun `saver saves and restores the marked card and the draft`() {
        val state = entered()
        state.step(MoveStep.TOP)
        val restored = restore(state)
        assertEquals("b", restored.movingId)
        assertEquals(listOf("b", "a", "c"), restored.draftOrder)
        assertTrue(restored.isActive)
    }

    @Test
    fun `saver restores no mode as null`() {
        val restored = restore(FavoritesMoveState())
        assertNull(restored.movingId)
        assertNull(restored.draftOrder)
        assertFalse(restored.isActive)
    }

    private fun restore(state: FavoritesMoveState): FavoritesMoveState {
        val saver = FavoritesMoveState.Saver
        val saved = with(saver) { SaverScope { true }.save(state) }
        return assertNotNull(saved).let { saver.restore(it) }!!
    }
}
