package com.javiervav.librarycatalog.data.cover

private const val CEGAL_KEY_DIGITS = 12
private const val CEGAL_DIR_DIGITS = 7
private const val ISBN_13_ODD_WEIGHT = 1
private const val ISBN_13_EVEN_WEIGHT = 3
private const val ISBN_13_MODULUS = 10

/** URL prefix of the AbeBooks fallback covers (ADR-052). Only CoverResponseInterceptor requests it. */
internal const val ABEBOOKS_COVER_PREFIX: String = "https://pictures.abebooks.com/isbn/"

/** Fewer bytes than this from AbeBooks means "no cover" (prudence; today AbeBooks answers 404). */
internal const val ABEBOOKS_MIN_COVER_BYTES: Int = 1_024

private val CEGAL_COVER_PATH_REGEX = Regex("^([0-9]{$CEGAL_DIR_DIGITS})/([0-9]{$CEGAL_KEY_DIGITS})\\.gif$")

/** https://pictures.abebooks.com/isbn/{isbn13}-us.jpg from a valid ISBN-13 (no validation here). */
internal fun abeBooksCoverUrl(isbn13: String): String = "$ABEBOOKS_COVER_PREFIX$isbn13-us.jpg"

/**
 * ISBN-13 rebuilt from a CEGAL cover URL: [url] must be exactly CEGAL_COVER_PREFIX + p7 + "/" +
 * k12 + ".gif", with k12 made of 12 ASCII digits and p7 equal to the first 7 of k12; the result is
 * k12 + its recomputed ISBN-13 check digit. Null otherwise.
 */
internal fun isbn13FromCegalCoverUrl(url: String): String? {
    if (!url.startsWith(CEGAL_COVER_PREFIX)) return null
    val match = CEGAL_COVER_PATH_REGEX.matchEntire(url.removePrefix(CEGAL_COVER_PREFIX)) ?: return null
    val (directory, key) = match.destructured
    if (key.take(CEGAL_DIR_DIGITS) != directory) return null
    val sum = key.foldIndexed(0) { index, acc, c ->
        acc + (c - '0') * if (index % 2 == 0) ISBN_13_ODD_WEIGHT else ISBN_13_EVEN_WEIGHT
    }
    return key + ('0' + (ISBN_13_MODULUS - sum % ISBN_13_MODULUS) % ISBN_13_MODULUS)
}
