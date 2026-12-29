package com.javiervav.librarycatalog.presentation.authorbooks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.BookCard
import com.javiervav.librarycatalog.presentation.common.LoadMoreEffect
import com.javiervav.librarycatalog.presentation.common.LoadingMoreIndicator
import com.javiervav.librarycatalog.presentation.common.NextPageError
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.ErrorMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import com.javiervav.librarycatalog.presentation.search.SearchSkeleton

/**
 * Books of an author, with state: collects the state of its [viewModel] and forwards its events.
 * The ViewModel comes from the navigation entry (assisted injection, ADR-015). [authorName] is
 * ready to show.
 */
@Composable
fun AuthorBooksScreen(
    authorName: String,
    viewModel: AuthorBooksViewModel,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AuthorBooksScreen(
        authorName = authorName,
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        onBack = onBack,
        modifier = modifier,
    )
}

/** Screen without state: renders every state of the design (mas-de-este-autor.md, section 5). */
@Composable
internal fun AuthorBooksScreen(
    authorName: String,
    state: AuthorBooksUIState,
    onEvent: (AuthorBooksUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                AuthorBooksTopBar(title = authorName, onBack = onBack)
                when (state) {
                    AuthorBooksUIState.Loading -> SearchSkeleton()
                    is AuthorBooksUIState.Books -> AuthorBooksList(
                        state = state,
                        onBookClick = onBookClick,
                        onLoadNextPage = { onEvent(AuthorBooksUIEvent.LoadNextPage) },
                        onRetryNextPage = { onEvent(AuthorBooksUIEvent.RetryNextPage) },
                    )
                    AuthorBooksUIState.Empty -> NoMoreBooksMessage(authorName = authorName)
                    is AuthorBooksUIState.Error -> ErrorMessage(
                        error = state.error,
                        onRetryClick = { onEvent(AuthorBooksUIEvent.Retry) },
                    )
                }
            }
        }
    }
}

/** Small top bar: back arrow (48 dp target) and the author name, on one line. */
@Composable
private fun AuthorBooksTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.detail_action_back),
            )
        }
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp, end = 16.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Design states 1, 3 and 4: number of books, cards and footer, all scrolling together. */
@Composable
private fun AuthorBooksList(
    state: AuthorBooksUIState.Books,
    onBookClick: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // The count item exists whenever there are books, even with no number to show: an item
    // inserted later above the first card would stay scrolled out of sight.
    val countItems = if (state.books.isEmpty()) 0 else 1

    LoadMoreEffect(
        listState = listState,
        bookCount = state.books.size,
        onLoadNextPage = onLoadNextPage,
        leadingItems = countItems,
        lastLoadedPage = state.lastLoadedPage,
    )

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (countItems > 0) {
            item(key = "count") {
                state.shownCount?.let { count ->
                    Text(
                        text = pluralStringResource(R.plurals.authorbooks_count, count, count),
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(state.books, key = { it.id }) { book ->
            BookCard(book = book, onClick = { onBookClick(book.id) }, showAuthor = false)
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

/** Design state 7. No button: the user goes back. */
@Composable
private fun NoMoreBooksMessage(authorName: String, modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_open_book),
        iconTint = MaterialTheme.colorScheme.primary,
        title = stringResource(R.string.authorbooks_empty, authorName),
        text = null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
