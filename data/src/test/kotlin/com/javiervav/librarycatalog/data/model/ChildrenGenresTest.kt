package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.data.datasource.remote.encodeGenre
import com.javiervav.librarycatalog.data.fixture
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.hasChildrenList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.jsoup.Jsoup

class ChildrenGenresTest {

    /** Text and link of every value of the saved "Xénero" filter of a search for children. */
    private val genreFacet: Map<String, String> by lazy {
        Jsoup.parse(fixture("genre-facet-children.html"))
            .select("li#index-term-genre_id span.facet-label > a")
            .associate { it.text() to it.attr("href") }
    }

    @Test
    fun `every children's theme has its own genre name`() {
        val names = ChildrenThemeModel.entries.map { it.genreName() }

        assertEquals(12, names.size)
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `every genre name is in the saved filter of the web, linked with the same encoding`() {
        for (theme in ChildrenThemeModel.entries) {
            val name = theme.genreName()
            val link = assertNotNull(genreFacet[name], "$name is not in the filter")
            val twiceEncoded = encodeGenre(name).replace("%", "%25")

            assertTrue(link.contains("limit=index-term-genre.raw:$twiceEncoded&"), "$name: $link")
        }
    }

    @Test
    fun `each of the genre names gives only its theme`() {
        for (theme in ChildrenThemeModel.entries) {
            assertEquals(setOf(theme), childrenThemesOf(listOf(theme.genreName())))
        }
    }

    @Test
    fun `a repeated subject gives its theme once`() {
        assertEquals(
            setOf(ChildrenThemeModel.HUMOR),
            childrenThemesOf(listOf("Humor", "Humor")),
        )
    }

    @Test
    fun `a subject that is not exactly a genre name gives no theme`() {
        val subjects = listOf(
            "Literatura infantil",
            "Contos",
            "Contos de animais",
            "Cuentos para contar",
            "Cómic de humor",
            "Aventuras -- Novela",
            "humor",
        )

        for (subject in subjects) {
            assertEquals(emptySet(), childrenThemesOf(listOf(subject)), subject)
        }
    }

    @Test
    fun `a children's list asks for the genre of its theme`() {
        assertEquals(
            "Cuentos de animales",
            ChildrenListModel.Theme(ChildrenThemeModel.ANIMALS).genreName(),
        )
        for (theme in ComicThemeModel.entries.filter { it.hasChildrenList }) {
            assertEquals(theme.genreName(), ChildrenListModel.Comics(theme).genreName())
        }
    }
}
