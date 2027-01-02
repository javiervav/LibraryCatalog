package com.javiervav.librarycatalog.presentation.booklist

import androidx.annotation.StringRes
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import kotlinx.coroutines.launch

/**
 * Bottom panel of the filter of a list (filtro-tematicas.md, sections 4 to 6). The choices are a
 * local saveable draft that starts from [applied] each time the panel enters the composition, so
 * leaving it without "Aplicar" discards them.
 *
 * "Aplicar" with a wrong year only moves the focus to it. Otherwise it calls [onApply], also with
 * nothing changed, closes the panel and calls [onDismiss]. [onDismiss] is also called when the
 * panel is dragged down, touched outside or closed with back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterPanel(
    options: FilterOptionsUIModel,
    applied: BookListFilterUIModel,
    currentYear: Int,
    onApply: (BookListFilterUIModel) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by rememberSaveable { mutableStateOf(applied.toDraft()) }
    val fromState = rememberTextFieldState(applied.years.typedFrom)
    val toState = rememberTextFieldState(applied.years.typedTo)
    var reported by rememberSaveable { mutableStateOf(ReportedYears()) }
    var titleFocused by rememberSaveable { mutableStateOf(false) }

    val titleFocus = remember { FocusRequester() }
    val fromFocus = remember { FocusRequester() }
    val toFocus = remember { FocusRequester() }
    // Fully open or closed: a half open panel would leave "Aplicar" out of sight.
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()

    fun currentErrors() =
        validateYears(fromState.text.toString(), toState.text.toString(), currentYear)

    val errors = currentErrors()
    LaunchedEffect(errors) { reported = reported.withoutCorrected(errors) }

    fun apply() {
        val found = currentErrors()
        val wrong = firstWrongField(draft.years, found)
        if (wrong == null) {
            onApply(draft.toFilter(fromState.text.toString(), toState.text.toString()))
            // A gesture can cut the animation short and leave the panel in sight: it stays then.
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) onDismiss()
            }
        } else {
            reported = found.allReported()
            when (wrong) {
                YearField.FROM -> fromFocus.requestFocus()
                YearField.TO -> toFocus.requestFocus()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
    ) {
        Text(
            text = stringResource(R.string.filter_title),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .focusRequester(titleFocus)
                .focusable()
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        // Once, when the panel opens: a rotation does not take the focus from a field.
        LaunchedEffect(Unit) {
            if (!titleFocused) {
                titleFocus.requestFocus()
                titleFocused = true
            }
        }
        // Only the choices scroll: the buttons stay in sight, also above the keyboard.
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            if (options.origins.isNotEmpty()) {
                ChoiceGroup(
                    title = stringResource(R.string.filter_origin),
                    choices = listOf(null) + options.origins,
                    selected = draft.origin,
                    labelRes = { it?.labelRes ?: R.string.filter_option_all },
                    onSelect = { draft = draft.copy(origin = it) },
                )
            }
            if (options.ages.isNotEmpty()) {
                ChoiceGroup(
                    title = stringResource(R.string.filter_age),
                    choices = listOf(null) + options.ages,
                    selected = draft.age,
                    labelRes = { it?.labelRes ?: R.string.filter_age_all },
                    onSelect = { draft = draft.copy(age = it) },
                )
                if (options.showsComicAgeHint) {
                    HintText(stringResource(R.string.filter_age_comic_hint))
                }
            }
            ChoiceGroup(
                title = stringResource(R.string.filter_year),
                choices = YearChoice.entries,
                selected = draft.years,
                labelRes = { it.labelRes },
                onSelect = { draft = draft.copy(years = it) },
            )
            draft.years.toFilter(from = "", to = "").firstYearOfLast(currentYear)?.let { year ->
                HintText(stringResource(R.string.filter_year_since, year))
            }
            if (draft.years == YearChoice.CUSTOM) {
                YearFields(
                    fromState = fromState,
                    toState = toState,
                    errors = errors.only(reported),
                    currentYear = currentYear,
                    fromFocus = fromFocus,
                    toFocus = toFocus,
                    onLeave = { reported = reported.afterLeaving(it, currentErrors()) },
                )
            }
            if (options.audiences.isNotEmpty()) {
                ChoiceGroup(
                    title = stringResource(R.string.filter_audience),
                    choices = listOf(null) + options.audiences,
                    selected = draft.audience,
                    labelRes = { it?.labelRes ?: R.string.filter_option_all },
                    onSelect = { draft = draft.copy(audience = it) },
                )
            }
            OnlyAvailableRow(
                checked = draft.onlyAvailable,
                onCheckedChange = { draft = draft.copy(onlyAvailable = it) },
            )
        }
        PanelButtons(
            onClearClick = {
                draft = FilterDraft()
                fromState.clearText()
                toState.clearText()
                reported = ReportedYears()
            },
            onApplyClick = ::apply,
        )
    }
}

/** A heading and chips of which one is chosen, marked with more than its color. */
@Composable
private fun <T> ChoiceGroup(
    title: String,
    choices: List<T>,
    selected: T,
    labelRes: (T) -> Int,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier
                .padding(top = 12.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            choices.forEach { choice ->
                ChoiceChip(
                    labelRes = labelRes(choice),
                    isSelected = choice == selected,
                    onClick = { onSelect(choice) },
                )
            }
        }
    }
}

@Composable
private fun ChoiceChip(@StringRes labelRes: Int, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(stringResource(labelRes)) },
        modifier = Modifier.semantics { role = Role.RadioButton },
        leadingIcon = if (isSelected) {
            {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun HintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** "Desde" and "Hasta", side by side while both fit. */
@Composable
private fun YearFields(
    fromState: TextFieldState,
    toState: TextFieldState,
    errors: YearErrors,
    currentYear: Int,
    fromFocus: FocusRequester,
    toFocus: FocusRequester,
    onLeave: (YearField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val minWidth = 110.dp * LocalDensity.current.fontScale
    Column(modifier = modifier.fillMaxWidth().padding(top = 8.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            YearTextField(
                state = fromState,
                label = stringResource(R.string.filter_year_from),
                error = errors.from?.let { yearErrorText(it, currentYear) },
                focusRequester = fromFocus,
                imeAction = ImeAction.Next,
                onImeAction = { toFocus.requestFocus() },
                onLeave = { onLeave(YearField.FROM) },
                modifier = Modifier.weight(1f).width(minWidth),
            )
            YearTextField(
                state = toState,
                label = stringResource(R.string.filter_year_to),
                error = errors.to?.let { yearErrorText(it, currentYear) },
                focusRequester = toFocus,
                imeAction = ImeAction.Done,
                // Closes the keyboard without applying; the field counts as left.
                onImeAction = { focusManager.clearFocus() },
                onLeave = { onLeave(YearField.TO) },
                modifier = Modifier.weight(1f).width(minWidth),
            )
        }
        HintText(stringResource(R.string.filter_year_help), Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun YearTextField(
    state: TextFieldState,
    label: String,
    error: String?,
    focusRequester: FocusRequester,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var hadFocus by remember { mutableStateOf(false) }
    OutlinedTextField(
        state = state,
        modifier = modifier
            .focusRequester(focusRequester)
            .onFocusChanged { focus ->
                if (hadFocus && !focus.hasFocus) onLeave()
                hadFocus = focus.hasFocus
            }
            .semantics { if (error != null) error(error) },
        label = { Text(label) },
        supportingText = error?.let { message ->
            { Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        },
        isError = error != null,
        inputTransformation = YearInputTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        onKeyboardAction = KeyboardActionHandler { onImeAction() },
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}

/** Only digits, four at most (see [acceptedYear]). */
private object YearInputTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val proposed = asCharSequence().toString()
        val original = originalText.toString()
        val accepted = acceptedYear(original, !originalSelection.collapsed, proposed)
        if (accepted == proposed) return
        // Reverting keeps the cursor where it was.
        if (accepted == original) revertAllChanges() else replace(0, length, accepted)
    }
}

@Composable
private fun yearErrorText(error: YearError, currentYear: Int): String = when (error) {
    YearError.NOT_FOUR_DIGITS -> stringResource(R.string.filter_error_year_digits)
    YearError.OUT_OF_RANGE ->
        stringResource(R.string.filter_error_year_range, MIN_FILTER_YEAR, currentYear)
    YearError.BEFORE_FROM -> stringResource(R.string.filter_error_year_before_from)
}

/** The whole row switches. */
@Composable
private fun OnlyAvailableRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .heightIn(min = 64.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.filter_only_available),
                style = MaterialTheme.typography.bodyLarge,
            )
            HintText(stringResource(R.string.filter_only_available_hint))
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** With a large font "Aplicar" moves to a second line. */
@Composable
private fun PanelButtons(
    onClearClick: () -> Unit,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onClearClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.filter_clear))
        }
        Button(onClick = onApplyClick) {
            Text(stringResource(R.string.filter_apply))
        }
    }
}

/** Also the text of the chip of the applied filter. */
internal val ComicOriginUIModel.labelRes: Int
    get() = when (this) {
        ComicOriginUIModel.EUROPEAN -> R.string.filter_origin_european
        ComicOriginUIModel.AMERICAN -> R.string.filter_origin_american
        ComicOriginUIModel.MANGA -> R.string.filter_origin_manga
    }

private val ChildrenAgeUIModel.labelRes: Int
    get() = when (this) {
        ChildrenAgeUIModel.UP_TO_5 -> R.string.filter_age_up_to_5
        ChildrenAgeUIModel.FROM_6_TO_8 -> R.string.filter_age_6_to_8
        ChildrenAgeUIModel.FROM_9_TO_13 -> R.string.filter_age_9_to_13
    }

private val YearChoice.labelRes: Int
    get() = when (this) {
        YearChoice.ANY -> R.string.filter_year_any
        YearChoice.LAST_TWO -> R.string.filter_year_last_two
        YearChoice.LAST_FIVE -> R.string.filter_year_last_five
        YearChoice.CUSTOM -> R.string.filter_year_custom
    }

/** Also the text of the chip of the applied filter. */
internal val ComicAudienceUIModel.labelRes: Int
    get() = when (this) {
        ComicAudienceUIModel.ADULT -> R.string.filter_audience_adult
        ComicAudienceUIModel.TEEN -> R.string.filter_audience_teen
        ComicAudienceUIModel.CHILDREN -> R.string.filter_audience_children
    }
