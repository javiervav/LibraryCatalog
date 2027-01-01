package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicAudienceModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicOriginModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel

internal fun BookOrderModel.toUIModel(): BookOrderUIModel = when (this) {
    BookOrderModel.NEWEST_FIRST -> BookOrderUIModel.NEWEST_FIRST
    BookOrderModel.OLDEST_FIRST -> BookOrderUIModel.OLDEST_FIRST
    BookOrderModel.MOST_POPULAR -> BookOrderUIModel.MOST_POPULAR
}

internal fun BookOrderUIModel.toModel(): BookOrderModel = when (this) {
    BookOrderUIModel.NEWEST_FIRST -> BookOrderModel.NEWEST_FIRST
    BookOrderUIModel.OLDEST_FIRST -> BookOrderModel.OLDEST_FIRST
    BookOrderUIModel.MOST_POPULAR -> BookOrderModel.MOST_POPULAR
}

/**
 * What the catalog is asked to filter. "Only available" is not part of it: the screen applies it
 * (ADR-079). [currentYear] is the last of "the last N years".
 */
internal fun BookListFilterUIModel.toModel(currentYear: Int): ComicFilterModel = ComicFilterModel(
    origin = origin?.toModel(),
    years = years.toModel(currentYear),
    audience = audience?.toModel(),
)

private fun ComicOriginUIModel.toModel(): ComicOriginModel = when (this) {
    ComicOriginUIModel.EUROPEAN -> ComicOriginModel.EUROPEAN
    ComicOriginUIModel.AMERICAN -> ComicOriginModel.AMERICAN
    ComicOriginUIModel.MANGA -> ComicOriginModel.MANGA
}

private fun ComicAudienceUIModel.toModel(): ComicAudienceModel = when (this) {
    ComicAudienceUIModel.ADULT -> ComicAudienceModel.ADULT
    ComicAudienceUIModel.TEEN -> ComicAudienceModel.TEEN
    ComicAudienceUIModel.CHILDREN -> ComicAudienceModel.CHILDREN
}

/**
 * Null: no limit, also with the two fields of the chosen years empty. "The last N years" have no
 * upper end.
 */
private fun YearFilterUIModel.toModel(currentYear: Int): YearRangeModel? = when (this) {
    YearFilterUIModel.Any -> null
    YearFilterUIModel.LastTwo -> YearRangeModel(from = currentYear - 1, to = null)
    YearFilterUIModel.LastFive -> YearRangeModel(from = currentYear - 4, to = null)
    is YearFilterUIModel.Custom ->
        if (from == null && to == null) null else YearRangeModel(from = from, to = to)
}
