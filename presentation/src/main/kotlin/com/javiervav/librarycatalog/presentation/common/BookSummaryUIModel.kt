package com.javiervav.librarycatalog.presentation.common

data class BookSummaryUIModel(
    val id: String,
    val title: String,
    /** Null if the record has no author. */
    val firstAuthor: String?,
    /** Design: "{first author} y otros". */
    val hasMoreAuthors: Boolean,
    val year: String?,
    val isAvailable: Boolean,
    /** Valid ISBN-13 for the cover, or null (no cover). */
    val coverIsbn: String?,
    /** Rede local record for the cover, non-null only if coverIsbn is null. */
    val localCoverId: String?,
)
