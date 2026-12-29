package com.javiervav.librarycatalog.data.datasource.remote

import org.jsoup.Jsoup
import org.jsoup.parser.Parser

/**
 * Reads the biblionumbers of the RSS of a public list, in feed order and without repetitions.
 *
 * Pure function. Always uses the XML parser (the HTML one leaves `link` empty), whatever
 * Content-Type the server announced. Throws [SourceException] if there is no `rss > channel`, or
 * if there are items and none of them has a biblionumber.
 */
internal fun parseComicNewsRss(xml: String): List<String> {
    val channel = Jsoup.parse(xml, "", Parser.xmlParser()).selectFirst("rss > channel")
        ?: throw SourceException("RSS without rss > channel")
    val items = channel.select("> item")
    val ids = items.mapNotNull { item ->
        val link = item.selectFirst("> link")?.text().orEmpty()
        BIBLIONUMBER_REGEX.find(link)?.groupValues?.get(1)
    }
    if (items.isNotEmpty() && ids.isEmpty()) {
        throw SourceException("RSS with items but none has a biblionumber")
    }
    return ids.distinct()
}
