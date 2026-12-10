package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel

sealed interface FavoritesMutation {
    data class FavoritesLoaded(val favorites: List<FavoriteModel>) : FavoritesMutation

    data class CheckStarted(val id: BookId) : FavoritesMutation

    data class CheckFinished(
        val id: BookId,
        val result: Outcome<Boolean, CatalogError>,
    ) : FavoritesMutation
}
