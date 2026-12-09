package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: DetailUIState, mutation: DetailMutation): DetailUIState =
    when (mutation) {
        DetailMutation.LoadStarted -> DetailUIState.Loading
        is DetailMutation.Loaded -> DetailUIState.Content(mutation.book.toUIModel())
        is DetailMutation.Failed -> DetailUIState.Error(mutation.error.toUIModel())
    }
