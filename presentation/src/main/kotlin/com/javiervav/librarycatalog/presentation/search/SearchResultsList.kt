package com.javiervav.librarycatalog.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.BookCard
import com.javiervav.librarycatalog.presentation.common.LoadMoreEffect
import com.javiervav.librarycatalog.presentation.common.LoadingMoreIndicator
import com.javiervav.librarycatalog.presentation.common.NextPageError
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlinx.coroutines.flow.filter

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
    val currentOnScrollStarted by rememberUpdatedState(onScrollStarted)

    LoadMoreEffect(listState, state.books.size, onLoadNextPage)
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
