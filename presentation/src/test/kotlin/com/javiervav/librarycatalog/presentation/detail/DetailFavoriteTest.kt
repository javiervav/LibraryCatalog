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
        shortTitle = "T",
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
        authorLinks = emptyList(),
        credits = emptyList(),
        themes = emptyList(),
    )
    private val content = DetailLoadUIState.Content(book)

    private val networkError = DetailLoadUIState.Error(ErrorUIModel.NoConnection)
    private val serviceError = DetailLoadUIState.Error(ErrorUIModel.ServiceUnavailable)
    private val flags = listOf(true, false, null)

    /** Expected result for isFavorite true, false and null. */
    private fun assertByFlag(
        load: DetailLoadUIState,
        expected: List<Boolean>,
        decision: (DetailUIState) -> Boolean,
    ) {
        assertEquals(expected, flags.map { decision(DetailUIState(load, it)) }, "$load")
    }

    @Test
    fun `heart with content needs a known flag, on error a favorite, never otherwise`() {
        val show = DetailUIState::showHeart

        assertByFlag(content, listOf(true, true, false), show)
        assertByFlag(networkError, listOf(true, false, false), show)
        assertByFlag(serviceError, listOf(true, false, false), show)
        assertByFlag(DetailLoadUIState.NotFound, listOf(false, false, false), show)
        assertByFlag(DetailLoadUIState.Loading, listOf(false, false, false), show)
    }

    @Test
    fun `a favorite can be removed in any load state except loading`() {
        val canRemove = DetailUIState::canRemoveFavorite

        assertByFlag(content, listOf(true, false, false), canRemove)
        assertByFlag(networkError, listOf(true, false, false), canRemove)
        assertByFlag(serviceError, listOf(true, false, false), canRemove)
        assertByFlag(DetailLoadUIState.NotFound, listOf(true, false, false), canRemove)
        assertByFlag(DetailLoadUIState.Loading, listOf(false, false, false), canRemove)
    }

    @Test
    fun `announced flag is followed with content and on error only`() {
        listOf(content, networkError, serviceError).forEach { load ->
            flags.forEach { assertEquals(it, DetailUIState(load, it).announcedFavorite()) }
        }
        listOf(DetailLoadUIState.NotFound, DetailLoadUIState.Loading).forEach { load ->
            flags.forEach { assertNull(DetailUIState(load, it).announcedFavorite()) }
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
