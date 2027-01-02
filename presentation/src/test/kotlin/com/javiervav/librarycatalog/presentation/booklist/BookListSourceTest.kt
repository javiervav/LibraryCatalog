package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.hasChildrenList
import com.javiervav.librarycatalog.presentation.R
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class BookListSourceTest {

    @Test
    fun `the books of an author offer only the two orders by year, newest first`() {
        assertEquals(
            listOf(BookOrderUIModel.NEWEST_FIRST, BookOrderUIModel.OLDEST_FIRST),
            BookListSource.Author(AuthorId("109788")).orders,
        )
    }

    @Test
    fun `the orders of an author are the same list every time`() {
        assertSame(
            BookListSource.Author(AuthorId("109788")).orders,
            BookListSource.Author(AuthorId("168761")).orders,
        )
    }

    @Test
    fun `every theme offers popularity first and then the two orders by year`() {
        ComicThemeModel.entries.forEach { theme ->
            assertEquals(
                listOf(
                    BookOrderUIModel.MOST_POPULAR,
                    BookOrderUIModel.NEWEST_FIRST,
                    BookOrderUIModel.OLDEST_FIRST,
                ),
                BookListSource.Theme(theme).orders,
            )
        }
    }

    @Test
    fun `the orders of a theme are the same list every time`() {
        assertSame(
            BookListSource.Theme(ComicThemeModel.HORROR).orders,
            BookListSource.Theme(ComicThemeModel.MANGA).orders,
        )
    }

    @Test
    fun `the books of an author have no filter`() {
        assertNull(BookListSource.Author(AuthorId("109788")).filterOptions)
    }

    @Test
    fun `every theme but manga offers the three origins and the three audiences`() {
        ComicThemeModel.entries.filterNot { it == ComicThemeModel.MANGA }.forEach { theme ->
            assertEquals(
                FilterOptionsUIModel(
                    origins = listOf(
                        ComicOriginUIModel.EUROPEAN,
                        ComicOriginUIModel.AMERICAN,
                        ComicOriginUIModel.MANGA,
                    ),
                    audiences = listOf(
                        ComicAudienceUIModel.ADULT,
                        ComicAudienceUIModel.TEEN,
                        ComicAudienceUIModel.CHILDREN,
                    ),
                    ages = emptyList(),
                    showsComicAgeHint = false,
                ),
                BookListSource.Theme(theme).filterOptions,
            )
        }
    }

    @Test
    fun `manga offers no origin`() {
        val options = BookListSource.Theme(ComicThemeModel.MANGA).filterOptions

        assertEquals(emptyList(), options?.origins)
        assertEquals(ComicAudienceUIModel.entries.toList(), options?.audiences)
    }

    private val childrenThemes = ChildrenThemeModel.entries
        .map { BookListSource.Children(ChildrenListModel.Theme(it)) }

    private val childrenComics = ComicThemeModel.entries
        .filter { it.hasChildrenList }
        .map { BookListSource.Children(ChildrenListModel.Comics(it)) }

    private val comicTile =
        BookListSource.Children(ChildrenListModel.Theme(ChildrenThemeModel.COMIC))

    private val from6 = listOf(ChildrenAgeUIModel.FROM_6_TO_8, ChildrenAgeUIModel.FROM_9_TO_13)

    @Test
    fun `every children's list offers the orders of a theme`() {
        (childrenThemes + childrenComics).forEach { source ->
            assertSame(BookListSource.Theme(ComicThemeModel.HORROR).orders, source.orders)
        }
    }

    @Test
    fun `every children's theme but comics offers the three ages and no hint`() {
        (childrenThemes - comicTile).forEach { source ->
            assertEquals(
                FilterOptionsUIModel(
                    origins = emptyList(),
                    audiences = emptyList(),
                    ages = listOf(ChildrenAgeUIModel.UP_TO_5) + from6,
                    showsComicAgeHint = false,
                ),
                source.filterOptions,
                "$source",
            )
        }
    }

    @Test
    fun `the comics tile starts at 6 and says why`() {
        assertEquals(
            FilterOptionsUIModel(
                origins = emptyList(),
                audiences = emptyList(),
                ages = from6,
                showsComicAgeHint = true,
            ),
            comicTile.filterOptions,
        )
    }

    @Test
    fun `the children's comics of a theme, manga included, start at 6 with no hint`() {
        childrenComics.forEach { source ->
            assertEquals(
                FilterOptionsUIModel(
                    origins = emptyList(),
                    audiences = emptyList(),
                    ages = from6,
                    showsComicAgeHint = false,
                ),
                source.filterOptions,
                "$source",
            )
        }
    }

    @Test
    fun `an empty children's list speaks of children's books`() {
        (childrenThemes + childrenComics).forEach { source ->
            assertEquals(R.string.childrenbooks_empty, source.emptyTextRes)
        }
    }
}
