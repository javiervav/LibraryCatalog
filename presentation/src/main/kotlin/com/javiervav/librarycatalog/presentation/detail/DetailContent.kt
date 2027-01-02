package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.CoverImage
import com.javiervav.librarycatalog.presentation.common.CoverSize
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.search.availableColor
import kotlin.math.roundToInt

/** Lines of the summary before "Leer más" (design: "unas 6 líneas"). */
private const val SUMMARY_COLLAPSED_LINES = 6

/** Design states 1, 7 and 8: header, copies, themes, data and summary in one scrolling column. */
@Composable
internal fun DetailContent(
    book: BookDetailUIModel,
    listState: LazyListState,
    onCoverEnlarge: () -> Unit,
    coverFocusRequester: FocusRequester,
    onAuthorClick: (authorId: String, authorName: String) -> Unit,
    onThemeClick: (ThemeTargetUIModel) -> Unit,
    onTitleBottomChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "header") {
            Header(book, onCoverEnlarge, coverFocusRequester, onTitleBottomChange)
        }
        item(key = "copies-title") { SectionTitle(R.string.detail_section_copies) }
        if (book.showCopiesSummary) {
            item(key = "copies-summary") {
                Text(
                    text = stringResource(
                        R.string.detail_copies_summary,
                        book.availableCopies,
                        book.copies.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (book.copies.isEmpty()) {
            item(key = "no-copies") { NoCopiesCard() }
        } else {
            itemsIndexed(book.copies) { index, copy ->
                CopyCard(copy = copy, position = index + 1, total = book.copies.size)
            }
        }
        // Also without copies; without themes, neither title nor gap (ficha-tematicas.md).
        if (book.themes.isNotEmpty()) {
            item(key = "themes-title") { SectionTitle(R.string.detail_section_themes) }
            item(key = "themes") { ThemePills(book.themes, onThemeClick) }
        }
        if (book.showDataSection) {
            item(key = "data-title") { SectionTitle(R.string.detail_section_data) }
            item(key = "data") { DataSection(book) }
        }
        book.summary?.let { summary ->
            item(key = "summary-title") { SectionTitle(R.string.detail_section_summary) }
            item(key = "summary") { Summary(summary) }
        }
        // Always the last section (mas-de-este-autor.md, section 2).
        if (book.authorLinks.isNotEmpty()) {
            item(key = "authors-title") { SectionTitle(R.string.detail_section_authors) }
            item(key = "authors") { AuthorRows(book.authorLinks, onAuthorClick) }
        }
    }
}

/** Cover, then title (heading, no line limit), all authors one per line, and year. */
@Composable
private fun Header(
    book: BookDetailUIModel,
    onCoverEnlarge: () -> Unit,
    coverFocusRequester: FocusRequester,
    onTitleBottomChange: (Int) -> Unit,
) {
    var header by remember { mutableStateOf<LayoutCoordinates?>(null) }
    DetailHeaderLayout(
        cover = {
            CoverImage(
                coverIsbn = book.coverIsbn,
                localCoverId = book.localCoverId,
                size = CoverSize.DETAIL,
                modifier = Modifier.focusRequester(coverFocusRequester),
                onEnlarge = onCoverEnlarge,
            )
        },
        modifier = Modifier
            .onPlaced { header = it }
            .padding(top = 8.dp),
    ) {
        Text(
            text = book.shortTitle,
            modifier = Modifier
                .onGloballyPositioned { title ->
                    header?.takeIf { it.isAttached }?.let {
                        val bottom = it.localPositionOf(title, Offset(0f, title.size.height.toFloat()))
                        onTitleBottomChange(bottom.y.roundToInt())
                    }
                }
                .semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (book.authors.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                book.authors.forEach { author ->
                    Text(
                        text = author,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        book.year?.let { year ->
            Text(
                text = year,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionTitle(titleRes: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(titleRes),
        modifier = modifier
            .padding(top = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/** One copy: status (icon + text + colour), call number and room, stacked for large fonts. */
@Composable
private fun CopyCard(
    copy: BookCopyUIModel,
    position: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val statusText = statusText(copy.status)
    val callNumberText = copy.callNumber
        ?.let { stringResource(R.string.detail_call_number_spoken, it) }
        ?: stringResource(R.string.detail_call_number_missing)
    val locationText = copy.location
        ?.let { stringResource(R.string.detail_location_spoken, it) }
        ?: stringResource(R.string.detail_location_missing)
    // The card reads as one unit: "Ejemplar 1 de 3. Disponible. Signatura X. Sala Y." (design).
    val description = stringResource(
        R.string.detail_copy_description,
        position,
        total,
        statusText,
        callNumberText,
        locationText,
    )
    CopyCardSurface(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Column(
            modifier = Modifier.clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CopyStatus(status = copy.status, text = statusText)
            CopyField(
                label = stringResource(R.string.detail_label_call_number),
                value = copy.callNumber,
                missing = stringResource(R.string.detail_call_number_missing),
                prominent = true,
            )
            CopyField(
                label = stringResource(R.string.detail_label_location),
                value = copy.location,
                missing = stringResource(R.string.detail_location_missing),
                prominent = false,
            )
        }
    }
}

/** Design state 7: not an error. */
@Composable
private fun NoCopiesCard(modifier: Modifier = Modifier) {
    CopyCardSurface(modifier = modifier) {
        Text(
            text = stringResource(R.string.detail_no_copies),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun CopyCardSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun statusText(status: CopyStatusUIModel): String = when (status) {
    CopyStatusUIModel.Available -> stringResource(R.string.detail_status_available)
    is CopyStatusUIModel.CheckedOut -> status.dueDate
        ?.let { stringResource(R.string.detail_status_checked_out_until, it) }
        ?: stringResource(R.string.detail_status_checked_out)
    // The OPAC label as it comes, without translating or rewriting it.
    is CopyStatusUIModel.Other -> status.label
}

/** Icon + text + colour; never colour alone (design, "Accesibilidad"). */
@Composable
private fun CopyStatus(status: CopyStatusUIModel, text: String) {
    val available = status == CopyStatusUIModel.Available
    val color = if (available) availableColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(
                if (available) R.drawable.ic_check_circle else R.drawable.ic_block,
            ),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = color,
        )
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

/** Small label over a value; a missing value stays visible in grey italics (design). */
@Composable
private fun CopyField(label: String, value: String?, missing: String, prominent: Boolean) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        when {
            value == null -> Text(
                text = missing,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontStyle = FontStyle.Italic,
            )
            prominent -> Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
            )
            else -> Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Credits, publisher and ISBNs (one per line); absent ones show no label and no gap. */
@Composable
private fun DataSection(book: BookDetailUIModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (book.credits.isNotEmpty()) {
            DataItem(
                label = stringResource(R.string.detail_label_responsibility),
                values = book.credits,
            )
        }
        book.publisher?.let { publisher ->
            DataItem(
                label = stringResource(R.string.detail_label_publisher),
                values = listOf(publisher),
            )
        }
        if (book.isbns.isNotEmpty()) {
            DataItem(label = stringResource(R.string.detail_label_isbn), values = book.isbns)
        }
    }
}

@Composable
private fun DataItem(label: String, values: List<String>) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        values.forEach { value ->
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Summary clipped to [SUMMARY_COLLAPSED_LINES] lines. "Leer más" appears only when the text is
 * clipped (design: "a partir de unas seis líneas"). Expanded state is UI element state.
 */
@Composable
private fun Summary(summary: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var clipped by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expanded) Int.MAX_VALUE else SUMMARY_COLLAPSED_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded && it.hasVisualOverflow) clipped = true },
        )
        // Kept while expanded (after a rotation the clipping is not measured again).
        if (expanded || clipped) {
            val state = stringResource(
                if (expanded) {
                    R.string.detail_summary_expanded
                } else {
                    R.string.detail_summary_collapsed
                },
            )
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { stateDescription = state },
            ) {
                Text(
                    stringResource(
                        if (expanded) {
                            R.string.detail_summary_read_less
                        } else {
                            R.string.detail_summary_read_more
                        },
                    ),
                )
            }
        }
    }
}

/** One row per linked author, in a tonal group; the whole row is the button. */
@Composable
private fun AuthorRows(
    authors: List<AuthorLinkUIModel>,
    onAuthorClick: (authorId: String, authorName: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column {
            authors.forEachIndexed { index, author ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onAuthorClick(author.id, author.name) }
                        .heightIn(min = 56.dp)
                        .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.detail_more_by_author, author.name),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
