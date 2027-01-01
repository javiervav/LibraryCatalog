package com.javiervav.librarycatalog.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.javiervav.librarycatalog.domain.model.hasChildrenList
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.common.toModel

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

/**
 * False when the top entry is already a list of books, of an author or of a theme: a double tap, or
 * a theme pill and an author row of the detail tapped in quick succession, open a single list.
 */
internal fun canOpenBookList(top: NavKey?): Boolean = top !is AuthorBooks &&
    top !is ThemeBooks &&
    top !is ChildrenThemeBooks &&
    top !is ChildrenComicBooks

/**
 * Key of the list a theme leads to (navigation.md, 6g), or null if there is none: comics for
 * children are only listed for a theme with a children's list (ADR-082).
 */
internal fun themeListKey(target: ThemeTargetUIModel, visitId: String): AppNavKey? = when (target) {
    is ThemeTargetUIModel.Comics -> ThemeBooks(target.theme.name, visitId)
    is ThemeTargetUIModel.Children -> ChildrenThemeBooks(target.theme.name, visitId)
    is ThemeTargetUIModel.ChildrenComics ->
        if (target.theme.toModel().hasChildrenList) {
            ChildrenComicBooks(target.theme.name, visitId)
        } else {
            null
        }
}
