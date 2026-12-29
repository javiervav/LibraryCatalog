package com.javiervav.librarycatalog.domain.model

/** One page of the comic news list for infinite scroll. */
data class ComicNewsPageModel(val books: List<ComicNewsBookModel>, val hasMore: Boolean)
