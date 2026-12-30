package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.fixture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchResultsParserTest {

    @Test
    fun `real page gives every result with biblionumber and title`() {
        val page = parseSearchResults(fixture("search-quijote.html"))

        assertEquals(18, page.results.size)
        assertEquals(page.results.size, page.results.map { it.biblionumber }.toSet().size)
        assertTrue(page.results.all { it.title.isNotBlank() })
        assertEquals("697722", page.results.first().biblionumber)
    }

    @Test
    fun `real page reads total and next page`() {
        val page = parseSearchResults(fixture("search-quijote.html"))

        assertEquals(397, page.totalCount)
        assertTrue(page.hasNextPage)
    }

    @Test
    fun `real page first result is not available at the target library`() {
        val first = parseSearchResults(fixture("search-quijote.html")).results.first()

        assertEquals(
            listOf("Glass, Bryan Jason Lee.", "Oeming, Michael Avon"),
            first.authors,
        )
        assertEquals("[2005]", first.rawDate)
        assertFalse(first.availableAtTargetLibrary)
        assertTrue(first.title.startsWith("Quijote /"))
    }

    @Test
    fun `real page second result is available at the target library`() {
        val second = parseSearchResults(fixture("search-quijote.html")).results[1]

        assertEquals("1803751", second.biblionumber)
        assertEquals(listOf("Rushdie, Salman", "Calvo, Javier"), second.authors)
        assertEquals(", 2020", second.rawDate)
        assertTrue(second.availableAtTargetLibrary)
    }

    private fun page(
        rows: String,
        total: String? = TOTAL_SENTENCE,
        pagination: String = "",
    ) = """
        <html><body>
        ${total.orEmpty()}
        $pagination
        <div class="searchresults"><table class="table">$rows</table></div>
        </body></html>
    """.trimIndent()

    private fun row(
        title: String? = "A title",
        biblionumber: String? = "42",
        extra: String = "",
    ): String {
        val href = if (biblionumber == null) {
            "/cgi-bin/koha/opac-detail.pl"
        } else {
            "/cgi-bin/koha/opac-detail.pl?biblionumber=$biblionumber"
        }
        val link = if (title == null) "" else "<a class=\"title\" href=\"$href\">$title</a>"
        return "<tr><td class=\"bibliocol\">$link $extra</td></tr>"
    }

    @Test
    fun `result without author date or availability has empty minor fields`() {
        val result = parseSearchResults(page(row())).results.single()

        assertEquals("42", result.biblionumber)
        assertEquals("A title", result.title)
        assertEquals(emptyList(), result.authors)
        assertNull(result.rawDate)
        assertFalse(result.availableAtTargetLibrary)
    }

    @Test
    fun `author link is used when COinS has no author`() {
        val extra = "<a class=\"author\" href=\"/x\">Cervantes, Miguel de</a>"

        val result = parseSearchResults(page(row(extra = extra))).results.single()

        assertEquals(listOf("Cervantes, Miguel de"), result.authors)
    }

    @Test
    fun `results without title or biblionumber are omitted`() {
        val rows = row(title = null) + row(biblionumber = null) + row(title = "  ") +
            row("Kept", "7")

        val page = parseSearchResults(page(rows))

        assertEquals(listOf("7"), page.results.map { it.biblionumber })
    }

    @Test
    fun `all results omitted is a source error`() {
        val rows = row(title = null) + row(biblionumber = null)

        assertFailsWith<SourceException> { parseSearchResults(page(rows)) }
    }

    @Test
    fun `missing total gives null total and not an error`() {
        val page = parseSearchResults(page(row(), total = null))

        assertNull(page.totalCount)
        assertEquals(1, page.results.size)
    }

    @Test
    fun `unreadable total gives null total`() {
        val total = "<p id=\"numresults\"><strong>Sen resultados.</strong></p>"

        assertNull(parseSearchResults(page(row(), total = total)).totalCount)
    }

    @Test
    fun `last page has no next page`() {
        val pagination = """
            <div class="pagination"><ul>
            <li><a href="/p?offset=0">&laquo; Anterior</a></li>
            <li><a href="/p?offset=0">1</a></li>
            <li class="active"><a href="#">2</a></li>
            </ul></div>
        """.trimIndent()

        assertFalse(parseSearchResults(page(row(), pagination = pagination)).hasNextPage)
    }

    @Test
    fun `single page without pagination has no next page`() {
        assertFalse(parseSearchResults(page(row())).hasNextPage)
    }

    @Test
    fun `author page gives thirteen rows of sixteen announced and no next page`() {
        val page = parseSearchResults(fixture("obras-an-109788.html"))

        assertEquals(13, page.results.size)
        assertEquals(16, page.totalCount)
        assertEquals(false, page.hasNextPage)
    }

    @Test
    fun `real page without results is an empty page`() {
        val page = parseSearchResults(fixture("no-results.html"))

        assertEquals(emptyList(), page.results)
        assertFalse(page.hasNextPage)
        assertEquals(0, page.totalCount)
    }

    @Test
    fun `empty numresults without results container is a source error`() {
        assertFailsWith<SourceException> {
            parseSearchResults("<html><body><p id=\"numresults\"></p></body></html>")
        }
    }

    @Test
    fun `empty html is a source error`() {
        assertFailsWith<SourceException> { parseSearchResults("") }
    }

    @Test
    fun `unrelated html is a source error`() {
        assertFailsWith<SourceException> {
            parseSearchResults("<html><body><h1>Service unavailable</h1></body></html>")
        }
    }

    @Test
    fun `page with a total but no rows is a source error`() {
        assertFailsWith<SourceException> {
            parseSearchResults(
                "<html><body>$TOTAL_SENTENCE</body></html>",
            )
        }
    }

    private companion object {
        const val TOTAL_SENTENCE =
            "<p id=\"numresults\"><strong>A súa busca xerou 3 resultados.</strong></p>"
    }

    @Test
    fun `keyword page gives twenty results with biblionumber and title, total and next page`() {
        val page = parseSearchResults(fixture("search-keyword-frank-miller.html"))

        assertEquals(20, page.results.size)
        assertEquals(page.results.size, page.results.map { it.biblionumber }.toSet().size)
        assertTrue(page.results.all { it.biblionumber.isNotBlank() && it.title.isNotBlank() })
        assertEquals(53, page.totalCount)
        assertTrue(page.hasNextPage)
    }

    @Test
    fun `keyword page gives the COinS ISBNs of each row, raw`() {
        val results = parseSearchResults(fixture("search-keyword-frank-miller.html")).results

        assertEquals(listOf("84-9814-492-2"), results[0].isbns)
        assertEquals(listOf("84-8914-219-9"), results[1].isbns) // local-thumbnail2, invalid check digit
        assertEquals(listOf("84-8431-151-1"), results[2].isbns)
        assertEquals(listOf("978-84-96874-21-3 (v.1)"), results[5].isbns) // qlees-thumbnail6
    }

    @Test
    fun `quijote page keeps the ISBN of the row with a single ISBN and none for empty COinS`() {
        val results = parseSearchResults(fixture("search-quijote.html")).results

        assertEquals(listOf("978-84-322-3637-2"), results.single { it.biblionumber == "1803751" }.isbns)
        assertEquals(emptyList(), results.single { it.biblionumber == "492216" }.isbns)
    }

    @Test
    fun `batman page gives empty ISBNs for the five rows with empty COinS and one value for the rest`() {
        val results = parseSearchResults(fixture("search-batman-caballero-maldito.html")).results

        assertEquals(17, results.size)
        val empty = results.filter { it.isbns.isEmpty() }.map { it.biblionumber }.toSet()
        assertEquals(setOf("1567555", "961610", "446580", "1247575", "446591"), empty)
        assertTrue(results.filter { it.isbns.isNotEmpty() }.all { it.isbns.size == 1 })
        assertEquals(listOf("84-8431-310-7 (v. 1)"), results.single { it.biblionumber == "446555" }.isbns)
        assertEquals(listOf("84-8431-474-X"), results.single { it.biblionumber == "446576" }.isbns)
    }

    @Test
    fun `row without COinS gives no ISBNs and not an error`() {
        val result = parseSearchResults(page(row())).results.single()

        assertEquals(emptyList(), result.isbns)
    }

    @Test
    fun `COinS ISBNs are URL-decoded and blank ones dropped`() {
        val coins = "<span class=\"Z3988\" title=\"ctx_ver=Z39.88&amp;amp;rft.isbn=84-8431-310-7+(v.+1)" +
            "&amp;amp;rft.isbn=&amp;amp;rft.isbn=978-84-15628-07-1\"></span>"

        val result = parseSearchResults(page(row(extra = coins))).results.single()

        assertEquals(listOf("84-8431-310-7 (v. 1)", "978-84-15628-07-1"), result.isbns)
    }

    @Test
    fun `batman page reads the local slot in the five rows without ISBN and in no other`() {
        val results = parseSearchResults(fixture("search-batman-caballero-maldito.html")).results

        val withSlot = results.filter { it.hasLocalCoverSlot }.map { it.biblionumber }.toSet()
        assertEquals(setOf("1567555", "961610", "446580", "1247575", "446591"), withSlot)
        assertEquals(12, results.count { !it.hasLocalCoverSlot })
    }

    @Test
    fun `keyword page reads the local slot in three rows and in no other`() {
        val results = parseSearchResults(fixture("search-keyword-frank-miller.html")).results

        val withSlot = results.filter { it.hasLocalCoverSlot }.map { it.biblionumber }.toSet()
        assertEquals(setOf("610143", "1220971", "1220942"), withSlot)
        assertEquals(17, results.count { !it.hasLocalCoverSlot })
    }

    @Test
    fun `local slot outside the row is ignored`() {
        val outside = "<tr><td><span id=\"local-thumbnail9\"></span></td></tr>"

        val result = parseSearchResults(page(row() + outside)).results.single()

        assertFalse(result.hasLocalCoverSlot)
    }

    @Test
    fun `local slot is found whatever its class`() {
        val slot = "<span id=\"local-thumbnail1\" class=\"x y\"></span>"

        val result = parseSearchResults(page(row(extra = slot))).results.single()

        assertTrue(result.hasLocalCoverSlot)
    }

    @Test
    fun `slot of another cover provider is not a local slot`() {
        val slot = "<span id=\"qlees-thumbnail1\"></span>"

        val result = parseSearchResults(page(row(extra = slot))).results.single()

        assertFalse(result.hasLocalCoverSlot)
    }
}
