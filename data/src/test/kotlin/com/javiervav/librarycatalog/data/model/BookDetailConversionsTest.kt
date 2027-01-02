package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.data.datasource.remote.parseBookDetail
import com.javiervav.librarycatalog.data.fixture
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.AuthorModel
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.jsoup.Jsoup

class BookDetailConversionsTest {

    private fun item(
        availability: String? = "OutOfStock",
        statusClass: String? = "checkedout",
        statusLabel: String? = "Prestado",
        dueDate: String? = "05/12/2026",
        homeLibrary: String = "A Coruña – Biblioteca Pública Miguel González Garcés",
        callNumber: String? = "N RUSH qui",
        location: String? = "Sala préstamo",
    ) = ItemDto(homeLibrary, location, callNumber, availability, statusClass, statusLabel, dueDate)

    private fun status(item: ItemDto) = item.toModel().status

    /** A detail with only what a test sets. */
    private fun bareDetail(
        biblionumber: String = "1",
        isbns: List<String> = emptyList(),
        items: List<ItemDto> = emptyList(),
        hasLocalCoverSlot: Boolean = false,
    ) = BookDetailDto(
        biblionumber = biblionumber,
        title = "T",
        authors = emptyList(),
        rawDate = null,
        publisher = null,
        isbns = isbns,
        summary = null,
        items = items,
        hasLocalCoverSlot = hasLocalCoverSlot,
        linkedAuthors = emptyList(),
        subjects = emptyList(),
    )

    @Test
    fun `available copy`() {
        val model = item("InStock", "available", "Dispoñible", null).toModel()

        assertEquals(BookCopyModel(CopyStatusModel.Available, "N RUSH qui", "Sala préstamo"), model)
    }

    @Test
    fun `checkedout with due date`() {
        assertEquals(CopyStatusModel.CheckedOut("05/12/2026"), status(item()))
    }

    @Test
    fun `checkedout without due date`() {
        assertEquals(CopyStatusModel.CheckedOut(null), status(item(dueDate = null)))
    }

    @Test
    fun `checkedout with blank due date`() {
        assertEquals(CopyStatusModel.CheckedOut(null), status(item(dueDate = "  ")))
    }

    @Test
    fun `checkedout with InStock is still checked out`() {
        assertEquals(CopyStatusModel.CheckedOut("05/12/2026"), status(item(availability = "InStock")))
    }

    @Test
    fun `checkedout with absent availability`() {
        assertEquals(CopyStatusModel.CheckedOut("05/12/2026"), status(item(availability = null)))
    }

    @Test
    fun `other class with label`() {
        assertEquals(
            CopyStatusModel.Unavailable("En tránsito"),
            status(item(statusClass = "intransit", statusLabel = "En tránsito")),
        )
    }

    @Test
    fun `absent class with label`() {
        assertEquals(CopyStatusModel.Unavailable("Perdido"), status(item(statusClass = null, statusLabel = "Perdido")))
    }

    @Test
    fun `null label gives the fallback`() {
        assertEquals(
            CopyStatusModel.Unavailable("No disponible"),
            status(item(statusClass = "lost", statusLabel = null)),
        )
    }

    @Test
    fun `blank label gives the fallback`() {
        assertEquals(
            CopyStatusModel.Unavailable("No disponible"),
            status(item(statusClass = null, statusLabel = " ")),
        )
    }

    @Test
    fun `available class without InStock is Unavailable`() {
        assertEquals(
            CopyStatusModel.Unavailable("Dispoñible"),
            status(item(availability = "OutOfStock", statusClass = "available", statusLabel = "Dispoñible", dueDate = null)),
        )
        assertEquals(
            CopyStatusModel.Unavailable("Dispoñible"),
            status(item(availability = null, statusClass = "available", statusLabel = "Dispoñible", dueDate = null)),
        )
    }

    @Test
    fun `InStock without available class is Unavailable`() {
        assertEquals(
            CopyStatusModel.Unavailable("Prestado"),
            status(item(availability = "InStock", statusClass = null)),
        )
    }

    @Test
    fun `detail keeps only target library copies in original order`() {
        val dto = BookDetailDto(
            biblionumber = "42",
            title = "Title",
            authors = listOf("A"),
            rawDate = ", 2020.",
            publisher = "P",
            isbns = listOf("1", "2"),
            summary = "S",
            items = listOf(
                item(homeLibrary = "Other", callNumber = "X"),
                item("InStock", "available", "Dispoñible", null, callNumber = "first"),
                item(homeLibrary = "Another", callNumber = "Y"),
                item(callNumber = "second"),
            ),
            hasLocalCoverSlot = false,
            linkedAuthors = listOf(AuthorDto("7", "Loeb, Jeph"), AuthorDto("8", "Sale, Tim")),
            subjects = emptyList(),
        )

        val model = dto.toModel()

        assertEquals(BookId("42"), model.id)
        assertEquals("Title", model.title)
        assertEquals(listOf("A"), model.authors)
        assertEquals("2020", model.year)
        assertEquals("P", model.publisher)
        assertEquals(listOf("1", "2"), model.isbns)
        assertEquals("S", model.summary)
        assertEquals(listOf("first", "second"), model.copies.map { it.callNumber })
        assertEquals(
            listOf(
                AuthorModel(AuthorId("7"), "Loeb, Jeph"),
                AuthorModel(AuthorId("8"), "Sale, Tim"),
            ),
            model.linkedAuthors,
        )
    }

    @Test
    fun `no copies at the target library gives empty list`() {
        val dto = bareDetail(items = listOf(item(homeLibrary = "Other")))

        val model = dto.toModel()

        assertEquals(emptyList(), model.copies)
        assertNull(model.year)
    }

    @Test
    fun `real page gives one available copy at the target library`() {
        val html = fixture("detail-1803751.html")

        val dto = parseBookDetail(html)
        val model = dto.toModel()

        assertEquals(13, dto.items.size)
        assertEquals(12, dto.items.count { it.isAvailable() })
        assertEquals("2020", model.year)
        assertEquals(
            listOf(BookCopyModel(CopyStatusModel.Available, "N RUSH qui", "Sala préstamo")),
            model.copies,
        )
    }

    @Test
    fun `real page checked out copy keeps its due date`() {
        val html = fixture("detail-1803751.html")

        val checkedOut = parseBookDetail(html).items.single { !it.isAvailable() }

        assertEquals(CopyStatusModel.CheckedOut(checkedOut.dueDate), checkedOut.toModel().status)
    }

    @Test
    fun `detail ISBNs give the first valid ISBN-13 and invalid or absent give null`() {
        fun cover(vararg isbns: String) = bareDetail(isbns = isbns.toList()).toModel().coverIsbn

        assertEquals("9788432236372", cover("9788432236372"))
        assertEquals("9788484311515", cover("84-8431-151-1"))
        assertEquals("9788415628071", cover("978-84-15628-07-1"))
        assertEquals("9788484311515", cover("1130-9091", "84-8431-151-1"))
        assertNull(cover("9788432236373"))
        assertNull(cover())
    }

    @Test
    fun `real detail page without COinS ISBN uses the visible ISBN for the cover`() {
        val html = fixture("detail-9788415628071.html")

        val dto = parseBookDetail(html)

        assertEquals(listOf("978-84-15628-07-1"), dto.isbns)
        assertEquals("9788415628071", dto.toModel().coverIsbn)
        assertEquals(listOf("978-84-15628-07-1"), dto.toSearchResultDto().isbns)
        assertEquals("9788415628071", dto.toSearchResultDto().toModel().coverIsbn)
    }

    @Test
    fun `real detail page gives its cover ISBN-13 and the search conversion keeps it`() {
        val html = fixture("detail-1803751.html")

        val dto = parseBookDetail(html)

        assertEquals("9788432236372", dto.toModel().coverIsbn)
        assertEquals("9788432236372", dto.toSearchResultDto().toModel().coverIsbn)
    }

    private fun detailFixture(name: String) = parseBookDetail(fixture(name))

    private fun filteredDocument() = Jsoup.parse(fixture("detail-2118251-bc.html"))

    @Test
    fun `filtered page gives one available copy in detail and search`() {
        val dto = detailFixture("detail-2118251-bc.html")

        assertEquals(
            listOf(BookCopyModel(CopyStatusModel.Available, "CE ROC abi", "Comicteca")),
            dto.toModel().copies,
        )
        assertTrue(dto.toSearchResultDto().availableAtTargetLibrary)
    }

    @Test
    fun `page of the other libraries gives no copies and not available`() {
        val dto = detailFixture("detail-2118251-other-libraries.html")

        assertEquals(19, dto.items.count { it.isAvailable() })
        assertEquals(emptyList(), dto.toModel().copies)
        assertFalse(dto.toSearchResultDto().availableAtTargetLibrary)
    }

    @Test
    fun `filtered page without rows or without table gives no copies`() {
        val withoutRows = filteredDocument()
        withoutRows.select("table#holdingst tr[typeof=Offer]").remove()
        val withoutTable = filteredDocument()
        withoutTable.select("table#holdingst").remove()

        for (document in listOf(withoutRows, withoutTable)) {
            val dto = parseBookDetail(document.outerHtml())

            assertEquals(emptyList(), dto.toModel().copies)
            assertFalse(dto.toSearchResultDto().availableAtTargetLibrary)
        }
    }

    @Test
    fun `copies of other libraries mixed in the filtered page are dropped`() {
        val others = Jsoup.parse(fixture("detail-2118251-other-libraries.html"))
            .select("table#holdingst tr[typeof=Offer]")
        val document = filteredDocument()
        val body = checkNotNull(document.selectFirst("table#holdingst tbody"))
        body.prependChild(others[0].clone())
        body.appendChild(others[1].clone())

        val dto = parseBookDetail(document.outerHtml())

        assertEquals(3, dto.items.size)
        assertEquals(listOf("CE ROC abi"), dto.toModel().copies.map { it.callNumber })
    }

    @Test
    fun `more than 25 copies of the target library are all kept`() {
        val document = filteredDocument()
        val row = checkNotNull(document.selectFirst("table#holdingst tr[typeof=Offer]"))
        val body = checkNotNull(document.selectFirst("table#holdingst tbody"))
        repeat(25) { body.appendChild(row.clone()) }

        assertEquals(26, parseBookDetail(document.outerHtml()).toModel().copies.size)
    }

    @Test
    fun `real detail page with ISBN and local slot keeps the ISBN and no local id`() {
        val dto = detailFixture("detail-9788415628071.html")

        assertTrue(dto.hasLocalCoverSlot)
        assertTrue(dto.toSearchResultDto().hasLocalCoverSlot)
        for (model in listOf(dto.toModel().let { it.coverIsbn to it.localCoverId },
            dto.toSearchResultDto().toModel().let { it.coverIsbn to it.localCoverId })) {
            assertEquals("9788415628071", model.first)
            assertNull(model.second)
        }
    }

    @Test
    fun `real detail page with a Qlees slot has no local slot and no local id`() {
        val dto = detailFixture("detail-1803751.html")

        assertFalse(dto.hasLocalCoverSlot)
        assertNull(dto.toModel().localCoverId)
        assertNull(dto.toSearchResultDto().toModel().localCoverId)
    }

    @Test
    fun `detail without ISBN and with a local slot gives its biblionumber as local id`() {
        fun dto(isbns: List<String>, slot: Boolean) =
            bareDetail(biblionumber = "1567555", isbns = isbns, hasLocalCoverSlot = slot)

        assertEquals("1567555", dto(emptyList(), true).toModel().localCoverId)
        assertEquals("1567555", dto(listOf("1130-9091"), true).toSearchResultDto().toModel().localCoverId)
        assertNull(dto(emptyList(), false).toModel().localCoverId)
        assertNull(dto(listOf("978-84-15628-07-1"), true).toModel().localCoverId)
    }

    @Test
    fun `real detail pages give the themes of their exact genre names`() {
        fun themes(name: String) = detailFixture(name).toModel().themes

        assertEquals(setOf(ComicThemeModel.SUPERHERO), themes("detail-9788415628071.html"))
        assertEquals(
            setOf(ComicThemeModel.HISTORICAL, ComicThemeModel.SOCIAL_POLITICAL),
            themes("detail-2118251-subjects.html"),
        )
        assertEquals(emptySet(), themes("detail-1803751.html"))
    }

    @Test
    fun `themes do not depend on the copies of the target library`() {
        val comic = detailFixture("detail-2118251-subjects.html")
        val withCopy = comic.copy(items = listOf(item())).toModel()
        val withoutCopies = comic.copy(items = listOf(item(homeLibrary = "Other"))).toModel()

        assertEquals(1, withCopy.copies.size)
        assertEquals(emptyList(), withoutCopies.copies)
        assertEquals(withCopy.themes, withoutCopies.themes)
    }

    private val childrenBook get() = detailFixture("detail-2125696.html")

    @Test
    fun `real children's book page is for children and gives its children's themes`() {
        val model = childrenBook.toModel()

        assertTrue(model.isForChildren)
        assertEquals(
            setOf(ChildrenThemeModel.HUMOR, ChildrenThemeModel.ANIMALS),
            model.childrenThemes,
        )
    }

    @Test
    fun `the same book in another room or library is not for children but keeps its themes`() {
        val dto = childrenBook
        val otherRoom = dto.items.map { it.copy(shelvingLocation = "Sala préstamo") }
        val otherLibrary = dto.items.map { it.copy(homeLibrary = "Negreira") }

        for (items in listOf(otherRoom, otherLibrary, emptyList())) {
            val model = dto.copy(items = items).toModel()

            assertFalse(model.isForChildren)
            assertEquals(dto.toModel().childrenThemes, model.childrenThemes)
        }
    }

    @Test
    fun `one copy in a children's room is enough`() {
        val items = listOf(
            item(location = "Sala préstamo"),
            item(location = "Depósito infantil"),
        )

        assertTrue(bareDetail(items = items).toModel().isForChildren)
    }

    @Test
    fun `real adult comic page is not for children`() {
        for (name in listOf("detail-2118251-bc.html", "detail-2118251-subjects.html")) {
            val model = detailFixture(name).toModel()

            assertFalse(model.isForChildren, name)
            assertEquals(emptySet(), model.childrenThemes, name)
        }
    }
}
