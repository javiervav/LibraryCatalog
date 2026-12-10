package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertEquals

class DetailReducerTest {
    private val book = aBookDetailModel()

    private val loads = listOf(
        DetailLoadUIState.Loading,
        DetailLoadUIState.Content(aBookDetailModel(title = "old").toUIModel()),
        DetailLoadUIState.NotFound,
        DetailLoadUIState.Error(ErrorUIModel.NoConnection),
    )

    /** Every load state combined with every favorite value. */
    private val allStates = loads.flatMap { load ->
        listOf(null, false, true).map { DetailUIState(load = load, isFavorite = it) }
    }

    @Test
    fun `initial state is Loading with unknown favorite`() {
        assertEquals(DetailLoadUIState.Loading, DetailUIState().load)
        assertEquals(null, DetailUIState().isFavorite)
    }

    @Test
    fun `LoadStarted gives Loading from any state and keeps isFavorite`() {
        allStates.forEach {
            assertEquals(
                it.copy(load = DetailLoadUIState.Loading),
                reduce(it, DetailMutation.LoadStarted),
            )
        }
    }

    @Test
    fun `Loaded gives Content from any state and keeps isFavorite`() {
        allStates.forEach {
            assertEquals(
                it.copy(load = DetailLoadUIState.Content(book.toUIModel())),
                reduce(it, DetailMutation.Loaded(book)),
            )
        }
    }

    @Test
    fun `Failed with NotFound gives NotFound from any state and keeps isFavorite`() {
        allStates.forEach {
            assertEquals(
                it.copy(load = DetailLoadUIState.NotFound),
                reduce(it, DetailMutation.Failed(CatalogError.NotFound)),
            )
        }
    }

    @Test
    fun `Failed with Network gives Error NoConnection from any state`() {
        allStates.forEach {
            assertEquals(
                it.copy(load = DetailLoadUIState.Error(ErrorUIModel.NoConnection)),
                reduce(it, DetailMutation.Failed(CatalogError.Network)),
            )
        }
    }

    @Test
    fun `Failed with Source gives Error ServiceUnavailable from any state`() {
        allStates.forEach {
            assertEquals(
                it.copy(load = DetailLoadUIState.Error(ErrorUIModel.ServiceUnavailable)),
                reduce(it, DetailMutation.Failed(CatalogError.Source)),
            )
        }
    }

    @Test
    fun `FavoriteChanged sets isFavorite from any state and leaves load untouched`() {
        allStates.forEach { state ->
            listOf(true, false).forEach { value ->
                assertEquals(
                    state.copy(isFavorite = value),
                    reduce(state, DetailMutation.FavoriteChanged(value)),
                )
            }
        }
    }
}
