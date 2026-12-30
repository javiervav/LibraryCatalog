package com.javiervav.librarycatalog.presentation.explore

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import kotlinx.coroutines.flow.drop

private val TileSpacing = 8.dp
private val TileMinHeight = 64.dp
private val TileShape = RoundedCornerShape(16.dp)

/**
 * Explore screen: the fixed tiles of the comic themes. It has no ViewModel and no state: there is
 * nothing to load, and nothing is requested until a theme is opened. [onThemeClick] receives the
 * name of the [ComicThemeUIModel]. The content goes to the top when [scrollToTopRequest], a
 * counter, changes after the screen entered the composition (navigation.md, 6.3).
 */
@Composable
fun ExploreScreen(
    onThemeClick: (themeId: String) -> Unit,
    scrollToTopRequest: Int,
    modifier: Modifier = Modifier,
) {
    // Kept across navigation and rotation by the entry's saveable state.
    val scrollState = rememberScrollState()
    val currentRequest by rememberUpdatedState(scrollToTopRequest)
    LaunchedEffect(scrollState) {
        snapshotFlow { currentRequest }
            .drop(1)
            .collect { scrollState.scrollTo(0) }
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
                ExploreTopBar()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.explore_subtitle),
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .semantics { heading() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ThemeGrid(columns = columns, onThemeClick = onThemeClick)
                }
            }
        }
    }
}

/** Small top bar with the title (a heading), as in the other tabs. */
@Composable
private fun ExploreTopBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.explore_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * The tiles by rows, each row as tall as its tallest tile. Not a lazy grid: the items are few and
 * fixed, and a lazy grid does not level the height of a row.
 */
@Composable
private fun ThemeGrid(
    columns: Int,
    onThemeClick: (themeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TileSpacing),
    ) {
        ComicThemeUIModel.entries.chunked(columns).forEach { themes ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(TileSpacing),
            ) {
                themes.forEach { theme ->
                    ThemeTile(
                        theme = theme,
                        onClick = { onThemeClick(theme.name) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

/** A button read by its name: the icon and its colour are decorative. */
@Composable
private fun ThemeTile(theme: ComicThemeUIModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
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
            imageVector = ImageVector.vectorResource(theme.iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = theme.iconColor(),
        )
        Text(
            text = stringResource(theme.labelRes),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
        )
    }
}
