package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.AuthorDto
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

private val DETAIL_BIBLIONUMBER_REGEX = Regex("""koha:biblionumber:(\S+)""")

/** Authority number of an author search link; the quotes are optional. */
private val AUTHORITY_NUMBER_REGEX = Regex("""[?&]q=an(?::|%3A)(?:"|%22)?(\d+)""")

/** Links of the author line, without the icons that open each authority record. */
private const val AUTHOR_LINK_SELECTOR = "h5.author > a:not(.authlink)"

/** Links of the subjects block, without the icons that open each authority record. */
private const val SUBJECT_LINK_SELECTOR = "span.results_summary.subjects a:not(.authlink)"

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
        document.select(AUTHOR_LINK_SELECTOR)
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
        hasLocalCoverSlot = document.selectFirst("div#bookcover [id=local-thumbnail-preview]") != null,
        linkedAuthors = parseLinkedAuthors(document),
        subjects = parseSubjects(document),
    )
}

private fun parseDetailBiblionumber(document: Document): String? {
    val fromInput = document.selectFirst("input[name=biblionumber]")?.attr("value")?.trim()
    if (!fromInput.isNullOrEmpty()) return fromInput
    val unapi = document.selectFirst("abbr.unapi-id")?.attr("title").orEmpty()
    return DETAIL_BIBLIONUMBER_REGEX.find(unapi)?.groupValues?.get(1)
}

/**
 * Authors linked by authority number, without their role. Links without number or name are
 * skipped; a repeated number keeps its first link.
 */
private fun parseLinkedAuthors(document: Document): List<AuthorDto> =
    document.select(AUTHOR_LINK_SELECTOR)
        .mapNotNull { link ->
            val number = AUTHORITY_NUMBER_REGEX.find(link.attr("href"))?.groupValues?.get(1)
                ?: return@mapNotNull null
            // A copy, so that the document is not modified.
            val nameOnly = link.clone()
            nameOnly.select("span.relatorcode").remove()
            val name = nameOnly.text().trim()
            if (name.isEmpty()) null else AuthorDto(authorityId = number, name = name)
        }
        .distinctBy { it.authorityId }

private fun parseSubjects(document: Document): List<String> =
    document.select(SUBJECT_LINK_SELECTOR)
        .map { it.text().trim() }
        .filter { it.isNotEmpty() }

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

private fun String?.blankToNull(): String? = this?.trim()?.ifEmpty { null }
