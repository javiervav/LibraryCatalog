package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.model.aComicNewsBookModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals

class ComicNewsReducerTest {

    private fun page(vararg ids: String, hasMore: Boolean = true) = ComicNewsPageModel(
        books = ids.map { aComicNewsBookModel(id = BookId(it)) },
        hasMore = hasMore,
    )

    private fun books(
        vararg ids: String,
        lastLoadedPage: Int = 0,
        hasMore: Boolean = true,
        nextPage: NextPageUIState = NextPageUIState.Idle,
    ) = ComicNewsContentUIState.Books(
        books = ids.map { aComicNewsBookModel(id = BookId(it)).toUIModel() },
        lastLoadedPage = lastLoadedPage,
        hasMore = hasMore,
        nextPage = nextPage,
    )

    private fun state(content: ComicNewsContentUIState) = ComicNewsUIState(content = content)

    private val header = ComicNewsHeaderUIModel(totalCount = 83, newCount = 2)

    @Test
    fun `the initial state is loading with a header without total`() {
        assertEquals(
            ComicNewsUIState(
                header = ComicNewsHeaderUIModel(totalCount = null, newCount = 0),
                content = ComicNewsContentUIState.Loading,
            ),
            ComicNewsUIState(),
        )
    }

    @Test
    fun `a status change only touches the header`() {
        val previous = state(books("1"))

        val result = reduce(
            previous,
            ComicNewsMutation.StatusChanged(
                ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = 83),
            ),
        )

        assertEquals(previous.copy(header = header), result)
    }

    @Test
    fun `a new load keeps the header`() {
        val previous = ComicNewsUIState(
            header = header,
            content = ComicNewsContentUIState.Error(ErrorUIModel.NoConnection),
        )

        assertEquals(
            ComicNewsUIState(header = header, content = ComicNewsContentUIState.Loading),
            reduce(previous, ComicNewsMutation.LoadStarted),
        )
    }

    @Test
    fun `the first page shows its books once`() {
        val result = reduce(
            ComicNewsUIState(),
            ComicNewsMutation.FirstPageLoaded(page("1", "2", "1")),
        )

        assertEquals(state(books("1", "2")), result)
    }

    @Test
    fun `an empty first page is the empty state`() {
        val result = reduce(
            ComicNewsUIState(),
            ComicNewsMutation.FirstPageLoaded(page(hasMore = false)),
        )

        assertEquals(state(ComicNewsContentUIState.Empty), result)
    }

    @Test
    fun `a failed first page shows its error`() {
        val result = reduce(
            ComicNewsUIState(),
            ComicNewsMutation.FirstPageFailed(ComicNewsError.ListUnavailable),
        )

        assertEquals(state(ComicNewsContentUIState.ListUnavailable), result)
    }

    @Test
    fun `the next page starts and fails over the books`() {
        val started = reduce(state(books("1")), ComicNewsMutation.NextPageStarted)
        val failed = reduce(started, ComicNewsMutation.NextPageFailed)

        assertEquals(state(books("1", nextPage = NextPageUIState.Loading)), started)
        assertEquals(state(books("1", nextPage = NextPageUIState.Failed)), failed)
    }

    @Test
    fun `the next page is appended without the ids already there`() {
        val result = reduce(
            state(books("1", "2", nextPage = NextPageUIState.Loading)),
            ComicNewsMutation.NextPageLoaded(page("2", "3", "3", hasMore = false)),
        )

        assertEquals(state(books("1", "2", "3", lastLoadedPage = 1, hasMore = false)), result)
    }

    @Test
    fun `a next page with nothing new still counts as loaded`() {
        val result = reduce(
            state(books("1", nextPage = NextPageUIState.Loading)),
            ComicNewsMutation.NextPageLoaded(page("1")),
        )

        assertEquals(state(books("1", lastLoadedPage = 1)), result)
    }

    @Test
    fun `the next page mutations do nothing without books`() {
        val previous = state(ComicNewsContentUIState.Empty)
        val mutations = listOf(
            ComicNewsMutation.NextPageStarted,
            ComicNewsMutation.NextPageLoaded(page("1")),
            ComicNewsMutation.NextPageFailed,
        )

        mutations.forEach { assertEquals(previous, reduce(previous, it)) }
    }
}
