package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    /** Emits the full list again on every change. Saved order: manual order, new favorites on top. */
    fun observeFavorites(): Flow<List<FavoriteModel>>

    fun observeIsFavorite(id: BookId): Flow<Boolean>

    /** Saves a copy of a loaded detail. Idempotent: if already saved, nothing changes. */
    suspend fun addFavorite(book: BookDetailModel)

    /** Idempotent: removing a missing favorite does nothing. */
    suspend fun removeFavorite(id: BookId)

    /**
     * One request to opac-detail.pl (ADR-033). Main-safe.
     * Success: true if any González Garcés copy is available ("copy is available" rule);
     * false otherwise, also with no copies. Updates the stored shelf marks if the book is
     * still a favorite.
     * Failure: Network, Source or NotFound; the stored copy does not change.
     */
    suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError>

    /**
     * Saves the manual order (ADR-037). [orderedIds] is the full list as shown, top first.
     * Ids that are not saved are ignored. Saved favorites missing from [orderedIds]
     * (added meanwhile) stay on top, in their current order. One transaction; no request.
     * If the resulting order equals the stored one, nothing is written.
     */
    suspend fun reorderFavorites(orderedIds: List<BookId>)
}
