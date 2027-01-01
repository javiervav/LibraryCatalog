package com.javiervav.librarycatalog.data.datasource.local

import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoriteConversionsTest {

    private fun copy(call: String?, location: String?, status: CopyStatusModel = CopyStatusModel.Available) =
        BookCopyModel(status, call, location)

    @Test
    fun `detail to entity keeps authors in order with positions`() {
        val stored = aBookDetailModel(id = BookId("42"), authors = listOf("B", "A", "C")).toFavoriteWithShelfMarks()

        assertEquals(listOf("B", "A", "C"), stored.authors.map { it.name })
        assertEquals(listOf(0, 1, 2), stored.authors.map { it.position })
        assertTrue(stored.authors.all { it.biblionumber == "42" })
    }

    @Test
    fun `detail to entity stores the same for a children's book`() {
        val childrens = aBookDetailModel(
            isForChildren = true,
            childrenThemes = setOf(ChildrenThemeModel.ANIMALS),
        )

        assertEquals(
            aBookDetailModel().toFavoriteWithShelfMarks(),
            childrens.toFavoriteWithShelfMarks(),
        )
    }

    @Test
    fun `detail to entity maps copies to shelf marks in the same order, without status`() {
        val stored = aBookDetailModel(
            id = BookId("42"),
            copies = listOf(
                copy("Z", "Sala 2", CopyStatusModel.CheckedOut("01/01/2027")),
                copy("A", "Sala 1"),
            ),
        ).toFavoriteWithShelfMarks()

        assertEquals(
            listOf(ShelfMarkEntity("42", 0, "Z", "Sala 2"), ShelfMarkEntity("42", 1, "A", "Sala 1")),
            stored.shelfMarks,
        )
    }

    @Test
    fun `detail to entity keeps null year, call number and location`() {
        val stored = aBookDetailModel(
            id = BookId("7"),
            year = null,
            copies = listOf(copy(null, null)),
        ).toFavoriteWithShelfMarks()

        assertNull(stored.favorite.year)
        assertEquals(listOf(ShelfMarkEntity("7", 0, null, null)), stored.shelfMarks)
    }

    @Test
    fun `detail to entity with no authors and no copies gives empty lists`() {
        val stored = aBookDetailModel(authors = emptyList(), copies = emptyList()).toFavoriteWithShelfMarks()

        assertTrue(stored.authors.isEmpty())
        assertTrue(stored.shelfMarks.isEmpty())
    }

    @Test
    fun `entity to model sorts authors and shelf marks by position`() {
        val stored = FavoriteWithShelfMarks(
            favorite = FavoriteEntity("42", "Title", "2020", addedOrder = 3, coverIsbn = null, localCoverId = null),
            authors = listOf(AuthorEntity("42", 1, "Second"), AuthorEntity("42", 0, "First")),
            shelfMarks = listOf(
                ShelfMarkEntity("42", 2, "C", "L3"),
                ShelfMarkEntity("42", 0, "A", "L1"),
                ShelfMarkEntity("42", 1, null, null),
            ),
        )

        assertEquals(
            FavoriteModel(
                id = BookId("42"),
                title = "Title",
                authors = listOf("First", "Second"),
                year = "2020",
                shelfMarks = listOf(
                    ShelfMarkModel("A", "L1"),
                    ShelfMarkModel(null, null),
                    ShelfMarkModel("C", "L3"),
                ),
                coverIsbn = null,
                localCoverId = null,
            ),
            stored.toModel(),
        )
    }

    @Test
    fun `entity to model with empty relations and null year`() {
        val model = FavoriteWithShelfMarks(
            favorite = FavoriteEntity("1", "T", null, 1, null, null),
            authors = emptyList(),
            shelfMarks = emptyList(),
        ).toModel()

        assertNull(model.year)
        assertTrue(model.authors.isEmpty())
        assertTrue(model.shelfMarks.isEmpty())
    }

    @Test
    fun `detail round trip through entity gives the saved copy`() {
        val detail = aBookDetailModel(
            id = BookId("9"),
            title = "T",
            authors = listOf("X", "Y"),
            year = "1999",
            copies = listOf(copy("N 1", "Sala A"), copy("N 2", "Sala B")),
        )

        assertEquals(
            FavoriteModel(
                BookId("9"), "T", listOf("X", "Y"), "1999",
                listOf(ShelfMarkModel("N 1", "Sala A"), ShelfMarkModel("N 2", "Sala B")),
                coverIsbn = null,
                localCoverId = null,
            ),
            detail.toFavoriteWithShelfMarks().toModel(),
        )
    }

    @Test
    fun `detail to entity copies the cover key`() {
        val withIsbn = aBookDetailModel(id = BookId("5"), coverIsbn = "9788484311515", localCoverId = null)
        val withLocal = aBookDetailModel(id = BookId("6"), coverIsbn = null, localCoverId = "6")

        assertEquals("9788484311515", withIsbn.toFavoriteWithShelfMarks().favorite.coverIsbn)
        assertNull(withIsbn.toFavoriteWithShelfMarks().favorite.localCoverId)
        assertNull(withLocal.toFavoriteWithShelfMarks().favorite.coverIsbn)
        assertEquals("6", withLocal.toFavoriteWithShelfMarks().favorite.localCoverId)
    }

    @Test
    fun `entity to model reads the cover key through the stored rules`() {
        fun model(isbn: String?, local: String?) =
            FavoriteWithShelfMarks(FavoriteEntity("7", "T", null, 1, isbn, local), emptyList(), emptyList()).toModel()

        assertEquals("9788484311515" to null, model("9788484311515", null).let { it.coverIsbn to it.localCoverId })
        assertEquals(null to "7", model(null, "7").let { it.coverIsbn to it.localCoverId })
        assertEquals(null to null, model("9788484311516", null).let { it.coverIsbn to it.localCoverId })
    }
}
