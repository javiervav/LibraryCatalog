package com.javiervav.librarycatalog.presentation.booklist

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.javiervav.librarycatalog.presentation.common.BookCardInfo
import com.javiervav.librarycatalog.presentation.common.LoadMoreEffect
import com.javiervav.librarycatalog.presentation.common.LoadingMoreIndicator
import com.javiervav.librarycatalog.presentation.common.NextPageError
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.isNearListEnd
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.ErrorMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import com.javiervav.librarycatalog.presentation.search.SearchSkeleton

/**
 * A list of books (ADR-072), with state: collects the state of its [viewModel] and forwards its
 * events. The ViewModel comes from the navigation entry (assisted injection, ADR-015). [title] and
 * [emptyText] are ready to show. [orders] are the ones of the source of the [viewModel], in menu
 * order, [filterOptions] those of its filter panel (null: no filter), and [cardInfo] says what each
 * card shows.
 */
@Composable
fun BookListScreen(
    title: String,
    emptyText: String,
    orders: List<BookOrderUIModel>,
    filterOptions: FilterOptionsUIModel?,
    cardInfo: BookCardInfo,
    viewModel: BookListViewModel,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookListScreen(
        title = title,
        emptyText = emptyText,
        orders = orders,
        filterOptions = filterOptions,
        cardInfo = cardInfo,
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        onBack = onBack,
        modifier = modifier,
    )
}

/** Screen without state: renders every state of the design (mas-de-este-autor.md, section 5). */
@Composable
internal fun BookListScreen(
    title: String,
    emptyText: String,
    orders: List<BookOrderUIModel>,
    filterOptions: FilterOptionsUIModel?,
    cardInfo: BookCardInfo,
    state: BookListUIState,
    onEvent: (BookListUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Whether the filter panel is open is UI element state (ui-models.md, 5m).
    var filterOpen by rememberSaveable { mutableStateOf(false) }

    // Closing the panel returns the focus to "Filtrar" (filtro-tematicas.md, section 10). A new
    // request replaces the button when its list arrives, so the focus is given again then.
    val filterFocus = remember { FocusRequester() }
    var returnFocusToFilter by remember { mutableStateOf(false) }
    val isLoading = state is BookListUIState.Loading
    LaunchedEffect(returnFocusToFilter, isLoading) {
        if (!returnFocusToFilter) return@LaunchedEffect
        // Wait for the frame in which the button has been placed.
        withFrameNanos { }
        try {
            filterFocus.requestFocus()
        } catch (_: IllegalStateException) {
            // The button is not on screen: nothing to focus.
        }
        if (!isLoading) returnFocusToFilter = false
    }

    val header: @Composable (announceCount: Boolean, modifier: Modifier) -> Unit =
        { announceCount, headerModifier ->
            ListHeader(
                state = state,
                hasFilter = filterOptions != null,
                orders = orders,
                announceCount = announceCount,
                filterFocus = filterFocus,
                onFilterClick = { filterOpen = true },
                onOrderChange = { onEvent(BookListUIEvent.ChangeOrder(it)) },
                onRemoveFilter = { onEvent(BookListUIEvent.RemoveFilter(it)) },
                modifier = headerModifier,
            )
        }
    // The header outside the list, above the skeleton or a message.
    val fixedHeaderModifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)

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
                BookListTopBar(title = title, onBack = onBack)
                when (state) {
                    is BookListUIState.Loading -> {
                        if (state.hasHeader) header(true, fixedHeaderModifier)
                        SearchSkeleton()
                    }
                    is BookListUIState.Books -> BookList(
                        state = state,
                        header = header,
                        cardInfo = cardInfo,
                        onBookClick = onBookClick,
                        onLoadNextPage = { onEvent(BookListUIEvent.LoadNextPage) },
                        onRetryNextPage = { onEvent(BookListUIEvent.RetryNextPage) },
                        onShowAll = {
                            onEvent(BookListUIEvent.RemoveFilter(FilterCriterion.ONLY_AVAILABLE))
                        },
                    )
                    is BookListUIState.Empty -> {
                        if (state.hasHeader) header(true, fixedHeaderModifier)
                        if (state.filter.hasCatalogFilter) {
                            NoFilteredBooksMessage(
                                textRes = noFilteredBooksRes(filterOptions),
                                onClearClick = { onEvent(BookListUIEvent.ClearFilters) },
                            )
                        } else {
                            NoBooksMessage(text = emptyText)
                        }
                    }
                    is BookListUIState.Error -> {
                        if (state.hasHeader) header(true, fixedHeaderModifier)
                        ErrorMessage(
                            error = state.error,
                            onRetryClick = { onEvent(BookListUIEvent.Retry) },
                        )
                    }
                }
            }
        }
    }

    // Outside the "when": the panel stays whatever happens to the list behind it. It is composed
    // only while open, so that it starts from the applied filter every time.
    if (filterOpen && filterOptions != null) {
        FilterPanel(
            options = filterOptions,
            applied = state.filter,
            currentYear = state.currentYear,
            onApply = { onEvent(BookListUIEvent.ApplyFilter(it)) },
            onDismiss = {
                filterOpen = false
                returnFocusToFilter = true
            },
        )
    }
}

/** Small top bar: back arrow (48 dp target) and the title, on one line. */
@Composable
private fun BookListTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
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

/**
 * Design states 1, 3 and 4: number of books, cards and footer, all scrolling together. With "only
 * available" it also asks for page after page until the screen is full (ADR-079).
 */
@Composable
private fun BookList(
    state: BookListUIState.Books,
    header: @Composable (announceCount: Boolean, modifier: Modifier) -> Unit,
    cardInfo: BookCardInfo,
    onBookClick: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val books = state.visibleBooks
    // The header item exists whenever there are books, even with no number to show: an item
    // inserted later above the first card would stay scrolled out of sight.
    val leadingItems = if (state.hasHeader) 1 else 0

    // A page may add no card: the end is checked after each one, also with no card at all.
    LoadMoreEffect(
        listState = listState,
        bookCount = books.size,
        onLoadNextPage = onLoadNextPage,
        leadingItems = leadingItems,
        lastLoadedPage = state.lastLoadedPage,
    )

    val nearEnd by remember(listState, books.size, leadingItems) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            isNearListEnd(lastVisible, books.size, leadingItems)
        }
    }
    val announceCount = state.isSearchOver(nearEnd)

    val noVisibleBooks = state.noVisibleBooks
    if (noVisibleBooks != null) {
        Column(modifier = modifier.fillMaxSize()) {
            header(announceCount, Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp))
            NoVisibleBooksContent(
                content = noVisibleBooks,
                total = state.reviewedCount,
                reviewed = state.reviewed,
                onRetryClick = onRetryNextPage,
                onShowAllClick = onShowAll,
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (leadingItems > 0) {
            item(key = "count") { header(announceCount, Modifier) }
        }
        items(books, key = { it.id }) { book ->
            BookCard(book = book, onClick = { onBookClick(book.id) }, cardInfo = cardInfo)
        }
        when {
            state.nextPage == NextPageUIState.Failed -> item(key = "footer-error") {
                NextPageError(onRetryClick = onRetryNextPage)
            }
            state.filter.onlyAvailable && state.hasMore -> item(key = "footer-searching") {
                SearchingMoreIndicator()
            }
            state.nextPage == NextPageUIState.Loading -> item(key = "footer-loading") {
                LoadingMoreIndicator()
            }
        }
    }
}

/** Design state 7. No button: the user goes back. */
@Composable
private fun NoBooksMessage(text: String, modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_open_book),
        iconTint = MaterialTheme.colorScheme.primary,
        title = text,
        text = null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
