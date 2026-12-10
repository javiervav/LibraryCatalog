package com.javiervav.librarycatalog.domain.model

/**
 * Saved copy of a favorite (ADR-033): what is always shown, also offline.
 * It carries no availability and no dates.
 */
data class FavoriteModel(
    val id: BookId,
    val title: String,
    val authors: List<String>, // may be empty
    val year: String?,
    /** González Garcés copies as of the last detail load; may be empty. */
    val shelfMarks: List<ShelfMarkModel>,
)
