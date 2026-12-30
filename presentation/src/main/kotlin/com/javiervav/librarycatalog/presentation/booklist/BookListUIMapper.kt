package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.BookOrderModel

internal fun BookOrderModel.toUIModel(): BookOrderUIModel = when (this) {
    BookOrderModel.NEWEST_FIRST -> BookOrderUIModel.NEWEST_FIRST
    BookOrderModel.OLDEST_FIRST -> BookOrderUIModel.OLDEST_FIRST
    BookOrderModel.MOST_POPULAR -> BookOrderUIModel.MOST_POPULAR
}

internal fun BookOrderUIModel.toModel(): BookOrderModel = when (this) {
    BookOrderUIModel.NEWEST_FIRST -> BookOrderModel.NEWEST_FIRST
    BookOrderUIModel.OLDEST_FIRST -> BookOrderModel.OLDEST_FIRST
    BookOrderUIModel.MOST_POPULAR -> BookOrderModel.MOST_POPULAR
}
