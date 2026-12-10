package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals

class FavoritesTextTest {
    @Test
    fun `call number spaces become non-breaking spaces`() {
        assertEquals("N RUSH qui", "N RUSH qui".withNonBreakingSpaces())
    }

    @Test
    fun `call number without spaces is unchanged`() {
        assertEquals("821.134.2", "821.134.2".withNonBreakingSpaces())
    }

    @Test
    fun `only the space character is replaced`() {
        assertEquals("A B\tC", "A B\tC".withNonBreakingSpaces())
    }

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

    @Test
    fun `buttons are fully opaque at rest and dimmed to 60 percent when lifted`() {
        assertEquals(1f, buttonAlpha(0f))
        assertEquals(LiftedIconAlpha, buttonAlpha(1f), 1e-6f)
        assertEquals(0.8f, buttonAlpha(0.5f), 1e-6f)
    }
}
