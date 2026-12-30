package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals

class FavoritesTextTest {
    @Test
    fun `spoken description joins the parts with a full stop and ends with one`() {
        assertEquals(
            "Quichotte. Signatura N RUSH qui. Sala Sala préstamo. Disponibilidad sin comprobar.",
            spokenDescription(
                listOf("Quichotte", "Signatura N RUSH qui", "Sala Sala préstamo", "Disponibilidad sin comprobar"),
            ),
        )
    }

    @Test
    fun `spoken description skips blank parts`() {
        assertEquals("A. B.", spokenDescription(listOf("A", " ", "", "B")))
    }

    /** The texts of strings.xml, which unit tests cannot read. */
    private val texts = object : SpokenTexts {
        override val noCopies = "Sin ejemplares en la Biblioteca González Garcés"
        override val callNumberMissing = "Signatura no indicada"
        override val locationMissing = "Sala no indicada"
        override val seeAvailabilityInDetail = "Ver disponibilidad en la ficha"

        override fun copies(count: Int) = "$count ejemplares"
        override fun callNumber(value: String) = "Signatura $value"
        override fun location(value: String) = "Sala $value"
        override fun moreCopies(count: Int) = "Y $count ejemplares más"
    }

    private fun singleBlock(group: ShelfMarkGroupUIModel?) =
        FavoriteCopiesUIModel.SingleBlock(group, AvailabilityCheckUIModel.Available)

    private fun description(copies: FavoriteCopiesUIModel) =
        spokenCardDescription("Quichotte", copies, "Disponible", texts)

    @Test
    fun `single block card says the block and the status of its check`() {
        val group = ShelfMarkGroupUIModel("N RUSH qui", "Sala préstamo", copies = 1)

        assertEquals(
            "Quichotte. Signatura N RUSH qui. Sala Sala préstamo. Disponible.",
            description(singleBlock(group)),
        )
    }

    @Test
    fun `the number of copies of the block is said from two on`() {
        val group = ShelfMarkGroupUIModel("N RUSH qui", "Sala préstamo", copies = 2)

        assertEquals(
            "Quichotte. 2 ejemplares. Signatura N RUSH qui. Sala Sala préstamo. Disponible.",
            description(singleBlock(group)),
        )
    }

    @Test
    fun `missing call number and room are said as such`() {
        val group = ShelfMarkGroupUIModel(callNumber = null, location = null, copies = 1)

        assertEquals(
            "Quichotte. Signatura no indicada. Sala no indicada. Disponible.",
            description(singleBlock(group)),
        )
    }

    @Test
    fun `card without copies says so`() {
        val copies =
            FavoriteCopiesUIModel.SingleBlock(null, AvailabilityCheckUIModel.Unavailable)

        assertEquals(
            "Quichotte. Sin ejemplares en la Biblioteca González Garcés. No disponible.",
            spokenCardDescription("Quichotte", copies, "No disponible", texts),
        )
    }

    @Test
    fun `multiple-block card says the first block, the other copies and no status`() {
        val copies = FavoriteCopiesUIModel.MultipleBlocks(
            first = ShelfMarkGroupUIModel("COM IBA mor 29", "Infantil e Xuvenil", copies = 1),
            moreCopies = 37,
        )

        assertEquals(
            "Quichotte. Signatura COM IBA mor 29. Sala Infantil e Xuvenil. " +
                "Y 37 ejemplares más. Ver disponibilidad en la ficha.",
            description(copies),
        )
    }
}
