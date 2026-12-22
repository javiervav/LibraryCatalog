package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow

internal interface FavoritesLocalDataSource {
    /** Saved order (position key descending): manual order, new favorites on top. Emits again on every change. */
    fun observeAll(): Flow<List<FavoriteWithShelfMarks>>

    fun observeIsFavorite(biblionumber: String): Flow<Boolean>

    /** Insert-or-ignore: an existing favorite keeps its data and its position. */
    suspend fun insert(favorite: FavoriteWithShelfMarks)

    suspend fun delete(biblionumber: String)

    /** Replaces the shelf marks only if the favorite exists; otherwise does nothing. */
    suspend fun refreshFromDetailIfFavorite(
        biblionumber: String,
        shelfMarks: List<ShelfMarkEntity>,
        coverIsbn: String?,
        localCoverId: String?,
    )

    /** Rewrites the position key in one transaction (ADR-037). See [mergeOrder]. */
    suspend fun reorder(orderedIds: List<String>)
}
