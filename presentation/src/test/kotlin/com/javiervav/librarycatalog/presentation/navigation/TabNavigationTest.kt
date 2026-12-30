package com.javiervav.librarycatalog.presentation.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TabNavigationTest {
    @Test
    fun `tabs are in bar order`() {
        assertEquals(
            listOf(
                TopLevelTab.SEARCH,
                TopLevelTab.EXPLORE,
                TopLevelTab.MEMBER_CARDS,
                TopLevelTab.COMIC_NEWS,
                TopLevelTab.FAVORITES,
            ),
            TopLevelTab.entries,
        )
    }

    @Test
    fun `the member card button is in the middle of the bar`() {
        assertEquals(TopLevelTab.MEMBER_CARDS, TopLevelTab.entries[TopLevelTab.entries.size / 2])
        assertEquals(1, TopLevelTab.entries.size % 2)
    }

    @Test
    fun `each tab has its own root key`() {
        assertEquals(Search, TopLevelTab.SEARCH.root)
        assertEquals(Explore, TopLevelTab.EXPLORE.root)
        assertEquals(ComicNews, TopLevelTab.COMIC_NEWS.root)
        assertEquals(MemberCards, TopLevelTab.MEMBER_CARDS.root)
        assertEquals(Favorites, TopLevelTab.FAVORITES.root)
    }

    @Test
    fun `tapping another tab switches to it`() {
        TopLevelTab.entries.forEach { current ->
            TopLevelTab.entries.filter { it != current }.forEach { tapped ->
                assertEquals(TabClickAction.SwitchTab, tabClickAction(current, tapped))
            }
        }
    }

    @Test
    fun `tapping the active Search, Explore, Novedades or Favorites sends the list to the top`() {
        assertEquals(TabClickAction.ScrollToTop, tabClickAction(TopLevelTab.SEARCH, TopLevelTab.SEARCH))
        assertEquals(
            TabClickAction.ScrollToTop,
            tabClickAction(TopLevelTab.EXPLORE, TopLevelTab.EXPLORE),
        )
        assertEquals(TabClickAction.ScrollToTop, tabClickAction(TopLevelTab.FAVORITES, TopLevelTab.FAVORITES))
        assertEquals(TabClickAction.ScrollToTop, tabClickAction(TopLevelTab.COMIC_NEWS, TopLevelTab.COMIC_NEWS))
    }

    @Test
    fun `tapping the member card button with the member card open does nothing`() {
        assertEquals(TabClickAction.None, tabClickAction(TopLevelTab.MEMBER_CARDS, TopLevelTab.MEMBER_CARDS))
    }

    @Test
    fun `only the active tab is selected`() {
        TopLevelTab.entries.forEach { active ->
            TopLevelTab.entries.forEach { tab -> assertEquals(tab == active, isTabSelected(tab, active)) }
        }
        // The central button is marked only while the member card is open.
        assertTrue(isTabSelected(TopLevelTab.MEMBER_CARDS, TopLevelTab.MEMBER_CARDS))
        assertFalse(isTabSelected(TopLevelTab.MEMBER_CARDS, TopLevelTab.SEARCH))
        assertFalse(isTabSelected(TopLevelTab.MEMBER_CARDS, TopLevelTab.FAVORITES))
        assertFalse(isTabSelected(TopLevelTab.SEARCH, TopLevelTab.MEMBER_CARDS))
        assertFalse(isTabSelected(TopLevelTab.FAVORITES, TopLevelTab.MEMBER_CARDS))
    }

    @Test
    fun `back removes the top entry when the stack has more than one`() {
        TopLevelTab.entries.forEach { assertEquals(BackAction.PopEntry, backAction(it, stackSize = 2)) }
    }

    @Test
    fun `back at the root of any tab but Search goes to Search`() {
        assertEquals(BackAction.GoToSearch, backAction(TopLevelTab.EXPLORE, stackSize = 1))
        assertEquals(BackAction.GoToSearch, backAction(TopLevelTab.MEMBER_CARDS, stackSize = 1))
        assertEquals(BackAction.GoToSearch, backAction(TopLevelTab.FAVORITES, stackSize = 1))
        assertEquals(BackAction.GoToSearch, backAction(TopLevelTab.COMIC_NEWS, stackSize = 1))
    }

    @Test
    fun `back at the root of Search leaves to the system`() {
        assertEquals(BackAction.LeaveApp, backAction(TopLevelTab.SEARCH, stackSize = 1))
    }

    @Test
    fun `back from the member card reached through Favorites ends on Search with Favorites kept`() {
        // Favorites root -> central button -> back: the active tab is Search; Favorites' own stack
        // is never touched by this rule (it is only a tab switch).
        var current = TopLevelTab.FAVORITES
        if (tabClickAction(current, TopLevelTab.MEMBER_CARDS) == TabClickAction.SwitchTab) current = TopLevelTab.MEMBER_CARDS
        assertEquals(TopLevelTab.MEMBER_CARDS, current)
        assertEquals(BackAction.GoToSearch, backAction(current, stackSize = 1))
    }

    @Test
    fun `NavDisplay gets Search first and the active tab behind it`() {
        assertEquals(listOf(TopLevelTab.SEARCH), visibleStackTabs(TopLevelTab.SEARCH))
        assertEquals(listOf(TopLevelTab.SEARCH, TopLevelTab.FAVORITES), visibleStackTabs(TopLevelTab.FAVORITES))
        assertEquals(listOf(TopLevelTab.SEARCH, TopLevelTab.MEMBER_CARDS), visibleStackTabs(TopLevelTab.MEMBER_CARDS))
        assertEquals(listOf(TopLevelTab.SEARCH, TopLevelTab.COMIC_NEWS), visibleStackTabs(TopLevelTab.COMIC_NEWS))
        assertEquals(
            listOf(TopLevelTab.SEARCH, TopLevelTab.EXPLORE),
            visibleStackTabs(TopLevelTab.EXPLORE),
        )
    }

    @Test
    fun `a detail opens unless a detail is already on top`() {
        openingTops.forEach { top -> assertEquals(top !is Detail, canOpenDetail(top), "top: $top") }
    }

    @Test
    fun `a list of books does not open over a list of an author or of a theme`() {
        assertFalse(canOpenBookList(AuthorBooks("1", "Jeph Loeb", "a")))
        assertFalse(canOpenBookList(ThemeBooks("HORROR", "a")))
    }

    @Test
    fun `a list of books opens over a detail and over Explore`() {
        assertTrue(canOpenBookList(Detail("1", "a")))
        assertTrue(canOpenBookList(Explore))
    }

    @Test
    fun `a list of books opens unless one is already on top`() {
        openingTops.forEach { top ->
            assertEquals(top !is AuthorBooks && top !is ThemeBooks, canOpenBookList(top), "top: $top")
        }
    }

    @Test
    fun `keys with the same data and another visit are different entries`() {
        assertNotEquals(Detail("1", "a").toString(), Detail("1", "b").toString())
        assertNotEquals(
            AuthorBooks("1", "Jeph Loeb", "a").toString(),
            AuthorBooks("1", "Jeph Loeb", "b").toString(),
        )
        assertNotEquals(ThemeBooks("HORROR", "a").toString(), ThemeBooks("HORROR", "b").toString())
    }

    /** One key of each kind, and an empty stack. */
    private val openingTops = listOf(
        null,
        Search,
        Explore,
        ComicNews,
        Favorites,
        MemberCards,
        NewMemberCard("content://image"),
        MemberCardImage("path"),
        Detail("1", "a"),
        AuthorBooks("1", "Jeph Loeb", "a"),
        ThemeBooks("HORROR", "a"),
    )
}
