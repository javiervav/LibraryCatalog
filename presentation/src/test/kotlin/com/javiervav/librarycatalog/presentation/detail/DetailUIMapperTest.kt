package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.AuthorModel
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.presentation.common.ChildrenThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.navigation.themeListKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DetailUIMapperTest {
    private fun copy(status: CopyStatusModel) = BookCopyModel(status, "call", "room")

    @Test
    fun `availableCopies counts only Available copies`() {
        val ui = aBookDetailModel(
            copies = listOf(
                copy(CopyStatusModel.Available),
                copy(CopyStatusModel.CheckedOut("2026-01-01")),
                copy(CopyStatusModel.Available),
                copy(CopyStatusModel.Unavailable("Lost")),
            ),
        ).toUIModel()

        assertEquals(2, ui.availableCopies)
    }

    @Test
    fun `showCopiesSummary is false with 0 or 1 copies`() {
        assertFalse(aBookDetailModel(copies = emptyList()).toUIModel().showCopiesSummary)
        assertFalse(
            aBookDetailModel(copies = listOf(copy(CopyStatusModel.Available)))
                .toUIModel().showCopiesSummary,
        )
    }

    @Test
    fun `showCopiesSummary is true with 2 copies even with none available`() {
        val ui = aBookDetailModel(
            copies = listOf(
                copy(CopyStatusModel.CheckedOut(null)),
                copy(CopyStatusModel.Unavailable("x")),
            ),
        ).toUIModel()

        assertTrue(ui.showCopiesSummary)
        assertEquals(0, ui.availableCopies)
    }

    @Test
    fun `showDataSection is true with publisher only`() {
        val ui = aBookDetailModel(publisher = "P", isbns = emptyList()).toUIModel()
        assertTrue(ui.showDataSection)
    }

    @Test
    fun `showDataSection is true with ISBNs only`() {
        val ui = aBookDetailModel(publisher = null, isbns = listOf("1")).toUIModel()
        assertTrue(ui.showDataSection)
    }

    @Test
    fun `showDataSection is false without credits, publisher and ISBNs`() {
        val ui = aBookDetailModel(title = "T", publisher = null, isbns = emptyList()).toUIModel()
        assertFalse(ui.showDataSection)
    }

    @Test
    fun `title stays complete and shortTitle is cut`() {
        val ui = aBookDetailModel(title = "Azúcar negro / guion, Séverine Vidal").toUIModel()

        assertEquals("Azúcar negro / guion, Séverine Vidal", ui.title)
        assertEquals("Azúcar negro", ui.shortTitle)
    }

    @Test
    fun `credits come from the statement of responsibility`() {
        val ui = aBookDetailModel(title = "T / guion, Séverine Vidal").toUIModel()
        assertEquals(listOf("Guion: Séverine Vidal"), ui.credits)
    }

    @Test
    fun `credits are empty without a statement of responsibility`() {
        assertTrue(aBookDetailModel(title = "T").toUIModel().credits.isEmpty())
    }

    @Test
    fun `showDataSection is true with credits only`() {
        val ui = aBookDetailModel(title = "T / Autor", publisher = null, isbns = emptyList()).toUIModel()
        assertTrue(ui.showDataSection)
    }

    @Test
    fun `Available maps to Available`() {
        assertEquals(CopyStatusUIModel.Available, CopyStatusModel.Available.toUIModel())
    }

    @Test
    fun `CheckedOut keeps the due date, or null`() {
        assertEquals(
            CopyStatusUIModel.CheckedOut("12/12/2026"),
            CopyStatusModel.CheckedOut("12/12/2026").toUIModel(),
        )
        assertEquals(
            CopyStatusUIModel.CheckedOut(null),
            CopyStatusModel.CheckedOut(null).toUIModel(),
        )
    }

    @Test
    fun `Unavailable maps to Other keeping the label`() {
        assertEquals(
            CopyStatusUIModel.Other("En tránsito"),
            CopyStatusModel.Unavailable("En tránsito").toUIModel(),
        )
    }

    @Test
    fun `fallback Unavailable No disponible maps to Other No disponible unchanged`() {
        assertEquals(
            CopyStatusUIModel.Other("No disponible"),
            CopyStatusModel.Unavailable("No disponible").toUIModel(),
        )
    }

    @Test
    fun `copy keeps call number and location, including nulls`() {
        val ui = BookCopyModel(CopyStatusModel.Available, null, null).toUIModel()

        assertNull(ui.callNumber)
        assertNull(ui.location)
        assertEquals("N AUT", BookCopyModel(CopyStatusModel.Available, "N AUT", "Sala").toUIModel().callNumber)
    }

    @Test
    fun `other fields are kept and copies keep their order`() {
        val book = aBookDetailModel(
            title = "T",
            authors = listOf("A", "B", "C"),
            year = "1999",
            publisher = "P",
            isbns = listOf("1", "2"),
            summary = "S",
            copies = listOf(
                BookCopyModel(CopyStatusModel.CheckedOut("d"), "c1", "l1"),
                BookCopyModel(CopyStatusModel.Available, "c2", "l2"),
            ),
        )

        val ui = book.toUIModel()

        assertEquals("T", ui.title)
        assertEquals(listOf("A", "B", "C"), ui.authors)
        assertEquals("1999", ui.year)
        assertEquals("P", ui.publisher)
        assertEquals(listOf("1", "2"), ui.isbns)
        assertEquals("S", ui.summary)
        assertEquals(book.copies.map { it.toUIModel() }, ui.copies)
        assertEquals(CopyStatusUIModel.CheckedOut("d"), ui.copies[0].status)
    }

    @Test
    fun `coverIsbn is copied from the model`() {
        assertEquals("9788498387087", aBookDetailModel(coverIsbn = "9788498387087").toUIModel().coverIsbn)
    }

    @Test
    fun `localCoverId is copied from the model`() {
        assertEquals("1567555", aBookDetailModel(localCoverId = "1567555").toUIModel().localCoverId)
    }

    @Test
    fun `localCoverId is null by default`() {
        assertNull(aBookDetailModel().toUIModel().localCoverId)
    }

    @Test
    fun `null coverIsbn stays null`() {
        assertNull(aBookDetailModel(coverIsbn = null).toUIModel().coverIsbn)
    }

    @Test
    fun `no copies gives an empty list`() {
        val ui = aBookDetailModel(copies = emptyList()).toUIModel()

        assertTrue(ui.copies.isEmpty())
        assertEquals(0, ui.availableCopies)
    }

    @Test
    fun `authorLinks keeps the catalog order with names ready to show`() {
        val ui = aBookDetailModel(
            linkedAuthors = listOf(
                AuthorModel(AuthorId("2"), "Sale, Tim (1956-)"),
                AuthorModel(AuthorId("1"), "Loeb, Jeph (1958- )"),
            ),
        ).toUIModel()

        assertEquals(
            listOf(AuthorLinkUIModel("2", "Tim Sale"), AuthorLinkUIModel("1", "Jeph Loeb")),
            ui.authorLinks,
        )
    }

    @Test
    fun `authorLinks is empty without linked authors`() {
        assertTrue(aBookDetailModel(linkedAuthors = emptyList()).toUIModel().authorLinks.isEmpty())
    }

    @Test
    fun `themes follow the order of Explore, not the order of the model`() {
        val ui = aBookDetailModel(
            themes = linkedSetOf(
                ComicThemeModel.SOCIAL_POLITICAL,
                ComicThemeModel.HISTORICAL,
                ComicThemeModel.ADVENTURE,
            ),
        ).toUIModel()

        assertEquals(
            listOf(
                comics(ComicThemeUIModel.ADVENTURE),
                comics(ComicThemeUIModel.HISTORICAL),
                comics(ComicThemeUIModel.SOCIAL_POLITICAL),
            ),
            ui.themes,
        )
    }

    @Test
    fun `themes are empty without any`() {
        assertTrue(aBookDetailModel(themes = emptySet()).toUIModel().themes.isEmpty())
    }

    @Test
    fun `themes are the same without copies`() {
        val themes = setOf(ComicThemeModel.HISTORICAL)

        val ui = aBookDetailModel(themes = themes, copies = emptyList()).toUIModel()

        assertEquals(listOf(comics(ComicThemeUIModel.HISTORICAL)), ui.themes)
    }

    @Test
    fun `a book that is not for children ignores its children themes and keeps the erotic one`() {
        val ui = aBookDetailModel(
            themes = setOf(ComicThemeModel.HUMOR, ComicThemeModel.EROTIC),
            isForChildren = false,
            childrenThemes = setOf(ChildrenThemeModel.HUMOR, ChildrenThemeModel.ANIMALS),
        ).toUIModel()

        assertEquals(
            listOf(comics(ComicThemeUIModel.HUMOR), comics(ComicThemeUIModel.EROTIC)),
            ui.themes,
        )
    }

    @Test
    fun `a book for children has its comic pills first and then the children ones`() {
        val ui = aChildrensBook(
            themes = linkedSetOf(ComicThemeModel.SUPERHERO, ComicThemeModel.FANTASY),
            childrenThemes = linkedSetOf(
                ChildrenThemeModel.COMIC,
                ChildrenThemeModel.SCARY,
                ChildrenThemeModel.STORIES,
            ),
        )

        assertEquals(
            listOf(
                childrenComics(ComicThemeUIModel.FANTASY),
                childrenComics(ComicThemeUIModel.SUPERHERO),
                children(ChildrenThemeUIModel.STORIES),
                children(ChildrenThemeUIModel.SCARY),
                children(ChildrenThemeUIModel.COMIC),
            ),
            ui.themes,
        )
    }

    @Test
    fun `Aventuras and Humor of both sides are one pill, where the comic one is`() {
        val ui = aChildrensBook(
            themes = setOf(
                ComicThemeModel.ADVENTURE,
                ComicThemeModel.HORROR,
                ComicThemeModel.HUMOR,
            ),
            childrenThemes = setOf(
                ChildrenThemeModel.ANIMALS,
                ChildrenThemeModel.ADVENTURE,
                ChildrenThemeModel.HUMOR,
            ),
        )

        assertEquals(
            listOf(
                children(ChildrenThemeUIModel.ADVENTURE),
                childrenComics(ComicThemeUIModel.HORROR),
                children(ChildrenThemeUIModel.HUMOR),
                children(ChildrenThemeUIModel.ANIMALS),
            ),
            ui.themes,
        )
    }

    @Test
    fun `a comic Aventuras or Humor alone opens the children list too`() {
        val ui = aChildrensBook(
            themes = setOf(ComicThemeModel.ADVENTURE, ComicThemeModel.HUMOR),
        )

        assertEquals(
            listOf(
                children(ChildrenThemeUIModel.ADVENTURE),
                children(ChildrenThemeUIModel.HUMOR),
            ),
            ui.themes,
        )
    }

    @Test
    fun `a children Humor alone goes with the children pills`() {
        val ui = aChildrensBook(
            themes = setOf(ComicThemeModel.HORROR),
            childrenThemes = setOf(ChildrenThemeModel.HUMOR, ChildrenThemeModel.STORIES),
        )

        assertEquals(
            listOf(
                childrenComics(ComicThemeUIModel.HORROR),
                children(ChildrenThemeUIModel.STORIES),
                children(ChildrenThemeUIModel.HUMOR),
            ),
            ui.themes,
        )
    }

    @Test
    fun `a book for children has no erotic pill`() {
        val withAnother = aChildrensBook(
            themes = setOf(ComicThemeModel.ROMANCE, ComicThemeModel.EROTIC),
        )
        val alone = aChildrensBook(themes = setOf(ComicThemeModel.EROTIC))

        assertEquals(listOf(childrenComics(ComicThemeUIModel.ROMANCE)), withAnother.themes)
        assertTrue(alone.themes.isEmpty())
    }

    @Test
    fun `every pill of a book for children opens a list, once each`() {
        val ui = aChildrensBook(
            themes = ComicThemeModel.entries.toSet(),
            childrenThemes = ChildrenThemeModel.entries.toSet(),
        )

        // 13 comic themes and 12 children ones, with two names of both sides.
        assertEquals(23, ui.themes.size)
        assertEquals(23, ui.themes.toSet().size)
        ui.themes.forEach { assertNotNull(themeListKey(it, "a"), "$it") }
    }

    private fun aChildrensBook(
        themes: Set<ComicThemeModel> = emptySet(),
        childrenThemes: Set<ChildrenThemeModel> = emptySet(),
    ): BookDetailUIModel = aBookDetailModel(
        themes = themes,
        isForChildren = true,
        childrenThemes = childrenThemes,
    ).toUIModel()

    private fun comics(theme: ComicThemeUIModel) = ThemeTargetUIModel.Comics(theme)

    private fun children(theme: ChildrenThemeUIModel) = ThemeTargetUIModel.Children(theme)

    private fun childrenComics(theme: ComicThemeUIModel) = ThemeTargetUIModel.ChildrenComics(theme)
}
