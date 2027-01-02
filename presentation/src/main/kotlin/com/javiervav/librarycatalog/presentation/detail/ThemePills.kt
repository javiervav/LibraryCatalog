package com.javiervav.librarycatalog.presentation.detail

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.common.iconColor
import com.javiervav.librarycatalog.presentation.common.softColor

/** Visible height of a pill with a normal font; it grows with the name. */
private val PillMinHeight = 32.dp

/**
 * The themes of a book, one pill per theme (design ficha-tematicas.md, style E2, and
 * explorar-infantil.md, section 7), in as many lines as they need. [onThemeClick] receives where
 * the pill leads.
 */
@Composable
internal fun ThemePills(
    themes: List<ThemeTargetUIModel>,
    onThemeClick: (ThemeTargetUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    // No spacing between lines: each pill already takes 48 dp of height.
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        themes.forEach { target ->
            ThemePill(target = target, onClick = { onThemeClick(target) })
        }
    }
}

/** Spoken action of a pill, by what it opens (explorar-infantil.md, section 9). */
@StringRes
internal fun ThemeTargetUIModel.descriptionRes(): Int = when (this) {
    is ThemeTargetUIModel.Comics -> R.string.detail_theme_description
    is ThemeTargetUIModel.Children -> R.string.detail_theme_description_children
    is ThemeTargetUIModel.ChildrenComics -> R.string.detail_theme_description_children_comics
}

/** The name, icon and colours of a pill: those of the tile of its theme. */
private class PillLook(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val iconTint: Color,
    val background: Color,
)

@Composable
@ReadOnlyComposable
private fun ThemeTargetUIModel.look(): PillLook = when (this) {
    is ThemeTargetUIModel.Comics -> theme.look()
    is ThemeTargetUIModel.ChildrenComics -> theme.look()
    is ThemeTargetUIModel.Children ->
        PillLook(theme.labelRes, theme.iconRes, theme.iconColor(), theme.softColor())
}

@Composable
@ReadOnlyComposable
private fun ComicThemeUIModel.look(): PillLook =
    PillLook(labelRes, iconRes, iconColor(), softColor())

/** A button read by its action and the theme: the visible name and the icon are not read apart. */
@Composable
private fun ThemePill(
    target: ThemeTargetUIModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = target.look()
    val name = stringResource(look.labelRes)
    val description = stringResource(target.descriptionRes(), name)
    // A clickable Surface reserves by itself the 48 dp touch target around the pill, but has no role.
    Surface(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.Button
            contentDescription = description
        },
        shape = CircleShape,
        color = look.background,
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
                imageVector = ImageVector.vectorResource(look.iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = look.iconTint,
            )
            Text(text = name, style = MaterialTheme.typography.labelLarge)
        }
    }
}
