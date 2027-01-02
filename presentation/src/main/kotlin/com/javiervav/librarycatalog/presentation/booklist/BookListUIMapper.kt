package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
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

/** The same as [toModel], for a children's list. */
internal fun BookListFilterUIModel.toChildrenModel(currentYear: Int): ChildrenFilterModel =
    ChildrenFilterModel(age = age?.toModel(), years = years.toModel(currentYear))

private fun ChildrenAgeUIModel.toModel(): ChildrenAgeModel = when (this) {
    ChildrenAgeUIModel.UP_TO_5 -> ChildrenAgeModel.UP_TO_5
    ChildrenAgeUIModel.FROM_6_TO_8 -> ChildrenAgeModel.FROM_6_TO_8
    ChildrenAgeUIModel.FROM_9_TO_13 -> ChildrenAgeModel.FROM_9_TO_13
}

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
 * First year of "the last N years", with [currentYear] as the last of them. Null for the other
 * choices.
 */
internal fun YearFilterUIModel.firstYearOfLast(currentYear: Int): Int? = when (this) {
    YearFilterUIModel.LastTwo -> currentYear - 1
    YearFilterUIModel.LastFive -> currentYear - 4
    YearFilterUIModel.Any, is YearFilterUIModel.Custom -> null
}

/**
 * Null: no limit, also with the two fields of the chosen years empty. "The last N years" have no
 * upper end.
 */
private fun YearFilterUIModel.toModel(currentYear: Int): YearRangeModel? = when (this) {
    YearFilterUIModel.Any -> null
    YearFilterUIModel.LastTwo, YearFilterUIModel.LastFive ->
        YearRangeModel(from = firstYearOfLast(currentYear), to = null)
    is YearFilterUIModel.Custom ->
        if (from == null && to == null) null else YearRangeModel(from = from, to = to)
}
