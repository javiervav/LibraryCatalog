package com.javiervav.librarycatalog.presentation.favorites

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.CoverDefaults
import com.javiervav.librarycatalog.presentation.common.CoverImage
import com.javiervav.librarycatalog.presentation.common.CoverSize
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.search.availableColor

/** Outline of the marked card in the move mode (favoritos.md, 12.2). */
private val MarkedOutline = 3.dp

/** In the move mode the card's buttons are neither drawn nor read, but keep their space. */
private fun Modifier.hiddenInMoveMode(hidden: Boolean): Modifier =
    if (hidden) alpha(0f).clearAndSetSemantics { } else this

/** Colour role of the status line; never the only cue (an icon and a text always go with it). */
private enum class StatusTone { Neutral, Available, Error }

private class StatusStyle(
    @StringRes val text: Int,
    @DrawableRes val icon: Int?,
    val tone: StatusTone,
)

/** Rows 1 to 8 of the design table "Estados de la comprobación de disponibilidad". */
private fun AvailabilityCheckUIModel.statusStyle(): StatusStyle = when (this) {
    AvailabilityCheckUIModel.NotChecked ->
        StatusStyle(R.string.favorites_status_not_checked, R.drawable.ic_help_outline, StatusTone.Neutral)
    AvailabilityCheckUIModel.Checking ->
        StatusStyle(R.string.favorites_status_checking, null, StatusTone.Neutral)
    AvailabilityCheckUIModel.Available ->
        StatusStyle(R.string.favorites_status_available, R.drawable.ic_check_circle, StatusTone.Available)
    AvailabilityCheckUIModel.Unavailable ->
        StatusStyle(R.string.favorites_status_unavailable, R.drawable.ic_block, StatusTone.Neutral)
    is AvailabilityCheckUIModel.Failed -> when (error) {
        ErrorUIModel.NoConnection ->
            StatusStyle(R.string.favorites_status_error_no_connection, R.drawable.ic_error, StatusTone.Error)
        ErrorUIModel.ServiceUnavailable ->
            StatusStyle(R.string.favorites_status_error_service, R.drawable.ic_error, StatusTone.Error)
    }
    AvailabilityCheckUIModel.NotInCatalog ->
        StatusStyle(R.string.favorites_status_not_in_catalog, R.drawable.ic_info, StatusTone.Neutral)
}

/** Description of the refresh icon, which changes with the state (design, "Accesibilidad"). */
@StringRes
private fun AvailabilityCheckUIModel.refreshDescription(): Int? = when (this) {
    AvailabilityCheckUIModel.NotChecked -> R.string.favorites_action_check
    AvailabilityCheckUIModel.Checking -> null
    AvailabilityCheckUIModel.Available, AvailabilityCheckUIModel.Unavailable -> R.string.favorites_action_recheck
    is AvailabilityCheckUIModel.Failed -> R.string.favorites_action_retry
    AvailabilityCheckUIModel.NotInCatalog -> null
}

/** A finished check (result or error) whose text is announced when it arrives. */
private fun AvailabilityCheckUIModel.isResult(): Boolean = when (this) {
    AvailabilityCheckUIModel.NotChecked, AvailabilityCheckUIModel.Checking -> false
    else -> true
}

/**
 * Favorite card B3 (favoritos.md): title and heart, one two-line block per distinct copy, and the
 * availability line. Tapping the card (outside the two buttons) opens the detail. Accessibility
 * order: body, refresh icon, heart.
 *
 * Move mode (ui-models.md, 5c.11): [onLongClick] (null when the mode cannot start) goes on the
 * body layer next to the click and enters the mode. With [moveMode] on, the heart, the refresh
 * icon and "Quitar de favoritos" are not drawn nor answer (their space stays, so the list does not
 * jump) and the body has neither click nor long click. The [marked] card is the one that moves:
 * secondaryContainer background and a 3 dp primary outline.
 *
 * TalkBack (M12): [moveSteps] are the steps that make sense for this card outside the mode (empty
 * when the mode is on, an order is pending or there is nothing to move); each one becomes a custom
 * action on the body that calls [onMoveStep].
 */
@Composable
internal fun FavoriteCard(
    favorite: FavoriteUIModel,
    onClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    bodyFocusRequester: FocusRequester? = null,
    onLongClick: (() -> Unit)? = null,
    moveMode: Boolean = false,
    marked: Boolean = false,
    moveSteps: Set<MoveStep> = emptySet(),
    onMoveStep: (MoveStep) -> Unit = {},
) {
    val copies = favorite.copies
    val groups = when (copies) {
        is FavoriteCopiesUIModel.SingleBlock -> listOfNotNull(copies.group)
        is FavoriteCopiesUIModel.MultipleBlocks -> listOf(copies.first)
    }
    // Only a single-block card has a check, a status line and a refresh icon (ADR-040).
    val check = (copies as? FavoriteCopiesUIModel.SingleBlock)?.check
    val style = check?.statusStyle()
    val statusText = style?.let { stringResource(it.text) }
    val copiesSpoken = copiesSpoken(groups)
    val bodyDescription = when (copies) {
        is FavoriteCopiesUIModel.SingleBlock ->
            spokenDescription(listOf(favorite.title) + copiesSpoken + listOfNotNull(statusText))
        is FavoriteCopiesUIModel.MultipleBlocks -> spokenDescription(
            listOf(favorite.title) + copiesSpoken +
                pluralStringResource(R.plurals.favorites_more_copies_spoken, copies.moreCopies, copies.moreCopies) +
                stringResource(R.string.favorites_see_availability_in_detail),
        )
    }
    val shape = RoundedCornerShape(16.dp)
    val moveActions = moveActions(if (moveMode) emptySet() else moveSteps, onMoveStep)

    // The result is announced only when a check ends while the card is on screen, not every time
    // the card is composed again (for example when it scrolls back into view).
    var lastCheck by remember { mutableStateOf(check) }
    var announcement by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(check) {
        announcement = if (lastCheck == AvailabilityCheckUIModel.Checking && check?.isResult() == true) {
            statusText
        } else {
            null
        }
        lastCheck = check
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (marked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            )
            .then(if (marked) Modifier.border(MarkedOutline, MaterialTheme.colorScheme.primary, shape) else Modifier)
            .semantics { isTraversalGroup = true },
    ) {
        // Body: a layer behind the content, so that the two buttons are separate elements.
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(if (bodyFocusRequester != null) Modifier.focusRequester(bodyFocusRequester) else Modifier)
                .then(
                    if (moveMode) {
                        // No click in the mode; the marked card stays focusable for the accessibility focus.
                        if (marked) Modifier.focusable() else Modifier
                    } else {
                        Modifier.combinedClickable(
                            onClickLabel = stringResource(R.string.favorites_action_open_detail),
                            onLongClickLabel = onLongClick?.let { stringResource(R.string.favorites_move_title) },
                            onLongClick = onLongClick,
                            onClick = onClick,
                        )
                    },
                )
                .semantics {
                    contentDescription = bodyDescription
                    traversalIndex = 0f
                    if (moveActions.isNotEmpty()) customActions = moveActions
                },
        )
        // Right padding is 4 dp: the 48 dp buttons keep their area and the icons sit 16 dp in.
        Column(modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp)) {
            // Top block: cover box on the left (design A, 3.1), header and copies on the right.
            Row(verticalAlignment = Alignment.Top) {
                // The box is decorative and has no touch of its own: the body layer receives it.
                CoverImage(
                    coverIsbn = favorite.coverIsbn,
                    localCoverId = favorite.localCoverId,
                    size = CoverSize.LIST,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Spacer(Modifier.width(CoverDefaults.ListGap))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = favorite.shortTitle,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp)
                                .clearAndSetSemantics { },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = onRemoveClick,
                            enabled = !moveMode,
                            modifier = Modifier
                                .size(48.dp)
                                .hiddenInMoveMode(moveMode)
                                .semantics { traversalIndex = 2f },
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.ic_favorite),
                                contentDescription = stringResource(R.string.favorites_action_remove, favorite.title),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    ShelfMarks(
                        groups = groups,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clearAndSetSemantics { },
                    )
                    if (copies is FavoriteCopiesUIModel.MultipleBlocks) {
                        MoreCopiesLine(
                            moreCopies = copies.moreCopies,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    }
                }
            }
            // Bottom row, full width of the card, under the cover.
            when (copies) {
                is FavoriteCopiesUIModel.MultipleBlocks -> SeeAvailabilityFooter(
                    modifier = Modifier.padding(end = 12.dp, bottom = 12.dp),
                )
                is FavoriteCopiesUIModel.SingleBlock -> if (check == null || style == null) {
                    Spacer(Modifier.height(12.dp))
                } else if (check == AvailabilityCheckUIModel.NotInCatalog) {
                    NotInCatalogLine(
                        style = style,
                        onRemoveClick = onRemoveClick,
                        modifier = Modifier.padding(top = 8.dp, end = 12.dp, bottom = 12.dp),
                        hidden = moveMode,
                    )
                } else {
                    AvailabilityLine(
                        check = check,
                        style = style,
                        title = favorite.title,
                        onRefreshClick = onRefreshClick,
                        hidden = moveMode,
                    )
                }
            }
        }
        announcement?.let { text ->
            val mode = if (check is AvailabilityCheckUIModel.Failed) LiveRegionMode.Assertive else LiveRegionMode.Polite
            // Invisible node that carries the live region (polite; errors assertive).
            Box(
                Modifier
                    .size(1.dp)
                    .semantics {
                        liveRegion = mode
                        contentDescription = text
                        traversalIndex = 3f
                    },
            )
        }
    }
}

/** M12: the custom actions of [steps], in the order top, up, down, bottom. Each saves at once. */
@Composable
private fun moveActions(steps: Set<MoveStep>, onMoveStep: (MoveStep) -> Unit): List<CustomAccessibilityAction> {
    val top = stringResource(R.string.favorites_move_action_top)
    val up = stringResource(R.string.favorites_move_action_up)
    val down = stringResource(R.string.favorites_move_action_down)
    val bottom = stringResource(R.string.favorites_move_action_bottom)
    return MoveStep.entries.filter { it in steps }.map { step ->
        val label = when (step) {
            MoveStep.TOP -> top
            MoveStep.UP -> up
            MoveStep.DOWN -> down
            MoveStep.BOTTOM -> bottom
        }
        CustomAccessibilityAction(label) {
            onMoveStep(step)
            true
        }
    }
}

/** Spoken form of the copies: "Signatura X. Sala Y." of the block shown, or "no copies". */
@Composable
private fun copiesSpoken(groups: List<ShelfMarkGroupUIModel>): List<String> {
    if (groups.isEmpty()) return listOf(stringResource(R.string.favorites_no_copies))
    return groups.map { group ->
        val parts = listOfNotNull(
            if (group.copies >= 2) pluralStringResource(R.plurals.favorites_copies_spoken, group.copies, group.copies) else null,
            group.callNumber?.let { stringResource(R.string.favorites_call_number_spoken, it) }
                ?: stringResource(R.string.favorites_call_number_missing),
            group.location?.let { stringResource(R.string.favorites_location_spoken, it) }
                ?: stringResource(R.string.favorites_location_missing),
        )
        parts.joinToString(separator = ". ")
    }
}

/**
 * Rest line of a multiple-block card (design 14.3). Not a button: no click, no focus, no semantics
 * of their own (the body reads it).
 */
@Composable
private fun MoreCopiesLine(moreCopies: Int, modifier: Modifier = Modifier) {
    Text(
        text = pluralStringResource(R.plurals.favorites_more_copies, moreCopies, moreCopies),
        modifier = modifier.padding(top = 2.dp).clearAndSetSemantics { },
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Footer of a multiple-block card (design 14.3): no click, no focus; the arrow is not dimmed. */
@Composable
private fun SeeAvailabilityFooter(modifier: Modifier = Modifier) {
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 12.dp).clearAndSetSemantics { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.favorites_see_availability_in_detail),
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            color = variant,
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = variant,
        )
    }
}

/** One two-line block per distinct copy: 2 dp between the lines, 8 dp between blocks, no dividers. */
@Composable
private fun ShelfMarks(groups: List<ShelfMarkGroupUIModel>, modifier: Modifier = Modifier) {
    if (groups.isEmpty()) {
        // Not an error: neutral tone (design, "Sin ejemplares").
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_block),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.favorites_no_copies),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        groups.forEach { group ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                CallNumberLine(group.callNumber)
                LocationLine(group.location, group.copies)
            }
        }
    }
}

/** "Signatura: " at 14 sp and the value at 18 sp, medium weight, without line breaks inside. */
@Composable
private fun CallNumberLine(callNumber: String?) {
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    if (callNumber == null) {
        Text(
            text = stringResource(R.string.favorites_call_number_missing),
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = variant,
            fontStyle = FontStyle.Italic,
        )
        return
    }
    val label = stringResource(R.string.favorites_call_number_label)
    val onSurface = MaterialTheme.colorScheme.onSurface
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontSize = 14.sp, color = variant)) { append("$label ") }
            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = onSurface)) {
                append(callNumber.withNonBreakingSpaces())
            }
        },
        lineHeight = 24.sp,
    )
}

/** "Sala: value", plus " · n ejemplares" for identical copies. No parentheses. */
@Composable
private fun LocationLine(location: String?, copies: Int) {
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val label = stringResource(R.string.favorites_location_label)
    val missing = stringResource(R.string.favorites_location_missing)
    val suffix = if (copies >= 2) pluralStringResource(R.plurals.favorites_copies_suffix, copies, copies) else null
    Text(
        text = buildAnnotatedString {
            if (location == null) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = variant)) { append(missing) }
            } else {
                withStyle(SpanStyle(color = variant)) { append("$label ") }
                withStyle(SpanStyle(color = onSurface)) { append(location) }
            }
            if (suffix != null) {
                withStyle(SpanStyle(color = variant)) { append(" $suffix") }
            }
        },
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
}

@Composable
private fun StatusTone.color(): Color = when (this) {
    StatusTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
    StatusTone.Available -> availableColor()
    StatusTone.Error -> MaterialTheme.colorScheme.error
}

/** Icon (20 dp) + text, in the colour of the tone. Hidden from accessibility: the body reads it. */
@Composable
private fun StatusText(style: StatusStyle, modifier: Modifier = Modifier) {
    val color = style.tone.color()
    Row(
        modifier = modifier.clearAndSetSemantics { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        style.icon?.let { icon ->
            Icon(
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = color,
            )
        }
        Text(text = stringResource(style.text), style = MaterialTheme.typography.labelLarge, color = color)
    }
}

/** State on the left and the 48 dp refresh slot on the right (rows 1 to 6 and 8). */
@Composable
private fun AvailabilityLine(
    check: AvailabilityCheckUIModel,
    style: StatusStyle,
    title: String,
    onRefreshClick: () -> Unit,
    hidden: Boolean,
) {
    val checking = check == AvailabilityCheckUIModel.Checking
    val description = check.refreshDescription()
        ?.let { stringResource(it, title) }
        ?: stringResource(R.string.favorites_checking_description)
    val tint = if (check is AvailabilityCheckUIModel.Failed) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusText(style = style, modifier = Modifier.weight(1f).padding(end = 8.dp))
        // One element for both the icon and the progress indicator, so that the accessibility
        // focus stays on it while the check runs and when it ends.
        Box(
            modifier = Modifier
                .size(48.dp)
                .hiddenInMoveMode(hidden)
                .clip(CircleShape)
                .then(
                    if (checking || hidden) Modifier else Modifier.clickable(role = Role.Button, onClick = onRefreshClick),
                )
                // Hidden: no description at all (the clearing modifier above also drops it).
                .then(
                    if (hidden) {
                        Modifier
                    } else {
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription = description
                            traversalIndex = 1f
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checking) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
            } else {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_refresh),
                    contentDescription = null,
                    tint = tint,
                )
            }
        }
    }
}

/** Row 7: no refresh icon; the text button removes the favorite (same as the heart). */
@Composable
private fun NotInCatalogLine(
    style: StatusStyle,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StatusText(style = style, modifier = Modifier.heightIn(min = 24.dp))
        Text(
            text = stringResource(R.string.favorites_status_not_in_catalog_support),
            modifier = Modifier.padding(top = 2.dp).clearAndSetSemantics { },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = onRemoveClick,
            enabled = !hidden,
            modifier = Modifier
                .padding(top = 4.dp)
                .offset(x = (-12).dp)
                .heightIn(min = 48.dp)
                .hiddenInMoveMode(hidden)
                .semantics { traversalIndex = 1f },
            contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
            Text(stringResource(R.string.favorites_action_remove_text))
        }
    }
}
