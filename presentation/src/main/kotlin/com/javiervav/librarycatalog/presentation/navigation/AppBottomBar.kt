package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R

/**
 * Own bottom bar (ADR-045): one equal-width slot per tab, measures in BottomBarDefaults.kt.
 * Colors follow visual-criteria.md section 5. The member card tab is drawn as a round button
 * without label (ADR-044, design tarjeta-de-socio.md section 1), also in an equal slot. The
 * Novedades icon carries a dot while there are unseen comics (ADR-063). The font scale of the bar
 * stops at [BottomBarMaxFontScale] (ADR-073).
 */
@Composable
internal fun AppBottomBar(
    selectedTab: TopLevelTab,
    onTabClick: (TopLevelTab) -> Unit,
    hasUnseenComicNews: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // Only replaced above the limit; up to it the density of the system is kept as it is.
    val barDensity = if (density.fontScale > BottomBarMaxFontScale) {
        Density(density.density, cappedFontScale(density.fontScale))
    } else {
        density
    }
    CompositionLocalProvider(LocalDensity provides barDensity) {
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
                    val selected = isTabSelected(tab, selectedTab)
                    if (tab == TopLevelTab.MEMBER_CARDS) {
                        BottomBarCenterButton(
                            selected = selected,
                            onClick = { onTabClick(tab) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        BottomBarTab(
                            tab = tab,
                            selected = selected,
                            hasDot = tab == TopLevelTab.COMIC_NEWS && hasUnseenComicNews,
                            onClick = { onTabClick(tab) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBarTab(
    tab: TopLevelTab,
    selected: Boolean,
    hasDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(tab.labelRes())
    // Only the Novedades tab can have a dot: it is read together with the name of the tab.
    val spokenName = if (hasDot) stringResource(R.string.nav_tab_comic_news_unseen) else label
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
        // Not clipped as a whole: the dot sticks out of the pill.
        Box(
            modifier = Modifier.size(BottomBarIndicatorSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(if (selected) colors.secondaryContainer else Color.Transparent),
            )
            // With visible labels the icon has no description of its own.
            Icon(
                imageVector = ImageVector.vectorResource(tab.iconRes(selected)),
                contentDescription = if (BottomBarShowLabels) null else spokenName,
                tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
            )
            if (hasDot) {
                // Up and to the end of the icon, clear of the small star of ic_auto_awesome.
                Box(
                    modifier = Modifier
                        .offset(x = DotOffsetX, y = DotOffsetY)
                        .size(DotSize)
                        .background(colors.error, CircleShape),
                )
            }
        }
        if (BottomBarShowLabels) {
            Text(
                text = label,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .then(
                        if (hasDot) {
                            Modifier.clearAndSetSemantics { contentDescription = spokenName }
                        } else {
                            Modifier
                        },
                    ),
                color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                fontSize = BottomBarLabelSize,
                fontWeight = FontWeight.Medium,
                softWrap = false,
                maxLines = 1,
            )
        }
    }
}

/**
 * Round member card button (design tarjeta-de-socio.md, section 1): `primary` fill, `onPrimary`
 * icon set explicitly, no pill and no label. Selected: a 2 dp `onPrimary` ring inside the circle,
 * 2 dp in from the edge, so it needs no extra size. Pressed or focused: 10 % layer of `onPrimary`.
 */
@Composable
private fun BottomBarCenterButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val layerColor = colors.onPrimary.copy(alpha = CenterButtonLayerAlpha)
    val ringColor = colors.onPrimary
    Box(modifier = modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(BottomBarCenterButtonSize)
                .clip(CircleShape)
                .background(colors.primary)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = null,
                )
                .drawWithContent {
                    drawContent()
                    if (pressed || focused) drawRect(layerColor)
                    if (selected) {
                        val ring = CenterButtonRingWidth.toPx()
                        // The stroke is centered on its path: inset by the gap plus half its width.
                        drawCircle(
                            color = ringColor,
                            radius = size.minDimension / 2 - CenterButtonRingInset.toPx() - ring / 2,
                            style = Stroke(width = ring),
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_barcode),
                contentDescription = stringResource(R.string.nav_tab_member_cards),
                tint = colors.onPrimary,
            )
        }
    }
}

private val DotSize = 10.dp

/** Offsets of the dot center from the icon center. */
private val DotOffsetX = 18.dp
private val DotOffsetY = (-11).dp

private val CenterButtonRingWidth = 2.dp
private val CenterButtonRingInset = 2.dp
private const val CenterButtonLayerAlpha = 0.10f

private fun TopLevelTab.iconRes(selected: Boolean): Int = when (this) {
    TopLevelTab.SEARCH -> R.drawable.ic_search
    TopLevelTab.EXPLORE -> R.drawable.ic_explore
    TopLevelTab.COMIC_NEWS -> R.drawable.ic_auto_awesome
    TopLevelTab.FAVORITES -> if (selected) R.drawable.ic_favorite else R.drawable.ic_favorite_border
    // Drawn by BottomBarCenterButton, never as a regular tab.
    TopLevelTab.MEMBER_CARDS -> R.drawable.ic_barcode
}

private fun TopLevelTab.labelRes(): Int = when (this) {
    TopLevelTab.SEARCH -> R.string.nav_tab_search
    TopLevelTab.EXPLORE -> R.string.nav_tab_explore
    TopLevelTab.COMIC_NEWS -> R.string.nav_tab_comic_news
    TopLevelTab.FAVORITES -> R.string.nav_tab_favorites
    TopLevelTab.MEMBER_CARDS -> R.string.nav_tab_member_cards
}
