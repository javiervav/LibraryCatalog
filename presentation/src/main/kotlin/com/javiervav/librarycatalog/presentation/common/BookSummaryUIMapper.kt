package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.BookSummaryModel

internal fun BookSummaryModel.toUIModel(): BookSummaryUIModel = BookSummaryUIModel(
    id = id.value,
    title = title,
    firstAuthor = authors.firstOrNull(),
    hasMoreAuthors = authors.size > 1,
    year = year,
    isAvailable = isAvailable,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
)
