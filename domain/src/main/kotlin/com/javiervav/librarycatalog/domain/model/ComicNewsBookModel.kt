package com.javiervav.librarycatalog.domain.model

/** One book of the library's comic news list. */
data class ComicNewsBookModel(
    val id: BookId,
    /** Full text of the row, responsibility statement included. The UI shortens it. */
    val title: String,
    /** Main author as the OPAC gives it ("Surname, Name"), or null. */
    val author: String?,
    /** Same rules as BookSummaryModel (ADR-050, ADR-051). At most one of the two is not null. */
    val coverIsbn: String?,
    val localCoverId: String?,
    /** Never seen before this app launch (ADR-062). Computed when the page is loaded. */
    val isNew: Boolean,
)
