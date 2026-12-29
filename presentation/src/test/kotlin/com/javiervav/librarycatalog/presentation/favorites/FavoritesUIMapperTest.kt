package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.shortTitleOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class FavoritesUIMapperTest {
    @Test
    fun `maps id and title and ignores authors and year`() {
        val ui = aFavoriteModel(
            id = BookId("42"),
            title = "T",
            authors = listOf("A", "B"),
            year = "1999",
            shelfMarks = emptyList(),
        ).toUIModel(AvailabilityCheckUIModel.Checking)

        assertEquals(
            aSingleBlockCard("42", "T", AvailabilityCheckUIModel.Checking),
            ui,
        )
    }

    @Test
    fun `cuts a real title with author and translator`() {
        assertEquals("Quijote", shortTitleOf("Quijote / Salman Rushdie ; traducción del inglés por Javier Calvo"))
    }

    @Test
    fun `keeps the subtitle of a real title`() {
        assertEquals(
            "Batman : caballero maldito",
            shortTitleOf(
                "Batman : caballero maldito / Jeph Loeb, Tim Sale ; Gregory Wright color",
            ),
        )
    }

    @Test
    fun `cuts a real title with a bracketed author`() {
        assertEquals("Mataría por ella", shortTitleOf("Mataría por ella / [Frank Miller]."))
    }

    @Test
    fun `keeps the material type of a real title`() {
        assertEquals(
            "Batman, año uno [ Cómic]",
            shortTitleOf(
                "Batman, año uno [ Cómic] / Frank Miller, guión ; David Mazzucchelli, dibujo ; " +
                    "Richmond Lewis, color ; [traducción, Ernest Riera].",
            ),
        )
    }

    @Test
    fun `keeps a bracketed subtitle of a real title`() {
        assertEquals(
            "Quijote : [liberado]",
            shortTitleOf(
                "Quijote : [liberado] / Miguel de Cervantes ; [edición de Gonzalo Pontón Gijón].",
            ),
        )
    }

    @Test
    fun `ignores a slash without spaces inside the title`() {
        assertEquals("24/7", shortTitleOf("24/7 / Jonathan Crary"))
    }

    @Test
    fun `cuts at the first of several slashes`() {
        assertEquals("Obra uno", shortTitleOf("Obra uno / Autor A. Obra dos / Autor B"))
    }

    @Test
    fun `keeps a parallel title`() {
        assertEquals("Título = Title", shortTitleOf("Título = Title / Autor"))
    }

    @Test
    fun `leaves a title without slash unchanged`() {
        assertEquals("Título sin barra", shortTitleOf("Título sin barra"))
    }

    @Test
    fun `leaves a slash without spaces unchanged`() {
        assertEquals("Título/Autor", shortTitleOf("Título/Autor"))
    }

    @Test
    fun `leaves a slash without a space before unchanged`() {
        assertEquals("Título/ Autor", shortTitleOf("Título/ Autor"))
    }

    @Test
    fun `cuts a slash at the end`() {
        assertEquals("Título", shortTitleOf("Título /"))
    }

    @Test
    fun `leaves a title with nothing before the slash unchanged`() {
        assertEquals("/ Autor", shortTitleOf("/ Autor"))
    }

    @Test
    fun `leaves a title unchanged when only spaces precede the slash`() {
        assertEquals(" / Autor", shortTitleOf(" / Autor"))
    }

    @Test
    fun `maps the full title and the short title`() {
        val title = "Quijote / Salman Rushdie ; traducción del inglés por Javier Calvo"

        val ui = aFavoriteModel(title = title).toUIModel(AvailabilityCheckUIModel.NotChecked)

        assertEquals(title, ui.title)
        assertEquals("Quijote", ui.shortTitle)
    }

    @Test
    fun `empty shelf marks give an empty list`() {
        assertEquals(emptyList(), emptyList<ShelfMarkModel>().toGroupUIModels())
    }

    @Test
    fun `identical copies are grouped with their count`() {
        val mark = ShelfMarkModel("N AUT", "Sala")
        assertEquals(
            listOf(ShelfMarkGroupUIModel("N AUT", "Sala", 2)),
            listOf(mark, mark).toGroupUIModels(),
        )
    }

    @Test
    fun `different copies stay in separate groups of one`() {
        assertEquals(
            listOf(
                ShelfMarkGroupUIModel("A", "Sala 1", 1),
                ShelfMarkGroupUIModel("A", "Sala 2", 1),
                ShelfMarkGroupUIModel("B", "Sala 1", 1),
            ),
            listOf(
                ShelfMarkModel("A", "Sala 1"),
                ShelfMarkModel("A", "Sala 2"),
                ShelfMarkModel("B", "Sala 1"),
            ).toGroupUIModels(),
        )
    }

    @Test
    fun `null equals null when grouping`() {
        assertEquals(
            listOf(
                ShelfMarkGroupUIModel(null, null, 2),
                ShelfMarkGroupUIModel(null, "Sala", 1),
                ShelfMarkGroupUIModel("A", null, 1),
            ),
            listOf(
                ShelfMarkModel(null, null),
                ShelfMarkModel(null, "Sala"),
                ShelfMarkModel("A", null),
                ShelfMarkModel(null, null),
            ).toGroupUIModels(),
        )
    }

    @Test
    fun `non consecutive equal copies are grouped at their first appearance`() {
        val a = ShelfMarkModel("A", "Sala")
        val b = ShelfMarkModel("B", "Sala")
        assertEquals(
            listOf(ShelfMarkGroupUIModel("A", "Sala", 2), ShelfMarkGroupUIModel("B", "Sala", 1)),
            listOf(a, b, a).toGroupUIModels(),
        )
    }

    @Test
    fun `Success true gives Available`() {
        assertEquals(AvailabilityCheckUIModel.Available, Outcome.Success(true).toCheckUIModel())
    }

    @Test
    fun `Success false gives Unavailable`() {
        assertEquals(AvailabilityCheckUIModel.Unavailable, Outcome.Success(false).toCheckUIModel())
    }

    @Test
    fun `Failure NotFound gives NotInCatalog`() {
        assertEquals(
            AvailabilityCheckUIModel.NotInCatalog,
            Outcome.Failure(CatalogError.NotFound).toCheckUIModel(),
        )
    }

    @Test
    fun `Failure Network gives Failed NoConnection`() {
        assertEquals(
            AvailabilityCheckUIModel.Failed(ErrorUIModel.NoConnection),
            Outcome.Failure(CatalogError.Network).toCheckUIModel(),
        )
    }

    @Test
    fun `Failure Source gives Failed ServiceUnavailable`() {
        assertEquals(
            AvailabilityCheckUIModel.Failed(ErrorUIModel.ServiceUnavailable),
            Outcome.Failure(CatalogError.Source).toCheckUIModel(),
        )
    }

    private val a = ShelfMarkModel("N AUT", "Sala préstamo")
    private val b = ShelfMarkModel("N BBB", "Sala adultos")
    private val c = ShelfMarkModel("N CCC", "Depósito")
    private val groupA1 = ShelfMarkGroupUIModel("N AUT", "Sala préstamo", 1)
    private val check = AvailabilityCheckUIModel.NotChecked

    private fun classOf(vararg marks: ShelfMarkModel) = marks.toList().toCopiesUIModel(check)

    @Test
    fun `no copies give SingleBlock without group and keep the check`() {
        assertEquals(FavoriteCopiesUIModel.SingleBlock(null, check), classOf())
    }

    @Test
    fun `one copy gives SingleBlock with one copy`() {
        assertEquals(FavoriteCopiesUIModel.SingleBlock(groupA1, check), classOf(a))
    }

    @Test
    fun `identical copies give SingleBlock with their count`() {
        assertEquals(
            FavoriteCopiesUIModel.SingleBlock(groupA1.copy(copies = 3), check),
            classOf(a, a, a),
        )
    }

    @Test
    fun `two different blocks give MultipleBlocks with one more copy`() {
        assertEquals(FavoriteCopiesUIModel.MultipleBlocks(groupA1, 1), classOf(a, b))
    }

    @Test
    fun `first block is grouped and counts only the others as more`() {
        assertEquals(FavoriteCopiesUIModel.MultipleBlocks(groupA1.copy(copies = 2), 1), classOf(a, a, b))
    }

    @Test
    fun `first block groups non consecutive copies`() {
        assertEquals(FavoriteCopiesUIModel.MultipleBlocks(groupA1.copy(copies = 2), 1), classOf(a, b, a))
    }

    @Test
    fun `first block is the one of the first saved copy`() {
        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel("N BBB", "Sala adultos", 1), 2),
            classOf(b, a, a),
        )
    }

    @Test
    fun `three different blocks give two more`() {
        assertEquals(FavoriteCopiesUIModel.MultipleBlocks(groupA1, 2), classOf(a, b, c))
    }

    @Test
    fun `38 distinct copies give 37 more`() {
        val marks = (1..38).map { ShelfMarkModel("SIG $it", "Sala") }
        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel("SIG 1", "Sala", 1), 37),
            marks.toCopiesUIModel(check),
        )
    }

    @Test
    fun `first block with null call number and room is shown as it is`() {
        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel(null, null, 1), 1),
            classOf(ShelfMarkModel(null, null), a),
        )
    }

    @Test
    fun `same call number in different rooms are two blocks`() {
        assertEquals(
            FavoriteCopiesUIModel.MultipleBlocks(ShelfMarkGroupUIModel("N RUSH qui", "Sala préstamo", 1), 1),
            classOf(ShelfMarkModel("N RUSH qui", "Sala préstamo"), ShelfMarkModel("N RUSH qui", "Depósito")),
        )
    }

    @Test
    fun `the check is ignored in MultipleBlocks and kept in SingleBlock`() {
        val multiple = aFavoriteModel(shelfMarks = listOf(a, b))
        assertEquals(
            multiple.toUIModel(AvailabilityCheckUIModel.NotChecked),
            multiple.toUIModel(AvailabilityCheckUIModel.Available),
        )
        assertIs<FavoriteCopiesUIModel.MultipleBlocks>(multiple.toUIModel(AvailabilityCheckUIModel.Checking).copies)
        assertEquals(
            FavoriteCopiesUIModel.SingleBlock(groupA1, AvailabilityCheckUIModel.Available),
            aFavoriteModel(shelfMarks = listOf(a)).toUIModel(AvailabilityCheckUIModel.Available).copies,
        )
    }

    @Test
    fun `copies the ISBN cover key as it is`() {
        val ui = aFavoriteModel(coverIsbn = "9788415628071", localCoverId = null)
            .toUIModel(AvailabilityCheckUIModel.NotChecked)
        assertEquals("9788415628071", ui.coverIsbn)
        assertEquals(null, ui.localCoverId)
    }

    @Test
    fun `copies the local cover key as it is`() {
        val ui = aFavoriteModel(coverIsbn = null, localCoverId = "1567555")
            .toUIModel(AvailabilityCheckUIModel.NotChecked)
        assertEquals(null, ui.coverIsbn)
        assertEquals("1567555", ui.localCoverId)
    }

    @Test
    fun `copies no cover key when there is none`() {
        val ui = aFavoriteModel(coverIsbn = null, localCoverId = null)
            .toUIModel(AvailabilityCheckUIModel.NotChecked)
        assertEquals(null, ui.coverIsbn)
        assertEquals(null, ui.localCoverId)
    }
}
