package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import com.javiervav.librarycatalog.presentation.R

/**
 * Scaffold of a tab root: the content plus the Material 3 NavigationBar with both tabs.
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
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                TopLevelTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onTabClick(tab) },
                        icon = {
                            // The label is always visible, so the icon has no description of its own.
                            Icon(imageVector = ImageVector.vectorResource(tab.iconRes(selected)), contentDescription = null)
                        },
                        label = { Text(text = stringResource(tab.labelRes())) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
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

private fun TopLevelTab.iconRes(selected: Boolean): Int = when (this) {
    TopLevelTab.SEARCH -> R.drawable.ic_search
    TopLevelTab.FAVORITES -> if (selected) R.drawable.ic_favorite else R.drawable.ic_favorite_border
}

private fun TopLevelTab.labelRes(): Int = when (this) {
    TopLevelTab.SEARCH -> R.string.nav_tab_search
    TopLevelTab.FAVORITES -> R.string.nav_tab_favorites
}
