package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import java.net.URLEncoder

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

/**
 * Percent-encodes [genre] as ISO-8859-1, with spaces as %20: "Cómic de terror" ->
 * "C%F3mic%20de%20terror". This is the first of the two encodings the OPAC expects; the second one
 * happens when the value is added to the URL.
 */
internal fun encodeGenre(genre: String): String =
    URLEncoder.encode(genre, Charsets.ISO_8859_1.name()).replace("+", "%20")
