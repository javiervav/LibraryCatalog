package com.javiervav.librarycatalog.presentation.booklist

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

class BookListReducerTest {
    private val newest = BookOrderUIModel.NEWEST_FIRST
    private val oldest = BookOrderUIModel.OLDEST_FIRST
    private val noFilter = BookListFilterUIModel()
    private val european = BookListFilterUIModel(origin = ComicOriginUIModel.EUROPEAN)
    private val onlyAvailable = BookListFilterUIModel(onlyAvailable = true)

    private fun loading(
        order: BookOrderUIModel = newest,
        reorder: ReorderUIModel? = null,
        filter: BookListFilterUIModel = noFilter,
    ) = BookListUIState.Loading(order, reorder, filter, currentYear = 2027)

    private fun failure(
        error: ErrorUIModel,
        order: BookOrderUIModel = newest,
        reorder: ReorderUIModel? = null,
        filter: BookListFilterUIModel = noFilter,
    ) = BookListUIState.Error(error, order, reorder, filter, currentYear = 2027)

    private fun empty(filter: BookListFilterUIModel = noFilter) =
        BookListUIState.Empty(newest, filter, currentYear = 2027)

    private fun BookListUIState.filtered(filter: BookListFilterUIModel) =
        reduce(this, BookListMutation.FilterChanged(filter))

    /** A page of the books "1" (available), "2" (not available) and "3" (available). */
    private fun mixedPage(hasMore: Boolean = false) = SearchPageModel(
        books = listOf(
            aBookSummaryModel(id = BookId("1")),
            aBookSummaryModel(id = BookId("2"), isAvailable = false),
            aBookSummaryModel(id = BookId("3")),
        ),
        hasMore = hasMore,
        totalCount = null,
    )

    private fun BookListUIState.visibleIds() = books().visibleBooks.map { it.id }

    private fun BookListUIState.changeToOldest() =
        reduce(this, BookListMutation.OrderChanged(BookOrderModel.OLDEST_FIRST))

    private fun page(vararg ids: String, hasMore: Boolean = false, total: Int? = null) =
        SearchPageModel(
            books = ids.map { aBookSummaryModel(id = BookId(it)) },
            hasMore = hasMore,
            totalCount = total,
        )

    private fun first(page: SearchPageModel) =
        reduce(loading(), BookListMutation.FirstPageLoaded(page))

    private fun BookListUIState.next(page: SearchPageModel) =
        reduce(this, BookListMutation.NextPageLoaded(page))

    private fun BookListUIState.books() = assertIs<BookListUIState.Books>(this)

    private fun BookListUIState.ids() = books().books.map { it.id }

    @Test
    fun `first page without books and without more pages is Empty`() {
        assertEquals(empty(), first(page()))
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

        assertEquals(empty(), state)
    }

    @Test
    fun `repeated books are added once`() {
        val state = first(page("1", "2", "1", hasMore = true)).next(page("2", "3"))

        assertEquals(listOf("1", "2", "3"), state.ids())
    }

    @Test
    fun `announced number of the first page is shown while there are more pages`() {
        val state = first(page("1", hasMore = true, total = 15))
            .next(page("2", hasMore = true, total = 99))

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
        val loaded = first(page("1", hasMore = true, total = 15))

        val state = reduce(loaded, BookListMutation.NextPageFailed)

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
        val failure = BookListMutation.FirstPageFailed(CatalogError.Source)
        val failed = reduce(loading(), failure)

        assertEquals(failure(ErrorUIModel.ServiceUnavailable), failed)
        assertEquals(loading(), reduce(failed, BookListMutation.LoadStarted))
    }

    @Test
    fun `next page mutations outside Books change nothing`() {
        val state = empty()

        assertEquals(state, reduce(state, BookListMutation.NextPageStarted))
        assertEquals(state, state.next(page("1")))
        assertEquals(state, reduce(state, BookListMutation.NextPageFailed))
    }

    @Test
    fun `change of order from Books keeps the shown number`() {
        val state = first(page("1", hasMore = true, total = 15)).changeToOldest()

        assertEquals(loading(oldest, ReorderUIModel(15)), state)
    }

    @Test
    fun `change of order from Loading and Error keeps the number`() {
        val loading = loading(reorder = ReorderUIModel(12))
        val error = failure(ErrorUIModel.NoConnection, reorder = ReorderUIModel(12))
        val expected = loading(oldest, ReorderUIModel(12))

        assertEquals(expected, loading.changeToOldest())
        assertEquals(expected, error.changeToOldest())
    }

    @Test
    fun `failure and retry keep the order and the number`() {
        val loading = first(page("1", "2")).changeToOldest()
        val failed = reduce(loading, BookListMutation.FirstPageFailed(CatalogError.Network))

        assertEquals(failure(ErrorUIModel.NoConnection, oldest, ReorderUIModel(2)), failed)
        assertEquals(loading, reduce(failed, BookListMutation.LoadStarted))
    }

    @Test
    fun `loaded pages keep the order`() {
        val state = reduce(
            first(page("1", "2")).changeToOldest(),
            BookListMutation.FirstPageLoaded(page("2", hasMore = true)),
        ).next(page("1"))

        assertEquals(oldest, state.order)
    }

    @Test
    fun `order control is hidden with a single book only when the list is complete`() {
        assertFalse(first(page("1")).books().showsOrder)
        assertTrue(first(page("1", "2")).books().showsOrder)
        assertTrue(first(page("1", hasMore = true)).books().showsOrder)
    }

    @Test
    fun `another catalog filter goes back to Loading without a number`() {
        val loaded = first(page("1", hasMore = true, total = 15)).changeToOldest()
            .let { reduce(it, BookListMutation.FirstPageLoaded(page("1", total = 15))) }

        val state = loaded.filtered(european)

        assertEquals(loading(oldest, ReorderUIModel(null), european), state)
    }

    @Test
    fun `only available alone keeps the loaded books and hides the others`() {
        val loaded = first(mixedPage(hasMore = true))

        val state = loaded.filtered(onlyAvailable)

        assertEquals(loaded.books().copy(filter = onlyAvailable), state)
        assertEquals(listOf("1", "3"), state.visibleIds())
        assertEquals(3, state.books().reviewedCount)
        assertEquals(listOf("1", "2", "3"), state.filtered(noFilter).visibleIds())
    }

    @Test
    fun `only available with another criterion goes back to Loading`() {
        val filter = european.copy(onlyAvailable = true)

        val state = first(mixedPage()).filtered(filter)

        assertEquals(loading(reorder = ReorderUIModel(null), filter = filter), state)
    }

    @Test
    fun `only available alone does not touch a load in progress`() {
        val reordering = loading(oldest, ReorderUIModel(12), european)
        val filter = european.copy(onlyAvailable = true)

        assertEquals(loading(oldest, ReorderUIModel(12), filter), reordering.filtered(filter))
    }

    @Test
    fun `only available alone asks again after a failure`() {
        val error = failure(ErrorUIModel.NoConnection, filter = onlyAvailable)

        assertEquals(loading(reorder = ReorderUIModel(null)), error.filtered(noFilter))
    }

    @Test
    fun `only available alone keeps an empty list`() {
        assertEquals(empty(onlyAvailable), empty().filtered(onlyAvailable))
        assertEquals(empty(), empty(onlyAvailable).filtered(noFilter))
        assertEquals(
            empty(european),
            empty(european.copy(onlyAvailable = true)).filtered(european),
        )
    }

    @Test
    fun `another catalog filter asks again for an empty list`() {
        assertEquals(
            loading(reorder = ReorderUIModel(null), filter = european),
            empty().filtered(european),
        )
    }

    @Test
    fun `a list with no available book is still Books`() {
        val page = SearchPageModel(
            books = listOf(aBookSummaryModel(isAvailable = false)),
            hasMore = false,
            totalCount = null,
        )

        val state = first(page).filtered(onlyAvailable)

        assertEquals(emptyList(), state.books().visibleBooks)
        assertEquals(1, state.books().shownCount)
    }

    @Test
    fun `every mutation keeps the filter and the year`() {
        val filter = european.copy(onlyAvailable = true)
        val failed = reduce(
            loading(filter = filter),
            BookListMutation.FirstPageFailed(CatalogError.Network),
        )
        val books = reduce(
            loading(filter = filter),
            BookListMutation.FirstPageLoaded(mixedPage(hasMore = true)),
        )
        val states = listOf(
            failed,
            reduce(failed, BookListMutation.LoadStarted),
            books,
            reduce(books, BookListMutation.NextPageStarted),
            reduce(books, BookListMutation.NextPageFailed),
            books.next(page("4")),
            books.changeToOldest(),
            reduce(loading(filter = filter), BookListMutation.FirstPageLoaded(page())),
        )

        states.forEach { state ->
            assertEquals(filter, state.filter)
            assertEquals(2027, state.currentYear)
        }
    }
}
