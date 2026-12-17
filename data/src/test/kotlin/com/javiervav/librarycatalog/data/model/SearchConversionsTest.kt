package com.javiervav.librarycatalog.data.model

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
}
