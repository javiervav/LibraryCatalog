package com.javiervav.librarycatalog.presentation.favorites

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.search.availableColor

/** What the 48 dp slot of a favorite shows (favoritos-cuadricula.md, section 3). */
internal enum class AvailabilitySlot { CHECK, CHECKING, AVAILABLE, UNAVAILABLE, ERROR, NOT_IN_CATALOG, SEE_DETAIL }

/** MultipleBlocks -> SEE_DETAIL; SingleBlock -> from its check. */
internal fun FavoriteCopiesUIModel.availabilitySlot(): AvailabilitySlot = when (this) {
    is FavoriteCopiesUIModel.MultipleBlocks -> AvailabilitySlot.SEE_DETAIL
    is FavoriteCopiesUIModel.SingleBlock -> when (check) {
        AvailabilityCheckUIModel.NotChecked -> AvailabilitySlot.CHECK
        AvailabilityCheckUIModel.Checking -> AvailabilitySlot.CHECKING
        AvailabilityCheckUIModel.Available -> AvailabilitySlot.AVAILABLE
        AvailabilityCheckUIModel.Unavailable -> AvailabilitySlot.UNAVAILABLE
        is AvailabilityCheckUIModel.Failed -> AvailabilitySlot.ERROR
        AvailabilityCheckUIModel.NotInCatalog -> AvailabilitySlot.NOT_IN_CATALOG
    }
}

private val SlotSize = 48.dp
private val SlotCircle = 40.dp
private val SlotOutline = 1.dp

/**
 * The availability slot. The five check states are one element (icon or progress indicator), so
 * that the accessibility focus stays on it while the check runs and when it ends. The two text
 * states have no click nor semantics of their own: the card body receives the tap and reads them.
 *
 * [error] is the cause of an ERROR slot, spoken in its description. With [hidden] (move mode) the
 * slot is neither drawn nor read nor answers, but keeps its space.
 */
@Composable
internal fun AvailabilitySlotBox(
    slot: AvailabilitySlot,
    title: String,
    error: ErrorUIModel?,
    onRefreshClick: () -> Unit,
    hidden: Boolean,
    modifier: Modifier = Modifier,
) {
    when (slot) {
        AvailabilitySlot.NOT_IN_CATALOG ->
            SlotText(R.string.favorites_slot_not_in_catalog, modifier.hiddenInMoveMode(hidden))
        AvailabilitySlot.SEE_DETAIL ->
            SlotText(R.string.favorites_slot_see_detail, modifier.hiddenInMoveMode(hidden))
        else -> SlotButton(slot, title, error, onRefreshClick, hidden, modifier)
    }
}

@Composable
private fun SlotButton(
    slot: AvailabilitySlot,
    title: String,
    error: ErrorUIModel?,
    onRefreshClick: () -> Unit,
    hidden: Boolean,
    modifier: Modifier = Modifier,
) {
    val checking = slot == AvailabilitySlot.CHECKING
    val description = if (checking) {
        stringResource(R.string.favorites_checking_description)
    } else {
        stringResource(slotDescription(slot, error), title)
    }
    val touch = when {
        hidden -> Modifier
        // Swallows the tap: without this it would reach the body layer and open the detail.
        checking -> Modifier.pointerInput(Unit) { detectTapGestures { } }
        else -> Modifier.clickable(role = Role.Button, onClick = onRefreshClick)
    }
    Box(
        modifier = modifier
            .size(SlotSize)
            .hiddenInMoveMode(hidden)
            .clip(CircleShape)
            .then(touch)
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
        when (slot) {
            AvailabilitySlot.CHECKING ->
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
            AvailabilitySlot.CHECK -> Box(
                modifier = Modifier
                    .size(SlotCircle)
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                SlotIcon(R.drawable.ic_refresh, MaterialTheme.colorScheme.onSecondaryContainer, 24)
            }
            AvailabilitySlot.AVAILABLE -> OutlinedIcon(R.drawable.ic_check_circle, availableColor(), 28)
            AvailabilitySlot.UNAVAILABLE ->
                OutlinedIcon(R.drawable.ic_block, MaterialTheme.colorScheme.error, 28)
            AvailabilitySlot.ERROR ->
                OutlinedIcon(R.drawable.ic_warning, MaterialTheme.colorScheme.onSurfaceVariant, 24)
            AvailabilitySlot.NOT_IN_CATALOG, AvailabilitySlot.SEE_DETAIL -> Unit
        }
    }
}

/** Spoken result and action of a tappable slot (design, section 8); takes the title. */
@StringRes
private fun slotDescription(slot: AvailabilitySlot, error: ErrorUIModel?): Int = when (slot) {
    AvailabilitySlot.AVAILABLE -> R.string.favorites_action_recheck_available
    AvailabilitySlot.UNAVAILABLE -> R.string.favorites_action_recheck_unavailable
    AvailabilitySlot.ERROR -> when (error) {
        ErrorUIModel.NoConnection -> R.string.favorites_action_retry_no_connection
        else -> R.string.favorites_action_retry_service
    }
    else -> R.string.favorites_action_check
}

/** A result or error icon inside the 40 dp outlined circle. */
@Composable
private fun OutlinedIcon(@DrawableRes icon: Int, tint: Color, iconSize: Int) {
    Box(
        modifier = Modifier
            .size(SlotCircle)
            .border(SlotOutline, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        SlotIcon(icon, tint, iconSize)
    }
}

@Composable
private fun SlotIcon(@DrawableRes icon: Int, tint: Color, iconSize: Int) {
    Icon(
        imageVector = ImageVector.vectorResource(icon),
        contentDescription = null,
        modifier = Modifier.size(iconSize.dp),
        tint = tint,
    )
}

/**
 * As wide as its longest word and at least 48 dp: "Ver ficha" and "Ya no está" break between words,
 * never inside one, also with a large font.
 */
@Composable
private fun SlotText(@StringRes text: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .widthIn(min = SlotSize)
            .width(IntrinsicSize.Min)
            .heightIn(min = SlotSize)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(text),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
