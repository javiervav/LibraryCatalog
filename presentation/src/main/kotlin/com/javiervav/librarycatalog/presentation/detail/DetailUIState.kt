package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel

data class BookDetailUIModel(
    val title: String,
    /** shortTitleOf(title); header and top bar. [title] stays complete (enlarged cover description). */
    val shortTitle: String,
    /** All of them (design: no "y otros"). */
    val authors: List<String>,
    val year: String?,
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    /** OPAC order; empty = "Sin ejemplares...". */
    val copies: List<BookCopyUIModel>,
    val availableCopies: Int,
    /** Design: only with 2 or more copies. */
    val showCopiesSummary: Boolean,
    /** Design: only if credits, publisher or ISBN exist. */
    val showDataSection: Boolean,
    /** Valid ISBN-13 for the cover, or null (no cover). */
    val coverIsbn: String?,
    /** Rede local record for the cover, non-null only if coverIsbn is null. */
    val localCoverId: String?,
    /** All linked authors, catalog order. Empty: the section is not shown. */
    val authorLinks: List<AuthorLinkUIModel>,
    /** creditLinesOf(title), ready to show. Empty: no "Autoría" label. */
    val credits: List<String>,
    /** Theme pills in screen order, without repeated names. Empty: the section is not shown. */
    val themes: List<ThemeTargetUIModel>,
)

/** [name] is ready to show: "Salman Rushdie". */
data class AuthorLinkUIModel(val id: String, val name: String)

data class BookCopyUIModel(
    val status: CopyStatusUIModel,
    /** Null = "Signatura no indicada". */
    val callNumber: String?,
    /** Null = "Sala no indicada". */
    val location: String?,
)

sealed interface CopyStatusUIModel {
    data object Available : CopyStatusUIModel

    /** Null due date = "Prestado". */
    data class CheckedOut(val dueDate: String?) : CopyStatusUIModel

    /** OPAC label as is. */
    data class Other(val label: String) : CopyStatusUIModel
}

data class DetailUIState(
    val load: DetailLoadUIState = DetailLoadUIState.Loading,
    /** From ObserveIsFavoriteUseCase. null until its first value: heart and button hidden. */
    val isFavorite: Boolean? = null,
)

sealed interface DetailLoadUIState {
    /** Design state 2. Initial state: the load starts when the ViewModel is created. */
    data object Loading : DetailLoadUIState

    /** Design states 1, 7 (no copies) and 8 (missing data). */
    data class Content(val book: BookDetailUIModel) : DetailLoadUIState

    /** Design state 9: the record no longer exists (CatalogError.NotFound). */
    data object NotFound : DetailLoadUIState

    /** Design states 5 and 6. */
    data class Error(val error: ErrorUIModel) : DetailLoadUIState
}
