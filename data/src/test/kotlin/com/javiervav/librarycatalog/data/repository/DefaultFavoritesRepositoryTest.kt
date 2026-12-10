package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeFavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class DefaultFavoritesRepositoryTest {

    private class FakeRemote(var detail: () -> BookDetailDto) : CatalogRemoteDataSource {
        val detailCalls = mutableListOf<String>()
        var searchCalls = 0

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            searchCalls++
            throw UnsupportedOperationException()
        }

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detail()
        }
    }

    private val target = "Town – Miguel González Garcés"

    private fun dto(items: List<ItemDto>) = BookDetailDto("9", "Title", listOf("Author"), ", 2020", null, emptyList(), null, items)

    private fun item(library: String, call: String, available: Boolean) = ItemDto(
        homeLibrary = library,
        shelvingLocation = "Sala",
        callNumber = call,
        availability = if (available) "InStock" else "OutOfStock",
        statusClass = if (available) "available" else "checkedout",
        statusLabel = null,
        dueDate = null,
    )

    private val book = BookDetailModel(
        id = BookId("9"),
        title = "Title",
        authors = listOf("A", "B"),
        year = "2020",
        publisher = null,
        isbns = emptyList(),
        summary = null,
        copies = listOf(
            BookCopyModel(CopyStatusModel.Available, "N A", "Sala"),
            BookCopyModel(CopyStatusModel.CheckedOut("01/01/2027"), null, null),
        ),
    )

    private val local = FakeFavoritesLocalDataSource()
    private val remote = FakeRemote { dto(emptyList()) }
    private val repository = DefaultFavoritesRepository(local, remote)

    @Test
    fun `add stores the book and it is observed as favorite`() = runTest {
        repository.addFavorite(book)

        val favorite = repository.observeFavorites().first().single()
        assertEquals(BookId("9"), favorite.id)
        assertEquals(listOf("A", "B"), favorite.authors)
        assertEquals(listOf(ShelfMarkModel("N A", "Sala"), ShelfMarkModel(null, null)), favorite.shelfMarks)
        assertEquals(true, repository.observeIsFavorite(BookId("9")).first())
    }

    @Test
    fun `add is idempotent`() = runTest {
        repository.addFavorite(book)
        repository.addFavorite(book.copy(title = "Other"))

        val favorites = repository.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("Title", favorites.single().title)
    }

    @Test
    fun `remove deletes the favorite and removing a missing one does nothing`() = runTest {
        repository.addFavorite(book)

        repository.removeFavorite(BookId("9"))
        repository.removeFavorite(BookId("9"))

        assertEquals(emptyList(), repository.observeFavorites().first())
        assertEquals(false, repository.observeIsFavorite(BookId("9")).first())
    }

    @Test
    fun `check with an available copy returns true and updates the shelf marks`() = runTest {
        repository.addFavorite(book)
        remote.detail = {
            dto(listOf(item(target, "N NEW", true), item("Other library", "N X", true)))
        }

        val outcome = repository.checkAvailability(BookId("9"))

        assertEquals(Outcome.Success(true), outcome)
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(
            listOf(ShelfMarkModel("N NEW", "Sala")),
            repository.observeFavorites().first().single().shelfMarks,
        )
    }

    @Test
    fun `check with only unavailable copies returns false`() = runTest {
        repository.addFavorite(book)
        remote.detail = { dto(listOf(item(target, "N A", false), item("Other library", "N X", true))) }

        assertEquals(Outcome.Success(false), repository.checkAvailability(BookId("9")))
    }

    @Test
    fun `check with no copies returns false and empties the shelf marks`() = runTest {
        repository.addFavorite(book)
        remote.detail = { dto(listOf(item("Other library", "N X", true))) }

        assertEquals(Outcome.Success(false), repository.checkAvailability(BookId("9")))
        assertEquals(emptyList(), repository.observeFavorites().first().single().shelfMarks)
    }

    @Test
    fun `check of a book that is no longer a favorite does not create it`() = runTest {
        remote.detail = { dto(listOf(item(target, "N A", true))) }

        assertEquals(Outcome.Success(true), repository.checkAvailability(BookId("9")))
        assertEquals(emptyList(), repository.observeFavorites().first())
        assertEquals(1, local.replaceCalls.size)
    }

    @Test
    fun `check failures map to errors and keep the stored copy`() = runTest {
        repository.addFavorite(book)
        val cases = listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
            NotFoundException("gone") to CatalogError.NotFound,
        )

        for ((exception, error) in cases) {
            remote.detail = { throw exception }
            assertEquals(Outcome.Failure(error), repository.checkAvailability(BookId("9")))
        }

        assertEquals(0, local.replaceCalls.size)
        assertEquals(2, repository.observeFavorites().first().single().shelfMarks.size)
    }

    @Test
    fun `check rethrows cancellation`() = runTest {
        remote.detail = { throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> { repository.checkAvailability(BookId("9")) }
    }
}
