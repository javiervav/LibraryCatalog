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
    /** Same rule as in [BookSummaryModel], applied to [isbns] (ADR-050). */
    val coverIsbn: String?,
    /** Same rule as in [BookSummaryModel]. No default value. */
    val localCoverId: String?,
    /** Authors with an authority number, in catalog order, unique ids. May be empty. */
    val linkedAuthors: List<AuthorModel>,
    /**
     * Comic themes of the book. Empty for novels and for comics without any of them. The order has
     * no meaning.
     */
    val themes: Set<ComicThemeModel>,
    /** True if any copy of González Garcés is in a children's room. */
    val isForChildren: Boolean,
    /** Children's themes found in the subjects, also when [isForChildren] is false. */
    val childrenThemes: Set<ChildrenThemeModel>,
)
