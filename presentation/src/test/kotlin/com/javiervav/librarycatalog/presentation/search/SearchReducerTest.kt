package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class SearchReducerTest {
    private val bookA = aBookSummaryModel(id = BookId("a"))
    private val bookB = aBookSummaryModel(id = BookId("b"))

    private fun results(
        nextPage: NextPageUIState = NextPageUIState.Idle,
        lastLoadedPage: Int = 0,
        hasMore: Boolean = true,
    ) = SearchUIState.Results(
        query = "q",
        books = listOf(bookA.toUIModel()),
        totalCount = 30,
        lastLoadedPage = lastLoadedPage,
        hasMore = hasMore,
        nextPage = nextPage,
    )

    private val allStates = listOf(
        SearchUIState.Initial,
        SearchUIState.Loading("old"),
        results(),
        SearchUIState.Empty("old"),
        SearchUIState.Error("old", ErrorUIModel.NoConnection),
    )

    @Test
    fun `SearchStarted gives Loading from any state`() {
        allStates.forEach {
            assertEquals(
                SearchUIState.Loading("q"),
                reduce(it, SearchMutation.SearchStarted("q")),
            )
        }
    }

    @Test
    fun `FirstPageLoaded with books gives Results from any state`() {
        val page = SearchPageModel(listOf(bookA, bookB), hasMore = true, totalCount = 45)
        val expected = SearchUIState.Results(
            query = "q",
            books = listOf(bookA.toUIModel(), bookB.toUIModel()),
            totalCount = 45,
            lastLoadedPage = 0,
            hasMore = true,
        )

        allStates.forEach {
            assertEquals(expected, reduce(it, SearchMutation.FirstPageLoaded("q", page)))
        }
    }

    @Test
    fun `FirstPageLoaded keeps a null total`() {
        val page = SearchPageModel(listOf(bookA), hasMore = false, totalCount = null)

        val state = reduce(
            SearchUIState.Loading("q"),
            SearchMutation.FirstPageLoaded("q", page),
        ) as SearchUIState.Results

        assertEquals(null, state.totalCount)
        assertEquals(false, state.hasMore)
        assertEquals(NextPageUIState.Idle, state.nextPage)
    }

    @Test
    fun `FirstPageLoaded without books gives Empty from any state`() {
        val page = SearchPageModel(emptyList(), hasMore = false, totalCount = 0)

        allStates.forEach {
            assertEquals(
                SearchUIState.Empty("q"),
                reduce(it, SearchMutation.FirstPageLoaded("q", page)),
            )
        }
    }

    @Test
    fun `FirstPageFailed gives Error with the mapped error from any state`() {
        allStates.forEach {
            assertEquals(
                SearchUIState.Error("q", ErrorUIModel.NoConnection),
                reduce(it, SearchMutation.FirstPageFailed("q", CatalogError.Network)),
            )
            assertEquals(
                SearchUIState.Error("q", ErrorUIModel.ServiceUnavailable),
                reduce(it, SearchMutation.FirstPageFailed("q", CatalogError.Source)),
            )
        }
    }

    @Test
    fun `SearchCleared gives Initial from any state`() {
        allStates.forEach {
            assertEquals(SearchUIState.Initial, reduce(it, SearchMutation.SearchCleared))
        }
    }

    @Test
    fun `NextPageStarted in Results sets nextPage to Loading`() {
        assertEquals(
            results(nextPage = NextPageUIState.Loading),
            reduce(results(), SearchMutation.NextPageStarted),
        )
    }

    @Test
    fun `NextPageStarted outside Results leaves the state unchanged`() {
        allStates.filter { it !is SearchUIState.Results }.forEach {
            assertSame(it, reduce(it, SearchMutation.NextPageStarted))
        }
    }

    @Test
    fun `NextPageLoaded in Results appends in order without removing duplicates`() {
        val page = SearchPageModel(listOf(bookB, bookA), hasMore = false, totalCount = 99)

        val state = reduce(
            results(nextPage = NextPageUIState.Loading),
            SearchMutation.NextPageLoaded(page),
        )

        assertEquals(
            SearchUIState.Results(
                query = "q",
                books = listOf(bookA, bookB, bookA).map { it.toUIModel() },
                totalCount = 30,
                lastLoadedPage = 1,
                hasMore = false,
                nextPage = NextPageUIState.Idle,
            ),
            state,
        )
    }

    @Test
    fun `NextPageLoaded outside Results leaves the state unchanged`() {
        val page = SearchPageModel(listOf(bookB), hasMore = true, totalCount = 1)

        allStates.filter { it !is SearchUIState.Results }.forEach {
            assertSame(it, reduce(it, SearchMutation.NextPageLoaded(page)))
        }
    }

    @Test
    fun `NextPageFailed in Results sets nextPage to Failed`() {
        assertEquals(
            results(nextPage = NextPageUIState.Failed),
            reduce(results(nextPage = NextPageUIState.Loading), SearchMutation.NextPageFailed),
        )
    }

    @Test
    fun `NextPageFailed outside Results leaves the state unchanged`() {
        allStates.filter { it !is SearchUIState.Results }.forEach {
            assertSame(it, reduce(it, SearchMutation.NextPageFailed))
        }
    }
}
