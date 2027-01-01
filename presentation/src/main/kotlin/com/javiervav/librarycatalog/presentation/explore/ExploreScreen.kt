package com.javiervav.librarycatalog.presentation.explore

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ChildrenThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.TabTopBar
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.common.iconColor
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import kotlinx.coroutines.flow.drop

private val TileSpacing = 8.dp
private val TileMinHeight = 64.dp
private val TileShape = RoundedCornerShape(16.dp)

/**
 * Explore screen: the fixed tiles of the themes, of comics or for children, chosen with a selector
 * that stays above them. It has no ViewModel: there is nothing to load, and nothing is requested
 * until a theme is opened. [onThemeClick] receives where the tile leads. The content of the side on
 * screen goes to the top when [scrollToTopRequest], a counter, changes after the screen entered the
 * composition (navigation.md, 6.3).
 */
@Composable
fun ExploreScreen(
    onThemeClick: (ThemeTargetUIModel) -> Unit,
    scrollToTopRequest: Int,
    modifier: Modifier = Modifier,
) {
    // UI element state (ui-models.md, 5n): the entry's saveable state keeps it across navigation
    // and rotation and, in the saved instance state, across a process death in the background
    // (ADR-025). Nothing else keeps it, so opening the app anew shows "Cómics".
    var side by rememberSaveable { mutableStateOf(ExploreSide.COMICS) }
    // One position per side.
    val comicsScroll = rememberScrollState()
    val childrenScroll = rememberScrollState()
    val scrollState = when (side) {
        ExploreSide.COMICS -> comicsScroll
        ExploreSide.CHILDREN -> childrenScroll
    }
    val currentScrollState by rememberUpdatedState(scrollState)
    val currentRequest by rememberUpdatedState(scrollToTopRequest)
    LaunchedEffect(Unit) {
        snapshotFlow { currentRequest }
            .drop(1)
            .collect { currentScrollState.scrollTo(0) }
    }
    val columns = exploreColumns(LocalDensity.current.fontScale)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize()) {
                TabTopBar(title = stringResource(R.string.explore_title))
                SideSelector(
                    selected = side,
                    onSideClick = { side = it },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                ) {
                    when (side) {
                        ExploreSide.COMICS -> ComicThemeGrid(
                            columns = columns,
                            onThemeClick = { onThemeClick(ThemeTargetUIModel.Comics(it)) },
                        )
                        ExploreSide.CHILDREN -> ChildrenThemeGrid(
                            columns = columns,
                            onThemeClick = { onThemeClick(ThemeTargetUIModel.Children(it)) },
                        )
                    }
                }
            }
        }
    }
}

/** Segmented buttons, one always selected. The selected one is also marked with a check. */
@Composable
private fun SideSelector(
    selected: ExploreSide,
    onSideClick: (ExploreSide) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        ExploreSide.entries.forEachIndexed { index, side ->
            SegmentedButton(
                selected = side == selected,
                onClick = { onSideClick(side) },
                shape = SegmentedButtonDefaults.itemShape(index, ExploreSide.entries.size),
            ) {
                Text(
                    text = stringResource(
                        when (side) {
                            ExploreSide.COMICS -> R.string.explore_side_comics
                            ExploreSide.CHILDREN -> R.string.explore_side_children
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun ComicThemeGrid(
    columns: Int,
    onThemeClick: (ComicThemeUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    TileGrid(
        items = ComicThemeUIModel.entries,
        columns = columns,
        modifier = modifier,
    ) { theme, tileModifier ->
        ThemeTile(
            labelRes = theme.labelRes,
            iconRes = theme.iconRes,
            iconTint = theme.iconColor(),
            onClick = { onThemeClick(theme) },
            modifier = tileModifier,
        )
    }
}

@Composable
private fun ChildrenThemeGrid(
    columns: Int,
    onThemeClick: (ChildrenThemeUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    TileGrid(
        items = ChildrenThemeUIModel.entries,
        columns = columns,
        modifier = modifier,
    ) { theme, tileModifier ->
        ThemeTile(
            labelRes = theme.labelRes,
            iconRes = theme.iconRes,
            iconTint = theme.iconColor(),
            onClick = { onThemeClick(theme) },
            modifier = tileModifier,
        )
    }
}

/**
 * The tiles by rows, each row as tall as its tallest tile. Not a lazy grid: the items are few and
 * fixed, and a lazy grid does not level the height of a row. [tile] has to use the modifier it gets.
 */
@Composable
private fun <T> TileGrid(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    tile: @Composable (item: T, modifier: Modifier) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TileSpacing),
    ) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(TileSpacing),
            ) {
                rowItems.forEach { item ->
                    tile(
                        item,
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

/**
 * A button read by its name: the icon and its colour are decorative. The name takes as many lines as
 * it needs and the tile grows.
 */
@Composable
private fun ThemeTile(
    @StringRes labelRes: Int,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = TileMinHeight)
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = iconTint,
        )
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
