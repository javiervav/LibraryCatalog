package com.javiervav.librarycatalog.presentation.search

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.CoverDefaults
import com.javiervav.librarycatalog.presentation.common.CoverImage
import com.javiervav.librarycatalog.presentation.common.CoverSize
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

/** Distance from the end of the list at which the next page is requested (ADR-014). */
private const val LOAD_MORE_DISTANCE = 5

/** Design states 4 to 7: optional total, list of cards and footer. */
@Composable
internal fun SearchResults(
    state: SearchUIState.Results,
    listState: LazyListState,
    onBookClick: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    onScrollStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)
    val currentOnScrollStarted by rememberUpdatedState(onScrollStarted)
    val bookCount = state.books.size

    // The UI only detects the end; the ViewModel decides whether to load (ADR-014).
    LaunchedEffect(listState, bookCount) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .map { lastVisible -> lastVisible != null && bookCount - 1 - lastVisible <= LOAD_MORE_DISTANCE }
            .distinctUntilChanged()
            .filter { it }
            .collect { currentOnLoadNextPage() }
    }
    // Keyboard hides when the list starts scrolling (design, "Teclado").
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .filter { it }
            .collect { currentOnScrollStarted() }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        state.totalCount?.let { total ->
            Text(
                text = pluralStringResource(R.plurals.search_total_results, total, total),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (state.totalCount == null) 4.dp else 0.dp,
                bottom = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.books, key = { it.id }) { book ->
                BookCard(book = book, onClick = { onBookClick(book.id) })
            }
            when (state.nextPage) {
                NextPageUIState.Idle -> Unit
                NextPageUIState.Loading -> item(key = "footer-loading") { LoadingMoreIndicator() }
                NextPageUIState.Failed -> item(key = "footer-error") {
                    NextPageError(onRetryClick = onRetryNextPage)
                }
            }
        }
    }
}

@Composable
private fun BookCard(book: BookSummaryUIModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val authorLine = authorYearLine(book, R.string.search_author_year)
    val spokenAuthorLine = authorYearLine(book, R.string.search_author_year_spoken)
    val availability = stringResource(
        if (book.isAvailable) R.string.search_available else R.string.search_unavailable,
    )
    // The card reads as one unit: "Title. Author, year. Availability." (design, "Accesibilidad").
    val description = if (spokenAuthorLine != null) {
        stringResource(R.string.search_result_description, book.title, spokenAuthorLine, availability)
    } else {
        stringResource(R.string.search_result_description_no_meta, book.title, availability)
    }
    val shape = RoundedCornerShape(16.dp)
    val openDetailLabel = stringResource(R.string.search_action_open_detail)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClickLabel = openDetailLabel, onClick = onClick)
            .semantics { contentDescription = description },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .clearAndSetSemantics { },
        ) {
            CoverImage(coverIsbn = book.coverIsbn, localCoverId = book.localCoverId, size = CoverSize.LIST)
            Spacer(Modifier.width(CoverDefaults.ListGap))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (authorLine != null) {
                    Text(
                        text = authorLine,
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Availability(isAvailable = book.isAvailable, text = availability, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/**
 * "Author · year" or "Author y otros · year" when [joinRes] is the visual line; the spoken line uses
 * "Author, year". A missing part leaves no separator or gap.
 */
@Composable
private fun authorYearLine(book: BookSummaryUIModel, @StringRes joinRes: Int): String? {
    val author = book.firstAuthor?.let {
        if (book.hasMoreAuthors) stringResource(R.string.search_author_and_others, it) else it
    }
    return when {
        author != null && book.year != null -> stringResource(joinRes, author, book.year)
        author != null -> author
        else -> book.year
    }
}

/** Icon + text + colour; never colour alone (design, "Disponibilidad"). */
@Composable
private fun Availability(isAvailable: Boolean, text: String, modifier: Modifier = Modifier) {
    val color = if (isAvailable) availableColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(
                if (isAvailable) R.drawable.ic_check_circle else R.drawable.ic_block,
            ),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = color,
        )
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

/** Design state 6. */
@Composable
private fun LoadingMoreIndicator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
    }
}

/** Design state 7. The loaded list stays; automatic loading stops until "Reintentar". */
@Composable
private fun NextPageError(onRetryClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_error),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
            Text(
                text = stringResource(R.string.search_next_page_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        FilledTonalButton(onClick = onRetryClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.search_action_retry))
        }
    }
}
