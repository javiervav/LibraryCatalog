package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlin.test.Test
import kotlin.test.assertEquals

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
            FavoriteUIModel("42", "T", emptyList(), AvailabilityCheckUIModel.Checking),
            ui,
        )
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
}
