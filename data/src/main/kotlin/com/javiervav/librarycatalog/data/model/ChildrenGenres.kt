package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel

/**
 * Exact Spanish name of the genre in the catalog, accents included. One name per theme, as in
 * the comic themes (ADR-076).
 */
internal fun ChildrenThemeModel.genreName(): String = when (this) {
    ChildrenThemeModel.STORIES -> "Cuentos"
    ChildrenThemeModel.ANIMALS -> "Cuentos de animales"
    ChildrenThemeModel.ADVENTURE -> "Aventuras"
    ChildrenThemeModel.FANTASY -> "Fantasía"
    ChildrenThemeModel.HUMOR -> "Humor"
    ChildrenThemeModel.MYSTERY -> "Misterio"
    ChildrenThemeModel.SCARY -> "Miedo"
    ChildrenThemeModel.REAL_LIFE -> "Vida real"
    ChildrenThemeModel.WORLD_AROUND_ME -> "El mundo que me rodea"
    ChildrenThemeModel.POETRY_AND_SONGS -> "Poesía rimas y canciones"
    ChildrenThemeModel.SURPRISE_BOOKS -> "Libros con sorpresa"
    ChildrenThemeModel.COMIC -> "Cómic"
}

/** The one genre a children's list asks for. */
internal fun ChildrenListModel.genreName(): String = when (this) {
    is ChildrenListModel.Theme -> theme.genreName()
    is ChildrenListModel.Comics -> theme.genreName()
}

/** Themes whose [genreName] is exactly one of [subjects]. */
internal fun childrenThemesOf(subjects: List<String>): Set<ChildrenThemeModel> =
    ChildrenThemeModel.entries.filter { it.genreName() in subjects }.toSet()
