package com.javiervav.librarycatalog.presentation.booklist

import java.io.Serializable

/** Oldest year that can be typed (filtro-tematicas.md, section 6). The newest is the current one. */
internal const val MIN_FILTER_YEAR = 1900

private const val YEAR_LENGTH = 4

/** The year chip chosen in the panel. */
internal enum class YearChoice { ANY, LAST_TWO, LAST_FIVE, CUSTOM }

/** The two year fields, in screen order. */
internal enum class YearField { FROM, TO }

enum class YearError { NOT_FOUR_DIGITS, OUT_OF_RANGE, BEFORE_FROM }

/** Errors of the two year fields. */
data class YearErrors(val from: YearError?, val to: YearError?)

/**
 * Errors of what is typed in the year fields. An empty field is valid, and the order of the two is
 * only checked between two valid years.
 */
internal fun validateYears(from: String, to: String, currentYear: Int): YearErrors {
    val fromError = yearError(from, currentYear)
    val toError = yearError(to, currentYear)
    val bothValid = fromError == null && toError == null && from.isNotEmpty() && to.isNotEmpty()
    return if (bothValid && from.toInt() > to.toInt()) {
        YearErrors(from = null, to = YearError.BEFORE_FROM)
    } else {
        YearErrors(from = fromError, to = toError)
    }
}

private fun yearError(text: String, currentYear: Int): YearError? {
    if (text.isEmpty()) return null
    val year = text.toIntOrNull()
    return when {
        text.length != YEAR_LENGTH || year == null -> YearError.NOT_FOUR_DIGITS
        year !in MIN_FILTER_YEAR..currentYear -> YearError.OUT_OF_RANGE
        else -> null
    }
}

/**
 * What a year field holds after an edit that would leave [proposed] in it: its first four digits.
 * A field with four digits and nothing selected takes no more and keeps [original].
 */
internal fun acceptedYear(original: String, hadSelection: Boolean, proposed: String): String {
    val digits = proposed.filter { it in '0'..'9' }
    val wasFull = original.length == YEAR_LENGTH && !hadSelection
    return if (wasFull && digits.length > YEAR_LENGTH) original else digits.take(YEAR_LENGTH)
}

/** Choices of the panel before "Aplicar". The typed years live in the text fields. */
internal data class FilterDraft(
    val origin: ComicOriginUIModel? = null,
    val years: YearChoice = YearChoice.ANY,
    val audience: ComicAudienceUIModel? = null,
    val age: ChildrenAgeUIModel? = null,
    val onlyAvailable: Boolean = false,
) : Serializable

/** The panel opens with what is applied. */
internal fun BookListFilterUIModel.toDraft(): FilterDraft = FilterDraft(
    origin = origin,
    years = when (years) {
        YearFilterUIModel.Any -> YearChoice.ANY
        YearFilterUIModel.LastTwo -> YearChoice.LAST_TWO
        YearFilterUIModel.LastFive -> YearChoice.LAST_FIVE
        is YearFilterUIModel.Custom -> YearChoice.CUSTOM
    },
    audience = audience,
    age = age,
    onlyAvailable = onlyAvailable,
)

/** What the "Desde" field shows when the panel opens. */
internal val YearFilterUIModel.typedFrom: String
    get() = (this as? YearFilterUIModel.Custom)?.from?.toString().orEmpty()

/** What the "Hasta" field shows when the panel opens. */
internal val YearFilterUIModel.typedTo: String
    get() = (this as? YearFilterUIModel.Custom)?.to?.toString().orEmpty()

/** [from] and [to] only count with the years chosen by hand. */
internal fun YearChoice.toFilter(from: String, to: String): YearFilterUIModel = when (this) {
    YearChoice.ANY -> YearFilterUIModel.Any
    YearChoice.LAST_TWO -> YearFilterUIModel.LastTwo
    YearChoice.LAST_FIVE -> YearFilterUIModel.LastFive
    YearChoice.CUSTOM -> YearFilterUIModel.Custom(from = from.toIntOrNull(), to = to.toIntOrNull())
}

/**
 * The filter the panel applies. With the years chosen by hand, [from] and [to] must have no error,
 * and both empty is no limit.
 */
internal fun FilterDraft.toFilter(from: String, to: String): BookListFilterUIModel =
    BookListFilterUIModel(
        origin = origin,
        years = years.toFilter(from, to),
        audience = audience,
        age = age,
        onlyAvailable = onlyAvailable,
    ).normalized()

/** First field whose error stops "Aplicar". Null: none, or the years are not chosen by hand. */
internal fun firstWrongField(choice: YearChoice, errors: YearErrors): YearField? = when {
    choice != YearChoice.CUSTOM -> null
    errors.from != null -> YearField.FROM
    errors.to != null -> YearField.TO
    else -> null
}

/**
 * Which year fields show their error: only after being left or after "Aplicar", never while typing
 * for the first time.
 */
internal data class ReportedYears(val from: Boolean = false, val to: Boolean = false) : Serializable

/** [field] was left. "Before from" is about both fields, so leaving either one shows it. */
internal fun ReportedYears.afterLeaving(field: YearField, errors: YearErrors): ReportedYears {
    val leftTo = field == YearField.TO || errors.to == YearError.BEFORE_FROM
    return ReportedYears(
        from = from || (field == YearField.FROM && errors.from != null),
        to = to || (leftTo && errors.to != null),
    )
}

/** Every field with an error shows it, as after "Aplicar". */
internal fun YearErrors.allReported(): ReportedYears =
    ReportedYears(from = from != null, to = to != null)

/** A corrected field is forgotten: typing in it again shows nothing until it is left. */
internal fun ReportedYears.withoutCorrected(errors: YearErrors): ReportedYears =
    ReportedYears(from = from && errors.from != null, to = to && errors.to != null)

/** The errors to show. */
internal fun YearErrors.only(reported: ReportedYears): YearErrors =
    YearErrors(from = from.takeIf { reported.from }, to = to.takeIf { reported.to })
