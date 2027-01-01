package com.javiervav.librarycatalog.presentation.booklist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FilterPanelLogicTest {

    private fun validate(from: String, to: String) = validateYears(from, to, currentYear = 2027)

    private val noErrors = YearErrors(from = null, to = null)
    private val beforeFrom = YearErrors(from = null, to = YearError.BEFORE_FROM)

    private fun custom(from: Int?, to: Int?) =
        BookListFilterUIModel(years = YearFilterUIModel.Custom(from = from, to = to))

    private fun applied(from: String, to: String) =
        FilterDraft(years = YearChoice.CUSTOM).toFilter(from, to)

    // Valid cases of the design (filtro-tematicas.md, section 6).

    @Test
    fun `two empty years have no error and limit nothing`() {
        assertEquals(noErrors, validate("", ""))
        assertEquals(BookListFilterUIModel(), applied("", ""))
    }

    @Test
    fun `only from is a lower limit`() {
        assertEquals(noErrors, validate("2015", ""))
        assertEquals(custom(from = 2015, to = null), applied("2015", ""))
    }

    @Test
    fun `only to is an upper limit`() {
        assertEquals(noErrors, validate("", "2010"))
        assertEquals(custom(from = null, to = 2010), applied("", "2010"))
    }

    @Test
    fun `both ends make a range`() {
        assertEquals(noErrors, validate("2015", "2020"))
        assertEquals(custom(from = 2015, to = 2020), applied("2015", "2020"))
    }

    @Test
    fun `the same year twice is that year alone`() {
        assertEquals(noErrors, validate("2019", "2019"))
        assertEquals(custom(from = 2019, to = 2019), applied("2019", "2019"))
    }

    // Errors of the design.

    @Test
    fun `less than four digits is an error in either field`() {
        for (text in listOf("2", "20", "201")) {
            assertEquals(
                YearErrors(YearError.NOT_FOUR_DIGITS, YearError.NOT_FOUR_DIGITS),
                validate(text, text),
            )
        }
    }

    @Test
    fun `a year before 1900 or after the current one is out of range`() {
        assertEquals(
            YearErrors(YearError.OUT_OF_RANGE, YearError.OUT_OF_RANGE),
            validate("1899", "2028"),
        )
        assertEquals(noErrors, validate("1900", "2027"))
    }

    @Test
    fun `from after to is an error under to`() {
        assertEquals(beforeFrom, validate("2020", "2015"))
    }

    @Test
    fun `the order is only checked between two valid years`() {
        assertEquals(YearErrors(YearError.OUT_OF_RANGE, null), validate("2050", "2015"))
        assertEquals(YearErrors(null, YearError.NOT_FOUR_DIGITS), validate("2020", "201"))
    }

    // Typing.

    @Test
    fun `only digits are taken`() {
        assertEquals("201", acceptedYear("20", hadSelection = false, proposed = "201"))
        assertEquals("20", acceptedYear("20", hadSelection = false, proposed = "20."))
        assertEquals("20", acceptedYear("20", hadSelection = false, proposed = "2-0"))
    }

    @Test
    fun `a paste keeps its first four digits`() {
        assertEquals("2015", acceptedYear("", hadSelection = false, proposed = "2015-2020"))
        assertEquals("1999", acceptedYear("2015", hadSelection = true, proposed = "19992000"))
    }

    @Test
    fun `a full field takes nothing more`() {
        assertEquals("2015", acceptedYear("2015", hadSelection = false, proposed = "20153"))
        assertEquals("2015", acceptedYear("2015", hadSelection = false, proposed = "29015"))
        assertEquals("201", acceptedYear("2015", hadSelection = false, proposed = "201"))
    }

    // The draft of the panel.

    @Test
    fun `the panel opens with the applied filter and applies it unchanged`() {
        val filters = listOf(
            BookListFilterUIModel(),
            BookListFilterUIModel(
                origin = ComicOriginUIModel.MANGA,
                years = YearFilterUIModel.LastTwo,
                audience = ComicAudienceUIModel.TEEN,
                onlyAvailable = true,
            ),
            BookListFilterUIModel(years = YearFilterUIModel.LastFive),
            BookListFilterUIModel(age = ChildrenAgeUIModel.FROM_9_TO_13),
            custom(from = 2015, to = null),
            custom(from = null, to = 2010),
            custom(from = 2015, to = 2020),
        )

        for (filter in filters) {
            assertEquals(
                filter,
                filter.toDraft().toFilter(filter.years.typedFrom, filter.years.typedTo),
            )
        }
    }

    @Test
    fun `typed years do not count with another year chip`() {
        val draft = FilterDraft(years = YearChoice.LAST_FIVE)

        assertEquals(
            BookListFilterUIModel(years = YearFilterUIModel.LastFive),
            draft.toFilter(from = "2015", to = "201"),
        )
        assertNull(firstWrongField(draft.years, validate("201", "2050")))
    }

    @Test
    fun `the first wrong field stops the typed years`() {
        fun wrong(from: String, to: String) =
            firstWrongField(YearChoice.CUSTOM, validate(from, to))

        assertEquals(YearField.FROM, wrong("201", "2050"))
        assertEquals(YearField.TO, wrong("2015", "2050"))
        assertEquals(YearField.TO, wrong("2020", "2015"))
        assertNull(wrong("2015", ""))
    }

    // When the errors show.

    @Test
    fun `no error shows while a field is typed for the first time`() {
        val errors = validate("201", "")

        assertEquals(noErrors, errors.only(ReportedYears()))
    }

    @Test
    fun `leaving a field shows its error and not the one of the other`() {
        val errors = validate("201", "20")

        assertEquals(
            YearErrors(YearError.NOT_FOUR_DIGITS, null),
            errors.only(ReportedYears().afterLeaving(YearField.FROM, errors)),
        )
        assertEquals(
            YearErrors(null, YearError.NOT_FOUR_DIGITS),
            errors.only(ReportedYears().afterLeaving(YearField.TO, errors)),
        )
    }

    @Test
    fun `leaving either field shows that to is before from`() {
        val errors = validate("2020", "2015")

        for (field in YearField.entries) {
            assertEquals(beforeFrom, errors.only(ReportedYears().afterLeaving(field, errors)))
        }
    }

    @Test
    fun `apply shows every error`() {
        val errors = validate("201", "2050")

        assertEquals(errors, errors.only(errors.allReported()))
    }

    @Test
    fun `a corrected field shows nothing again until it is left`() {
        val reported = validate("201", "2050").allReported()

        val corrected = reported.withoutCorrected(validate("2015", "2050"))

        assertEquals(ReportedYears(from = false, to = true), corrected)
        assertEquals(
            YearErrors(null, YearError.OUT_OF_RANGE),
            validate("201", "2050").only(corrected),
        )
    }
}
