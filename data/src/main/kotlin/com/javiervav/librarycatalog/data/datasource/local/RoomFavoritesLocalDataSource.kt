package com.javiervav.librarycatalog.data.datasource.local

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class RoomFavoritesLocalDataSource @Inject constructor(
    private val dao: FavoritesDao,
) : FavoritesLocalDataSource {

    override fun observeAll(): Flow<List<FavoriteWithShelfMarks>> = dao.observeAll()

    override fun observeIsFavorite(biblionumber: String): Flow<Boolean> = dao.observeIsFavorite(biblionumber)

    override suspend fun insert(favorite: FavoriteWithShelfMarks) = dao.insert(favorite)

    override suspend fun delete(biblionumber: String) = dao.delete(biblionumber)

    override suspend fun refreshFromDetailIfFavorite(
        biblionumber: String,
        shelfMarks: List<ShelfMarkEntity>,
        coverIsbn: String?,
        localCoverId: String?,
    ) = dao.refreshFromDetailIfFavorite(biblionumber, shelfMarks, coverIsbn, localCoverId)

    override suspend fun reorder(orderedIds: List<String>) = dao.reorder(orderedIds)
}
