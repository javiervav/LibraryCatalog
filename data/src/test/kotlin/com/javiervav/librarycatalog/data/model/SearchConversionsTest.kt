package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.data.datasource.remote.parseSearchResults
import com.javiervav.librarycatalog.domain.model.BookId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchConversionsTest {

    private fun dto(
        rawDate: String? = ", 2020",
        title: String = "El Quijote / Cervantes",
        authors: List<String> = listOf("Cervantes, Miguel de"),
        available: Boolean = true,
    ) = SearchResultDto("42", title, authors, rawDate, available, emptyList(), false)

    @Test
    fun `result maps every field and keeps the raw title`() {
        val model = dto().toModel()

        assertEquals(BookId("42"), model.id)
        assertEquals("El Quijote / Cervantes", model.title)
        assertEquals(listOf("Cervantes, Miguel de"), model.authors)
        assertEquals("2020", model.year)
        assertTrue(model.isAvailable)
    }

    @Test
    fun `year loses ISBD punctuation`() {
        assertEquals("2005", dto(rawDate = ", 2005").toModel().year)
        assertEquals("2005", dto(rawDate = " 2005. ").toModel().year)
        assertEquals("2005", dto(rawDate = "2005").toModel().year)
    }

    @Test
    fun `missing or blank year is null`() {
        assertNull(dto(rawDate = null).toModel().year)
        assertNull(dto(rawDate = " , ").toModel().year)
    }

    @Test
    fun `empty authors and unavailable are kept`() {
        val model = dto(authors = emptyList(), available = false).toModel()

        assertTrue(model.authors.isEmpty())
        assertFalse(model.isAvailable)
    }

    @Test
    fun `page maps books, hasMore and total`() {
        val model = SearchPageDto(listOf(dto(), dto()), hasNextPage = true, totalCount = 397).toModel()

        assertEquals(2, model.books.size)
        assertTrue(model.hasMore)
        assertEquals(397, model.totalCount)
    }

    @Test
    fun `empty page with unknown total`() {
        val model = SearchPageDto(emptyList(), hasNextPage = false, totalCount = null).toModel()

        assertTrue(model.books.isEmpty())
        assertFalse(model.hasMore)
        assertNull(model.totalCount)
    }

    @Test
    fun `ISBNs are normalised to ISBN-13 and invalid or absent give null`() {
        fun cover(vararg isbns: String) =
            SearchResultDto("42", "T", emptyList(), null, true, isbns.toList(), false).toModel().coverIsbn

        assertEquals("9788484311515", cover("84-8431-151-1"))
        assertEquals("9788496874213", cover("9788496874213"))
        assertEquals("9788496874213", cover("978-84-96874-21-3 (v.1)"))
        assertNull(cover("84-8914-219-9"))
        assertNull(cover())
    }

    @Test
    fun `real batman page gives a cover ISBN for rows with ISBN and null for the five without`() {
        val html = checkNotNull(javaClass.classLoader?.getResourceAsStream("search-batman-caballero-maldito.html"))
            .use { it.readBytes().toString(Charsets.UTF_8) }

        val models = parseSearchResults(html).results.map { it.toModel() }.associateBy { it.id.value }

        assertEquals(17, models.size)
        val withoutIsbn = setOf("1567555", "961610", "446580", "1247575", "446591")
        assertEquals(withoutIsbn, models.filterValues { it.coverIsbn == null }.keys)
        assertEquals(12, models.values.count { it.coverIsbn != null })
        assertEquals("9788460927129", models.getValue("446564").coverIsbn)
        assertEquals("9788484314745", models.getValue("446576").coverIsbn)
        assertEquals("9788484313106", models.getValue("446555").coverIsbn)
        assertEquals("9788467449051", models.getValue("785340").coverIsbn)
    }

    @Test
    fun `real keyword page gives cover ISBN-13 for valid slots and null for local ones`() {
        val html = checkNotNull(javaClass.classLoader?.getResourceAsStream("search-keyword-frank-miller.html"))
            .use { it.readBytes().toString(Charsets.UTF_8) }

        val models = parseSearchResults(html).results.map { it.toModel() }

        assertEquals("9788498144925", models[0].coverIsbn)
        assertNull(models[1].coverIsbn)
        assertEquals("9788484311515", models[2].coverIsbn)
        assertEquals("9788496874213", models[5].coverIsbn)
        assertEquals("9788498140651", models.single { it.id == BookId("557016") }.coverIsbn)
    }

    @Test
    fun `real lists give the local cover id of the rows with a local slot and null for the rest`() {
        fun models(name: String) = checkNotNull(javaClass.classLoader?.getResourceAsStream(name))
            .use { parseSearchResults(it.readBytes().toString(Charsets.UTF_8)) }
            .results.map { it.toModel() }

        val batman = models("search-batman-caballero-maldito.html")
        val batmanIds = setOf("1567555", "961610", "446580", "1247575", "446591")
        assertEquals(batmanIds, batman.mapNotNull { it.localCoverId }.toSet())
        assertTrue(batman.all { it.localCoverId == null || it.localCoverId == it.id.value })
        assertEquals(12, batman.count { it.localCoverId == null })
        assertTrue(batman.all { (it.localCoverId == null) != (it.coverIsbn == null) })

        val miller = models("search-keyword-frank-miller.html")
        assertEquals(setOf("610143", "1220971", "1220942"), miller.mapNotNull { it.localCoverId }.toSet())
        assertTrue(miller.all { it.localCoverId == null || it.localCoverId == it.id.value })
        assertEquals(17, miller.count { it.localCoverId == null })
    }
}
