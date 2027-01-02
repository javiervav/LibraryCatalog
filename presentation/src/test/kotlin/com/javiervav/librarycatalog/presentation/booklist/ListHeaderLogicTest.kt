package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ListHeaderLogicTest {
    private val noFilter = BookListFilterUIModel()
    private val onlyAvailable = BookListFilterUIModel(onlyAvailable = true)
    private val european = BookListFilterUIModel(origin = ComicOriginUIModel.EUROPEAN)
    private val newest = BookOrderUIModel.NEWEST_FIRST

    private fun aBook(id: String, isAvailable: Boolean) = BookSummaryUIModel(
        id = id,
        title = "Title $id",
        firstAuthor = null,
        hasMoreAuthors = false,
        year = null,
        isAvailable = isAvailable,
        coverIsbn = null,
        localCoverId = null,
    )

    /** [available] available books followed by [unavailable] that are not. */
    private fun books(
        available: Int = 0,
        unavailable: Int = 0,
        filter: BookListFilterUIModel = onlyAvailable,
        announcedCount: Int? = 124,
        hasMore: Boolean = true,
        nextPage: NextPageUIState = NextPageUIState.Idle,
    ) = BookListUIState.Books(
        books = List(available + unavailable) { aBook("$it", isAvailable = it < available) },
        announcedCount = announcedCount,
        lastLoadedPage = 0,
        hasMore = hasMore,
        nextPage = nextPage,
        order = newest,
        filter = filter,
        currentYear = 2027,
    )

    private fun loading(
        reorder: ReorderUIModel? = null,
        filter: BookListFilterUIModel = noFilter,
    ) = BookListUIState.Loading(newest, reorder, filter, currentYear = 2027)

    private fun error(reorder: ReorderUIModel? = null, filter: BookListFilterUIModel = noFilter) =
        BookListUIState.Error(ErrorUIModel.NoConnection, newest, reorder, filter, currentYear = 2027)

    private fun empty(filter: BookListFilterUIModel = noFilter) =
        BookListUIState.Empty(newest, filter, currentYear = 2027)

    private fun yearChip(years: YearFilterUIModel) =
        BookListFilterUIModel(years = years).activeFilters.single()

    private fun yearsFilter(labelRes: Int, vararg years: Int) =
        ActiveFilterUIModel(FilterCriterion.YEARS, labelRes, years.toList())

    // Chips

    @Test
    fun `the last years have their own chip text`() {
        assertEquals(
            yearsFilter(R.string.filter_chip_last_two),
            yearChip(YearFilterUIModel.LastTwo),
        )
        assertEquals(
            yearsFilter(R.string.filter_chip_last_five),
            yearChip(YearFilterUIModel.LastFive),
        )
    }

    @Test
    fun `typed years with one end say from or until`() {
        assertEquals(
            yearsFilter(R.string.filter_chip_from, 2015),
            yearChip(YearFilterUIModel.Custom(from = 2015, to = null)),
        )
        assertEquals(
            yearsFilter(R.string.filter_chip_until, 2010),
            yearChip(YearFilterUIModel.Custom(from = null, to = 2010)),
        )
    }

    @Test
    fun `the same typed year at both ends is a single year`() {
        assertEquals(
            yearsFilter(R.string.filter_chip_year, 2019),
            yearChip(YearFilterUIModel.Custom(from = 2019, to = 2019)),
        )
    }

    @Test
    fun `a range of years is read as from one to the other`() {
        assertEquals(
            yearsFilter(R.string.filter_chip_range, 2015, 2020)
                .copy(spokenRes = R.string.filter_chip_range_spoken),
            yearChip(YearFilterUIModel.Custom(from = 2015, to = 2020)),
        )
    }

    @Test
    fun `any year has no chip, also with both typed years empty`() {
        assertEquals(emptyList(), noFilter.activeFilters)
        assertEquals(
            emptyList(),
            BookListFilterUIModel(
                years = YearFilterUIModel.Custom(from = null, to = null),
            ).activeFilters,
        )
    }

    @Test
    fun `the chips follow the order of the panel`() {
        val filter = BookListFilterUIModel(
            origin = ComicOriginUIModel.MANGA,
            years = YearFilterUIModel.LastTwo,
            audience = ComicAudienceUIModel.CHILDREN,
            onlyAvailable = true,
        )

        assertEquals(
            listOf(
                ActiveFilterUIModel(FilterCriterion.ORIGIN, R.string.filter_origin_manga),
                yearsFilter(R.string.filter_chip_last_two),
                ActiveFilterUIModel(FilterCriterion.AUDIENCE, R.string.filter_audience_children),
                ActiveFilterUIModel(FilterCriterion.ONLY_AVAILABLE, R.string.filter_only_available),
            ),
            filter.activeFilters,
        )
    }

    @Test
    fun `each age has a chip text that says years`() {
        assertEquals(
            listOf(
                R.string.filter_chip_age_up_to_5,
                R.string.filter_chip_age_6_to_8,
                R.string.filter_chip_age_9_to_13,
            ),
            ChildrenAgeUIModel.entries.map {
                val chip = BookListFilterUIModel(age = it).activeFilters.single()
                assertEquals(FilterCriterion.AGE, chip.criterion)
                assertEquals(chip.labelRes, chip.spokenRes)
                chip.labelRes
            },
        )
    }

    @Test
    fun `in a children's list the age chip goes before the years, as in the panel`() {
        val filter = BookListFilterUIModel(
            years = YearFilterUIModel.LastTwo,
            age = ChildrenAgeUIModel.UP_TO_5,
            onlyAvailable = true,
        )

        assertEquals(
            listOf(FilterCriterion.AGE, FilterCriterion.YEARS, FilterCriterion.ONLY_AVAILABLE),
            filter.activeFilters.map { it.criterion },
        )
        assertTrue(filter.hasCatalogFilter)
        assertEquals(
            BookListFilterUIModel(years = YearFilterUIModel.LastTwo, onlyAvailable = true),
            filter.without(FilterCriterion.AGE),
        )
    }

    @Test
    fun `an empty filtered list speaks of books for children and of comics elsewhere`() {
        val children = FilterOptionsUIModel(
            origins = emptyList(),
            audiences = emptyList(),
            ages = ChildrenAgeUIModel.entries,
            showsComicAgeHint = false,
        )
        val comics = FilterOptionsUIModel(
            origins = emptyList(),
            audiences = ComicAudienceUIModel.entries,
            ages = emptyList(),
            showsComicAgeHint = false,
        )

        assertEquals(R.string.filter_empty_books, noFilteredBooksRes(children))
        assertEquals(R.string.filter_empty_comics, noFilteredBooksRes(comics))
    }

    @Test
    fun `only available is not a filter of the catalog`() {
        assertFalse(noFilter.hasCatalogFilter)
        assertFalse(onlyAvailable.hasCatalogFilter)
        assertTrue(european.hasCatalogFilter)
        assertTrue(european.copy(onlyAvailable = true).hasCatalogFilter)
    }

    // Number of books

    @Test
    fun `with no available book found there is no number`() {
        assertNull(books(available = 0, unavailable = 20).headerCount)
    }

    @Test
    fun `one and several available books are counted out of the whole list`() {
        assertEquals(
            BookCountUIModel.Available(1, total = 124),
            books(available = 1, unavailable = 19).headerCount,
        )
        assertEquals(
            BookCountUIModel.Available(3, total = 124),
            books(available = 3, unavailable = 17).headerCount,
        )
    }

    @Test
    fun `a list of one available book is counted in the singular`() {
        assertEquals(
            BookCountUIModel.OnlyBookAvailable,
            books(available = 1, announcedCount = 1, hasMore = false).headerCount,
        )
    }

    @Test
    fun `with everything loaded the total is the number of books`() {
        assertEquals(
            BookCountUIModel.Available(5, total = 9),
            books(available = 5, unavailable = 4, hasMore = false).headerCount,
        )
    }

    @Test
    fun `without only available the number is the total of the list`() {
        assertEquals(
            BookCountUIModel.Total(124),
            books(available = 1, unavailable = 19, filter = noFilter).headerCount,
        )
    }

    @Test
    fun `without an announced total there is no number until everything is loaded`() {
        assertNull(books(available = 3, announcedCount = null).headerCount)
        assertNull(books(available = 3, announcedCount = null).reviewed)
        assertNull(books(available = 3, filter = noFilter, announcedCount = null).headerCount)
    }

    @Test
    fun `a new order keeps the number unless only available is on`() {
        assertEquals(
            BookCountUIModel.Total(40),
            loading(ReorderUIModel(40), european).headerCount,
        )
        assertNull(loading(ReorderUIModel(40), onlyAvailable).headerCount)
        assertNull(loading().headerCount)
        assertNull(error(ReorderUIModel(40)).headerCount)
        assertNull(empty(european).headerCount)
    }

    // Reviewed books

    @Test
    fun `the reviewed books go below the number, also with a single book`() {
        assertEquals(
            ReviewedUIModel(reviewed = 20, total = 124),
            books(available = 3, unavailable = 17).headerReviewed,
        )
        val onlyBook = books(available = 1, announcedCount = 1)
        assertEquals(BookCountUIModel.OnlyBookAvailable, onlyBook.headerCount)
        assertEquals(ReviewedUIModel(reviewed = 1, total = 1), onlyBook.headerReviewed)
    }

    @Test
    fun `without a number the reviewed books are not told in the header`() {
        assertNull(books(unavailable = 20).headerReviewed)
        assertNull(books(available = 3, filter = noFilter).headerReviewed)
        assertNull(loading(ReorderUIModel(40), onlyAvailable).headerReviewed)
    }

    @Test
    fun `the reviewed books are told while some are left to look at`() {
        assertEquals(
            ReviewedUIModel(reviewed = 20, total = 124),
            books(available = 3, unavailable = 17).reviewed,
        )
        assertNull(books(available = 3, unavailable = 6, hasMore = false).reviewed)
        assertNull(books(available = 3, filter = noFilter).reviewed)
    }

    // No card to show

    @Test
    fun `with every loaded book hidden the search goes on until the list ends`() {
        assertEquals(NoVisibleBooks.SEARCHING, books(unavailable = 20).noVisibleBooks)
        assertEquals(
            NoVisibleBooks.SEARCHING,
            books(unavailable = 20, nextPage = NextPageUIState.Loading).noVisibleBooks,
        )
        assertEquals(
            NoVisibleBooks.FAILED,
            books(unavailable = 20, nextPage = NextPageUIState.Failed).noVisibleBooks,
        )
        assertEquals(
            NoVisibleBooks.NONE_AVAILABLE,
            books(unavailable = 9, hasMore = false).noVisibleBooks,
        )
    }

    @Test
    fun `nothing takes the place of the cards when there are some or none is hidden`() {
        assertNull(books(available = 1, unavailable = 19).noVisibleBooks)
        assertNull(books(filter = noFilter).noVisibleBooks)
    }

    @Test
    fun `the search is over when the screen is full, the list ends or a page fails`() {
        val searching = books(available = 1, unavailable = 19)

        assertFalse(searching.isSearchOver(nearEnd = true))
        assertTrue(searching.isSearchOver(nearEnd = false))
        assertTrue(books(available = 1, hasMore = false).isSearchOver(nearEnd = true))
        assertTrue(
            books(available = 1, nextPage = NextPageUIState.Failed).isSearchOver(nearEnd = true),
        )
        assertTrue(books(available = 1, filter = european).isSearchOver(nearEnd = true))
    }

    // Header and buttons

    private fun BookListUIState.buttons() = showsFilterButton to showsOrderButton

    private val none = false to false
    private val both = true to true
    private val filterOnly = true to false

    @Test
    fun `without filters the filter button follows the rule of the order`() {
        assertEquals(none, loading().buttons())
        assertEquals(none, error().buttons())
        assertEquals(none, empty().buttons())
        assertEquals(none, books(available = 1, filter = noFilter, hasMore = false).buttons())
        assertEquals(both, books(available = 2, filter = noFilter, hasMore = false).buttons())
        assertEquals(both, loading(ReorderUIModel(count = null)).buttons())
        assertEquals(both, error(ReorderUIModel(count = null)).buttons())
    }

    @Test
    fun `with a filter on the filter button is always there`() {
        assertEquals(both, loading(ReorderUIModel(count = null), european).buttons())
        assertEquals(both, error(ReorderUIModel(count = null), european).buttons())
        assertEquals(filterOnly, empty(european).buttons())
        assertEquals(filterOnly, books(available = 1, filter = european, hasMore = false).buttons())
    }

    @Test
    fun `there is nothing to order when no book of the list is available`() {
        assertEquals(filterOnly, books(unavailable = 9, hasMore = false).buttons())
        assertEquals(both, books(unavailable = 20).buttons())
    }

    @Test
    fun `the header is there when it has something to show`() {
        assertFalse(loading().hasHeader)
        assertFalse(error().hasHeader)
        assertFalse(empty().hasHeader)
        assertFalse(books(filter = noFilter).hasHeader)
        assertTrue(books(available = 1, filter = noFilter, hasMore = false).hasHeader)
        assertTrue(books(filter = onlyAvailable).hasHeader)
        assertTrue(loading(ReorderUIModel(count = null)).hasHeader)
        assertTrue(error(ReorderUIModel(count = null)).hasHeader)
        assertTrue(empty(onlyAvailable).hasHeader)
    }
}
