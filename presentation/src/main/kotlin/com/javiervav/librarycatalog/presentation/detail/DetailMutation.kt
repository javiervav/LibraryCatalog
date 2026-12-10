package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel

sealed interface DetailMutation {
    data object LoadStarted : DetailMutation

    data class Loaded(val book: BookDetailModel) : DetailMutation

    data class Failed(val error: CatalogError) : DetailMutation

    data class FavoriteChanged(val isFavorite: Boolean) : DetailMutation
}
