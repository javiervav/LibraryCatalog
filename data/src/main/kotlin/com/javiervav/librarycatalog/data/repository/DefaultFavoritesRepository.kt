package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.toFavoriteWithShelfMarks
import com.javiervav.librarycatalog.data.datasource.local.toModel
import com.javiervav.librarycatalog.data.datasource.local.toShelfMarkEntities
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.model.isAvailable
import com.javiervav.librarycatalog.data.model.isFromTargetLibrary
import com.javiervav.librarycatalog.data.model.toModel
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class DefaultFavoritesRepository @Inject constructor(
    private val local: FavoritesLocalDataSource,
    private val remote: CatalogRemoteDataSource,
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<FavoriteModel>> =
        local.observeAll().map { favorites -> favorites.map { it.toModel() } }

    override fun observeIsFavorite(id: BookId): Flow<Boolean> = local.observeIsFavorite(id.value)

    override suspend fun addFavorite(book: BookDetailModel) {
        local.insert(book.toFavoriteWithShelfMarks())
    }

    override suspend fun removeFavorite(id: BookId) {
        local.delete(id.value)
    }

    override suspend fun reorderFavorites(orderedIds: List<BookId>) {
        local.reorder(orderedIds.map { it.value })
    }

    override suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError> =
        outcomeOf {
            val detail = remote.getBookDetail(id.value)
            val model = detail.toModel()
            val targetItems = detail.items.filter { it.isFromTargetLibrary() }
            // Same cover key as the detail screen (ADR-050, ADR-051, ADR-054).
            local.refreshFromDetailIfFavorite(
                biblionumber = id.value,
                shelfMarks = model.copies.toShelfMarkEntities(id.value),
                coverIsbn = model.coverIsbn,
                localCoverId = model.localCoverId,
            )
            targetItems.any { it.isAvailable() }
        }
}
