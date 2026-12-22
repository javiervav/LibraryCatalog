package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory fake: the most recently inserted favorite comes first; [reorder] uses [mergeOrder]. */
internal class FakeFavoritesLocalDataSource : FavoritesLocalDataSource {
    private val state = MutableStateFlow<List<FavoriteWithShelfMarks>>(emptyList())

    val stored: List<FavoriteWithShelfMarks> get() = state.value

    /** Every call to [refreshFromDetailIfFavorite], also those that changed nothing. */
    val refreshCalls = mutableListOf<RefreshCall>()

    data class RefreshCall(
        val biblionumber: String,
        val shelfMarks: List<ShelfMarkEntity>,
        val coverIsbn: String?,
        val localCoverId: String?,
    )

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

    override suspend fun refreshFromDetailIfFavorite(
        biblionumber: String,
        shelfMarks: List<ShelfMarkEntity>,
        coverIsbn: String?,
        localCoverId: String?,
    ) {
        refreshCalls += RefreshCall(biblionumber, shelfMarks, coverIsbn, localCoverId)
        state.value = state.value.map {
            if (it.favorite.biblionumber == biblionumber) {
                it.copy(
                    favorite = it.favorite.copy(coverIsbn = coverIsbn, localCoverId = localCoverId),
                    shelfMarks = shelfMarks,
                )
            } else {
                it
            }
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
