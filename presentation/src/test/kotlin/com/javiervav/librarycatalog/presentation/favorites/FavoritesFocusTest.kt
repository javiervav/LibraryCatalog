package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FavoritesFocusTest {
    private val before = listOf("a", "b", "c")

    @Test
    fun `no target while the removed card is still in the list`() {
        assertNull(focusTargetAfterRemoval(PendingRemoval("b", before), before))
    }

    @Test
    fun `focus goes to the next card`() {
        assertEquals(
            FocusTarget.Card("c"),
            focusTargetAfterRemoval(PendingRemoval("b", before), listOf("a", "c")),
        )
    }

    @Test
    fun `removing the first card focuses the new first card`() {
        assertEquals(
            FocusTarget.Card("b"),
            focusTargetAfterRemoval(PendingRemoval("a", before), listOf("b", "c")),
        )
    }

    @Test
    fun `removing the last card focuses the previous one`() {
        assertEquals(
            FocusTarget.Card("b"),
            focusTargetAfterRemoval(PendingRemoval("c", before), listOf("a", "b")),
        )
    }

    @Test
    fun `removing the only card focuses the title`() {
        assertEquals(
            FocusTarget.Title,
            focusTargetAfterRemoval(PendingRemoval("a", listOf("a")), emptyList()),
        )
    }

    @Test
    fun `a neighbour removed at the same time is skipped`() {
        assertEquals(
            FocusTarget.Card("d"),
            focusTargetAfterRemoval(PendingRemoval("b", listOf("a", "b", "c", "d")), listOf("a", "d")),
        )
    }

    @Test
    fun `an unknown removed id falls back to the first card`() {
        assertEquals(
            FocusTarget.Card("a"),
            focusTargetAfterRemoval(PendingRemoval("x", before), listOf("a", "c")),
        )
    }
}
