package com.javiervav.librarycatalog.data.datasource.remote

import java.net.URLEncoder

/**
 * Percent-encodes [genre] as ISO-8859-1, with spaces as %20: "Cómic de terror" ->
 * "C%F3mic%20de%20terror". This is the first of the two encodings the OPAC expects; the second one
 * happens when the value is added to the URL.
 */
internal fun encodeGenre(genre: String): String =
    URLEncoder.encode(genre, Charsets.ISO_8859_1.name()).replace("+", "%20")
