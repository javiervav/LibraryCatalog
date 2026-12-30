package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ComicGenresTest {

    @Test
    fun `each of the genre names gives only its theme`() {
        for (theme in ComicThemeModel.entries) {
            assertEquals(setOf(theme), comicThemesOf(listOf(theme.genreName())))
        }
    }

    @Test
    fun `a repeated subject gives its theme once`() {
        assertEquals(
            setOf(ComicThemeModel.HORROR),
            comicThemesOf(listOf("Cómic de terror", "Cómic de terror")),
        )
    }

    @Test
    fun `a subject that is not exactly a genre name gives no theme`() {
        val subjects = listOf(
            "Novela histórica",
            "Banda deseñada de terror",
            "Cómic de superheroes",
            "Cómic de fantasía",
            "Cómic",
            "Cómic manga -- Historia",
            "cómic de terror",
        )

        for (subject in subjects) {
            assertEquals(emptySet(), comicThemesOf(listOf(subject)), subject)
        }
    }
}
