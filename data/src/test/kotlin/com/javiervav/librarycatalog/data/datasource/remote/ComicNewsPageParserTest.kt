package com.javiervav.librarycatalog.data.datasource.remote

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.jsoup.Jsoup

class ComicNewsPageParserTest {

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "Missing $name" }
            .use { it.readBytes().toString(Charsets.UTF_8) }

    /** Invented HTML with the structure of the real list page. */
    private fun shelves(content: String): String =
        """<html><body><div id="usershelves">$content</div></body></html>"""

    private fun table(vararg rows: String): String =
        """<table id="listcontents"><tbody>${rows.joinToString("")}</tbody></table>"""

    private fun row(
        id: String = "1",
        title: String = "A title",
        extra: String = "",
    ): String =
        """<tr><td class="bibliocol">""" +
            """<a class="title" href="/cgi-bin/koha/opac-detail.pl?biblionumber=$id">$title</a>""" +
            """$extra</td></tr>"""

    /** Notice that the real page always shows to anonymous visitors. */
    private val logInNotice =
        """<div class="alert alert-info"><a href="/cgi-bin/koha/opac-user.pl">Ingrese</a>""" +
            """ para crear novas listas.</div>"""

    /** Invented after the community template of Koha. */
    private val emptyListNotice =
        """<div class="alert alert-info">This list is empty. """ +
            """<a href="/cgi-bin/koha/opac-main.pl">Home</a></div>"""

    private fun assertEmptyPage(html: String) {
        val page = parseComicNewsPage(html)

        assertEquals(emptyList(), page.rows)
        assertFalse(page.hasNextPage)
    }

    @Test
    fun `real first page gives its twenty rows and a next page`() {
        val page = parseComicNewsPage(fixture("comic-news-page-1.html"))

        assertEquals(20, page.rows.size)
        assertEquals("2212794", page.rows.first().biblionumber)
        assertEquals("2209262", page.rows.last().biblionumber)
        assertTrue(page.hasNextPage)
    }

    @Test
    fun `real first page reads the data of each row`() {
        val rows = parseComicNewsPage(fixture("comic-news-page-1.html")).rows

        val first = rows.first()
        assertTrue(first.title.startsWith("Vidas con nombre : historias Reales"))
        assertTrue(first.title.endsWith("/ Almudena Ariza, Fermín Solís"))
        assertEquals("Ariza, Almudena", first.author)
        assertEquals(listOf("9788419981400"), first.isbns)
        assertTrue(rows.all { it.isbns.isNotEmpty() })
        assertFalse(rows.any { it.hasLocalCoverSlot })
    }

    @Test
    fun `real last page has no next page`() {
        val page = parseComicNewsPage(fixture("comic-news-last-page.html"))

        assertEquals(
            listOf("2194452", "2194451", "2194269"),
            page.rows.map { it.biblionumber },
        )
        assertFalse(page.hasNextPage)
    }

    @Test
    fun `a row without author or isbn is kept`() {
        val row = parseComicNewsPage(shelves(table(row()))).rows.single()

        assertNull(row.author)
        assertEquals(emptyList(), row.isbns)
        assertFalse(row.hasLocalCoverSlot)
    }

    @Test
    fun `takes the first non blank author`() {
        val authors = """<a class="author"> </a><a class="author">Doe, Jane</a>""" +
            """<a class="author">Roe, John</a>"""

        val row = parseComicNewsPage(shelves(table(row(extra = authors)))).rows.single()

        assertEquals("Doe, Jane", row.author)
    }

    @Test
    fun `notes the local cover slot`() {
        val html = shelves(table(row(extra = """<span id="local-thumbnail1"></span>""")))

        assertTrue(parseComicNewsPage(html).rows.single().hasLocalCoverSlot)
    }

    @Test
    fun `skips a row without title or biblionumber`() {
        val html = shelves(table(row(id = "1", title = " "), row(id = ""), row(id = "3")))

        assertEquals(listOf("3"), parseComicNewsPage(html).rows.map { it.biblionumber })
    }

    @Test
    fun `a table with every row skipped is a source error`() {
        assertFailsWith<SourceException> {
            parseComicNewsPage(shelves(table(row(title = " "))))
        }
    }

    @Test
    fun `a page without the list container is a source error`() {
        assertFailsWith<SourceException> {
            parseComicNewsPage("<html><body>${table(row())}</body></html>")
        }
    }

    @Test
    fun `the error notice means the list is unavailable`() {
        val html = shelves(
            """<div class="alert alert-danger">No such list</div>""" + logInNotice,
        )

        assertFailsWith<ListUnavailableException> { parseComicNewsPage(html) }
    }

    @Test
    fun `the empty list notice means an empty page`() {
        assertEmptyPage(shelves(emptyListNotice))
    }

    @Test
    fun `the empty list notice is found next to the log in one`() {
        assertEmptyPage(shelves(emptyListNotice + logInNotice))
    }

    @Test
    fun `the log in notice alone is a source error`() {
        assertFailsWith<SourceException> { parseComicNewsPage(shelves(logInNotice)) }
    }

    @Test
    fun `an informative notice without a link is a source error`() {
        val html = shelves("""<div class="alert alert-info">Empty</div>""")

        assertFailsWith<SourceException> { parseComicNewsPage(html) }
    }

    @Test
    fun `a home link outside an informative notice is a source error`() {
        val html = shelves("""<a href="/cgi-bin/koha/opac-main.pl">Home</a>""" + logInNotice)

        assertFailsWith<SourceException> { parseComicNewsPage(html) }
    }

    @Test
    fun `real pages without their table are a source error`() {
        listOf("comic-news-page-1.html", "comic-news-last-page.html").forEach { name ->
            val document = Jsoup.parse(fixture(name))
            document.select("table#listcontents").remove()

            assertFailsWith<SourceException>(name) { parseComicNewsPage(document.outerHtml()) }
        }
    }

    @Test
    fun `a container without table or notice is a source error`() {
        assertFailsWith<SourceException> { parseComicNewsPage(shelves("<h3>List</h3>")) }
    }

    @Test
    fun `the page of the server filter is a source error`() {
        val html = """<html><head><title>Redirecting</title></head>""" +
            """<body><form method="post"><noscript>Enable JavaScript</noscript></form></body></html>"""

        assertFailsWith<SourceException> { parseComicNewsPage(html) }
    }
}
