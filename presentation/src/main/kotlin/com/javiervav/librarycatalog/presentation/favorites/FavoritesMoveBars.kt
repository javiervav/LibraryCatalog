package com.javiervav.librarycatalog.presentation.favorites

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Minimum height of the move bar, without the system bar inset (favoritos-orden.md, 1.1; M14). */
private val MoveBarHeight = 64.dp

/** Opacity of a step that cannot change the order (design 1.4). */
private const val DisabledStepAlpha = 0.38f

/**
 * Contextual top bar of the move mode (design 1.1): X "Cancelar", the title and "Listo". It takes
 * the place of the "Favoritos" bar, with the same 56 dp.
 */
@Composable
internal fun FavoritesMoveTopBar(
    onCancel: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onCancel) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.favorites_move_cancel),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.favorites_move_title),
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onClick = onDone) {
            Text(stringResource(R.string.favorites_move_done))
        }
    }
}

/**
 * Bottom bar of the move mode (ui-models.md, 5c.11, M14): 64 dp plus the system bar inset, four
 * tonal buttons that do not change in height unless the font grows. Steps not in [available] are
 * drawn at 38 % and do not answer. Up and Down repeat while held (M5): [onRepeatStep] applies one
 * repeated step and returns whether the order changed (false stops the repetition), and
 * [onRepeatEnd] is called once when a press that repeated ends. A plain tap calls [onStep].
 */
@Composable
internal fun FavoritesMoveBar(
    available: Set<MoveStep>,
    onStep: (MoveStep) -> Unit,
    onRepeatStep: (MoveStep) -> Boolean,
    onRepeatEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .heightIn(min = MoveBarHeight)
                // Gives every button the full row height, also when the labels take two lines.
                .height(IntrinsicSize.Min)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MoveBarButton(
                icon = R.drawable.ic_vertical_align_top,
                label = R.string.favorites_move_top,
                enabled = MoveStep.TOP in available,
                onClick = { onStep(MoveStep.TOP) },
                modifier = Modifier.weight(1f),
            )
            MoveBarButton(
                icon = R.drawable.ic_arrow_upward,
                label = R.string.favorites_move_up,
                enabled = MoveStep.UP in available,
                onClick = { onStep(MoveStep.UP) },
                modifier = Modifier.weight(1f),
                onRepeat = { onRepeatStep(MoveStep.UP) },
                onRepeatEnd = onRepeatEnd,
            )
            MoveBarButton(
                icon = R.drawable.ic_arrow_downward,
                label = R.string.favorites_move_down,
                enabled = MoveStep.DOWN in available,
                onClick = { onStep(MoveStep.DOWN) },
                modifier = Modifier.weight(1f),
                onRepeat = { onRepeatStep(MoveStep.DOWN) },
                onRepeatEnd = onRepeatEnd,
            )
            MoveBarButton(
                icon = R.drawable.ic_vertical_align_bottom,
                label = R.string.favorites_move_bottom,
                enabled = MoveStep.BOTTOM in available,
                onClick = { onStep(MoveStep.BOTTOM) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MoveBarButton(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRepeat: (() -> Boolean)? = null,
    onRepeatEnd: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hold = remember { HoldState() }
    val currentRepeat by rememberUpdatedState(onRepeat)
    val currentRepeatEnd by rememberUpdatedState(onRepeatEnd)
    // A button that was disabled while pressed (the end of the list) may leave the flag set.
    LaunchedEffect(enabled) { hold.ignoreNextClick = false }
    if (onRepeat != null) {
        // M5: while pressed, repeat the step; a tap that follows a repeating press is ignored.
        LaunchedEffect(interactionSource) {
            var loop: Job? = null
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        loop?.cancel()
                        hold.ignoreNextClick = false
                        loop = launch {
                            repeatWhileHeld(
                                hold = hold,
                                onRepeat = { currentRepeat?.invoke() ?: false },
                                onEnd = { currentRepeatEnd() },
                            )
                        }
                    }
                    is PressInteraction.Release -> loop?.cancel()
                    is PressInteraction.Cancel -> {
                        loop?.cancel()
                        hold.ignoreNextClick = false
                    }
                }
            }
        }
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 6.dp)
            .alpha(if (enabled) 1f else DisabledStepAlpha)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    // Without a press (TalkBack, keyboard) this is always one step.
                    if (hold.ignoreNextClick) hold.ignoreNextClick = false else onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Per-button flag of the hold-to-repeat: the click that ends a press that repeated is ignored. */
internal class HoldState {
    var ignoreNextClick = false
}

/**
 * M5: waits [nextRepeatDelayMillis] for the time held and applies one step, until [onRepeat]
 * returns false (the end of the list) or the press ends (cancellation). [onEnd] runs once if at
 * least one step was repeated. The only wait loop allowed in the UI (ADR-056, 3(b)).
 * [timeSource] is a parameter only so that tests can run it in virtual time.
 */
internal suspend fun repeatWhileHeld(
    hold: HoldState,
    onRepeat: () -> Boolean,
    onEnd: () -> Unit,
    timeSource: TimeSource = TimeSource.Monotonic,
) {
    val start = timeSource.markNow()
    var repeated = false
    try {
        while (true) {
            delay(nextRepeatDelayMillis(start.elapsedNow().inWholeMilliseconds))
            if (!onRepeat()) break
            repeated = true
            hold.ignoreNextClick = true
        }
    } finally {
        if (repeated) onEnd()
    }
}
