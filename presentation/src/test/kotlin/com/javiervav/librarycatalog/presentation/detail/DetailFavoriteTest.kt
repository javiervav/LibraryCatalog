package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DetailFavoriteTest {
    private val book = BookDetailUIModel(
        title = "T",
        authors = emptyList(),
        year = null,
        publisher = null,
        isbns = emptyList(),
        summary = null,
        copies = emptyList(),
        availableCopies = 0,
        showCopiesSummary = false,
        showDataSection = false,
        coverIsbn = null,
        localCoverId = null,
    )
    private val content = DetailLoadUIState.Content(book)

    @Test
    fun `heart is shown with content and a known flag`() {
        assertTrue(DetailUIState(content, isFavorite = false).showHeart())
        assertTrue(DetailUIState(content, isFavorite = true).showHeart())
    }

    @Test
    fun `heart is hidden while the flag is unknown`() {
        assertFalse(DetailUIState(content, isFavorite = null).showHeart())
    }

    @Test
    fun `heart is hidden in loading, not found and error`() {
        listOf(
            DetailLoadUIState.Loading,
            DetailLoadUIState.NotFound,
            DetailLoadUIState.Error(ErrorUIModel.NoConnection),
        ).forEach { load ->
            assertFalse(DetailUIState(load, isFavorite = true).showHeart())
        }
    }

    @Test
    fun `remove button only in not found with a favorite`() {
        assertTrue(DetailUIState(DetailLoadUIState.NotFound, isFavorite = true).showRemoveButton())
        assertFalse(DetailUIState(DetailLoadUIState.NotFound, isFavorite = false).showRemoveButton())
        assertFalse(DetailUIState(DetailLoadUIState.NotFound, isFavorite = null).showRemoveButton())
        assertFalse(DetailUIState(content, isFavorite = true).showRemoveButton())
    }

    @Test
    fun `heart sends add or remove, never a toggle`() {
        assertEquals(DetailUIEvent.AddFavorite, heartEvent(isFavorite = false))
        assertEquals(DetailUIEvent.RemoveFavorite, heartEvent(isFavorite = true))
    }

    @Test
    fun `announcement only when a known flag changes`() {
        assertNull(favoriteAnnouncement(null, false))
        assertNull(favoriteAnnouncement(null, true))
        assertNull(favoriteAnnouncement(true, true))
        assertNull(favoriteAnnouncement(true, null))
        assertEquals(FavoriteAnnouncement.Added, favoriteAnnouncement(false, true))
        assertEquals(FavoriteAnnouncement.Removed, favoriteAnnouncement(true, false))
    }
}
