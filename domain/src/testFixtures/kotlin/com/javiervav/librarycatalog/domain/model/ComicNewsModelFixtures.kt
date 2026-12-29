package com.javiervav.librarycatalog.domain.model

fun aComicNewsBookModel(
    id: BookId = BookId("1"),
    title: String = "A title",
    author: String? = "Author, An",
    coverIsbn: String? = null,
    localCoverId: String? = null,
    isNew: Boolean = false,
): ComicNewsBookModel = ComicNewsBookModel(
    id = id,
    title = title,
    author = author,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
    isNew = isNew,
)
