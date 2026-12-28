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

    @Test
    fun `spoken description of a multiple-block card follows the design`() {
        assertEquals(
            "Mortadelo. Signatura COM IBA mor 29. Sala Infantil e Xuvenil. Y 37 ejemplares más. " +
                "Ver disponibilidad en la ficha.",
            spokenDescription(
                listOf(
                    "Mortadelo",
                    "Signatura COM IBA mor 29. Sala Infantil e Xuvenil",
                    "Y 37 ejemplares más",
                    "Ver disponibilidad en la ficha",
                ),
            ),
        )
    }
}
