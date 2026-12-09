package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertEquals

class DetailReducerTest {
    private val book = aBookDetailModel()

    private val allStates = listOf(
        DetailUIState.Loading,
        DetailUIState.Content(aBookDetailModel(title = "old").toUIModel()),
        DetailUIState.Error(ErrorUIModel.NoConnection),
    )

    @Test
    fun `LoadStarted gives Loading from any state`() {
        allStates.forEach {
            assertEquals(DetailUIState.Loading, reduce(it, DetailMutation.LoadStarted))
        }
    }

    @Test
    fun `Loaded gives Content from any state`() {
        allStates.forEach {
            assertEquals(
                DetailUIState.Content(book.toUIModel()),
                reduce(it, DetailMutation.Loaded(book)),
            )
        }
    }

    @Test
    fun `Failed with Network gives Error NoConnection from any state`() {
        allStates.forEach {
            assertEquals(
                DetailUIState.Error(ErrorUIModel.NoConnection),
                reduce(it, DetailMutation.Failed(CatalogError.Network)),
            )
        }
    }

    @Test
    fun `Failed with Source gives Error ServiceUnavailable from any state`() {
        allStates.forEach {
            assertEquals(
                DetailUIState.Error(ErrorUIModel.ServiceUnavailable),
                reduce(it, DetailMutation.Failed(CatalogError.Source)),
            )
        }
    }
}
