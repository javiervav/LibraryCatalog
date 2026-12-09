package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

data class BookDetailUIModel(
    val title: String,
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
    /** Design: only if publisher or ISBN exist. */
    val showDataSection: Boolean,
)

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

sealed interface DetailUIState {
    /** Design state 2. Initial state: the load starts when the ViewModel is created. */
    data object Loading : DetailUIState

    /** Design states 1, 7 (no copies) and 8 (missing data). */
    data class Content(val book: BookDetailUIModel) : DetailUIState

    /** Design states 5 and 6 (including a record that does not exist). */
    data class Error(val error: ErrorUIModel) : DetailUIState
}
