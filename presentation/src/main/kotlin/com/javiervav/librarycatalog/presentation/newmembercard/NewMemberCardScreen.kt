package com.javiervav.librarycatalog.presentation.newmembercard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.StoredImage
import com.javiervav.librarycatalog.presentation.membercards.LimitReachedDialog
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import java.util.Locale

/** MIME filter of the system picker (ADR-042). */
private val ImageMimeTypes = arrayOf("image/*")

/**
 * "Nueva tarjeta" with state: gets its [NewMemberCardViewModel] for [sourceUri] (the image the
 * person picked, a navigation argument given by assisted injection) and collects its state.
 * [onClose] is the X, the "Entendido" of the limit dialog and any other way out without saving;
 * [onSaved] is called once after the card is saved (ui-models.md, 5e.6).
 */
@Composable
fun NewMemberCardScreen(
    sourceUri: String,
    onClose: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewMemberCardViewModel = hiltViewModel<NewMemberCardViewModel, NewMemberCardViewModel.Factory>(key = sourceUri) {
        it.create(sourceUri)
    },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NewMemberCardScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onClose = onClose,
        onSaved = onSaved,
        modifier = modifier,
    )
}

/**
 * "Nueva tarjeta" without state (design, section 6 and mockup B1 to B3). The name field lives in
 * the UI (ADR-024): [defaultNameToApply] fills it once, [MemberCardRules.MAX_NAME_LENGTH] limits
 * it and "Guardar" needs [NewMemberCardUIState.canSave]. The field never takes the focus by itself.
 */
@Composable
internal fun NewMemberCardScreen(
    state: NewMemberCardUIState,
    onEvent: (NewMemberCardUIEvent) -> Unit,
    onClose: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldState = rememberTextFieldState()
    val defaultNameTemplate = stringResource(R.string.newmembercard_default_name)
    var defaultNameApplied by rememberSaveable { mutableStateOf(false) }
    var savedNotified by rememberSaveable { mutableStateOf(false) }
    val latestOnSaved by rememberUpdatedState(onSaved)

    LaunchedEffect(state.existingNames) {
        val name = defaultNameToApply(
            existingNames = state.existingNames,
            alreadyApplied = defaultNameApplied,
            currentText = fieldState.text,
        ) { n -> String.format(Locale.ROOT, defaultNameTemplate, n) }
        if (state.existingNames != null) defaultNameApplied = true
        if (name != null) fieldState.setTextAndPlaceCursorAtEnd(name)
    }
    LaunchedEffect(state.isSaved) {
        if (shouldNotifySaved(state.isSaved, savedNotified)) {
            savedNotified = true
            latestOnSaved()
        }
    }

    // Cancelling the picker (null) does nothing.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onEvent(NewMemberCardUIEvent.ChangeImage(uri.toString()))
    }
    val chooseImage = { picker.launch(ImageMimeTypes) }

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
                NewMemberCardTopBar(onClose = onClose)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ImagePreview(
                        image = state.image,
                        onChooseAnotherClick = chooseImage,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                    NameField(fieldState = fieldState, readOnly = state.isSaving)
                    if (state.image is NewMemberCardImageUIModel.Ready) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            TextButton(
                                onClick = chooseImage,
                                enabled = !state.isSaving,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) { Text(stringResource(R.string.newmembercard_change_image)) }
                        }
                    }
                }
                Button(
                    onClick = { onEvent(NewMemberCardUIEvent.Save(fieldState.text.toString())) },
                    enabled = state.canSave(fieldState.text.toString()),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                        .heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.membercards_save)) }
            }
        }
    }

    if (state.showLimitDialog) LimitReachedDialog(onDismiss = onClose)
    if (state.showNoSpaceDialog) {
        val dismiss = { onEvent(NewMemberCardUIEvent.NoSpaceDialogDismissed) }
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.newmembercard_no_space_title)) },
            text = { Text(stringResource(R.string.newmembercard_no_space_text)) },
            confirmButton = {
                TextButton(onClick = dismiss) { Text(stringResource(R.string.newmembercard_no_space_action)) }
            },
        )
    }
}

/** Small top bar: the X ("Cerrar") on the left and the title. */
@Composable
private fun NewMemberCardTopBar(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.newmembercard_close_description),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.newmembercard_title),
            modifier = Modifier
                .padding(start = 4.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Preview slot (mockup B1 to B3): the whole image, the preparing indicator or the error panel. */
@Composable
private fun ImagePreview(
    image: NewMemberCardImageUIModel,
    onChooseAnotherClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (image) {
            NewMemberCardImageUIModel.Preparing -> Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(40.dp))
                Text(
                    text = stringResource(R.string.newmembercard_preparing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            is NewMemberCardImageUIModel.Ready -> StoredImage(
                imagePath = image.path,
                contentDescription = null,
                unreadable = { UnreadablePanel(onChooseAnotherClick) },
            )
            NewMemberCardImageUIModel.Unreadable -> UnreadablePanel(onChooseAnotherClick)
        }
    }
}

/** Design B3: neutral icon (not red), one message and the tonal "Elegir otra imagen". */
@Composable
private fun UnreadablePanel(onChooseAnotherClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_error),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.newmembercard_error_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        FilledTonalButton(onClick = onChooseAnotherClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.membercards_image_error_action))
        }
    }
}

/** Same limit and counter as the rename dialog: at most [MemberCardRules.MAX_NAME_LENGTH] UTF-16 units. */
@Composable
private fun NameField(
    fieldState: TextFieldState,
    readOnly: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        state = fieldState,
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        label = { Text(stringResource(R.string.membercards_name_label)) },
        lineLimits = TextFieldLineLimits.SingleLine,
        inputTransformation = InputTransformation.maxLengthTrim(MemberCardRules.MAX_NAME_LENGTH),
        supportingText = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(R.string.newmembercard_name_help),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        R.string.membercards_name_counter,
                        fieldState.text.length,
                        MemberCardRules.MAX_NAME_LENGTH,
                    ),
                )
            }
        },
    )
}
