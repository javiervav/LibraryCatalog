package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoritesReorderTest {
    private fun card(id: String) =
        aSingleBlockCard(id)

    private val cards = listOf(card("1"), card("2"), card("3"))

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
    fun `taps are enabled only with no move mode and no pending order`() {
        assertTrue(tapsEnabled(isMoveModeActive = false, hasPendingOrder = false))
        assertFalse(tapsEnabled(isMoveModeActive = true, hasPendingOrder = false))
        assertFalse(tapsEnabled(isMoveModeActive = false, hasPendingOrder = true))
        assertFalse(tapsEnabled(isMoveModeActive = true, hasPendingOrder = true))
    }
}
