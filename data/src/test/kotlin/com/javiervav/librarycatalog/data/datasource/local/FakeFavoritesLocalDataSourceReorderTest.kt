package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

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
        val fake = fakeWith("a", "b")
        val before = fake.stored

        fake.reorder(listOf("b", "a"))

        assertEquals(before, fake.stored)
        assertEquals(listOf("b", "a"), fake.ids())
    }
}
