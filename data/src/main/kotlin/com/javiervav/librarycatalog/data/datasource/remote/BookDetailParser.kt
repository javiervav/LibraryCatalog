package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

private val DETAIL_BIBLIONUMBER_REGEX = Regex("""koha:biblionumber:(\S+)""")

/**
 * Parses an OPAC detail page (opac-detail.pl). It is the only detail parser: the detail screen
 * and the single-result search (ADR-030) both use it.
 *
 * Pure function. Throws [SourceException] if the page has no title (`h1.title`) or no
 * biblionumber, which also covers empty, malformed and unrelated HTML. A page without a copies
 * table gives an empty item list. Rows without a home library are skipped.
 */
internal fun parseBookDetail(html: String): BookDetailDto {
    val document = Jsoup.parse(html)

    val title = document.selectFirst("h1.title")?.text()?.trim().orEmpty()
    if (title.isEmpty()) throw SourceException("Detail page without title")
    val biblionumber = parseDetailBiblionumber(document)
        ?: throw SourceException("Detail page without biblionumber")

    val coins = parseCoins(document.selectFirst("span.Z3988")?.attr("title").orEmpty())
    val authors = coins["rft.au"].orEmpty().ifEmpty {
        document.select("h5.author > a:not(.authlink)")
            .map { it.text().trim() }
            .filter { it.isNotEmpty() }
    }
    val isbns = coins["rft.isbn"].orEmpty().ifEmpty {
        summaryText(document, "isbn")?.trimEnd('.', ' ')?.let { listOf(it) }.orEmpty()
    }

    return BookDetailDto(
        biblionumber = biblionumber,
        title = title,
        authors = authors,
        rawDate = coins["rft.date"]?.firstOrNull(),
        publisher = summaryText(document, "publisher"),
        isbns = isbns,
        summary = summaryText(document, "summary"),
        items = document.select("table#holdingst tr[typeof=Offer]").mapNotNull { parseItem(it) },
        coverSlotIsbn = document.selectFirst("div#bookcover span[id^=qlees-thumbnail]").coverSlotValue(),
    )
}

private fun parseDetailBiblionumber(document: Document): String? {
    val fromInput = document.selectFirst("input[name=biblionumber]")?.attr("value")?.trim()
    if (!fromInput.isNullOrEmpty()) return fromInput
    val unapi = document.selectFirst("abbr.unapi-id")?.attr("title").orEmpty()
    return DETAIL_BIBLIONUMBER_REGEX.find(unapi)?.groupValues?.get(1)
}

/** Text of `span.results_summary.{kind}` without its label, or null if absent or blank. */
private fun summaryText(document: Document, kind: String): String? {
    val span = document.selectFirst("span.results_summary.$kind")?.clone() ?: return null
    span.select("span.label").remove()
    return span.text().trim().ifEmpty { null }
}

private fun parseItem(row: Element): ItemDto? {
    // The first td.location is "Biblioteca de orixe" (home library); the second is the current location.
    val locations = row.select("td.location")
    val homeLibrary = locations.firstOrNull()
        ?.let { it.selectFirst("span span") ?: it.selectFirst("span") }
        ?.text()?.trim()
    if (homeLibrary.isNullOrEmpty()) return null

    val status = row.selectFirst("td.status span.item-status")
    return ItemDto(
        homeLibrary = homeLibrary,
        shelvingLocation = row.selectFirst("td.location span.shelvingloc")?.text().blankToNull(),
        callNumber = row.selectFirst("td.call_no")?.text().blankToNull(),
        availability = row.selectFirst("td.status link[property=availability]")
            ?.attr("href")?.substringAfterLast('/').blankToNull(),
        statusClass = status?.classNames()?.firstOrNull { it != "item-status" },
        statusLabel = status?.text().blankToNull(),
        dueDate = row.selectFirst("td.date_due")?.text().blankToNull(),
    )
}

/**
 * Raw `class` of a Qlees thumbnail slot (it holds the ISBN as the OPAC wrote it). Absent slot or
 * blank class gives null. Validation and normalisation are not done here.
 */
internal fun Element?.coverSlotValue(): String? = this?.attr("class").blankToNull()

private fun String?.blankToNull(): String? = this?.trim()?.ifEmpty { null }
