package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicAudienceModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicOriginModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.domain.usecase.GetChildrenBooksUseCase
import com.javiervav.librarycatalog.domain.usecase.GetComicsByThemeUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import java.time.Year
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import org.junit.Before
import org.junit.Rule

class BookListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** [source] tells which of the three operations of the repository was called. */
    private data class Request(val source: BookListSource, val order: BookOrderModel, val page: Int)

    /** Repository whose calls stay suspended until the test completes them. */
    private class ControlledRepository : CatalogRepository {
        val requests = mutableListOf<Request>()
        val filters = mutableListOf<ComicFilterModel>()
        val childrenFilters = mutableListOf<ChildrenFilterModel>()
        private val results =
            mutableListOf<CompletableDeferred<Outcome<SearchPageModel, CatalogError>>>()

        fun complete(
            outcome: Outcome<SearchPageModel, CatalogError>,
            request: Int = results.lastIndex,
        ) {
            results[request].complete(outcome)
        }

        private suspend fun suspendRequest(
            request: Request,
        ): Outcome<SearchPageModel, CatalogError> {
            requests += request
            val result = CompletableDeferred<Outcome<SearchPageModel, CatalogError>>()
            results += result
            return result.await()
        }

        override suspend fun getBooksByAuthor(
            authorId: AuthorId,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> =
            suspendRequest(Request(BookListSource.Author(authorId), order, page))

        override suspend fun searchBooks(
            query: String,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the book list tests")

        override suspend fun getComicsByTheme(
            theme: ComicThemeModel,
            filter: ComicFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> {
            filters += filter
            return suspendRequest(Request(BookListSource.Theme(theme), order, page))
        }

        override suspend fun getChildrenBooks(
            list: ChildrenListModel,
            filter: ChildrenFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> {
            childrenFilters += filter
            return suspendRequest(Request(BookListSource.Children(list), order, page))
        }

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
            error("Not used by the book list tests")
    }

    private val authorId = AuthorId("109788")
    private lateinit var repository: ControlledRepository
    private lateinit var viewModel: BookListViewModel

    /** A new list of [source] over an empty repository. */
    private fun open(source: BookListSource) {
        repository = ControlledRepository()
        viewModel = BookListViewModel(
            source,
            GetBooksByAuthorUseCase(repository),
            GetComicsByThemeUseCase(repository),
            GetChildrenBooksUseCase(repository),
        )
    }

    // Not a property initializer: it loads on creation and needs the Main dispatcher set by the
    // rule. The tests of a theme or of a children's list open their own.
    @Before
    fun openAuthor() = open(BookListSource.Author(authorId))

    /** The one the list counts "the last N years" from, so that expectations do not read the clock. */
    private val currentYear: Int
        get() = viewModel.state.value.currentYear

    private fun loading(order: BookOrderUIModel = BookOrderUIModel.NEWEST_FIRST) =
        BookListUIState.Loading(
            order = order,
            filter = BookListFilterUIModel(),
            currentYear = currentYear,
        )

    private fun request(page: Int, order: BookOrderModel = BookOrderModel.NEWEST_FIRST) =
        Request(BookListSource.Author(authorId), order, page)

    private fun oldest(page: Int) = request(page, BookOrderModel.OLDEST_FIRST)

    private val theme = BookListSource.Theme(ComicThemeModel.HORROR)

    private fun themeRequest(page: Int, order: BookOrderModel = BookOrderModel.MOST_POPULAR) =
        Request(theme, order, page)

    private fun change(order: BookOrderUIModel) =
        viewModel.onEvent(BookListUIEvent.ChangeOrder(order))

    private fun page(vararg ids: String, hasMore: Boolean = false) =
        Outcome.Success(
            SearchPageModel(
                books = ids.map { aBookSummaryModel(id = BookId(it)) },
                hasMore = hasMore,
                totalCount = null,
            ),
        )

    private fun books() = assertIs<BookListUIState.Books>(viewModel.state.value)

    private val european = BookListFilterUIModel(origin = ComicOriginUIModel.EUROPEAN)
    private val europeanModel = ComicFilterModel(origin = ComicOriginModel.EUROPEAN)
    private val onlyAvailable = BookListFilterUIModel(onlyAvailable = true)

    private fun apply(filter: BookListFilterUIModel) =
        viewModel.onEvent(BookListUIEvent.ApplyFilter(filter))

    private fun remove(criterion: FilterCriterion) =
        viewModel.onEvent(BookListUIEvent.RemoveFilter(criterion))

    /** A page of the books "1" (available) and "2" (not available). */
    private fun mixedPage(hasMore: Boolean = false) = Outcome.Success(
        SearchPageModel(
            books = listOf(
                aBookSummaryModel(id = BookId("1")),
                aBookSummaryModel(id = BookId("2"), isAvailable = false),
            ),
            hasMore = hasMore,
            totalCount = null,
        ),
    )

    private fun visibleIds() = books().visibleBooks.map { it.id }

    @Test
    fun `creation shows Loading and requests page 0 once`() {
        assertEquals(loading(), viewModel.state.value)
        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `takes the current year from the clock when the list is opened`() {
        val before = Year.now().value
        open(theme)
        val after = Year.now().value

        assertTrue(viewModel.state.value.currentYear in before..after)
    }

    @Test
    fun `events while the first page loads do nothing`() {
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `first page failure ends in Error and Retry requests page 0 again`() {
        repository.complete(Outcome.Failure(CatalogError.Network))
        assertEquals(
            BookListUIState.Error(
                error = ErrorUIModel.NoConnection,
                order = BookOrderUIModel.NEWEST_FIRST,
                reorder = null,
                filter = BookListFilterUIModel(),
                currentYear = currentYear,
            ),
            viewModel.state.value,
        )

        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(loading(), viewModel.state.value)
        assertEquals(listOf(request(0), request(0)), repository.requests)
        repository.complete(page("1"))
        assertEquals(listOf("1"), books().books.map { it.id })
    }

    @Test
    fun `LoadNextPage requests the following pages one at a time`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("3"))

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
        assertEquals(listOf("1", "2", "3"), books().books.map { it.id })
    }

    @Test
    fun `an empty page with more pages lets the next one be requested`() {
        repository.complete(page(hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page(hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
    }

    @Test
    fun `LoadNextPage does nothing at the end of the list`() {
        repository.complete(page("1"))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `after a next page failure only RetryNextPage requests it again`() {
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Failed, books().nextPage)
        assertEquals(2, repository.requests.size)

        viewModel.onEvent(BookListUIEvent.RetryNextPage)

        assertEquals(listOf(request(0), request(1), request(1)), repository.requests)
        repository.complete(page("2"))
        assertEquals(listOf("1", "2"), books().books.map { it.id })
    }

    @Test
    fun `retrying a next page keeps the oldest first order`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Network))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        repository.complete(page("1"))

        assertEquals(listOf(request(0), oldest(0), oldest(1), oldest(1)), repository.requests)
        assertEquals(listOf("2", "1"), books().books.map { it.id })
    }

    @Test
    fun `RetryNextPage and Retry do nothing without a failure`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `choosing the active order requests nothing`() {
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.NEWEST_FIRST)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `order cannot change during the first load nor after its failure`() {
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(Outcome.Failure(CatalogError.Network))
        change(BookOrderUIModel.OLDEST_FIRST)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `another order requests page 0 and the following pages keep it`() {
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("1"))

        assertEquals(listOf(request(0), oldest(0), oldest(1)), repository.requests)
        assertEquals(listOf("2", "1"), books().books.map { it.id })
    }

    @Test
    fun `changing the order discards a next page in progress`() {
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("9"), request = 1)
        repository.complete(page("3"))

        assertEquals(listOf("3"), books().books.map { it.id })
    }

    @Test
    fun `changing the order again discards the previous reorder`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(page("9"), request = 1)
        assertIs<BookListUIState.Loading>(viewModel.state.value)
        repository.complete(page("3"))

        assertEquals(listOf(request(0), oldest(0), request(0)), repository.requests)
        assertEquals(listOf("3"), books().books.map { it.id })
    }

    @Test
    fun `after a failed reorder, retry repeats the order and the other one can be chosen`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(Outcome.Failure(CatalogError.Source))
        change(BookOrderUIModel.NEWEST_FIRST)

        assertEquals(listOf(request(0), oldest(0), oldest(0), request(0)), repository.requests)
    }

    @Test
    fun `a theme starts loading and requests page 0 by popularity`() {
        open(theme)

        assertEquals(loading(BookOrderUIModel.MOST_POPULAR), viewModel.state.value)
        assertEquals(listOf(themeRequest(0)), repository.requests)
    }

    @Test
    fun `a theme is requested without filters, on every page`() {
        open(theme)
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(ComicFilterModel(), ComicFilterModel()), repository.filters)
    }

    @Test
    fun `the following pages of a theme are requested by popularity`() {
        open(theme)
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("2"))

        assertEquals(listOf(themeRequest(0), themeRequest(1)), repository.requests)
        assertEquals(listOf("1", "2"), books().books.map { it.id })
    }

    @Test
    fun `a theme requests page 0 in another order and its following pages keep it`() {
        open(theme)
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("1"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.MOST_POPULAR)

        assertEquals(
            listOf(
                themeRequest(0),
                themeRequest(0, BookOrderModel.NEWEST_FIRST),
                themeRequest(1, BookOrderModel.NEWEST_FIRST),
                themeRequest(0, BookOrderModel.OLDEST_FIRST),
                themeRequest(0),
            ),
            repository.requests,
        )
    }

    @Test
    fun `retries of a theme ask for the theme again`() {
        open(theme)
        repository.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)

        assertEquals(
            listOf(themeRequest(0), themeRequest(0), themeRequest(1), themeRequest(1)),
            repository.requests,
        )
    }

    @Test
    fun `a filter requests page 0 and the following pages and orders keep it`() {
        open(theme)
        repository.complete(page("1"))

        apply(european)
        assertIs<BookListUIState.Loading>(viewModel.state.value)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("3"))
        change(BookOrderUIModel.NEWEST_FIRST)

        assertEquals(
            listOf(
                themeRequest(0),
                themeRequest(0),
                themeRequest(1),
                themeRequest(0, BookOrderModel.NEWEST_FIRST),
            ),
            repository.requests,
        )
        assertEquals(
            listOf(ComicFilterModel(), europeanModel, europeanModel, europeanModel),
            repository.filters,
        )
    }

    @Test
    fun `every criterion of the catalog reaches the request`() {
        open(theme)
        repository.complete(page("1", "2"))

        apply(
            BookListFilterUIModel(
                origin = ComicOriginUIModel.EUROPEAN,
                years = YearFilterUIModel.LastTwo,
                audience = ComicAudienceUIModel.TEEN,
            ),
        )

        assertEquals(
            ComicFilterModel(
                origin = ComicOriginModel.EUROPEAN,
                years = YearRangeModel(from = currentYear - 1, to = null),
                audience = ComicAudienceModel.TEEN,
            ),
            repository.filters.last(),
        )
    }

    @Test
    fun `applying the applied filter requests nothing`() {
        open(theme)
        repository.complete(page("1", "2"))

        apply(BookListFilterUIModel())
        apply(BookListFilterUIModel(years = YearFilterUIModel.Custom(from = null, to = null)))

        assertEquals(listOf(themeRequest(0)), repository.requests)
        assertEquals(BookListFilterUIModel(), books().filter)
    }

    @Test
    fun `two empty years are no limit of years`() {
        open(theme)
        repository.complete(page("1", "2"))

        apply(european.copy(years = YearFilterUIModel.Custom(from = null, to = null)))

        assertEquals(europeanModel, repository.filters.last())
        assertEquals(european, viewModel.state.value.filter)
    }

    @Test
    fun `only available hides and shows books without requesting them again`() {
        open(theme)
        repository.complete(mixedPage())

        apply(onlyAvailable)
        assertEquals(listOf("1"), visibleIds())
        remove(FilterCriterion.ONLY_AVAILABLE)

        assertEquals(listOf("1", "2"), visibleIds())
        assertEquals(listOf(themeRequest(0)), repository.requests)
    }

    @Test
    fun `with only available the next page is requested with the same catalog filter`() {
        open(theme)
        repository.complete(page("1"))
        apply(european)
        repository.complete(mixedPage(hasMore = true))
        apply(european.copy(onlyAvailable = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("3"))

        assertEquals(europeanModel, repository.filters.last())
        assertEquals(listOf("1", "3"), visibleIds())
        assertEquals(3, books().reviewedCount)
    }

    @Test
    fun `only available keeps a next page in progress`() {
        open(theme)
        repository.complete(mixedPage(hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        apply(onlyAvailable)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        repository.complete(page("3"))

        assertEquals(listOf("1", "3"), visibleIds())
        assertEquals(listOf(themeRequest(0), themeRequest(1)), repository.requests)
    }

    @Test
    fun `removing only available keeps a next page in progress`() {
        open(theme)
        repository.complete(mixedPage(hasMore = true))
        apply(onlyAvailable)
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        remove(FilterCriterion.ONLY_AVAILABLE)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        repository.complete(page("3"))

        assertEquals(listOf("1", "2", "3"), visibleIds())
        assertEquals(listOf(themeRequest(0), themeRequest(1)), repository.requests)
    }

    @Test
    fun `only available keeps a reload in progress`() {
        open(theme)
        repository.complete(page("1"))
        apply(european.copy(onlyAvailable = true))

        remove(FilterCriterion.ONLY_AVAILABLE)
        repository.complete(mixedPage())

        assertEquals(listOf(themeRequest(0), themeRequest(0)), repository.requests)
        assertEquals(listOf("1", "2"), visibleIds())
        assertEquals(european, books().filter)
    }

    @Test
    fun `a new filter discards the load in progress`() {
        open(theme)
        repository.complete(mixedPage(hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        apply(european)
        apply(BookListFilterUIModel(origin = ComicOriginUIModel.AMERICAN))
        repository.complete(page("8"), request = 1)
        repository.complete(page("9"), request = 2)
        assertIs<BookListUIState.Loading>(viewModel.state.value)
        repository.complete(page("3"))

        assertEquals(listOf("3"), books().books.map { it.id })
    }

    @Test
    fun `removing a criterion of the catalog keeps the others and requests page 0`() {
        open(theme)
        repository.complete(page("1", "2"))
        apply(
            BookListFilterUIModel(
                origin = ComicOriginUIModel.EUROPEAN,
                years = YearFilterUIModel.LastFive,
                audience = ComicAudienceUIModel.ADULT,
            ),
        )
        repository.complete(page("1"))

        remove(FilterCriterion.YEARS)
        remove(FilterCriterion.AUDIENCE)
        remove(FilterCriterion.ORIGIN)

        assertEquals(
            listOf(
                ComicFilterModel(
                    origin = ComicOriginModel.EUROPEAN,
                    audience = ComicAudienceModel.ADULT,
                ),
                europeanModel,
                ComicFilterModel(),
            ),
            repository.filters.takeLast(3),
        )
        assertEquals(BookListFilterUIModel(), viewModel.state.value.filter)
    }

    @Test
    fun `an empty filtered list can be cleared, reordered and filtered again`() {
        open(theme)
        repository.complete(page("1", "2"))
        apply(european)
        repository.complete(page())
        assertIs<BookListUIState.Empty>(viewModel.state.value)

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(page())
        apply(BookListFilterUIModel(origin = ComicOriginUIModel.MANGA))
        repository.complete(page())
        viewModel.onEvent(BookListUIEvent.ClearFilters)
        repository.complete(page("1"))

        assertEquals(5, repository.requests.size)
        assertEquals(ComicFilterModel(), repository.filters.last())
        assertEquals(themeRequest(0, BookOrderModel.NEWEST_FIRST), repository.requests.last())
        assertEquals(listOf("1"), books().books.map { it.id })
    }

    @Test
    fun `only available asks nothing for an empty list and keeps it`() {
        open(theme)
        repository.complete(page("1", "2"))
        apply(european)
        repository.complete(page())

        apply(european.copy(onlyAvailable = true))
        assertIs<BookListUIState.Empty>(viewModel.state.value)
        remove(FilterCriterion.ONLY_AVAILABLE)

        assertIs<BookListUIState.Empty>(viewModel.state.value)
        assertEquals(european, viewModel.state.value.filter)
        assertEquals(listOf(themeRequest(0), themeRequest(0)), repository.requests)
    }

    @Test
    fun `with a filter on, order and filter can change while loading and after a failure`() {
        open(theme)
        repository.complete(page("1", "2"))
        apply(european)

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(BookListUIEvent.Retry)
        assertEquals(europeanModel, repository.filters.last())
        repository.complete(Outcome.Failure(CatalogError.Network))
        remove(FilterCriterion.ORIGIN)

        assertEquals(ComicFilterModel(), repository.filters.last())
        assertEquals(5, repository.requests.size)
    }

    @Test
    fun `without a filter, none can be set where there is no control`() {
        open(theme)

        apply(european)
        repository.complete(Outcome.Failure(CatalogError.Network))
        apply(european)
        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(page())
        apply(european)

        assertEquals(listOf(themeRequest(0), themeRequest(0)), repository.requests)
        assertEquals(BookListFilterUIModel(), viewModel.state.value.filter)
    }

    @Test
    fun `the books of an author never have a filter`() {
        repository.complete(mixedPage())

        apply(european)
        apply(onlyAvailable)
        remove(FilterCriterion.ONLY_AVAILABLE)
        viewModel.onEvent(BookListUIEvent.ClearFilters)

        assertEquals(listOf(request(0)), repository.requests)
        assertEquals(BookListFilterUIModel(), books().filter)
        assertEquals(listOf("1", "2"), visibleIds())
    }

    private val animals =
        BookListSource.Children(ChildrenListModel.Theme(ChildrenThemeModel.ANIMALS))

    private fun childrenRequest(page: Int, order: BookOrderModel = BookOrderModel.MOST_POPULAR) =
        Request(animals, order, page)

    @Test
    fun `a children's list requests page 0 by popularity without filters`() {
        open(animals)

        assertEquals(loading(BookOrderUIModel.MOST_POPULAR), viewModel.state.value)
        assertEquals(listOf(childrenRequest(0)), repository.requests)
        assertEquals(listOf(ChildrenFilterModel()), repository.childrenFilters)
    }

    @Test
    fun `a children's list asks only for children's books, also on later requests`() {
        open(animals)
        repository.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        repository.complete(page("2"))
        change(BookOrderUIModel.OLDEST_FIRST)

        assertEquals(
            listOf(
                childrenRequest(0),
                childrenRequest(0),
                childrenRequest(1),
                childrenRequest(1),
                childrenRequest(0, BookOrderModel.OLDEST_FIRST),
            ),
            repository.requests,
        )
        assertEquals(emptyList(), repository.filters)
    }

    @Test
    fun `age and years reach a children's list, and the following pages and orders keep them`() {
        open(animals)
        repository.complete(page("1", "2"))

        apply(
            BookListFilterUIModel(
                years = YearFilterUIModel.LastTwo,
                age = ChildrenAgeUIModel.UP_TO_5,
            ),
        )
        assertIs<BookListUIState.Loading>(viewModel.state.value)
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("2"))
        change(BookOrderUIModel.NEWEST_FIRST)

        val filter = ChildrenFilterModel(
            age = ChildrenAgeModel.UP_TO_5,
            years = YearRangeModel(from = currentYear - 1, to = null),
        )
        assertEquals(
            listOf(ChildrenFilterModel(), filter, filter, filter),
            repository.childrenFilters,
        )
    }

    @Test
    fun `removing the age requests page 0 without it`() {
        open(animals)
        repository.complete(page("1", "2"))
        apply(BookListFilterUIModel(age = ChildrenAgeUIModel.FROM_6_TO_8))
        repository.complete(page())
        assertIs<BookListUIState.Empty>(viewModel.state.value)

        remove(FilterCriterion.AGE)

        assertEquals(3, repository.requests.size)
        assertEquals(ChildrenFilterModel(), repository.childrenFilters.last())
        assertEquals(BookListFilterUIModel(), viewModel.state.value.filter)
    }

    @Test
    fun `only available asks a children's list for nothing new`() {
        open(animals)
        repository.complete(mixedPage())

        apply(onlyAvailable)

        assertEquals(listOf(childrenRequest(0)), repository.requests)
        assertEquals(listOf("1"), visibleIds())
    }

    @Test
    fun `the children's comics of a theme are asked for as a children's list`() {
        val manga = BookListSource.Children(ChildrenListModel.Comics(ComicThemeModel.MANGA))

        open(manga)
        repository.complete(page("1", "2"))
        apply(BookListFilterUIModel(age = ChildrenAgeUIModel.FROM_9_TO_13))

        val request = Request(manga, BookOrderModel.MOST_POPULAR, page = 0)
        assertEquals(listOf(request, request), repository.requests)
        assertEquals(
            ChildrenFilterModel(age = ChildrenAgeModel.FROM_9_TO_13),
            repository.childrenFilters.last(),
        )
    }
}
