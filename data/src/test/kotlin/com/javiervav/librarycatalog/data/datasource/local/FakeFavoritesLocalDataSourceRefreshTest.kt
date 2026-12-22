package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class FakeFavoritesLocalDataSourceRefreshTest {

    private fun stored(id: String, coverIsbn: String? = null, localCoverId: String? = null) = FavoriteWithShelfMarks(
        favorite = FavoriteEntity(
            biblionumber = id,
            title = "T$id",
            year = null,
            addedOrder = 0,
            coverIsbn = coverIsbn,
            localCoverId = localCoverId,
        ),
        authors = emptyList(),
        shelfMarks = listOf(ShelfMarkEntity(id, 0, "OLD", "Sala")),
    )

    private val newMarks = listOf(ShelfMarkEntity("1", 0, "NEW", "Sala 2"))

    @Test
    fun `refresh does nothing if the book is not a favorite`() = runTest {
        val fake = FakeFavoritesLocalDataSource()
        fake.insert(stored("2"))

        fake.refreshFromDetailIfFavorite("1", newMarks, "9788484311515", null)

        assertEquals(listOf(stored("2")), fake.stored)
    }

    @Test
    fun `refresh replaces the shelf marks and fills the cover key of a favorite`() = runTest {
        val fake = FakeFavoritesLocalDataSource()
        fake.insert(stored("1"))

        fake.refreshFromDetailIfFavorite("1", newMarks, "9788484311515", null)

        val favorite = fake.stored.single()
        assertEquals(newMarks, favorite.shelfMarks)
        assertEquals("9788484311515", favorite.favorite.coverIsbn)
        assertEquals(null, favorite.favorite.localCoverId)
    }

    @Test
    fun `refresh sets the local cover id and can also clear the key to null`() = runTest {
        val fake = FakeFavoritesLocalDataSource()
        fake.insert(stored("1", coverIsbn = "9788484311515"))

        fake.refreshFromDetailIfFavorite("1", newMarks, null, "1")
        assertEquals(null, fake.stored.single().favorite.coverIsbn)
        assertEquals("1", fake.stored.single().favorite.localCoverId)

        fake.refreshFromDetailIfFavorite("1", newMarks, null, null)
        assertEquals(null, fake.stored.single().favorite.coverIsbn)
        assertEquals(null, fake.stored.single().favorite.localCoverId)
    }
}
