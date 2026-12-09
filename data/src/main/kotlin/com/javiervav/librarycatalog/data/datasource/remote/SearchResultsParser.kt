package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.SearchResultDto
import java.net.URLDecoder
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Visible name fragment that identifies the target library (Biblioteca Pública Miguel González
 * Garcés) in the availability block. The list only exposes names, not codes (koha-opac.md).
 */
private const val TARGET_LIBRARY_NAME = "Miguel González Garcés"

private val BIBLIONUMBER_REGEX = Regex("""[?&]biblionumber=([^&#\s]+)""")
private val TOTAL_REGEX = Regex("""\d+(?:[.,]\d{3})*""")
private val KEV_SEPARATOR_REGEX = Regex("&(?:amp;)?")

/**
 * Parses an OPAC search results page (opac-search.pl).
 *
 * Pure function. Throws [SourceException] if the expected structure is missing, or if the page
 * has results and all of them lack critical data (title or biblionumber).
 */
internal fun parseSearchResults(html: String): SearchPageDto {
    val document = Jsoup.parse(html)
    val totalCount = parseTotalCount(document)
    val rows = document.select("div.searchresults td.bibliocol")

    if (rows.isEmpty()) {
        if (!isEmptySearchPage(document)) {
            throw SourceException("Search page without the expected results structure")
        }
        return SearchPageDto(results = emptyList(), hasNextPage = false, totalCount = 0)
    }

    val results = rows.mapNotNull { parseResult(it) }
    if (results.isEmpty()) {
        throw SourceException("Search page with results but none has title and biblionumber")
    }
    return SearchPageDto(
        results = results,
        hasNextPage = hasNextPage(document),
        totalCount = totalCount,
    )
}

/**
 * An empty search (real page saved by the user, no-results.html) has the results container
 * `#userresults`, an empty `#numresults` paragraph and no `div.searchresults` table. All three
 * are required so that a broken or unrelated page is not mistaken for an empty search.
 */
private fun isEmptySearchPage(document: Document): Boolean {
    val numResults = document.selectFirst("p#numresults") ?: return false
    return numResults.text().isBlank() &&
        document.selectFirst("div#userresults") != null &&
        document.selectFirst("div.searchresults") == null
}

private fun parseResult(row: Element): SearchResultDto? {
    val titleLink = row.selectFirst("a.title") ?: return null
    val title = titleLink.text().trim()
    val biblionumber = BIBLIONUMBER_REGEX.find(titleLink.attr("href"))?.groupValues?.get(1)
    if (title.isEmpty() || biblionumber.isNullOrEmpty()) return null

    val coins = parseCoins(row.selectFirst("span.Z3988")?.attr("title").orEmpty())
    val authors = coins["rft.au"].orEmpty().ifEmpty {
        row.select("a.author").map { it.text().trim() }.filter { it.isNotEmpty() }
    }
    return SearchResultDto(
        biblionumber = biblionumber,
        title = title,
        authors = authors,
        rawDate = coins["rft.date"]?.firstOrNull(),
        availableAtTargetLibrary = isAvailableAtTargetLibrary(row),
    )
}

private fun isAvailableAtTargetLibrary(row: Element): Boolean =
    row.select("span.results_summary > span.available > span").any {
        it.text().contains(TARGET_LIBRARY_NAME)
    }

/**
 * Reads the COinS KEV string. The attribute is double escaped (`&amp;amp;`), so after HTML
 * decoding the separator is a literal `&amp;`. Returns non-blank values per key, URL-decoded.
 */
internal fun parseCoins(kev: String): Map<String, List<String>> =
    kev.split(KEV_SEPARATOR_REGEX)
        .mapNotNull { pair ->
            val separator = pair.indexOf('=')
            if (separator <= 0) return@mapNotNull null
            val value = urlDecode(pair.substring(separator + 1)).trim()
            if (value.isEmpty()) null else pair.substring(0, separator) to value
        }
        .groupBy({ it.first }, { it.second })

private fun urlDecode(value: String): String =
    try {
        URLDecoder.decode(value, "UTF-8")
    } catch (_: IllegalArgumentException) {
        value
    }

/** The total sentence is language dependent: only its first number is read. */
private fun parseTotalCount(document: Document): Int? {
    val sentence = document.selectFirst("#numresults strong")?.text() ?: return null
    val digits = TOTAL_REGEX.find(sentence)?.value?.filter { it.isDigit() }
    return digits?.toIntOrNull()
}

/** There is a next page when the active page item in the pagination has a following item. */
private fun hasNextPage(document: Document): Boolean =
    document.selectFirst("div.pagination li.active")?.nextElementSibling() != null
