package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.ComicNewsPageDto
import com.javiervav.librarycatalog.data.model.ComicNewsRowDto
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

/** Matched by the link, not by the text, so it does not depend on the language. */
private const val EMPTY_LIST_NOTICE = "div.alert-info a[href*=opac-main.pl]"

/**
 * Parses a public list page of the OPAC (opac-shelves.pl, ADR-060).
 *
 * Pure function. Throws [ListUnavailableException] if the OPAC says the list is not available,
 * and [SourceException] if the expected structure is missing or every row lacks title or
 * biblionumber. Without a table, the list is empty only if the page carries the empty list notice,
 * an informative one linking to opac-main.pl; any other informative notice (the page always asks
 * anonymous visitors to log in) is ignored. The empty and unavailable notices come from the
 * community template of Koha and have not been seen on this server.
 */
internal fun parseComicNewsPage(html: String): ComicNewsPageDto {
    val document = Jsoup.parse(html)
    val shelves = document.selectFirst("div#usershelves")
        ?: throw SourceException("List page without the list container")
    val table = shelves.selectFirst("table#listcontents")

    if (table == null) {
        // Order matters: the error notice wins over the empty list one.
        if (shelves.selectFirst("div.alert-danger") != null) {
            throw ListUnavailableException("The OPAC reports that the list is not available")
        }
        if (shelves.selectFirst(EMPTY_LIST_NOTICE) != null) {
            return ComicNewsPageDto(rows = emptyList(), hasNextPage = false)
        }
        throw SourceException("List page without the expected structure")
    }

    val rows = table.select("td.bibliocol").mapNotNull { parseRow(it) }
    if (rows.isEmpty()) {
        throw SourceException("List table without any row with title and biblionumber")
    }
    return ComicNewsPageDto(
        rows = rows,
        hasNextPage = document.selectFirst("div.pages a[rel=next]") != null,
    )
}

private fun parseRow(row: Element): ComicNewsRowDto? {
    val titleLink = row.selectFirst("a.title") ?: return null
    val title = titleLink.text().trim()
    val biblionumber = BIBLIONUMBER_REGEX.find(titleLink.attr("href"))?.groupValues?.get(1)
    if (title.isEmpty() || biblionumber.isNullOrEmpty()) return null

    val coins = parseCoins(row.selectFirst("span.Z3988")?.attr("title").orEmpty())
    return ComicNewsRowDto(
        biblionumber = biblionumber,
        title = title,
        author = row.select("a.author").map { it.text().trim() }.firstOrNull { it.isNotEmpty() },
        isbns = coins["rft.isbn"].orEmpty(),
        hasLocalCoverSlot = row.selectFirst("span[id^=local-thumbnail]") != null,
    )
}
