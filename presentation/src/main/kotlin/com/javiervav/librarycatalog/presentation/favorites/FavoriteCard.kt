package com.javiervav.librarycatalog.presentation.favorites

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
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

/** Minimum height of a row; it grows with its texts. */
private val RowMinHeight = 80.dp

/** Outline of the marked card in the move mode (favoritos.md, 12.2). */
private val MarkedOutline = 3.dp

/** In the move mode the card's buttons are neither drawn nor read, but keep their space. */
internal fun Modifier.hiddenInMoveMode(hidden: Boolean): Modifier =
    if (hidden) alpha(0f).clearAndSetSemantics { } else this

/** Spoken status of a check, also announced when it ends (rows 1 to 8 of the design table). */
@StringRes
private fun AvailabilityCheckUIModel.statusText(): Int = when (this) {
    AvailabilityCheckUIModel.NotChecked -> R.string.favorites_status_not_checked
    AvailabilityCheckUIModel.Checking -> R.string.favorites_status_checking
    AvailabilityCheckUIModel.Available -> R.string.favorites_status_available
    AvailabilityCheckUIModel.Unavailable -> R.string.favorites_status_unavailable
    is AvailabilityCheckUIModel.Failed -> when (error) {
        ErrorUIModel.NoConnection -> R.string.favorites_status_error_no_connection
        ErrorUIModel.ServiceUnavailable -> R.string.favorites_status_error_service
    }
    AvailabilityCheckUIModel.NotInCatalog -> R.string.favorites_status_not_in_catalog
}

/** A finished check (result or error) whose text is announced when it arrives. */
private fun AvailabilityCheckUIModel.isResult(): Boolean = when (this) {
    AvailabilityCheckUIModel.NotChecked, AvailabilityCheckUIModel.Checking -> false
    else -> true
}

/**
 * Favorite row of the compact list (favoritos-cuadricula.md, section 2; ui-models.md, 5c.13):
 * cover, short title, call number and room of the first block, heart and availability slot. No
 * fixed height: call number and room are never cut. Tapping the row (outside the two buttons, also
 * on the slot texts "Ver ficha" and "Ya no está") opens the detail. Accessibility order: body,
 * availability slot, heart. The heart and the 72 x 96 dp cover are the accepted intermediate state.
 *
 * Move mode (ui-models.md, 5c.11): [onLongClick] (null when the mode cannot start) goes on the
 * body layer next to the click and enters the mode. With [moveMode] on, the heart and the
 * availability slot are not drawn nor answer (their space stays, so the list does not jump) and the
 * body has neither click nor long click. The [marked] card is the one that moves:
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
    // Only a single-block card has a check (ADR-040).
    val check = (copies as? FavoriteCopiesUIModel.SingleBlock)?.check
    val statusText = check?.let { stringResource(it.statusText()) }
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
        // Right padding is 4 dp: the 48 dp buttons keep their area.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowMinHeight)
                .padding(start = 8.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(CoverDefaults.FavoriteGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The box is decorative and has no touch of its own: the body layer receives it.
            CoverImage(
                coverIsbn = favorite.coverIsbn,
                localCoverId = favorite.localCoverId,
                size = CoverSize.LIST,
            )
            // No pointer input here, so taps reach the body layer; the body also reads it.
            Column(modifier = Modifier.weight(1f).clearAndSetSemantics { }) {
                Text(
                    text = favorite.shortTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                ShelfMark(
                    group = groups.firstOrNull(),
                    moreCopies = (copies as? FavoriteCopiesUIModel.MultipleBlocks)?.moreCopies,
                )
            }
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
            AvailabilitySlotBox(
                slot = copies.availabilitySlot(),
                title = favorite.title,
                error = (check as? AvailabilityCheckUIModel.Failed)?.error,
                onRefreshClick = onRefreshClick,
                hidden = moveMode,
            )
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
 * Call number and room of the block shown, never with a line limit (they may wrap, and the row
 * grows). Without copies, "Sin ejemplares" instead. [moreCopies] (several blocks) follows the room.
 */
@Composable
private fun ShelfMark(group: ShelfMarkGroupUIModel?, moreCopies: Int?) {
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    if (group == null) {
        // Not an error: neutral tone (design, "Sin ejemplares").
        Text(
            text = stringResource(R.string.favorites_no_copies_short),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = variant,
        )
        return
    }
    val callNumber = group.callNumber
    Text(
        text = callNumber ?: stringResource(R.string.favorites_call_number_missing),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = if (callNumber != null) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (callNumber != null) FontStyle.Normal else FontStyle.Italic,
        color = if (callNumber != null) MaterialTheme.colorScheme.onSurface else variant,
    )
    val location = group.location
    val missing = stringResource(R.string.favorites_location_missing)
    val more = moreCopies?.let { stringResource(R.string.favorites_more_copies, it) }
    Text(
        text = buildAnnotatedString {
            if (location == null) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(missing) }
            } else {
                append(location)
            }
            if (more != null) append(" · $more")
        },
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = variant,
    )
}
