package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeFavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.FavoriteEntity
import com.javiervav.librarycatalog.data.datasource.local.FavoriteWithShelfMarks
import com.javiervav.librarycatalog.data.datasource.local.ShelfMarkEntity
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.datasource.remote.ThemeSearchRequest
import com.javiervav.librarycatalog.data.datasource.remote.themeSearchUrl
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.SearchResultDto
import com.javiervav.librarycatalog.data.model.genreName
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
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
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import com.javiervav.librarycatalog.domain.model.hasChildrenList
import com.javiervav.librarycatalog.domain.model.includesUpTo5
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class DefaultCatalogRepositoryTest {

    /** An operation the test gives no behaviour to fails. */
    private class FakeRemote(
        private val detailBehavior: () -> BookDetailDto = { error("Detail not expected") },
        private val searchBehavior: () -> SearchPageDto = { error("Search not expected") },
    ) : CatalogRemoteDataSource {
        val calls = mutableListOf<Pair<String, Int>>()
        val detailCalls = mutableListOf<String>()

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            calls += query to offset
            return searchBehavior()
        }

        val authorCalls = mutableListOf<Triple<String, String, Int>>()

        override suspend fun searchByAuthor(
            authorityId: String,
            sortBy: String,
            offset: Int,
        ): SearchPageDto {
            authorCalls += Triple(authorityId, sortBy, offset)
            return searchBehavior()
        }

        val themeRequests = mutableListOf<ThemeSearchRequest>()

        override suspend fun searchByTheme(request: ThemeSearchRequest): SearchPageDto {
            themeRequests += request
            return searchBehavior()
        }

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detailBehavior()
        }
    }

    private val page = SearchPageDto(
        results = listOf(
            SearchResultDto("7", "Title", listOf("Author"), ", 1999", true, emptyList(), false),
        ),
        hasNextPage = true,
        totalCount = 1,
    )

    private val clock = Clock.fixed(Instant.parse("2027-01-01T12:00:00Z"), ZoneOffset.UTC)

    private fun themeRequest(genre: String, sortBy: String, offset: Int) = ThemeSearchRequest(
        genres = listOf(genre),
        audiences = emptyList(),
        years = null,
        sortBy = sortBy,
        offset = offset,
        excludesComicRoom = false,
        loanableBooksOnly = false,
    )

    /** What the "Cómic histórico" list filtered by [filter] asks the remote source for. */
    private suspend fun requestFor(filter: ComicFilterModel): ThemeSearchRequest {
        val remote = FakeRemote { page }
        DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)
            .getComicsByTheme(ComicThemeModel.HISTORICAL, filter, BookOrderModel.MOST_POPULAR, 0)
        return remote.themeRequests.single()
    }

    private fun repository(
        remote: FakeRemote,
        local: FakeFavoritesLocalDataSource = FakeFavoritesLocalDataSource(),
    ) = DefaultCatalogRepository(remote, local, clock)

    @Test
    fun `success converts the page to the domain model`() = runTest {
        val repository = repository(FakeRemote { page })

        val outcome = repository.searchBooks("quijote", 0)

        val value = (outcome as Outcome.Success).value
        assertEquals("7", value.books.single().id.value)
        assertEquals("1999", value.books.single().year)
        assertEquals(true, value.hasMore)
        assertEquals(1, value.totalCount)
    }

    @Test
    fun `offset is page times 20`() = runTest {
        val remote = FakeRemote { page }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)

        repository.searchBooks("a", 0)
        repository.searchBooks("a", 3)

        assertEquals(listOf("a" to 0, "a" to 60), remote.calls)
    }

    @Test
    fun `IOException is Network`() = runTest {
        val repository = repository(FakeRemote { throw IOException("down") })

        assertEquals(Outcome.Failure(CatalogError.Network), repository.searchBooks("a", 0))
    }

    @Test
    fun `SourceException is Source`() = runTest {
        val repository = repository(FakeRemote { throw SourceException("bad") })

        assertEquals(Outcome.Failure(CatalogError.Source), repository.searchBooks("a", 0))
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        val repository = repository(FakeRemote { throw CancellationException("cancelled") })

        assertFailsWith<CancellationException> { repository.searchBooks("a", 0) }
    }

    private fun authorPage(vararg ids: String, totalCount: Int?) = SearchPageDto(
        results = ids.map {
            SearchResultDto(it, "Title", emptyList(), null, true, emptyList(), false)
        },
        hasNextPage = false,
        totalCount = totalCount,
    )

    private suspend fun booksByAuthor(dto: SearchPageDto, page: Int = 0) =
        repository(FakeRemote { dto })
            .getBooksByAuthor(AuthorId("109788"), BookOrderModel.NEWEST_FIRST, page)

    @Test
    fun `books by author return every book and the announced total as is`() = runTest {
        for (announced in listOf(16, null)) {
            val outcome = booksByAuthor(authorPage("6", "7", "8", totalCount = announced))

            val value = (outcome as Outcome.Success).value
            assertEquals(listOf("6", "7", "8"), value.books.map { it.id.value })
            assertEquals(announced, value.totalCount)
        }
    }

    @Test
    fun `books by author forwards the author and offset`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)

        repository.getBooksByAuthor(AuthorId("109788"), BookOrderModel.NEWEST_FIRST, 1)
        repository.getBooksByAuthor(AuthorId("109788"), BookOrderModel.OLDEST_FIRST, 1)

        assertEquals(
            listOf(Triple("109788", "pubdate_dsc", 20), Triple("109788", "pubdate_asc", 20)),
            remote.authorCalls,
        )
    }

    @Test
    fun `books by author failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val repository = repository(FakeRemote { throw failure })

            assertEquals(
                Outcome.Failure(expected),
                repository.getBooksByAuthor(AuthorId("1"), BookOrderModel.NEWEST_FIRST, 0),
            )
        }
    }

    @Test
    fun `comics by theme forwards the genre name, the order and the offset`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)
        val none = ComicFilterModel()

        repository.getComicsByTheme(ComicThemeModel.HORROR, none, BookOrderModel.MOST_POPULAR, 0)
        repository.getComicsByTheme(ComicThemeModel.SUPERHERO, none, BookOrderModel.NEWEST_FIRST, 1)
        repository.getComicsByTheme(ComicThemeModel.SUPERHERO, none, BookOrderModel.OLDEST_FIRST, 2)

        assertEquals(
            listOf(
                themeRequest("Cómic de terror", "popularity_dsc", 0),
                themeRequest("Cómic de superhéroes", "pubdate_dsc", 20),
                themeRequest("Cómic de superhéroes", "pubdate_asc", 40),
            ),
            remote.themeRequests,
        )
    }

    @Test
    fun `an origin adds its genre after the one of the theme`() = runTest {
        val genres = mapOf(
            ComicOriginModel.EUROPEAN to "Cómic europeo",
            ComicOriginModel.AMERICAN to "Cómic americano",
            ComicOriginModel.MANGA to "Cómic manga",
        )
        assertEquals(ComicOriginModel.entries.toSet(), genres.keys)

        for ((origin, genre) in genres) {
            val request = requestFor(ComicFilterModel(origin = origin))

            assertEquals(listOf("Cómic histórico", genre), request.genres)
            assertEquals(emptyList(), request.audiences)
            assertEquals(null, request.years)
        }
    }

    @Test
    fun `each audience asks for its catalog values`() = runTest {
        val values = mapOf(
            ComicAudienceModel.ADULT to listOf('e', 'a'),
            ComicAudienceModel.TEEN to listOf('d'),
            ComicAudienceModel.CHILDREN to listOf('b', 'c'),
        )
        assertEquals(ComicAudienceModel.entries.toSet(), values.keys)

        for ((audience, expected) in values) {
            val request = requestFor(ComicFilterModel(audience = audience))

            assertEquals(expected, request.audiences, "$audience")
            assertEquals(listOf("Cómic histórico"), request.genres)
        }
    }

    @Test
    fun `only the children audience leaves out the comics room`() = runTest {
        for (audience in listOf(null) + ComicAudienceModel.entries) {
            val request = requestFor(ComicFilterModel(audience = audience))

            assertEquals(
                audience == ComicAudienceModel.CHILDREN,
                request.excludesComicRoom,
                "$audience",
            )
        }
    }

    @Test
    fun `comics for children are not limited by item type or record type`() = runTest {
        val request = requestFor(ComicFilterModel(audience = ComicAudienceModel.CHILDREN))

        val query = themeSearchUrl(request).query.orEmpty()

        assertFalse("itype.raw" in query)
        assertFalse("rtype" in query)
    }

    @Test
    fun `an open end of the years is closed with the year of the clock`() = runTest {
        val filter = ComicFilterModel(years = YearRangeModel(from = 2022, to = null))

        assertEquals(2022..2027, requestFor(filter).years)
    }

    @Test
    fun `comics by theme pass the theme, the filter, the order and the page`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)
        val filter = ComicFilterModel(
            origin = ComicOriginModel.EUROPEAN,
            years = YearRangeModel(from = 2015, to = 2020),
            audience = ComicAudienceModel.CHILDREN,
        )

        repository.getComicsByTheme(
            ComicThemeModel.HISTORICAL,
            filter,
            BookOrderModel.OLDEST_FIRST,
            3,
        )

        assertEquals(
            listOf(
                ThemeSearchRequest(
                    genres = listOf("Cómic histórico", "Cómic europeo"),
                    audiences = listOf('b', 'c'),
                    years = 2015..2020,
                    sortBy = "pubdate_asc",
                    offset = 60,
                    excludesComicRoom = true,
                    loanableBooksOnly = false,
                ),
            ),
            remote.themeRequests,
        )
    }

    @Test
    fun `comics by theme keep the received order and the announced total`() = runTest {
        for (announced in listOf(160, null)) {
            val repository = DefaultCatalogRepository(
                FakeRemote { authorPage("8", "6", "7", totalCount = announced) },
                FakeFavoritesLocalDataSource(),
                clock,
            )

            val outcome = repository.getComicsByTheme(
                ComicThemeModel.MANGA,
                ComicFilterModel(),
                BookOrderModel.MOST_POPULAR,
                0,
            )

            val value = (outcome as Outcome.Success).value
            assertEquals(listOf("8", "6", "7"), value.books.map { it.id.value })
            assertEquals(announced, value.totalCount)
        }
    }

    @Test
    fun `comics by theme failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val remote = FakeRemote { throw failure }
            val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource(), clock)

            val outcome = repository.getComicsByTheme(
                ComicThemeModel.EROTIC,
                ComicFilterModel(),
                BookOrderModel.MOST_POPULAR,
                0,
            )

            assertEquals(Outcome.Failure(expected), outcome)
        }
    }

    /** What the list [list] filtered by [filter] asks the remote source for. */
    private suspend fun childrenRequestFor(
        list: ChildrenListModel,
        filter: ChildrenFilterModel = ChildrenFilterModel(),
        order: BookOrderModel = BookOrderModel.MOST_POPULAR,
        page: Int = 0,
    ): ThemeSearchRequest {
        val remote = FakeRemote { this.page }
        repository(remote).getChildrenBooks(list, filter, order, page)
        return remote.themeRequests.single()
    }

    private val adventure = ChildrenListModel.Theme(ChildrenThemeModel.ADVENTURE)

    private val childrenComics = ComicThemeModel.entries
        .filter { it.hasChildrenList }
        .map { ChildrenListModel.Comics(it) }

    /** Raw start of every children's url, up to the genre name. */
    private val childrenUrlStart = "idx=kw&q=*" +
        "&op=not&idx=callnum&q=CE&op=not&idx=callnum&q=CA" +
        "&op=not&idx=callnum&q=CM&op=not&idx=callnum&q=CU" +
        "&limit=branch%3ABC&limit=index-term-genre.raw%3A"

    private val childrenTypes = "&limit=itype.raw%3ALP&limit=rtype%3Aa"

    private val childrenUrlEnd = "&sort_by=popularity_dsc&offset=0"

    @Test
    fun `a children's list sends the url tried on the web`() = runTest {
        val filter = ChildrenFilterModel(years = YearRangeModel(from = 2022, to = null))

        val url = themeSearchUrl(childrenRequestFor(adventure, filter))

        assertEquals(
            childrenUrlStart + "Aventuras" + childrenTypes +
                "&limit=mc-ta.raw%3Aa&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" +
                "&limit-yr=2022-2027" + childrenUrlEnd,
            url.encodedQuery,
        )
    }

    @Test
    fun `a children's list of one age sends it without the mc form`() = runTest {
        val filter = ChildrenFilterModel(age = ChildrenAgeModel.UP_TO_5)

        val url = themeSearchUrl(childrenRequestFor(adventure, filter))

        assertEquals(
            childrenUrlStart + "Aventuras" + childrenTypes + "&limit=ta.raw%3Aa" + childrenUrlEnd,
            url.encodedQuery,
        )
    }

    @Test
    fun `a list of children's comics sends the two ages from 6 to 13`() = runTest {
        val list = ChildrenListModel.Comics(ComicThemeModel.MANGA)

        val url = themeSearchUrl(childrenRequestFor(list))

        assertEquals(
            childrenUrlStart + "C%25F3mic%2520manga" + childrenTypes +
                "&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" + childrenUrlEnd,
            url.encodedQuery,
        )
    }

    @Test
    fun `every children's list and age asks only for loanable books for children`() = runTest {
        val lists = ChildrenThemeModel.entries.map { ChildrenListModel.Theme(it) } + childrenComics
        val ageValues = mapOf(
            ChildrenAgeModel.UP_TO_5 to "a",
            ChildrenAgeModel.FROM_6_TO_8 to "b",
            ChildrenAgeModel.FROM_9_TO_13 to "c",
        )

        for (list in lists) {
            val startsAt6 = list is ChildrenListModel.Comics ||
                list == ChildrenListModel.Theme(ChildrenThemeModel.COMIC)
            val admittedAges = ChildrenAgeModel.entries
                .filter { !startsAt6 || it != ChildrenAgeModel.UP_TO_5 }
            // Null: no age chosen.
            for (age in admittedAges + null) {
                val url = themeSearchUrl(childrenRequestFor(list, ChildrenFilterModel(age = age)))

                val case = "$list, $age"
                val query = url.encodedQuery.orEmpty()
                assertTrue(query.startsWith(childrenUrlStart), "$case: $query")
                val limits = url.queryParameterValues("limit").filterNotNull()
                assertTrue("itype.raw:LP" in limits, case)
                assertTrue("rtype:a" in limits, case)
                val audiences = limits
                    .filter { it.startsWith("ta.raw:") || it.startsWith("mc-ta.raw:") }
                // Never "d" (14 to 17) nor "e" (adults). One value goes without the mc form.
                val expected = when {
                    age != null -> listOf("ta.raw:${ageValues.getValue(age)}")
                    startsAt6 -> listOf("mc-ta.raw:b", "mc-ta.raw:c")
                    else -> listOf("mc-ta.raw:a", "mc-ta.raw:b", "mc-ta.raw:c")
                }
                assertEquals(expected, audiences, case)
            }
        }
    }

    @Test
    fun `every theme but comics asks for 0 to 13 by default`() = runTest {
        for (theme in ChildrenThemeModel.entries - ChildrenThemeModel.COMIC) {
            val request = childrenRequestFor(ChildrenListModel.Theme(theme))

            assertEquals(listOf(theme.genreName()), request.genres, "$theme")
            assertEquals(listOf('a', 'b', 'c'), request.audiences, "$theme")
            assertEquals(null, request.years)
            assertTrue(request.excludesComicRoom)
            assertTrue(request.loanableBooksOnly)
        }
    }

    @Test
    fun `the comic list and the comics of a theme ask only for 6 to 13`() = runTest {
        val lists = mapOf(
            ChildrenListModel.Theme(ChildrenThemeModel.COMIC) to "Cómic",
            ChildrenListModel.Comics(ComicThemeModel.SUPERHERO) to "Cómic de superhéroes",
        )

        for ((list, genre) in lists) {
            val request = childrenRequestFor(list)

            assertEquals(listOf(genre), request.genres)
            assertEquals(listOf('b', 'c'), request.audiences, "$list")
            assertTrue(request.excludesComicRoom)
            assertTrue(request.loanableBooksOnly)
        }
    }

    @Test
    fun `each age asks for its one catalog value`() = runTest {
        val values = mapOf(
            ChildrenAgeModel.UP_TO_5 to 'a',
            ChildrenAgeModel.FROM_6_TO_8 to 'b',
            ChildrenAgeModel.FROM_9_TO_13 to 'c',
        )
        assertEquals(ChildrenAgeModel.entries.toSet(), values.keys)

        for ((age, value) in values) {
            val request = childrenRequestFor(adventure, ChildrenFilterModel(age = age))

            assertEquals(listOf(value), request.audiences, "$age")
        }
    }

    @Test
    fun `up to 5 is not admitted in the lists that start at 6`() = runTest {
        val lists = listOf(ChildrenListModel.Theme(ChildrenThemeModel.COMIC)) + childrenComics
        val filter = ChildrenFilterModel(age = ChildrenAgeModel.UP_TO_5)
        val remote = FakeRemote { page }
        val repository = repository(remote)

        for (list in lists) {
            assertFailsWith<IllegalArgumentException>("$list") {
                repository.getChildrenBooks(list, filter, BookOrderModel.MOST_POPULAR, 0)
            }
        }
        assertTrue(remote.themeRequests.isEmpty())
    }

    @Test
    fun `a children's list passes the order and the page`() = runTest {
        val request = childrenRequestFor(adventure, order = BookOrderModel.NEWEST_FIRST, page = 2)

        assertEquals("pubdate_dsc", request.sortBy)
        assertEquals(40, request.offset)
    }

    @Test
    fun `a children's list with a single book gives a one element page`() = runTest {
        val single = SearchPageDto(page.results, hasNextPage = false, totalCount = 1)

        val outcome = repository(FakeRemote { single })
            .getChildrenBooks(adventure, ChildrenFilterModel(), BookOrderModel.MOST_POPULAR, 0)

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("7"), value.books.map { it.id.value })
        assertFalse(value.hasMore)
        assertEquals(1, value.totalCount)
    }

    @Test
    fun `children's list failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val outcome = repository(FakeRemote { throw failure })
                .getChildrenBooks(adventure, ChildrenFilterModel(), BookOrderModel.MOST_POPULAR, 0)

            assertEquals(Outcome.Failure(expected), outcome)
        }
    }

    private fun storedFavorite(id: String, coverIsbn: String? = null) = FavoriteWithShelfMarks(
        favorite = FavoriteEntity(
            biblionumber = id,
            title = "T",
            year = null,
            addedOrder = 0,
            coverIsbn = coverIsbn,
            localCoverId = null,
        ),
        authors = emptyList(),
        shelfMarks = listOf(ShelfMarkEntity(id, 0, "OLD", "Sala")),
    )

    private fun availableItem(library: String, callNumber: String) =
        ItemDto(library, "Sala", callNumber, "InStock", "available", "Dispoñible", null)

    private fun detailDto(
        isbns: List<String> = listOf("1"),
        slot: Boolean = false,
        subjects: List<String> = emptyList(),
    ) = BookDetailDto(
        biblionumber = "9",
        title = "Title",
        authors = listOf("Author"),
        rawDate = ", 2020",
        publisher = "Publisher",
        isbns = isbns,
        summary = null,
        items = listOf(
            availableItem("Town – Miguel González Garcés", "N A"),
            availableItem("Other library", "N B"),
        ),
        hasLocalCoverSlot = slot,
        linkedAuthors = emptyList(),
        subjects = subjects,
    )

    @Test
    fun `detail success converts and asks for the biblionumber`() = runTest {
        val remote = FakeRemote(detailBehavior = { detailDto() })

        val outcome = repository(remote).getBookDetail(BookId("9"))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(BookId("9"), value.id)
        assertEquals("2020", value.year)
        assertEquals(1, value.copies.size)
        assertEquals(CopyStatusModel.Available, value.copies.single().status)
    }

    @Test
    fun `detail gives the themes of its subjects with a single request`() = runTest {
        val remote = FakeRemote(
            detailBehavior = {
                detailDto(subjects = listOf("Cómic de terror", "Novela histórica"))
            },
        )

        val outcome = repository(remote).getBookDetail(BookId("9"))

        assertEquals(setOf(ComicThemeModel.HORROR), (outcome as Outcome.Success).value.themes)
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(emptyList(), remote.themeRequests)
    }

    @Test
    fun `detail says whether the book is for children with a single request`() = runTest {
        val childrenRoom = availableItem("Town – Miguel González Garcés", "I A")
            .copy(shelvingLocation = "Infantil e Xuvenil")
        val remote = FakeRemote(
            detailBehavior = {
                detailDto(subjects = listOf("Humor", "Contos")).copy(items = listOf(childrenRoom))
            },
        )

        val outcome = repository(remote).getBookDetail(BookId("9"))

        val value = (outcome as Outcome.Success).value
        assertTrue(value.isForChildren)
        assertEquals(setOf(ChildrenThemeModel.HUMOR), value.childrenThemes)
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(emptyList(), remote.themeRequests)
        assertEquals(emptyList(), remote.calls)
    }

    @Test
    fun `detail IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw IOException("down") }),
            FakeFavoritesLocalDataSource(),
            clock,
        )

        assertEquals(Outcome.Failure(CatalogError.Network), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw SourceException("bad") }),
            FakeFavoritesLocalDataSource(),
            clock,
        )

        assertEquals(Outcome.Failure(CatalogError.Source), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail NotFoundException is NotFound`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw NotFoundException("gone") }),
            FakeFavoritesLocalDataSource(),
            clock,
        )

        assertEquals(Outcome.Failure(CatalogError.NotFound), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw CancellationException("cancelled") }),
            FakeFavoritesLocalDataSource(),
            clock,
        )

        assertFailsWith<CancellationException> { repository.getBookDetail(BookId("9")) }
    }

    @Test
    fun `detail success refreshes the shelf marks of a favorite without creating one`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        val remote = FakeRemote(detailBehavior = { detailDto() })
        val repository = DefaultCatalogRepository(remote, local, clock)

        repository.getBookDetail(BookId("9"))

        assertEquals(1, remote.detailCalls.size)
        assertEquals(listOf("9"), local.refreshCalls.map { it.biblionumber })
        assertEquals(listOf("N A"), local.refreshCalls.single().shelfMarks.map { it.callNumber })
        assertEquals(0, local.stored.size)
    }

    @Test
    fun `detail of a favorite without key writes shelf marks and key together`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }),
            local,
            clock,
        )

        repository.getBookDetail(BookId("9"))

        val favorite = local.stored.single()
        assertEquals("9788484311515", favorite.favorite.coverIsbn)
        assertEquals(null, favorite.favorite.localCoverId)
        assertEquals(listOf("N A"), favorite.shelfMarks.map { it.callNumber })
    }

    @Test
    fun `detail of a favorite with local slot stores the local cover id`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList(), slot = true) }),
            local,
            clock,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(null, local.stored.single().favorite.coverIsbn)
        assertEquals("9", local.stored.single().favorite.localCoverId)
    }

    @Test
    fun `detail of a favorite can set the stored key back to null`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9", coverIsbn = "9788484311515"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList()) }),
            local,
            clock,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(null, local.stored.single().favorite.coverIsbn)
        assertEquals(null, local.stored.single().favorite.localCoverId)
    }

    @Test
    fun `detail of a non favorite writes nothing`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("5"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }),
            local,
            clock,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(listOf(storedFavorite("5")), local.stored)
    }

    @Test
    fun `detail failure leaves the stored favorite untouched`() = runTest {
        val failures = listOf(
            IOException("down"),
            SourceException("bad"),
            NotFoundException("gone"),
        )
        for (failure in failures) {
            val local = FakeFavoritesLocalDataSource()
            local.insert(storedFavorite("9", coverIsbn = "9788484311515"))
            val repository = DefaultCatalogRepository(
                FakeRemote(detailBehavior = { throw failure }),
                local,
                clock,
            )

            repository.getBookDetail(BookId("9"))

            assertEquals(emptyList(), local.refreshCalls, "$failure")
            assertEquals(
                listOf(storedFavorite("9", coverIsbn = "9788484311515")),
                local.stored,
                "$failure",
            )
        }
    }

    @Test
    fun `search does not touch the local source`() = runTest {
        val local = FakeFavoritesLocalDataSource()

        DefaultCatalogRepository(FakeRemote { page }, local, clock).searchBooks("a", 0)

        assertEquals(emptyList(), local.refreshCalls)
    }
}
