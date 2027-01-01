package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.fixture
import com.javiervav.librarycatalog.data.model.AuthorDto
import com.javiervav.librarycatalog.data.model.ItemDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.jsoup.Jsoup

class BookDetailParserTest {

    private val realPage get() = fixture("detail-1803751.html")

    private fun minimalPage(
        title: String? = "<h1 class=\"title\">Un libro</h1>",
        biblionumber: String? = "<input type=\"hidden\" name=\"biblionumber\" value=\"42\">",
        body: String = "",
    ) = "<html><body>${title.orEmpty()}${biblionumber.orEmpty()}$body</body></html>"

    @Test
    fun `real page gives bibliographic data`() {
        val detail = parseBookDetail(realPage)

        assertEquals("1803751", detail.biblionumber)
        assertEquals("Quijote / Salman Rushdie ; traducción del inglés por Javier Calvo", detail.title)
        assertEquals(listOf("Rushdie, Salman", "Calvo, Javier"), detail.authors)
        assertEquals(", 2020", detail.rawDate)
        assertEquals("Barcelona : Seix Barral , 2020", detail.publisher)
        assertEquals(listOf("978-84-322-3637-2"), detail.isbns)
        assertTrue(detail.summary.orEmpty().startsWith("Inspirado pola obra de Cervantes"))
    }

    @Test
    fun `real page gives every copy in page order`() {
        val items = parseBookDetail(realPage).items

        assertEquals(13, items.size)
        assertEquals(
            ItemDto(
                homeLibrary = "Negreira – Biblioteca Pública Municipal de Negreira",
                shelvingLocation = "Sala xeral",
                callNumber = "N RUS qui",
                availability = "InStock",
                statusClass = "available",
                statusLabel = "Dispoñible",
                dueDate = null,
            ),
            items.first(),
        )
    }

    @Test
    fun `real page copy at the target library is available`() {
        val item = parseBookDetail(realPage).items
            .single { it.homeLibrary.contains("Miguel González Garcés") }

        assertEquals("A Coruña – Biblioteca Pública Miguel González Garcés", item.homeLibrary)
        assertEquals("Sala préstamo", item.shelvingLocation)
        assertEquals("N RUSH qui", item.callNumber)
        assertEquals("InStock", item.availability)
        assertEquals("available", item.statusClass)
        assertNull(item.dueDate)
    }

    @Test
    fun `real page checked out copy has status and due date`() {
        val item = parseBookDetail(realPage).items.single { it.statusClass == "checkedout" }

        assertEquals("Narón – Biblioteca Pública Municipal de Narón", item.homeLibrary)
        assertEquals("OutOfStock", item.availability)
        assertEquals("Prestado", item.statusLabel)
        assertEquals("05/12/2026", item.dueDate)
    }

    @Test
    fun `page filtered by library gives the only copy of the target library`() {
        val detail = parseBookDetail(fixture("detail-2118251-bc.html"))

        assertEquals("2118251", detail.biblionumber)
        assertEquals(
            listOf(
                ItemDto(
                    homeLibrary = "A Coruña – Biblioteca Pública Miguel González Garcés",
                    shelvingLocation = "Comicteca",
                    callNumber = "CE ROC abi",
                    availability = "InStock",
                    statusClass = "available",
                    statusLabel = "Dispoñible",
                    dueDate = null,
                ),
            ),
            detail.items,
        )
    }

    @Test
    fun `page of the other libraries gives the copies of its first page`() {
        val items = parseBookDetail(fixture("detail-2118251-other-libraries.html")).items

        assertEquals(25, items.size)
        assertEquals(19, items.count { it.statusClass == "available" })
        assertTrue(items.none { it.homeLibrary.contains("Miguel González Garcés") })
    }

    @Test
    fun `page without copies table gives empty items`() {
        val document = Jsoup.parse(realPage)
        document.select("table#holdingst").remove()

        val detail = parseBookDetail(document.outerHtml())

        assertEquals("1803751", detail.biblionumber)
        assertTrue(detail.items.isEmpty())
    }

    @Test
    fun `page with copies table but no rows gives empty items`() {
        val document = Jsoup.parse(realPage)
        document.select("table#holdingst tr[typeof=Offer]").remove()

        assertTrue(parseBookDetail(document.outerHtml()).items.isEmpty())
    }

    @Test
    fun `minor data missing gives null or empty fields`() {
        val detail = parseBookDetail(minimalPage())

        assertEquals("42", detail.biblionumber)
        assertEquals("Un libro", detail.title)
        assertTrue(detail.authors.isEmpty())
        assertNull(detail.rawDate)
        assertNull(detail.publisher)
        assertTrue(detail.isbns.isEmpty())
        assertNull(detail.summary)
        assertTrue(detail.items.isEmpty())
    }

    @Test
    fun `authors fall back to the author line without authority links`() {
        val detail = parseBookDetail(
            minimalPage(
                body = "<h5 class=\"author\"><a href=\"/x\">Rushdie, Salman</a>" +
                    "<a class=\"authlink\" href=\"/y\">icon</a></h5>",
            ),
        )

        assertEquals(listOf("Rushdie, Salman"), detail.authors)
    }

    @Test
    fun `biblionumber falls back to the unAPI identifier`() {
        val detail = parseBookDetail(
            minimalPage(
                biblionumber = "<abbr class=\"unapi-id\" title=\"koha:biblionumber:77\"></abbr>",
            ),
        )

        assertEquals("77", detail.biblionumber)
    }

    @Test
    fun `row without home library is skipped`() {
        val rows = """
            <table id="holdingst"><tbody>
            <tr typeof="Offer"><td class="call_no">X</td></tr>
            <tr typeof="Offer"><td class="location"><span><span>Lib A</span></span></td></tr>
            </tbody></table>
        """.trimIndent()

        val items = parseBookDetail(minimalPage(body = rows)).items

        assertEquals(listOf("Lib A"), items.map { it.homeLibrary })
        assertNull(items.single().statusClass)
        assertNull(items.single().availability)
    }

    @Test
    fun `home library is the first td location when the current location differs`() {
        val rows = """
            <table id="holdingst"><tr typeof="Offer">
              <td class="location"><span><span>Home Lib</span></span></td>
              <td class="location"><span><span>Current Lib</span></span><span class="shelvingloc">Sala</span></td>
            </tr></table>
        """.trimIndent()

        val item = parseBookDetail(minimalPage(body = rows)).items.single()

        assertEquals("Home Lib", item.homeLibrary)
        assertEquals("Sala", item.shelvingLocation)
    }

    @Test
    fun `empty html throws SourceException`() {
        assertFailsWith<SourceException> { parseBookDetail("") }
        assertFailsWith<SourceException> { parseBookDetail("   \n ") }
    }

    @Test
    fun `unrelated html throws SourceException`() {
        assertFailsWith<SourceException> { parseBookDetail("<html><body><p>Hola</p></body></html>") }
        assertFailsWith<SourceException> { parseBookDetail(fixture("search-quijote.html")) }
        assertFailsWith<SourceException> { parseBookDetail("not html <<< at all") }
    }

    @Test
    fun `page without title throws SourceException`() {
        assertFailsWith<SourceException> { parseBookDetail(minimalPage(title = null)) }
        assertFailsWith<SourceException> {
            parseBookDetail(minimalPage(title = "<h1 class=\"title\">  </h1>"))
        }
    }

    @Test
    fun `page without biblionumber throws SourceException`() {
        assertFailsWith<SourceException> { parseBookDetail(minimalPage(biblionumber = null)) }
    }

    @Test
    fun `truncated real page throws SourceException`() {
        assertFailsWith<SourceException> { parseBookDetail(realPage.take(500)) }
    }

    @Test
    fun `real page gives the COinS ISBN`() {
        assertEquals(listOf("978-84-322-3637-2"), parseBookDetail(realPage).isbns)
    }

    @Test
    fun `real page with empty COinS ISBN gives the visible ISBN without the final dot`() {
        val detail = parseBookDetail(fixture("detail-9788415628071.html"))

        assertEquals(listOf("978-84-15628-07-1"), detail.isbns)
    }

    @Test
    fun `page without ISBN gives an empty list and not an error`() {
        assertEquals(emptyList(), parseBookDetail(minimalPage()).isbns)
    }

    @Test
    fun `real pages read the local slot`() {
        assertEquals(true, parseBookDetail(fixture("detail-9788415628071.html")).hasLocalCoverSlot)
        assertEquals(false, parseBookDetail(realPage).hasLocalCoverSlot)
    }

    @Test
    fun `local slot as span or div inside bookcover is read and outside it is not`() {
        val asSpan = parseBookDetail(minimalPage(body = "<div id=\"bookcover\"><span id=\"local-thumbnail-preview\"></span></div>"))
        val asDiv = parseBookDetail(minimalPage(body = "<div id=\"bookcover\"><div id=\"local-thumbnail-preview\"></div></div>"))
        val outside = parseBookDetail(minimalPage(body = "<div id=\"local-thumbnail-preview\"></div>"))

        assertEquals(true, asSpan.hasLocalCoverSlot)
        assertEquals(true, asDiv.hasLocalCoverSlot)
        assertEquals(false, outside.hasLocalCoverSlot)
        assertEquals(false, parseBookDetail(minimalPage()).hasLocalCoverSlot)
    }

    private fun authorLine(vararg links: String) =
        minimalPage(body = "<h5 class=\"author\">${links.joinToString("; ")}</h5>")

    private fun link(query: String, name: String) =
        "<a href='/cgi-bin/koha/opac-search.pl?q=$query'>$name</a>"

    @Test
    fun `real pages give the linked authors without role or subjects`() {
        assertEquals(
            listOf(
                AuthorDto("167108", "Rushdie, Salman (1947- )"),
                AuthorDto("34580", "Calvo, Javier (1973- )"),
            ),
            parseBookDetail(realPage).linkedAuthors,
        )
        assertEquals(
            listOf(
                AuthorDto("109788", "Loeb, Jeph"),
                AuthorDto("168761", "Sale, Tim (1956-)"),
            ),
            parseBookDetail(fixture("detail-9788415628071.html")).linkedAuthors,
        )
    }

    @Test
    fun `author without authority number is not linked but stays in authors`() {
        val detail = parseBookDetail(
            authorLine(
                link("au:%22Doe,%20Jane%22", "Doe, Jane"),
                "<a href='/x'>Roe, Richard</a>",
                "Poe, Edgar",
                link("an:5", "Loeb, Jeph"),
            ),
        )

        assertEquals(listOf(AuthorDto("5", "Loeb, Jeph")), detail.linkedAuthors)
        assertEquals(listOf("Doe, Jane", "Roe, Richard", "Loeb, Jeph"), detail.authors)
    }

    @Test
    fun `repeated number keeps the first link and an empty name is skipped`() {
        val detail = parseBookDetail(
            authorLine(
                link("an:5", "<span class='relatorcode'>[tradutor]</span>"),
                link("an:5", "First"),
                link("an:5", "Second"),
            ),
        )

        assertEquals(listOf(AuthorDto("5", "First")), detail.linkedAuthors)
    }

    @Test
    fun `encoded colon and quotes are accepted`() {
        val detail = parseBookDetail(
            authorLine(
                link("an%3A1", "One"),
                link("an%3A%222%22", "Two"),
                link("an:\"3\"", "Three"),
                "<a href='/s?idx=kw&amp;q=an:4'>Four</a>",
            ),
        )

        assertEquals(listOf("1", "2", "3", "4"), detail.linkedAuthors.map { it.authorityId })
    }

    @Test
    fun `role stays in authors when the line is the only source`() {
        val detail = parseBookDetail(
            authorLine(link("an:9", "Calvo, Javier<span class='relatorcode'> [tradutor]</span>")),
        )

        assertEquals(listOf("Calvo, Javier [tradutor]"), detail.authors)
        assertEquals(listOf(AuthorDto("9", "Calvo, Javier")), detail.linkedAuthors)
    }

    @Test
    fun `page without author line gives no linked authors`() {
        assertTrue(parseBookDetail(minimalPage()).linkedAuthors.isEmpty())
    }

    @Test
    fun `real comic page gives every subject link in page order, repeated ones included`() {
        assertEquals(
            listOf(
                "Banda deseñada de superheroes",
                "Cómic americano",
                "Cómic americano",
                "Cómic de superhéroes",
            ),
            parseBookDetail(fixture("detail-9788415628071.html")).subjects,
        )
    }

    @Test
    fun `real novel page gives its subjects`() {
        assertEquals(
            listOf(
                "Novela de aventuras",
                "Novela de aventuras",
                "Novela fantástica",
                "Novela fantástica",
            ),
            parseBookDetail(realPage).subjects,
        )
    }

    @Test
    fun `subjects include the links that are not of an authority record`() {
        assertEquals(
            listOf(
                "Cómic histórico",
                "Banda deseñada histórica",
                "Banda deseñada social e política",
                "Cómic social y político",
                "Cómic español e hispanoamericano",
                "Banda deseñada española e hispanoamericana",
                // A plain subject search (q=su,phr:), without the icon of an authority record.
                "Cómic e novela gráfica",
            ),
            parseBookDetail(fixture("detail-2118251-subjects.html")).subjects,
        )
    }

    @Test
    fun `real children's book page gives its subjects and the room of each copy`() {
        val detail = parseBookDetail(fixture("detail-2125696.html"))

        assertEquals("2125696", detail.biblionumber)
        assertEquals(
            listOf(
                "Literatura infantil",
                "Humor",
                "Contos de animais",
                "Cuentos de animales",
                "Contos",
            ),
            detail.subjects,
        )
        val own = detail.items.single { it.homeLibrary.endsWith("González Garcés") }
        assertEquals("Infantil e Xuvenil", own.shelvingLocation)
    }

    @Test
    fun `page without subjects block or with empty links gives no subjects`() {
        val emptyLinks = "<span class=\"results_summary subjects\">" +
            "<span class=\"label\">Materia(s): </span>" +
            "<a href='/x'></a><a href='/y'>  </a><a class=\"authlink\" href='/z'>icon</a></span>"

        assertEquals(emptyList(), parseBookDetail(minimalPage()).subjects)
        assertEquals(emptyList(), parseBookDetail(minimalPage(body = emptyLinks)).subjects)
    }
}
