package com.javiervav.librarycatalog.domain.model

/** Detail of a book: bibliographic data and copies at the González Garcés library. */
data class BookDetailModel(
    val id: BookId,
    val title: String,
    val authors: List<String>,      // may be empty; display decided by the designer
    val year: String?,              // display text, ISBD punctuation removed
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    val copies: List<BookCopyModel>, // only copies of González Garcés
    /** Same rule as in [BookSummaryModel], from the slot inside the cover block. Independent of [isbns]. */
    val coverIsbn: String?,
)
