package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

/** Order shown in the menu. Converted to and from BookOrderModel in BookListUIMapper.kt. */
enum class BookOrderUIModel { NEWEST_FIRST, OLDEST_FIRST, MOST_POPULAR }

/**
 * The list is being requested again, in another order or with another filter. [count]: number seen
 * before a change of order, or null. Always null after a change of filter.
 */
data class ReorderUIModel(val count: Int?)

enum class ComicOriginUIModel { EUROPEAN, AMERICAN, MANGA }

enum class ComicAudienceUIModel { ADULT, TEEN, CHILDREN }

/** Age of the reader, in the filter of a children's list. */
enum class ChildrenAgeUIModel { UP_TO_5, FROM_6_TO_8, FROM_9_TO_13 }

/** Publication years chosen in the filter. */
sealed interface YearFilterUIModel {
    data object Any : YearFilterUIModel

    data object LastTwo : YearFilterUIModel

    data object LastFive : YearFilterUIModel

    /** At least one end. Both fields empty is [Any]. */
    data class Custom(val from: Int?, val to: Int?) : YearFilterUIModel
}

/** Applied filters. Null or Any: that criterion is off. */
data class BookListFilterUIModel(
    val origin: ComicOriginUIModel? = null,
    val years: YearFilterUIModel = YearFilterUIModel.Any,
    val audience: ComicAudienceUIModel? = null,
    val age: ChildrenAgeUIModel? = null,
    val onlyAvailable: Boolean = false,
)

enum class FilterCriterion { ORIGIN, YEARS, AUDIENCE, AGE, ONLY_AVAILABLE }

/**
 * Options of the filter panel of a list. The choices of years are the same in every list, and a
 * criterion with no option is not shown.
 */
data class FilterOptionsUIModel(
    val origins: List<ComicOriginUIModel>,
    val audiences: List<ComicAudienceUIModel>,
    /** Empty in a comic theme, which is narrowed by audience. */
    val ages: List<ChildrenAgeUIModel>,
    /** Whether to say under the ages why "0 a 5" is missing. */
    val showsComicAgeHint: Boolean = false,
)

/** Whether any criterion is on. */
internal val BookListFilterUIModel.isActive: Boolean
    get() = this != BookListFilterUIModel()

/** Whether a criterion applied by the catalog is on: any but "only available". */
internal val BookListFilterUIModel.hasCatalogFilter: Boolean
    get() = copy(onlyAvailable = false).isActive

/** Two empty year fields are the same as any year: no limit and no chip. */
internal fun BookListFilterUIModel.normalized(): BookListFilterUIModel =
    if (years == YearFilterUIModel.Custom(from = null, to = null)) {
        copy(years = YearFilterUIModel.Any)
    } else {
        this
    }

internal fun BookListFilterUIModel.without(criterion: FilterCriterion): BookListFilterUIModel =
    when (criterion) {
        FilterCriterion.ORIGIN -> copy(origin = null)
        FilterCriterion.YEARS -> copy(years = YearFilterUIModel.Any)
        FilterCriterion.AUDIENCE -> copy(audience = null)
        FilterCriterion.AGE -> copy(age = null)
        FilterCriterion.ONLY_AVAILABLE -> copy(onlyAvailable = false)
    }

sealed interface BookListUIState {
    val order: BookOrderUIModel

    /** Applied filter. Always empty in a list without filter. */
    val filter: BookListFilterUIModel

    /** Year when the list was opened: "the last N years" count back from it. */
    val currentYear: Int

    /** Design state 2. Initial state. [reorder] null: first load, without number or order control. */
    data class Loading(
        override val order: BookOrderUIModel,
        val reorder: ReorderUIModel? = null,
        override val filter: BookListFilterUIModel,
        override val currentYear: Int,
    ) : BookListUIState

    /** Design states 1, 3 and 4. */
    data class Books(
        /** Unique ids. Empty only while [hasMore]. */
        val books: List<BookSummaryUIModel>,
        /** Announced total, or null. */
        val announcedCount: Int?,
        /**
         * 0-based (ADR-014). Grows with every loaded page, also with one that adds no book, so the
         * end-of-list detection must react to it and not only to the number of books.
         */
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
        override val order: BookOrderUIModel,
        override val filter: BookListFilterUIModel,
        override val currentYear: Int,
    ) : BookListUIState {
        /** What the list shows: only the available books with "only available" (ADR-079). */
        val visibleBooks: List<BookSummaryUIModel>
            get() = if (filter.onlyAvailable) books.filter { it.isAvailable } else books

        /** Books looked at so far, shown or not. */
        val reviewedCount: Int
            get() = books.size

        /** False with a single book. */
        val showsOrder: Boolean
            get() = hasMore || books.size > 1

        /** Real number once the list is complete; the announced one until then. Null: not shown. */
        val shownCount: Int?
            get() = if (hasMore) announcedCount?.coerceAtLeast(books.size) else books.size
    }

    /** Design state 7. */
    data class Empty(
        override val order: BookOrderUIModel,
        override val filter: BookListFilterUIModel,
        override val currentYear: Int,
    ) : BookListUIState

    /** Design states 5 and 6. [reorder] not null: the order control stays above the message, without the number. */
    data class Error(
        val error: ErrorUIModel,
        override val order: BookOrderUIModel,
        val reorder: ReorderUIModel?,
        override val filter: BookListFilterUIModel,
        override val currentYear: Int,
    ) : BookListUIState
}
