package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.model.aComicNewsBookModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ComicNewsUIMapperTest {

    @Test
    fun `a book keeps its data and shows the title without the responsibility statement`() {
        val model = aComicNewsBookModel(
            id = BookId("7"),
            title = "Sandman / Neil Gaiman",
            author = "Gaiman, Neil",
            coverIsbn = "9788415628071",
            isNew = true,
        )

        assertEquals(
            ComicNewsBookUIModel("7", "Sandman", "Gaiman, Neil", "9788415628071", null, true),
            model.toUIModel(),
        )
    }

    @Test
    fun `a book without author and with a local cover`() {
        val model = aComicNewsBookModel(id = BookId("7"), author = null, localCoverId = "7")

        assertEquals(
            ComicNewsBookUIModel("7", "A title", null, null, "7", false),
            model.toUIModel(),
        )
    }

    @Test
    fun `the header has the total and the new ones`() {
        val status = ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = 83)

        assertEquals(ComicNewsHeaderUIModel(totalCount = 83, newCount = 2), status.toUIModel())
    }

    @Test
    fun `a header without total has no new ones`() {
        val status = ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = null)

        assertEquals(ComicNewsHeaderUIModel(totalCount = null, newCount = 0), status.toUIModel())
    }

    @Test
    fun `each error has its content`() {
        assertEquals(
            ComicNewsContentUIState.Error(ErrorUIModel.NoConnection),
            ComicNewsError.Network.toContentUIState(),
        )
        assertEquals(
            ComicNewsContentUIState.Error(ErrorUIModel.ServiceUnavailable),
            ComicNewsError.Source.toContentUIState(),
        )
        assertEquals(
            ComicNewsContentUIState.ListUnavailable,
            ComicNewsError.ListUnavailable.toContentUIState(),
        )
    }
}
