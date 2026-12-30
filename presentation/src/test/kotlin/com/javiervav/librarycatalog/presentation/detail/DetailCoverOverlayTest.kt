package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DetailCoverOverlayTest {
    private fun content(coverIsbn: String?, localCoverId: String?) = DetailLoadUIState.Content(
        BookDetailUIModel(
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
            coverIsbn = coverIsbn,
            localCoverId = localCoverId,
            authorLinks = emptyList(),
            credits = emptyList(),
            themes = emptyList(),
        ),
    )

    @Test
    fun `not shown when not requested`() {
        assertFalse(isCoverOverlayShown(false, content("9788467449051", null)))
    }

    @Test
    fun `not shown when requested over loading, error or not found`() {
        assertFalse(isCoverOverlayShown(true, DetailLoadUIState.Loading))
        assertFalse(isCoverOverlayShown(true, DetailLoadUIState.NotFound))
        assertFalse(isCoverOverlayShown(true, DetailLoadUIState.Error(ErrorUIModel.NoConnection)))
    }

    @Test
    fun `shown when requested over content with an ISBN`() {
        assertTrue(isCoverOverlayShown(true, content("9788467449051", null)))
    }

    @Test
    fun `shown when requested over content with a local cover id`() {
        assertTrue(isCoverOverlayShown(true, content(null, "123")))
    }

    @Test
    fun `not shown when requested over content without any cover key`() {
        assertFalse(isCoverOverlayShown(true, content(null, null)))
    }
}
