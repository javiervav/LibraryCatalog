package com.javiervav.librarycatalog.data.datasource.remote

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * `comic-news-rss.xml` is the real feed, saved as served (no personal data). Every other feed is
 * invented, with the same structure (koha-opac.md, 5b).
 */
class ComicNewsRssParserTest {

    private fun item(id: String): String =
        "<item><title>A title  por An author</title>" +
            "<link>https://example.org/cgi-bin/koha/opac-detail.pl?biblionumber=$id</link></item>"

    /** Like the real feed: leading blank lines and no XML declaration. */
    private fun rss(vararg items: String): String =
        "\n\n<rss version=\"2.0\"><channel><title>List</title>" +
            "<link>https://example.org/cgi-bin/koha/opac-shelves.pl?shelfnumber=1</link>" +
            items.joinToString("") + "</channel></rss>"

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "Missing $name" }
            .bufferedReader()
            .use { it.readText() }

    @Test
    fun `reads every work of the real feed`() {
        val ids = parseComicNewsRss(fixture("comic-news-rss.xml"))

        assertEquals(83, ids.size)
        assertEquals("2194269", ids.first())
        assertEquals("2212794", ids.last())
    }

    @Test
    fun `gives the biblionumbers in feed order`() {
        assertEquals(listOf("3", "1", "2"), parseComicNewsRss(rss(item("3"), item("1"), item("2"))))
    }

    @Test
    fun `removes repeated biblionumbers`() {
        assertEquals(listOf("1", "2"), parseComicNewsRss(rss(item("1"), item("2"), item("1"))))
    }

    @Test
    fun `skips an item without biblionumber`() {
        val broken = "<item><title>No link</title></item>"

        assertEquals(listOf("2"), parseComicNewsRss(rss(broken, item("2"))))
    }

    @Test
    fun `a feed without items is an empty list`() {
        assertEquals(emptyList(), parseComicNewsRss(rss()))
    }

    @Test
    fun `items without any biblionumber are a source error`() {
        assertFailsWith<SourceException> {
            parseComicNewsRss(rss("<item><title>No link</title></item>"))
        }
    }

    @Test
    fun `an html page instead of the feed is a source error`() {
        assertFailsWith<SourceException> {
            parseComicNewsRss("<!DOCTYPE html><html><body><p>Error</p></body></html>")
        }
    }
}
