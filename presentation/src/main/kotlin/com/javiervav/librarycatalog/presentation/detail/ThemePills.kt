package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.iconColor
import com.javiervav.librarycatalog.presentation.common.softColor

/** Visible height of a pill with a normal font; it grows with the name. */
private val PillMinHeight = 32.dp

/**
 * The comic themes of a book, one pill per theme (design ficha-tematicas.md, style E2), in as many
 * lines as they need. [onThemeClick] receives the name of the [ComicThemeUIModel].
 */
@Composable
internal fun ThemePills(
    themes: List<ComicThemeUIModel>,
    onThemeClick: (themeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // No spacing between lines: each pill already takes 48 dp of height.
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        themes.forEach { theme ->
            ThemePill(theme = theme, onClick = { onThemeClick(theme.name) })
        }
    }
}

/** A button read by its action and the theme: the visible name and the icon are not read apart. */
@Composable
private fun ThemePill(theme: ComicThemeUIModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = stringResource(theme.labelRes)
    val description = stringResource(R.string.detail_theme_description, name)
    // A clickable Surface reserves by itself the 48 dp touch target around the pill, but has no role.
    Surface(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.Button
            contentDescription = description
        },
        shape = CircleShape,
        color = theme.softColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = PillMinHeight)
                // The vertical padding only shows when the name takes more than one line.
                .padding(start = 8.dp, top = 4.dp, end = 16.dp, bottom = 4.dp)
                .clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(theme.iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = theme.iconColor(),
            )
            Text(text = name, style = MaterialTheme.typography.labelLarge)
        }
    }
}
