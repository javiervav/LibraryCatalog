package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
