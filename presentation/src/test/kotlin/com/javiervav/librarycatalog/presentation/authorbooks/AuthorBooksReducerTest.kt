package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthorBooksReducerTest {
    private val newest = BookOrderUIModel.NEWEST_FIRST
    private val oldest = BookOrderUIModel.OLDEST_FIRST

    private fun AuthorBooksUIState.changeToOldest() =
        reduce(this, AuthorBooksMutation.OrderChanged(BookOrderModel.OLDEST_FIRST))

    private fun page(vararg ids: String, hasMore: Boolean = false, total: Int? = null) =
        SearchPageModel(
            books = ids.map { aBookSummaryModel(id = BookId(it)) },
            hasMore = hasMore,
            totalCount = total,
        )

    private fun first(page: SearchPageModel) =
        reduce(AuthorBooksUIState.Loading(), AuthorBooksMutation.FirstPageLoaded(page))

    private fun AuthorBooksUIState.next(page: SearchPageModel) =
        reduce(this, AuthorBooksMutation.NextPageLoaded(page))

    private fun AuthorBooksUIState.books() = assertIs<AuthorBooksUIState.Books>(this)

    private fun AuthorBooksUIState.ids() = books().books.map { it.id }

    @Test
    fun `first page without books and without more pages is Empty`() {
        assertEquals(AuthorBooksUIState.Empty(newest), first(page()))
    }

    @Test
    fun `first page without books but with more pages is Books`() {
        val state = first(page(hasMore = true, total = 4)).books()

        assertEquals(emptyList(), state.books)
        assertEquals(0, state.lastLoadedPage)
        assertEquals(4, state.shownCount)
    }

    @Test
    fun `a page that adds no book still advances the page`() {
        val empty = first(page(hasMore = true)).next(page(hasMore = true))
        val repeated = first(page("1", hasMore = true)).next(page("1", hasMore = true))

        assertEquals(1, empty.books().lastLoadedPage)
        assertEquals(NextPageUIState.Idle, empty.books().nextPage)
        assertEquals(1, repeated.books().lastLoadedPage)
        assertEquals(listOf("1"), repeated.ids())
    }

    @Test
    fun `list that ends without any book is Empty`() {
        val state = first(page(hasMore = true)).next(page())

        assertEquals(AuthorBooksUIState.Empty(newest), state)
    }

    @Test
    fun `repeated books are added once`() {
        val state = first(page("1", "2", "1", hasMore = true)).next(page("2", "3"))

        assertEquals(listOf("1", "2", "3"), state.ids())
    }

    @Test
    fun `announced number of the first page is shown while there are more pages`() {
        val state = first(page("1", hasMore = true, total = 15)).next(page("2", hasMore = true, total = 99))

        assertEquals(15, state.books().shownCount)
    }

    @Test
    fun `announced number is never below the number of books`() {
        val state = first(page("1", "2", hasMore = true, total = 1))

        assertEquals(2, state.books().shownCount)
    }

    @Test
    fun `number is corrected at the end of the list`() {
        val state = first(page("1", hasMore = true, total = 15)).next(page("2", total = 15))

        assertEquals(2, state.books().shownCount)
    }

    @Test
    fun `number is kept after a next page failure`() {
        val state = reduce(first(page("1", hasMore = true, total = 15)), AuthorBooksMutation.NextPageFailed)

        assertEquals(NextPageUIState.Failed, state.books().nextPage)
        assertEquals(15, state.books().shownCount)
    }

    @Test
    fun `unknown number is not shown until the list is complete`() {
        val partial = first(page("1", hasMore = true))

        assertNull(partial.books().shownCount)
        assertEquals(2, partial.next(page("2")).books().shownCount)
    }

    @Test
    fun `first page failure is Error and LoadStarted goes back to Loading`() {
        val failed = reduce(AuthorBooksUIState.Loading(), AuthorBooksMutation.FirstPageFailed(CatalogError.Source))

        assertEquals(AuthorBooksUIState.Error(ErrorUIModel.ServiceUnavailable, newest, null), failed)
        assertEquals(AuthorBooksUIState.Loading(), reduce(failed, AuthorBooksMutation.LoadStarted))
    }

    @Test
    fun `next page mutations outside Books change nothing`() {
        val state = AuthorBooksUIState.Empty(newest)

        assertEquals(state, reduce(state, AuthorBooksMutation.NextPageStarted))
        assertEquals(state, state.next(page("1")))
        assertEquals(state, reduce(state, AuthorBooksMutation.NextPageFailed))
    }

    @Test
    fun `change of order from Books keeps the shown number`() {
        val state = first(page("1", hasMore = true, total = 15)).changeToOldest()

        assertEquals(AuthorBooksUIState.Loading(oldest, ReorderUIModel(15)), state)
    }

    @Test
    fun `change of order from Loading and Error keeps the number`() {
        val loading = AuthorBooksUIState.Loading(newest, ReorderUIModel(12))
        val error = AuthorBooksUIState.Error(ErrorUIModel.NoConnection, newest, ReorderUIModel(12))
        val expected = AuthorBooksUIState.Loading(oldest, ReorderUIModel(12))

        assertEquals(expected, loading.changeToOldest())
        assertEquals(expected, error.changeToOldest())
    }

    @Test
    fun `failure and retry keep the order and the number`() {
        val loading = first(page("1", "2")).changeToOldest()
        val failed = reduce(loading, AuthorBooksMutation.FirstPageFailed(CatalogError.Network))

        assertEquals(AuthorBooksUIState.Error(ErrorUIModel.NoConnection, oldest, ReorderUIModel(2)), failed)
        assertEquals(loading, reduce(failed, AuthorBooksMutation.LoadStarted))
    }

    @Test
    fun `loaded pages keep the order`() {
        val state = reduce(
            first(page("1", "2")).changeToOldest(),
            AuthorBooksMutation.FirstPageLoaded(page("2", hasMore = true)),
        ).next(page("1"))

        assertEquals(oldest, state.order)
    }

    @Test
    fun `order control is hidden with a single book only when the list is complete`() {
        assertFalse(first(page("1")).books().showsOrder)
        assertTrue(first(page("1", "2")).books().showsOrder)
        assertTrue(first(page("1", hasMore = true)).books().showsOrder)
    }
}
