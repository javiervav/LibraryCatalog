package com.javiervav.librarycatalog.presentation.membercards

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MemberCardsPagerTest {
    private val cards = listOf("a", "b", "c").map { MemberCardUIModel(id = it, name = "Card $it", imagePath = "/img/$it") }

    @Test
    fun `page of a card is its index`() {
        assertEquals(0, pageOf(cards, "a"))
        assertEquals(2, pageOf(cards, "c"))
    }

    @Test
    fun `page of an absent card is null`() {
        assertNull(pageOf(cards, "z"))
    }

    @Test
    fun `initial page is the one of the current card`() {
        assertEquals(1, initialPage(cards, "b"))
    }

    @Test
    fun `initial page is the first when the current card is absent`() {
        assertEquals(0, initialPage(cards, "z"))
    }

    @Test
    fun `scrolls to the current card when the pager shows another one`() {
        assertEquals(2, pageToScrollTo(cards, "c", currentPage = 0, isScrollInProgress = false))
    }

    @Test
    fun `does not scroll when the pager already shows the current card`() {
        assertNull(pageToScrollTo(cards, "b", currentPage = 1, isScrollInProgress = false))
    }

    @Test
    fun `does not scroll while the person is swiping`() {
        assertNull(pageToScrollTo(cards, "c", currentPage = 0, isScrollInProgress = true))
    }

    @Test
    fun `does not scroll to an absent card`() {
        assertNull(pageToScrollTo(cards, "z", currentPage = 0, isScrollInProgress = false))
    }

    @Test
    fun `settled card is the one of the settled page`() {
        assertEquals("b", settledCardId(cards, 1))
    }

    @Test
    fun `settled card is null outside the list`() {
        assertNull(settledCardId(cards, 3))
        assertNull(settledCardId(emptyList(), 0))
    }

    @Test
    fun `card shown ids drop repeats and nulls`() = runTest {
        val ids = flowOf("a", "a", null, "b", "b", "a").cardShownIds().toList()
        assertEquals(listOf("a", "b", "a"), ids)
    }

    @Test
    fun `a deleted card that leaves another one on the same page is reported`() = runTest {
        // Page 1 showed "b"; after deleting it the same page shows "c".
        val before = settledCardId(cards, 1)
        val after = settledCardId(cards.filterNot { it.id == "b" }, 1)
        assertEquals(listOf("b", "c"), flowOf(before, after).cardShownIds().toList())
    }

    @Test
    fun `visible card index follows the current page and stays inside the list`() {
        assertEquals(1, visibleCardIndex(cardCount = 3, currentPage = 1))
        assertEquals(2, visibleCardIndex(cardCount = 3, currentPage = 5))
        assertEquals(0, visibleCardIndex(cardCount = 3, currentPage = -1))
        assertEquals(0, visibleCardIndex(cardCount = 0, currentPage = 0))
    }
}
