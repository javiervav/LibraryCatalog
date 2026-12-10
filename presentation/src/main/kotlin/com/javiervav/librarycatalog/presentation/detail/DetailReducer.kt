package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: DetailUIState, mutation: DetailMutation): DetailUIState =
    when (mutation) {
        DetailMutation.LoadStarted -> state.copy(load = DetailLoadUIState.Loading)
        is DetailMutation.Loaded ->
            state.copy(load = DetailLoadUIState.Content(mutation.book.toUIModel()))
        is DetailMutation.Failed -> state.copy(
            load = when (mutation.error) {
                CatalogError.NotFound -> DetailLoadUIState.NotFound
                else -> DetailLoadUIState.Error(mutation.error.toUIModel())
            },
        )
        is DetailMutation.FavoriteChanged -> state.copy(isFavorite = mutation.isFavorite)
    }
