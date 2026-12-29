package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.presentation.common.toUIModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchUIMapperTest {
    @Test
    fun `maps id to its value and keeps title, year and availability`() {
        val ui = aBookSummaryModel(
            id = BookId("42"),
            title = "Raw title / Someone",
            year = "1999",
            isAvailable = false,
        ).toUIModel()

        assertEquals("42", ui.id)
        assertEquals("Raw title / Someone", ui.title)
        assertEquals("1999", ui.year)
        assertFalse(ui.isAvailable)
    }

    @Test
    fun `no authors gives null first author and no more authors`() {
        val ui = aBookSummaryModel(authors = emptyList()).toUIModel()

        assertNull(ui.firstAuthor)
        assertFalse(ui.hasMoreAuthors)
    }

    @Test
    fun `one author gives first author and no more authors`() {
        val ui = aBookSummaryModel(authors = listOf("A")).toUIModel()

        assertEquals("A", ui.firstAuthor)
        assertFalse(ui.hasMoreAuthors)
    }

    @Test
    fun `several authors give the first one and more authors`() {
        val ui = aBookSummaryModel(authors = listOf("A", "B", "C")).toUIModel()

        assertEquals("A", ui.firstAuthor)
        assertTrue(ui.hasMoreAuthors)
    }

    @Test
    fun `coverIsbn is copied from the model`() {
        assertEquals("9788498387087", aBookSummaryModel(coverIsbn = "9788498387087").toUIModel().coverIsbn)
    }

    @Test
    fun `localCoverId is copied from the model`() {
        assertEquals("1567555", aBookSummaryModel(localCoverId = "1567555").toUIModel().localCoverId)
    }

    @Test
    fun `localCoverId is null by default`() {
        assertNull(aBookSummaryModel().toUIModel().localCoverId)
    }

    @Test
    fun `null coverIsbn stays null`() {
        assertNull(aBookSummaryModel(coverIsbn = null).toUIModel().coverIsbn)
    }

    @Test
    fun `null year stays null`() {
        assertNull(aBookSummaryModel(year = null).toUIModel().year)
    }
}
