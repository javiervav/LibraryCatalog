package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** In-memory fake with the same rules as the DAO transactions. */
internal class FakeComicNewsLocalDataSource : ComicNewsLocalDataSource {
    private data class Data(
        val comics: Map<String, Boolean> = emptyMap(),
        val state: ComicNewsStateEntity = ComicNewsStateEntity(),
    ) {
        val unseen: Set<String> get() = comics.filterValues { seen -> !seen }.keys
    }

    private val data = MutableStateFlow(Data())

    /** Known ids and whether each one is seen. */
    val comics: Map<String, Boolean> get() = data.value.comics
    val state: ComicNewsStateEntity get() = data.value.state

    override fun observeUnseenIds(): Flow<Set<String>> = data.map { it.unseen }.distinctUntilChanged()

    override fun observeLastTotal(): Flow<Int?> = data.map { it.state.lastTotal }.distinctUntilChanged()

    override suspend fun lastCheckDay(): Long? = state.lastCheckDay

    override suspend fun recordCheck(ids: List<String>, day: Long) {
        val current = data.value
        val hasBaseline = current.state.baselineDone
        val comics = if (hasBaseline) {
            current.comics.withUnknown(ids)
        } else {
            current.comics + ids.associateWith { true }
        }
        data.value = Data(
            comics = comics,
            state = current.state.copy(
                baselineDone = hasBaseline || ids.isNotEmpty(),
                lastCheckDay = day,
                lastTotal = ids.toSet().size,
            ),
        )
    }

    override suspend fun recordFailedCheck(day: Long?) {
        val current = data.value
        data.value = current.copy(
            state = current.state.copy(lastCheckDay = day ?: current.state.lastCheckDay, lastTotal = null),
        )
    }

    override suspend fun recordPage(ids: List<String>): Set<String> {
        if (!state.baselineDone) return emptySet()
        data.value = data.value.copy(comics = comics.withUnknown(ids))
        return data.value.unseen.intersect(ids.toSet())
    }

    override suspend fun unseenIds(): Set<String> = data.value.unseen

    override suspend fun markSeen(ids: Set<String>) {
        data.value = data.value.copy(comics = comics.mapValues { (id, seen) -> seen || id in ids })
    }

    private fun Map<String, Boolean>.withUnknown(ids: List<String>): Map<String, Boolean> =
        this + ids.filterNot { it in this }.associateWith { false }
}
