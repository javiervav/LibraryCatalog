package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow

internal interface FavoritesLocalDataSource {
    /** Most recently added first. Emits again on every change. */
    fun observeAll(): Flow<List<FavoriteWithShelfMarks>>

    fun observeIsFavorite(biblionumber: String): Flow<Boolean>

    /** Insert-or-ignore: an existing favorite keeps its data and its position. */
    suspend fun insert(favorite: FavoriteWithShelfMarks)

    suspend fun delete(biblionumber: String)

    /** Replaces the shelf marks only if the favorite exists; otherwise does nothing. */
    suspend fun replaceShelfMarksIfFavorite(biblionumber: String, shelfMarks: List<ShelfMarkEntity>)
}
