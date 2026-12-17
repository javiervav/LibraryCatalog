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
    ) = SearchResultDto("42", title, authors, rawDate, available, null)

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
    fun `cover slot is normalised to ISBN-13 and invalid or absent gives null`() {
        fun cover(slot: String?) = SearchResultDto("42", "T", emptyList(), null, true, slot).toModel().coverIsbn

        assertEquals("9788484311515", cover("8484311511"))
        assertEquals("9788496874213", cover("9788496874213"))
        assertNull(cover("8489142199"))
        assertNull(cover(null))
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
}
