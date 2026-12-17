package com.javiervav.librarycatalog.data.cover

private const val KEY_LENGTH = 12
private const val PREFIX_LENGTH = 7

/** The only URL prefix the image client may request (ADR-048, point 1). */
internal const val CEGAL_COVER_PREFIX: String = "https://static.cegal.es/imagenes/marcadas/"

/**
 * https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif from a valid ISBN-13: k12 is the
 * first 12 digits (no check digit) and p7 the first 7 of them.
 */
internal fun cegalCoverUrl(isbn13: String): String {
    val key = isbn13.take(KEY_LENGTH)
    return "$CEGAL_COVER_PREFIX${key.take(PREFIX_LENGTH)}/$key.gif"
}
