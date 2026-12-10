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

    private val _reorderCalls = mutableListOf<List<BookId>>()
    val reorderCalls: List<List<BookId>> get() = _reorderCalls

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

    /**
     * Records the call and reorders [favorites] with the ADR-037 rule: saved favorites missing
     * from [orderedIds] go on top in their current order, then the requested ones in the
     * requested order. Unknown ids are ignored and a repeated id counts once. Emits only if
     * the order changes.
     */
    override suspend fun reorderFavorites(orderedIds: List<BookId>) {
        _reorderCalls += orderedIds
        val current = favorites.value
        val byId = current.associateBy { it.id }
        val requested = orderedIds.distinct().filter { it in byId }
        val missing = current.filter { it.id !in requested }
        val merged = missing + requested.map { byId.getValue(it) }
        if (merged != current) favorites.value = merged
    }
}
