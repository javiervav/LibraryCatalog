package com.javiervav.librarycatalog.domain.model

/** One result of the search list. */
data class BookSummaryModel(
    val id: BookId,
    val title: String,
    val authors: List<String>, // may be empty; display decided by the designer
    val year: String?, // display text, ISBD punctuation removed (", 2020" -> "2020")
    val isAvailable: Boolean, // available copies at González Garcés
)
