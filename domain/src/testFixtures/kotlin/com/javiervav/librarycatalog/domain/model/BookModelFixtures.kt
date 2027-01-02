package com.javiervav.librarycatalog.domain.model

fun aBookSummaryModel(
    id: BookId = BookId("1"),
    title: String = "A title",
    authors: List<String> = listOf("An Author"),
    year: String? = "2020",
    isAvailable: Boolean = true,
    coverIsbn: String? = null,
    localCoverId: String? = null,
): BookSummaryModel = BookSummaryModel(
    id = id,
    title = title,
    authors = authors,
    year = year,
    isAvailable = isAvailable,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
)

fun aBookDetailModel(
    id: BookId = BookId("1"),
    title: String = "A title",
    authors: List<String> = listOf("An Author"),
    year: String? = "2020",
    publisher: String? = "A Publisher",
    isbns: List<String> = listOf("9781234567890"),
    summary: String? = "A summary.",
    copies: List<BookCopyModel> = listOf(
        BookCopyModel(
            status = CopyStatusModel.Available,
            callNumber = "N AUT tit",
            location = "Sala préstamo",
        ),
    ),
    coverIsbn: String? = null,
    localCoverId: String? = null,
    linkedAuthors: List<AuthorModel> = emptyList(),
    themes: Set<ComicThemeModel> = emptySet(),
    isForChildren: Boolean = false,
    childrenThemes: Set<ChildrenThemeModel> = emptySet(),
): BookDetailModel = BookDetailModel(
    id = id,
    title = title,
    authors = authors,
    year = year,
    publisher = publisher,
    isbns = isbns,
    summary = summary,
    copies = copies,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
    linkedAuthors = linkedAuthors,
    themes = themes,
    isForChildren = isForChildren,
    childrenThemes = childrenThemes,
)

fun aFavoriteModel(
    id: BookId = BookId("1"),
    title: String = "A title",
    authors: List<String> = listOf("An Author"),
    year: String? = "2020",
    shelfMarks: List<ShelfMarkModel> = listOf(
        ShelfMarkModel(callNumber = "N AUT tit", location = "Sala préstamo"),
    ),
    coverIsbn: String? = null,
    localCoverId: String? = null,
): FavoriteModel = FavoriteModel(
    id = id,
    title = title,
    authors = authors,
    year = year,
    shelfMarks = shelfMarks,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
)
