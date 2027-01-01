package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.ComicOriginModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel

/**
 * Exact Spanish name of the genre in the catalog, accents included. One name per theme: several
 * genre limits in one request are combined with "and" (ADR-071).
 */
internal fun ComicThemeModel.genreName(): String = when (this) {
    ComicThemeModel.ADVENTURE -> "Cómic de aventuras"
    ComicThemeModel.FANTASY -> "Cómic fantástico"
    ComicThemeModel.SCIENCE_FICTION -> "Cómic de ciencia ficción"
    ComicThemeModel.HORROR -> "Cómic de terror"
    ComicThemeModel.MYSTERY -> "Cómic de intriga y misterio"
    ComicThemeModel.HUMOR -> "Cómic de humor"
    ComicThemeModel.HISTORICAL -> "Cómic histórico"
    ComicThemeModel.BIOGRAPHICAL -> "Cómic biográfico"
    ComicThemeModel.EVERYDAY_LIFE -> "Cómic de la vida cotidiana"
    ComicThemeModel.SOCIAL_POLITICAL -> "Cómic social y político"
    ComicThemeModel.SUPERHERO -> "Cómic de superhéroes"
    ComicThemeModel.MANGA -> "Cómic manga"
    ComicThemeModel.ROMANCE -> "Cómic romántico"
    ComicThemeModel.EROTIC -> "Cómic erótico"
}

/** Exact Spanish name of the origin genre, sent together with the one of the theme. */
internal fun ComicOriginModel.genreName(): String = when (this) {
    ComicOriginModel.EUROPEAN -> "Cómic europeo"
    ComicOriginModel.AMERICAN -> "Cómic americano"
    ComicOriginModel.MANGA -> "Cómic manga"
}

/** Themes whose [genreName] is exactly one of [subjects]. */
internal fun comicThemesOf(subjects: List<String>): Set<ComicThemeModel> =
    ComicThemeModel.entries.filter { it.genreName() in subjects }.toSet()
