package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory fake: the most recently inserted favorite comes first; [reorder] uses [mergeOrder]. */
internal class FakeFavoritesLocalDataSource : FavoritesLocalDataSource {
    private val state = MutableStateFlow<List<FavoriteWithShelfMarks>>(emptyList())

    val stored: List<FavoriteWithShelfMarks> get() = state.value

    /** Every call to [replaceShelfMarksIfFavorite], also those that changed nothing. */
    val replaceCalls = mutableListOf<Pair<String, List<ShelfMarkEntity>>>()

    override fun observeAll(): Flow<List<FavoriteWithShelfMarks>> = state

    override fun observeIsFavorite(biblionumber: String): Flow<Boolean> =
        state.map { list -> list.any { it.favorite.biblionumber == biblionumber } }

    override suspend fun insert(favorite: FavoriteWithShelfMarks) {
        if (state.value.any { it.favorite.biblionumber == favorite.favorite.biblionumber }) return
        state.value = listOf(favorite) + state.value
    }

    override suspend fun delete(biblionumber: String) {
        state.value = state.value.filterNot { it.favorite.biblionumber == biblionumber }
    }

    override suspend fun replaceShelfMarksIfFavorite(biblionumber: String, shelfMarks: List<ShelfMarkEntity>) {
        replaceCalls += biblionumber to shelfMarks
        state.value = state.value.map {
            if (it.favorite.biblionumber == biblionumber) it.copy(shelfMarks = shelfMarks) else it
        }
    }

    override suspend fun reorder(orderedIds: List<String>) {
        val current = state.value
        val currentIds = current.map { it.favorite.biblionumber }
        val merged = mergeOrder(currentIds, orderedIds)
        if (merged == currentIds) return
        val byId = current.associateBy { it.favorite.biblionumber }
        state.value = merged.map { byId.getValue(it) }
    }
}
