package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Scaffold of a tab root: the content plus the AppBottomBar with its four items.
 * Screens do not know about the bar (ADR-036, point 2, P2). [showBottomBar] is false only while the
 * Favorites move mode is on (ADR-056, point 3a); the screen then draws its own bar and takes the
 * system insets itself, so this scaffold stops consuming them. [hasUnseenComicNews] draws the dot
 * of the Novedades tab (ADR-063).
 */
@Composable
internal fun TopLevelScaffold(
    selectedTab: TopLevelTab,
    onTabClick: (TopLevelTab) -> Unit,
    hasUnseenComicNews: Boolean,
    modifier: Modifier = Modifier,
    showBottomBar: Boolean = true,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    selectedTab = selectedTab,
                    onTabClick = onTabClick,
                    hasUnseenComicNews = hasUnseenComicNews,
                )
            }
        },
        contentWindowInsets = if (showBottomBar) ScaffoldDefaults.contentWindowInsets else WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        // The inner Scaffold of each screen uses WindowInsets.safeDrawing: mark the padding as
        // consumed so the system bar and the keyboard are not added twice.
        Box(
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            content()
        }
    }
}
