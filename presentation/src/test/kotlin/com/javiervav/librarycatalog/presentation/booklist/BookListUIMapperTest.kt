package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.BookOrderModel
import kotlin.test.Test
import kotlin.test.assertEquals

class BookListUIMapperTest {

    private val pairs = listOf(
        BookOrderModel.NEWEST_FIRST to BookOrderUIModel.NEWEST_FIRST,
        BookOrderModel.OLDEST_FIRST to BookOrderUIModel.OLDEST_FIRST,
        BookOrderModel.MOST_POPULAR to BookOrderUIModel.MOST_POPULAR,
    )

    @Test
    fun `every order is converted to the screen and back`() {
        assertEquals(BookOrderModel.entries, pairs.map { it.first })
        assertEquals(BookOrderUIModel.entries, pairs.map { it.second })
        for ((model, uiModel) in pairs) {
            assertEquals(uiModel, model.toUIModel())
            assertEquals(model, uiModel.toModel())
        }
    }
}
