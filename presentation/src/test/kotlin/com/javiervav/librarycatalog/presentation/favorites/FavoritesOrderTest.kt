package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

class FavoritesOrderTest {
    private fun card(id: String, check: AvailabilityCheckUIModel = AvailabilityCheckUIModel.NotChecked) =
        aSingleBlockCard(id = id, check = check)

    private val cards = listOf(card("1"), card("2"), card("3"))

    private fun List<FavoriteUIModel>.ids() = map { it.id }

    @Test
    fun `full list gives that order`() {
        assertEquals(listOf("3", "1", "2"), cards.arrangedBy(listOf("3", "1", "2")).ids())
    }

    @Test
    fun `cards missing from ids go first in their current order`() {
        assertEquals(listOf("1", "3", "2"), cards.arrangedBy(listOf("3", "2")).ids())
    }

    @Test
    fun `unknown ids are ignored`() {
        assertEquals(listOf("1", "3", "2"), cards.arrangedBy(listOf("9", "3", "2", "8")).ids())
    }

    @Test
    fun `a repeated id counts once`() {
        assertEquals(listOf("2", "1", "3"), cards.arrangedBy(listOf("1", "3", "1")).ids())
    }

    @Test
    fun `empty ids keep the current order`() {
        assertEquals(listOf("1", "2", "3"), cards.arrangedBy(emptyList()).ids())
    }

    @Test
    fun `the same order gives the same ids`() {
        assertEquals(cards.ids(), cards.arrangedBy(cards.ids()).ids())
    }

    @Test
    fun `the check follows its id and the models are not copied`() {
        val checked = listOf(
            card("1", AvailabilityCheckUIModel.Available),
            card("2", AvailabilityCheckUIModel.Checking),
            card("3"),
        )

        val arranged = checked.arrangedBy(listOf("3", "2", "1"))

        assertEquals(listOf("3", "2", "1"), arranged.ids())
        assertEquals(AvailabilityCheckUIModel.Checking, arranged[1].check)
        assertEquals(AvailabilityCheckUIModel.Available, arranged[2].check)
        assertSame(checked[0], arranged[2])
    }

    @Test
    fun `a multiple-block card keeps its identity and its data when arranged`() {
        val multiple = FavoriteUIModel(
            id = "m",
            title = "Mortadelo",
            shortTitle = "Mortadelo",
            copies = FavoriteCopiesUIModel.MultipleBlocks(
                first = ShelfMarkGroupUIModel(callNumber = "COM IBA mor 29", location = "Infantil", copies = 2),
                moreCopies = 37,
            ),
            coverIsbn = null,
            localCoverId = null,
        )
        val mixed = listOf(card("1"), multiple, card("3"))

        val arranged = mixed.arrangedBy(listOf("3", "m", "1"))

        assertEquals(listOf("3", "m", "1"), arranged.ids())
        assertSame(multiple, arranged[1])
        assertEquals(37, assertIs<FavoriteCopiesUIModel.MultipleBlocks>(arranged[1].copies).moreCopies)
    }
}
