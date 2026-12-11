package com.javiervav.librarycatalog.presentation.membercards

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.presentation.R

/** Paints the dialog of [dialog] (design states 7 and 8, "Cambiar nombre"); every exit is [MemberCardsUIEvent]. */
@Composable
internal fun MemberCardsDialog(
    dialog: MemberCardsDialogUIModel,
    onEvent: (MemberCardsUIEvent) -> Unit,
) {
    val onDismiss = { onEvent(MemberCardsUIEvent.DialogDismissed) }
    when (dialog) {
        MemberCardsDialogUIModel.LimitReached -> LimitReachedDialog(onDismiss = onDismiss)
        is MemberCardsDialogUIModel.ConfirmDelete -> ConfirmDeleteDialog(
            name = dialog.name,
            onConfirm = { onEvent(MemberCardsUIEvent.DeleteConfirmed(dialog.cardId)) },
            onDismiss = onDismiss,
        )
        // A new card id restarts the field with that card's name.
        is MemberCardsDialogUIModel.Rename -> key(dialog.cardId) {
            RenameDialog(
                initialName = dialog.name,
                onConfirm = { name -> onEvent(MemberCardsUIEvent.RenameConfirmed(dialog.cardId, name)) },
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
internal fun LimitReachedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.membercards_limit_title)) },
        text = { Text(stringResource(R.string.membercards_limit_text)) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.membercards_limit_action)) }
        },
    )
}

/** No red and no undo (design, section 7); the initial focus is on "Cancelar". */
@Composable
private fun ConfirmDeleteDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { cancelFocus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.membercards_delete_title, name)) },
        text = { Text(stringResource(R.string.membercards_delete_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.membercards_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.focusRequester(cancelFocus)) {
                Text(stringResource(R.string.membercards_cancel))
            }
        },
    )
}

/**
 * The field lives in the UI (ADR-024). It cannot grow past [MemberCardRules.MAX_NAME_LENGTH]
 * UTF-16 units, the domain criterion, and "Guardar" needs [isValidCardName].
 */
@Composable
private fun RenameDialog(
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val fieldState = rememberTextFieldState(initialText = initialName)
    val canSave = isValidCardName(fieldState.text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.membercards_rename)) },
        text = {
            OutlinedTextField(
                state = fieldState,
                label = { Text(stringResource(R.string.membercards_name_label)) },
                lineLimits = TextFieldLineLimits.SingleLine,
                inputTransformation = InputTransformation.maxLengthTrim(MemberCardRules.MAX_NAME_LENGTH),
                supportingText = {
                    Text(
                        text = stringResource(
                            R.string.membercards_name_counter,
                            fieldState.text.length,
                            MemberCardRules.MAX_NAME_LENGTH,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(fieldState.text.toString()) },
                enabled = canSave,
            ) { Text(stringResource(R.string.membercards_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.membercards_cancel)) }
        },
    )
}
