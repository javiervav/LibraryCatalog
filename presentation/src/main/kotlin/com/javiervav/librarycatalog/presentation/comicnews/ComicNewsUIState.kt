package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

data class ComicNewsBookUIModel(
    val id: String,
    /** Title without the responsibility statement. */
    val title: String,
    /** Null if the record has no author. */
    val author: String?,
    /** Valid ISBN-13 for the cover, or null. */
    val coverIsbn: String?,
    /** Rede local record for the cover, non-null only if coverIsbn is null. */
    val localCoverId: String?,
    val isNew: Boolean,
)

data class ComicNewsHeaderUIModel(
    /** Null: the header only names the list. */
    val totalCount: Int?,
    /** 0 when totalCount is null. */
    val newCount: Int,
)

/** The header is apart from the content because it comes from the saved status (ADR-062). */
data class ComicNewsUIState(
    val header: ComicNewsHeaderUIModel = ComicNewsHeaderUIModel(totalCount = null, newCount = 0),
    val content: ComicNewsContentUIState = ComicNewsContentUIState.Loading,
)

sealed interface ComicNewsContentUIState {
    /** Design state 1. */
    data object Loading : ComicNewsContentUIState

    /** Design states 2 to 6. */
    data class Books(
        /** Never empty, unique ids. */
        val books: List<ComicNewsBookUIModel>,
        /** 0-based (ADR-014). */
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : ComicNewsContentUIState

    /** Design state 9. */
    data object Empty : ComicNewsContentUIState

    /** Design state 10. */
    data object ListUnavailable : ComicNewsContentUIState

    /** Design states 7 and 8. */
    data class Error(val error: ErrorUIModel) : ComicNewsContentUIState
}
