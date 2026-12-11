package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R

/**
 * Own bottom bar (ADR-045): one equal-width slot per tab, measures in BottomBarDefaults.kt.
 * Colors follow visual-criteria.md section 5. The center button is added in a later step.
 */
@Composable
internal fun AppBottomBar(
    selectedTab: TopLevelTab,
    onTabClick: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .heightIn(min = BottomBarHeight)
                // Gives every slot the full row height as touch area, also when the bar grows.
                .height(IntrinsicSize.Min)
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            TopLevelTab.entries.forEach { tab ->
                BottomBarTab(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabClick(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomBarTab(
    tab: TopLevelTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(tab.labelRes())
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(BottomBarIndicatorSize)
                .clip(CircleShape)
                .background(if (selected) colors.secondaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            // With visible labels the icon has no description of its own.
            Icon(
                imageVector = ImageVector.vectorResource(tab.iconRes(selected)),
                contentDescription = if (BottomBarShowLabels) null else label,
                tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
            )
        }
        if (BottomBarShowLabels) {
            Text(
                text = label,
                modifier = Modifier.padding(top = 4.dp),
                color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontSize = BottomBarLabelSize,
                fontWeight = FontWeight.Medium,
            )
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
