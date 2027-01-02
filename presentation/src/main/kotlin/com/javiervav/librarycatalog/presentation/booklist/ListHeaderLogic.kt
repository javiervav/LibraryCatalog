package com.javiervav.librarycatalog.presentation.booklist

import androidx.annotation.StringRes
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

/** The number above a list (filtro-tematicas.md, sections 7 and 9). */
internal sealed interface BookCountUIModel {
    /** "{M} obras". */
    data class Total(val count: Int) : BookCountUIModel

    /** "{d} disponibles de {M} obras", with "only available". [available] is never 0. */
    data class Available(val available: Int, val total: Int) : BookCountUIModel

    /** "1 disponible de 1 obra": the plural of [Available] agrees with the available books only. */
    data object OnlyBookAvailable : BookCountUIModel
}

/** "Revisadas {r} de {M}", so that the books found so far are not taken for all of them. */
internal data class ReviewedUIModel(val reviewed: Int, val total: Int)

/** What takes the place of the cards when "only available" hides every loaded book. */
internal enum class NoVisibleBooks { SEARCHING, FAILED, NONE_AVAILABLE }

/** A chip of an applied filter: the criterion it removes and its texts. */
internal data class ActiveFilterUIModel(
    val criterion: FilterCriterion,
    @StringRes val labelRes: Int,
    /** Years that [labelRes] and [spokenRes] show, in order. */
    val years: List<Int> = emptyList(),
    /** How screen readers name the filter. */
    @StringRes val spokenRes: Int = labelRes,
)

/** The applied filters, in the order of the panel. */
internal val BookListFilterUIModel.activeFilters: List<ActiveFilterUIModel>
    get() = listOfNotNull(
        origin?.let { ActiveFilterUIModel(FilterCriterion.ORIGIN, it.labelRes) },
        age?.let { ActiveFilterUIModel(FilterCriterion.AGE, it.chipRes) },
        years.toActiveFilter(),
        audience?.let { ActiveFilterUIModel(FilterCriterion.AUDIENCE, it.labelRes) },
        ActiveFilterUIModel(FilterCriterion.ONLY_AVAILABLE, R.string.filter_only_available)
            .takeIf { onlyAvailable },
    )

/** A chip says "años", which the chips of the panel leave to their heading. */
private val ChildrenAgeUIModel.chipRes: Int
    get() = when (this) {
        ChildrenAgeUIModel.UP_TO_5 -> R.string.filter_chip_age_up_to_5
        ChildrenAgeUIModel.FROM_6_TO_8 -> R.string.filter_chip_age_6_to_8
        ChildrenAgeUIModel.FROM_9_TO_13 -> R.string.filter_chip_age_9_to_13
    }

private fun YearFilterUIModel.toActiveFilter(): ActiveFilterUIModel? = when (this) {
    YearFilterUIModel.Any -> null
    YearFilterUIModel.LastTwo -> yearsFilter(R.string.filter_chip_last_two)
    YearFilterUIModel.LastFive -> yearsFilter(R.string.filter_chip_last_five)
    is YearFilterUIModel.Custom -> when {
        from == null -> to?.let { yearsFilter(R.string.filter_chip_until, it) }
        to == null -> yearsFilter(R.string.filter_chip_from, from)
        from == to -> yearsFilter(R.string.filter_chip_year, from)
        else -> yearsFilter(R.string.filter_chip_range, from, to)
            .copy(spokenRes = R.string.filter_chip_range_spoken)
    }
}

private fun yearsFilter(@StringRes labelRes: Int, vararg years: Int) =
    ActiveFilterUIModel(FilterCriterion.YEARS, labelRes, years.toList())

/**
 * The number to show, or null. With "only available" it is never "0 disponibles", and it is not
 * shown while it belongs to a list being requested again.
 */
internal val BookListUIState.headerCount: BookCountUIModel?
    get() = when (this) {
        is BookListUIState.Books -> if (filter.onlyAvailable) {
            val available = visibleBooks.size
            shownCount
                ?.takeIf { available > 0 }
                ?.let {
                    if (it == 1) {
                        BookCountUIModel.OnlyBookAvailable
                    } else {
                        BookCountUIModel.Available(available, total = it)
                    }
                }
        } else {
            shownCount?.let { BookCountUIModel.Total(it) }
        }
        is BookListUIState.Loading -> reorder?.count
            ?.takeUnless { filter.onlyAvailable }
            ?.let { BookCountUIModel.Total(it) }
        is BookListUIState.Empty, is BookListUIState.Error -> null
    }

/** Null without "only available", once every book has been looked at, or with no total. */
internal val BookListUIState.Books.reviewed: ReviewedUIModel?
    get() = shownCount
        ?.takeIf { filter.onlyAvailable && hasMore }
        ?.let { ReviewedUIModel(reviewedCount, total = it) }

/** [reviewed] below the number of books; without a number it goes with the message of the list. */
internal val BookListUIState.headerReviewed: ReviewedUIModel?
    get() = (this as? BookListUIState.Books)?.reviewed.takeIf { headerCount != null }

/** Null when there are cards to show, or nothing is hiding them. */
internal val BookListUIState.Books.noVisibleBooks: NoVisibleBooks?
    get() = when {
        !filter.onlyAvailable || visibleBooks.isNotEmpty() -> null
        !hasMore -> NoVisibleBooks.NONE_AVAILABLE
        nextPage == NextPageUIState.Failed -> NoVisibleBooks.FAILED
        else -> NoVisibleBooks.SEARCHING
    }

/**
 * Whether the number can be announced: not while "only available" asks for one page after another
 * to fill the screen, that is, while the end of what it shows is [nearEnd] and there are more
 * (filtro-tematicas.md, section 10).
 */
internal fun BookListUIState.Books.isSearchOver(nearEnd: Boolean): Boolean =
    !filter.onlyAvailable || !hasMore || nextPage == NextPageUIState.Failed || !nearEnd

/** Whether something goes above the cards, the skeleton or the message. */
internal val BookListUIState.hasHeader: Boolean
    get() = filter.isActive || when (this) {
        is BookListUIState.Books -> books.isNotEmpty()
        is BookListUIState.Loading -> reorder != null
        is BookListUIState.Error -> reorder != null
        is BookListUIState.Empty -> false
    }

/**
 * Not in the first load, its error, an empty list or with a single book; nor when no book of the
 * whole list is available, as there is nothing to sort.
 */
internal val BookListUIState.showsOrderButton: Boolean
    get() = when (this) {
        is BookListUIState.Books -> showsOrder && noVisibleBooks != NoVisibleBooks.NONE_AVAILABLE
        is BookListUIState.Loading -> reorder != null
        is BookListUIState.Error -> reorder != null
        is BookListUIState.Empty -> false
    }

/** "Filtrar" follows the rule of the order, and is always there with a filter on, to undo it. */
internal val BookListUIState.showsFilterButton: Boolean
    get() = filter.isActive || showsOrderButton

/**
 * What an empty filtered list says: "Ningún libro…" in a children's list, the one with [options]
 * of age, and "Ningún cómic…" in a comic theme.
 */
@StringRes
internal fun noFilteredBooksRes(options: FilterOptionsUIModel?): Int =
    if (options?.ages.isNullOrEmpty()) {
        R.string.filter_empty_comics
    } else {
        R.string.filter_empty_books
    }
