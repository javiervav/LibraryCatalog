package com.javiervav.librarycatalog.data.model

private const val ISBN_10_LENGTH = 10
private const val ISBN_13_LENGTH = 13
private const val ISBN_10_MODULUS = 11
private const val ISBN_13_MODULUS = 10
private const val ISBN_10_CHECK_X_VALUE = 10
private const val ISBN_13_ODD_WEIGHT = 1
private const val ISBN_13_EVEN_WEIGHT = 3
private const val ISBN_13_PREFIX_978 = "978"
private const val ISBN_13_PREFIX_979 = "979"

/** Returns the valid ISBN-13, or null if [raw] is not a valid ISBN-10/ISBN-13. */
internal fun normalizeCoverIsbn(raw: String?): String? {
    val compact = raw?.filterNot { it.isWhitespace() || it == '-' }?.uppercase()
    val isbn13 = when (compact?.length) {
        ISBN_10_LENGTH -> compact.takeIf(::isValidIsbn10)?.let(::isbn10ToIsbn13)
        ISBN_13_LENGTH -> compact.takeIf(::isValidIsbn13)
        else -> null
    }
    return isbn13
}

/** The single cover switch (exit plan, ADR-048 point 9). false = no cover ISBN anywhere. */
internal const val COVERS_ENABLED: Boolean = true

private val ISBN_CANDIDATE_REGEX = Regex("^[0-9Xx-]+")

/**
 * Leading ISBN-like run of [raw] after trimming: characters '0'..'9', '-', 'X' or 'x', up to the
 * first other character. "84-8431-310-7 (v. 1)" -> "84-8431-310-7";
 * "978-84-15628-07-1." -> "978-84-15628-07-1"; "(v. 1) 84-..." -> null (nothing at the start).
 * Null if the run is empty. No validation here.
 */
internal fun firstIsbnCandidate(raw: String): String? =
    ISBN_CANDIDATE_REGEX.find(raw.trim())?.value

/**
 * What the conversions store in coverIsbn: if [enabled], the first value of [isbns] whose
 * firstIsbnCandidate passes normalizeCoverIsbn (in list order); else, or if none, null.
 */
internal fun coverIsbnFrom(isbns: List<String>, enabled: Boolean = COVERS_ENABLED): String? =
    if (enabled) {
        isbns.firstNotNullOfOrNull { raw -> firstIsbnCandidate(raw)?.let(::normalizeCoverIsbn) }
    } else {
        null
    }

/** Nine digits followed by a digit or X, with weighted sum (10..1) divisible by 11. */
private fun isValidIsbn10(isbn: String): Boolean {
    val body = isbn.take(ISBN_10_LENGTH - 1)
    if (!body.all { it in '0'..'9' }) return false
    val check = when (val last = isbn.last()) {
        'X' -> ISBN_10_CHECK_X_VALUE
        in '0'..'9' -> last - '0'
        else -> return false
    }
    val sum = body.foldIndexed(check) { index, acc, c -> acc + (c - '0') * (ISBN_10_LENGTH - index) }
    return sum % ISBN_10_MODULUS == 0
}

/** 978 + the first nine digits of the ISBN-10, with the ISBN-13 check digit recomputed. */
private fun isbn10ToIsbn13(isbn10: String): String {
    val body = ISBN_13_PREFIX_978 + isbn10.take(ISBN_10_LENGTH - 1)
    return body + isbn13CheckDigit(body)
}

private fun isValidIsbn13(isbn: String): Boolean {
    if (!isbn.all { it in '0'..'9' }) return false
    if (!isbn.startsWith(ISBN_13_PREFIX_978) && !isbn.startsWith(ISBN_13_PREFIX_979)) return false
    return isbn13CheckDigit(isbn.dropLast(1)) == isbn.last()
}

private fun isbn13CheckDigit(first12: String): Char {
    val sum = first12.foldIndexed(0) { index, acc, c ->
        acc + (c - '0') * if (index % 2 == 0) ISBN_13_ODD_WEIGHT else ISBN_13_EVEN_WEIGHT
    }
    return '0' + (ISBN_13_MODULUS - sum % ISBN_13_MODULUS) % ISBN_13_MODULUS
}

/** Switch for the AbeBooks fallback only (exit plan, ADR-052 point 9). COVERS_ENABLED still turns off everything. */
internal const val ABEBOOKS_COVERS_ENABLED: Boolean = true

/** Switch for the Rede's local covers only (exit plan, ADR-051 point 9). COVERS_ENABLED still turns off everything. */
internal const val LOCAL_COVERS_ENABLED: Boolean = true

/**
 * [biblionumber] if [enabled], [coverIsbn] is null, [hasLocalCoverSlot] is true and [biblionumber]
 * is non-empty and made only of the ASCII digits '0'..'9' (not Char.isDigit(), which accepts other
 * Unicode digits); else null.
 */
internal fun localCoverIdFor(
    coverIsbn: String?,
    hasLocalCoverSlot: Boolean,
    biblionumber: String,
    enabled: Boolean = COVERS_ENABLED && LOCAL_COVERS_ENABLED,
): String? =
    if (enabled && coverIsbn == null && hasLocalCoverSlot && biblionumber.isNotEmpty() &&
        biblionumber.all { it in '0'..'9' }
    ) {
        biblionumber
    } else {
        null
    }

/**
 * Cover key of a stored favorite (ADR-054, point 4), with today's rules and switches:
 * coverIsbn = normalizeCoverIsbn(stored) if [coversEnabled], else null; localCoverId =
 * localCoverIdFor(coverIsbn, hasLocalCoverSlot = (storedLocalCoverId == biblionumber), biblionumber,
 * enabled = coversEnabled && localCoversEnabled). Returns (coverIsbn, localCoverId).
 */
internal fun storedFavoriteCoverKey(
    storedCoverIsbn: String?,
    storedLocalCoverId: String?,
    biblionumber: String,
    coversEnabled: Boolean = COVERS_ENABLED,
    localCoversEnabled: Boolean = LOCAL_COVERS_ENABLED,
): Pair<String?, String?> {
    val coverIsbn = if (coversEnabled) normalizeCoverIsbn(storedCoverIsbn) else null
    val localCoverId = localCoverIdFor(
        coverIsbn = coverIsbn,
        hasLocalCoverSlot = storedLocalCoverId == biblionumber,
        biblionumber = biblionumber,
        enabled = coversEnabled && localCoversEnabled,
    )
    return coverIsbn to localCoverId
}
