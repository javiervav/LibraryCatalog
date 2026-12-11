package com.javiervav.librarycatalog.presentation.membercards

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth

/** MIME filter of the system picker (ADR-042). */
private val ImageMimeTypes = arrayOf("image/*")

/**
 * Member card screen with state: gets its [MemberCardsViewModel] and collects its state.
 * [onImagePicked] receives the URI (as a String) of the image chosen to add a new card, and
 * [onImageClick] the `imagePath` of the image the person tapped (ui-models.md, 5d.7).
 */
@Composable
fun MemberCardsScreen(
    onImagePicked: (String) -> Unit,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MemberCardsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MemberCardsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onImagePicked = onImagePicked,
        onImageClick = onImageClick,
        modifier = modifier,
    )
}

/**
 * Member card screen without state: renders the states of the design (tarjeta-de-socio.md,
 * section 4). It owns the two system pickers (ADR-042): one to add a card, whose result goes up
 * through [onImagePicked], and one to replace the image of a card, whose result becomes
 * [MemberCardsUIEvent.ReplaceImage]. Cancelling a picker does nothing.
 */
@Composable
internal fun MemberCardsScreen(
    state: MemberCardsUIState,
    onEvent: (MemberCardsUIEvent) -> Unit,
    onImagePicked: (String) -> Unit,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val addPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImagePicked(uri.toString())
    }
    // The card being replaced is kept across rotation and process death while the picker is open.
    var replaceTargetId by rememberSaveable { mutableStateOf<String?>(null) }
    val replacePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val cardId = replaceTargetId
        replaceTargetId = null
        if (uri != null && cardId != null) onEvent(MemberCardsUIEvent.ReplaceImage(cardId, uri.toString()))
    }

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
                MemberCardsTopBar(
                    showAdd = state is MemberCardsUIState.Content,
                    onAddClick = {
                        // "+" at the limit explains it with a dialog (M11) instead of opening the picker.
                        if (state is MemberCardsUIState.Content && !state.canAdd) {
                            onEvent(MemberCardsUIEvent.AddBlocked)
                        } else {
                            addPicker.launch(ImageMimeTypes)
                        }
                    },
                )
                when (state) {
                    MemberCardsUIState.Loading -> MemberCardsSkeleton()
                    MemberCardsUIState.Empty -> MemberCardsEmpty(
                        onChooseClick = { addPicker.launch(ImageMimeTypes) },
                    )
                    is MemberCardsUIState.Content -> MemberCardsContent(
                        state = state,
                        onEvent = onEvent,
                        onReplaceClick = { cardId ->
                            replaceTargetId = cardId
                            replacePicker.launch(ImageMimeTypes)
                        },
                        onImageClick = onImageClick,
                    )
                }
            }
        }
    }
    // M11: paint here the dialog of (state as? Content)?.dialog (limit, delete, rename). M10 only
    // sends the events that open them (AddBlocked, DeleteClicked, RenameClicked).
}

/** Small top bar: the title and, with at least one card, the "+" action of 48 dp. */
@Composable
private fun MemberCardsTopBar(showAdd: Boolean, onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.membercards_title),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (showAdd) {
            IconButton(onClick = onAddClick) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.membercards_add_description),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** Design state 2: no "+" in the top bar; this button is the only action. */
@Composable
private fun MemberCardsEmpty(onChooseClick: () -> Unit, modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_barcode),
        iconTint = MaterialTheme.colorScheme.primary,
        title = stringResource(R.string.membercards_empty_title),
        text = stringResource(R.string.membercards_empty_text),
        modifier = modifier,
        action = {
            Button(
                onClick = onChooseClick,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.membercards_empty_action))
            }
        },
    )
}
