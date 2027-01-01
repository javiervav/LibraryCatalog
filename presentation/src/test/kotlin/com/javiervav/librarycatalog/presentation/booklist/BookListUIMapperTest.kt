package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ComicAudienceModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicOriginModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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

    private fun years(years: YearFilterUIModel) =
        BookListFilterUIModel(years = years).toModel(currentYear = 2027).years

    @Test
    fun `no criterion is no limit`() {
        assertEquals(ComicFilterModel(), BookListFilterUIModel().toModel(currentYear = 2027))
    }

    @Test
    fun `only available is not sent to the catalog`() {
        val filter = BookListFilterUIModel(onlyAvailable = true)

        assertEquals(ComicFilterModel(), filter.toModel(currentYear = 2027))
    }

    @Test
    fun `every origin is converted`() {
        assertEquals(
            ComicOriginModel.entries,
            ComicOriginUIModel.entries.map {
                BookListFilterUIModel(origin = it).toModel(currentYear = 2027).origin
            },
        )
    }

    @Test
    fun `every audience is converted`() {
        assertEquals(
            ComicAudienceModel.entries,
            ComicAudienceUIModel.entries.map {
                BookListFilterUIModel(audience = it).toModel(currentYear = 2027).audience
            },
        )
    }

    @Test
    fun `the last years include the current one and have no upper end`() {
        assertEquals(YearRangeModel(from = 2026, to = null), years(YearFilterUIModel.LastTwo))
        assertEquals(YearRangeModel(from = 2023, to = null), years(YearFilterUIModel.LastFive))
    }

    @Test
    fun `chosen years are sent as written`() {
        assertEquals(
            YearRangeModel(from = 2015, to = 2020),
            years(YearFilterUIModel.Custom(from = 2015, to = 2020)),
        )
        assertEquals(
            YearRangeModel(from = 2015, to = null),
            years(YearFilterUIModel.Custom(from = 2015, to = null)),
        )
        assertEquals(
            YearRangeModel(from = null, to = 2010),
            years(YearFilterUIModel.Custom(from = null, to = 2010)),
        )
    }

    @Test
    fun `any year and two empty years are no limit`() {
        assertNull(years(YearFilterUIModel.Any))
        assertNull(years(YearFilterUIModel.Custom(from = null, to = null)))
    }

    @Test
    fun `no criterion is no limit in a children's list`() {
        assertEquals(
            ChildrenFilterModel(),
            BookListFilterUIModel(onlyAvailable = true).toChildrenModel(currentYear = 2027),
        )
    }

    @Test
    fun `every age is converted`() {
        assertEquals(
            ChildrenAgeModel.entries,
            ChildrenAgeUIModel.entries.map {
                BookListFilterUIModel(age = it).toChildrenModel(currentYear = 2027).age
            },
        )
    }

    @Test
    fun `a children's list is filtered by years as a comic theme is`() {
        val filter = BookListFilterUIModel(
            years = YearFilterUIModel.LastFive,
            age = ChildrenAgeUIModel.FROM_6_TO_8,
        )

        assertEquals(
            ChildrenFilterModel(
                age = ChildrenAgeModel.FROM_6_TO_8,
                years = YearRangeModel(from = 2023, to = null),
            ),
            filter.toChildrenModel(currentYear = 2027),
        )
    }
}
