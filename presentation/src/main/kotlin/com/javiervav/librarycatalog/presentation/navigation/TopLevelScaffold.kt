package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Scaffold of a tab root: the content plus the AppBottomBar with its three items.
 * Screens do not know about the bar (ADR-036, point 2, P2).
 */
@Composable
internal fun TopLevelScaffold(
    selectedTab: TopLevelTab,
    onTabClick: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            AppBottomBar(selectedTab = selectedTab, onTabClick = onTabClick)
        },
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
