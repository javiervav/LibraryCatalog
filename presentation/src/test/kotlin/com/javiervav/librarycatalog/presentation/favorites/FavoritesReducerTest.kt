package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class FavoritesReducerTest {
    private val one = aFavoriteModel(id = BookId("1"), title = "One")
    private val two = aFavoriteModel(id = BookId("2"), title = "Two")

    private fun content(vararg checks: Pair<String, AvailabilityCheckUIModel>) =
        FavoritesUIState.Content(
            checks.map { (id, check) ->
                aFavoriteModel(id = BookId(id)).toUIModel(check)
            },
        )

    private val anyState = listOf(
        FavoritesUIState.Loading,
        FavoritesUIState.Empty,
        content("1" to AvailabilityCheckUIModel.Available),
    )

    @Test
    fun `FavoritesLoaded with empty list gives Empty from any state`() {
        anyState.forEach {
            assertEquals(
                FavoritesUIState.Empty,
                reduce(it, FavoritesMutation.FavoritesLoaded(emptyList())),
            )
        }
    }

    @Test
    fun `FavoritesLoaded from Loading gives Content with NotChecked in received order`() {
        assertEquals(
            FavoritesUIState.Content(
                listOf(
                    two.toUIModel(AvailabilityCheckUIModel.NotChecked),
                    one.toUIModel(AvailabilityCheckUIModel.NotChecked),
                ),
            ),
            reduce(FavoritesUIState.Loading, FavoritesMutation.FavoritesLoaded(listOf(two, one))),
        )
    }

    @Test
    fun `FavoritesLoaded from Empty gives Content with NotChecked`() {
        assertEquals(
            FavoritesUIState.Content(listOf(one.toUIModel(AvailabilityCheckUIModel.NotChecked))),
            reduce(FavoritesUIState.Empty, FavoritesMutation.FavoritesLoaded(listOf(one))),
        )
    }

    @Test
    fun `FavoritesLoaded keeps the check of the same id and drops removed ones`() {
        val state = content(
            "1" to AvailabilityCheckUIModel.Available,
            "2" to AvailabilityCheckUIModel.Checking,
        )
        val three = aFavoriteModel(id = BookId("3"))

        assertEquals(
            FavoritesUIState.Content(
                listOf(
                    three.toUIModel(AvailabilityCheckUIModel.NotChecked),
                    one.toUIModel(AvailabilityCheckUIModel.Available),
                ),
            ),
            reduce(state, FavoritesMutation.FavoritesLoaded(listOf(three, one))),
        )
    }

    @Test
    fun `a removed favorite does not get its old check back when re-added`() {
        val withCheck = content("1" to AvailabilityCheckUIModel.Available)
        val afterRemoval = reduce(withCheck, FavoritesMutation.FavoritesLoaded(emptyList()))
        val readded = reduce(afterRemoval, FavoritesMutation.FavoritesLoaded(listOf(one)))

        assertEquals(
            FavoritesUIState.Content(listOf(one.toUIModel(AvailabilityCheckUIModel.NotChecked))),
            readded,
        )
    }

    @Test
    fun `CheckStarted sets Checking only on its card`() {
        val state = content(
            "1" to AvailabilityCheckUIModel.NotChecked,
            "2" to AvailabilityCheckUIModel.Available,
        )
        assertEquals(
            content(
                "1" to AvailabilityCheckUIModel.Checking,
                "2" to AvailabilityCheckUIModel.Available,
            ),
            reduce(state, FavoritesMutation.CheckStarted(BookId("1"))),
        )
    }

    @Test
    fun `CheckFinished sets the mapped result only on its card`() {
        val state = content(
            "1" to AvailabilityCheckUIModel.Checking,
            "2" to AvailabilityCheckUIModel.NotChecked,
        )
        assertEquals(
            content(
                "1" to AvailabilityCheckUIModel.NotInCatalog,
                "2" to AvailabilityCheckUIModel.NotChecked,
            ),
            reduce(
                state,
                FavoritesMutation.CheckFinished(BookId("1"), Outcome.Failure(CatalogError.NotFound)),
            ),
        )
    }

    @Test
    fun `CheckFinished success gives Available`() {
        assertEquals(
            content("1" to AvailabilityCheckUIModel.Available),
            reduce(
                content("1" to AvailabilityCheckUIModel.Checking),
                FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true)),
            ),
        )
    }

    @Test
    fun `CheckStarted and CheckFinished of an absent id leave the state unchanged`() {
        val state = content("1" to AvailabilityCheckUIModel.Available)
        assertEquals(state, reduce(state, FavoritesMutation.CheckStarted(BookId("9"))))
        assertEquals(
            state,
            reduce(state, FavoritesMutation.CheckFinished(BookId("9"), Outcome.Success(false))),
        )
    }

    @Test
    fun `CheckStarted and CheckFinished outside Content leave the state unchanged`() {
        listOf(FavoritesUIState.Loading, FavoritesUIState.Empty).forEach {
            assertEquals(it, reduce(it, FavoritesMutation.CheckStarted(BookId("1"))))
            assertEquals(
                it,
                reduce(it, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true))),
            )
        }
    }

    private val markA = ShelfMarkModel("N AUT", "Sala préstamo")
    private val markB = ShelfMarkModel("N BBB", "Sala adultos")
    private val markC = ShelfMarkModel("N CCC", "Depósito")

    private fun book(vararg marks: ShelfMarkModel) = aFavoriteModel(id = BookId("1"), shelfMarks = marks.toList())

    private fun load(state: FavoritesUIState, vararg marks: ShelfMarkModel) =
        reduce(state, FavoritesMutation.FavoritesLoaded(listOf(book(*marks))))

    private fun FavoritesUIState.card() = assertIs<FavoritesUIState.Content>(this).favorites.single()

    private fun FavoritesUIState.checkOfCard() = card().check

    private fun loadedWithCheck(check: AvailabilityCheckUIModel, vararg marks: ShelfMarkModel): FavoritesUIState {
        val loaded = load(FavoritesUIState.Loading, *marks)
        return when (check) {
            AvailabilityCheckUIModel.Checking -> reduce(loaded, FavoritesMutation.CheckStarted(BookId("1")))
            else -> loaded
        }
    }

    @Test
    fun `one block to one block keeps the check, also Checking`() {
        val checking = loadedWithCheck(AvailabilityCheckUIModel.Checking, markA)

        val after = load(checking, markB)

        assertEquals(AvailabilityCheckUIModel.Checking, after.checkOfCard())
        assertEquals(
            FavoriteCopiesUIModel.SingleBlock(
                ShelfMarkGroupUIModel("N BBB", "Sala adultos", 1),
                AvailabilityCheckUIModel.Checking,
            ),
            after.card().copies,
        )
    }

    @Test
    fun `one block to several drops the check`() {
        val checked = reduce(
            reduce(load(FavoritesUIState.Loading, markA), FavoritesMutation.CheckStarted(BookId("1"))),
            FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true)),
        )

        val after = load(checked, markA, markB)

        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel("N AUT", "Sala préstamo", 1), 1),
            after.card().copies,
        )
    }

    @Test
    fun `several blocks to one block gives NotChecked`() {
        val multiple = load(FavoritesUIState.Loading, markA, markB)

        assertEquals(AvailabilityCheckUIModel.NotChecked, load(multiple, markA).checkOfCard())
    }

    @Test
    fun `several blocks to several blocks stays MultipleBlocks`() {
        val multiple = load(FavoritesUIState.Loading, markA, markB)

        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel("N AUT", "Sala préstamo", 1), 2),
            load(multiple, markA, markB, markC).card().copies,
        )
    }

    @Test
    fun `CheckStarted and CheckFinished on MultipleBlocks change nothing`() {
        val multiple = load(FavoritesUIState.Loading, markA, markB)

        assertEquals(multiple, reduce(multiple, FavoritesMutation.CheckStarted(BookId("1"))))
        assertEquals(
            multiple,
            reduce(multiple, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true))),
        )
    }

    @Test
    fun `CheckFinished on a NotChecked card changes nothing after a round trip through several blocks`() {
        val started = reduce(load(FavoritesUIState.Loading, markA), FavoritesMutation.CheckStarted(BookId("1")))
        val toMultiple = load(started, markA, markB)
        val backToOne = load(toMultiple, markA)

        val after = reduce(backToOne, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true)))

        assertEquals(AvailabilityCheckUIModel.NotChecked, after.checkOfCard())
    }

    @Test
    fun `a check that finds more blocks, emission first, ends in MultipleBlocks without result`() {
        val checking = reduce(load(FavoritesUIState.Loading, markA), FavoritesMutation.CheckStarted(BookId("1")))

        val emitted = load(checking, markA, markB)
        val finished = reduce(emitted, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true)))

        assertIs<FavoriteCopiesUIModel.MultipleBlocks>(emitted.card().copies)
        assertEquals(emitted, finished)
    }

    @Test
    fun `a check that finds more blocks, result first, ends in MultipleBlocks without result`() {
        val checking = reduce(load(FavoritesUIState.Loading, markA), FavoritesMutation.CheckStarted(BookId("1")))

        val finished = reduce(checking, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(true)))
        assertEquals(AvailabilityCheckUIModel.Available, finished.checkOfCard())

        val emitted = load(finished, markA, markB)
        assertIs<FavoriteCopiesUIModel.MultipleBlocks>(emitted.card().copies)
        assertEquals(load(FavoritesUIState.Loading, markA, markB), emitted)
    }

    @Test
    fun `CheckFinished on a card that is not Checking changes nothing`() {
        val state = content("1" to AvailabilityCheckUIModel.Available)

        assertEquals(
            state,
            reduce(state, FavoritesMutation.CheckFinished(BookId("1"), Outcome.Success(false))),
        )
    }
}
