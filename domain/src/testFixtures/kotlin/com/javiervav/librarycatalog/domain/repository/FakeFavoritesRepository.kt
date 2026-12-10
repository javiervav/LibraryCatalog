package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Fake repository for tests. Set [favorites] to emit a new list. */
class FakeFavoritesRepository : FavoritesRepository {
    val favorites = MutableStateFlow<List<FavoriteModel>>(emptyList())

    var checkAvailabilityResult: Outcome<Boolean, CatalogError> = Outcome.Success(true)

    private val _addCalls = mutableListOf<BookDetailModel>()
    val addCalls: List<BookDetailModel> get() = _addCalls

    private val _removeCalls = mutableListOf<BookId>()
    val removeCalls: List<BookId> get() = _removeCalls

    private val _checkAvailabilityCalls = mutableListOf<BookId>()
    val checkAvailabilityCalls: List<BookId> get() = _checkAvailabilityCalls

    override fun observeFavorites(): Flow<List<FavoriteModel>> = favorites

    override fun observeIsFavorite(id: BookId): Flow<Boolean> =
        favorites.map { list -> list.any { it.id == id } }

    override suspend fun addFavorite(book: BookDetailModel) {
        _addCalls += book
    }

    override suspend fun removeFavorite(id: BookId) {
        _removeCalls += id
    }

    override suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError> {
        _checkAvailabilityCalls += id
        return checkAvailabilityResult
    }
}
