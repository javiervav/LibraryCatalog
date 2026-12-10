package com.javiervav.librarycatalog.presentation.navigation

/** Top-level tabs, in bar order. Saved with rememberSaveable (an enum is saveable, ADR-036). */
enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    FAVORITES(Favorites),
}
