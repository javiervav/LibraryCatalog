package com.javiervav.librarycatalog.presentation.navigation

import androidx.navigation3.runtime.NavKey

/** What happens when a bar item is tapped (ADR-036, ADR-044). */
internal enum class TabClickAction {
    /** Make the tapped tab the active one. */
    SwitchTab,

    /** Tapped the active tab: its list goes back to the top. */
    ScrollToTop,

    /** Tapped the active member card button: nothing happens (design, section 1). */
    None,
}

internal fun tabClickAction(currentTab: TopLevelTab, tappedTab: TopLevelTab): TabClickAction = when {
    tappedTab != currentTab -> TabClickAction.SwitchTab
    tappedTab == TopLevelTab.MEMBER_CARDS -> TabClickAction.None
    else -> TabClickAction.ScrollToTop
}

/** What the back action does (ADR-036, ADR-044). */
internal enum class BackAction {
    /** Remove the top entry of the active stack. */
    PopEntry,

    /** At the root of a tab other than Search: the active tab becomes Search ("exit through home"). */
    GoToSearch,

    /** At the root of Search: not handled here; the system leaves the app. */
    LeaveApp,
}

internal fun backAction(currentTab: TopLevelTab, stackSize: Int): BackAction = when {
    stackSize > 1 -> BackAction.PopEntry
    currentTab != TopLevelTab.SEARCH -> BackAction.GoToSearch
    else -> BackAction.LeaveApp
}

/**
 * Whether the bar shows [tab] as selected: only the active tab, so the central button is marked
 * only while the member card screen is open and Search and Favorites are not (design, section 1).
 */
internal fun isTabSelected(tab: TopLevelTab, activeTab: TopLevelTab): Boolean = tab == activeTab

/**
 * Tabs whose entries NavDisplay gets, besides Search which is always at the bottom: the active
 * tab when it is not Search (ADR-036, ADR-044).
 */
internal fun visibleStackTabs(currentTab: TopLevelTab): List<TopLevelTab> =
    if (currentTab == TopLevelTab.SEARCH) listOf(TopLevelTab.SEARCH) else listOf(TopLevelTab.SEARCH, currentTab)

/** False when the top entry is already a detail (double tap on a card). */
internal fun canOpenDetail(top: NavKey?): Boolean = top !is Detail

/** False when the top entry is already a list of an author (double tap on a row). */
internal fun canOpenAuthorBooks(top: NavKey?): Boolean = top !is AuthorBooks

/** False when the top entry is already the list of a theme (double tap on a tile). */
internal fun canOpenThemeBooks(top: NavKey?): Boolean = top !is ThemeBooks
