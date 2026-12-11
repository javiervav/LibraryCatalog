package com.javiervav.librarycatalog.presentation.navigation

/**
 * Top-level tabs, in bar order (ADR-036, ADR-044). Saved with rememberSaveable (an enum is
 * saveable). [MEMBER_CARDS] is the central button of the bar, not a regular tab.
 */
enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    MEMBER_CARDS(MemberCards),
    FAVORITES(Favorites),
}
