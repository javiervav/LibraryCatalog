package com.javiervav.librarycatalog.domain.model

fun aBookSummaryModel(
    id: BookId = BookId("1"),
    title: String = "A title",
    authors: List<String> = listOf("An Author"),
    year: String? = "2020",
    isAvailable: Boolean = true,
): BookSummaryModel = BookSummaryModel(
    id = id,
    title = title,
    authors = authors,
    year = year,
    isAvailable = isAvailable,
)
