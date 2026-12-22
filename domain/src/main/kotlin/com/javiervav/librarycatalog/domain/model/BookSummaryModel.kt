package com.javiervav.librarycatalog.domain.model

/** One result of the search list. */
data class BookSummaryModel(
    val id: BookId,
    val title: String,
    val authors: List<String>, // may be empty; display decided by the designer
    val year: String?, // display text, ISBD punctuation removed (", 2020" -> "2020")
    val isAvailable: Boolean, // available copies at González Garcés
    /**
     * Valid ISBN-13 (13 digits, ISBN-10 converted with recomputed check digit): the first valid
     * ISBN among the result's COinS rft.isbn values, or null: none valid or covers disabled.
     * Source-neutral: the image URL is built only in :data (ADR-048, point 7; origin, ADR-050).
     */
    val coverIsbn: String?,
    /**
     * Biblionumber (BookId.value, ASCII digits only) of the record whose local catalogue cover is
     * shown, or null. Non-null only if coverIsbn is null, the page had a local cover slot and both
     * cover switches are on (ADR-051). Source-neutral: the image URL is built only in :data.
     * No default value.
     */
    val localCoverId: String?,
)
