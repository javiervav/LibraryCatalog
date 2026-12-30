package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class FakeFavoritesLocalDataSourceReorderTest {

    private fun stored(id: String) = FavoriteWithShelfMarks(
        favorite = FavoriteEntity(
            biblionumber = id,
            title = "T$id",
            year = null,
            addedOrder = 0,
            coverIsbn = null,
            localCoverId = null,
        ),
        authors = emptyList(),
        shelfMarks = emptyList(),
    )

    private suspend fun fakeWith(vararg idsBottomFirst: String): FakeFavoritesLocalDataSource =
        FakeFavoritesLocalDataSource().also { fake -> idsBottomFirst.forEach { fake.insert(stored(it)) } }

    private suspend fun FakeFavoritesLocalDataSource.ids() =
        observeAll().first().map { it.favorite.biblionumber }

    @Test
    fun `reorder applies the merged order`() = runTest {
        val fake = fakeWith("a", "b", "c") // top first: c, b, a

        fake.reorder(listOf("a", "c", "b"))

        assertEquals(listOf("a", "c", "b"), fake.ids())
    }

    @Test
    fun `reorder ignores unknown ids and keeps absent ones on top`() = runTest {
        val fake = fakeWith("a", "b", "c") // c, b, a

        fake.reorder(listOf("x", "a", "b"))

        assertEquals(listOf("c", "a", "b"), fake.ids())
    }

    @Test
    fun `reorder with the same order does not write`() = runTest {
        val fake = fakeWith("a", "b") // top first: b, a
        val emissions = mutableListOf<List<String>>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            fake.observeAll().collect { list ->
                emissions += list.map { it.favorite.biblionumber }
            }
        }

        fake.reorder(listOf("b", "a"))
        fake.reorder(listOf("a", "b"))
        job.cancel()

        // The first value and the real change: nothing for the same order.
        assertEquals(listOf(listOf("b", "a"), listOf("a", "b")), emissions)
    }
}
