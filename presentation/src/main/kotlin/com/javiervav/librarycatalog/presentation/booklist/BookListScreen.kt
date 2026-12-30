package com.javiervav.librarycatalog.presentation.booklist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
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
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.ErrorMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import com.javiervav.librarycatalog.presentation.search.SearchSkeleton

/**
 * A list of books (ADR-072), with state: collects the state of its [viewModel] and forwards its
 * events. The ViewModel comes from the navigation entry (assisted injection, ADR-015). [title] and
 * [emptyText] are ready to show. [orders] are the ones of the source of the [viewModel], in menu
 * order, and [cardInfo] says what each card shows.
 */
@Composable
fun BookListScreen(
    title: String,
    emptyText: String,
    orders: List<BookOrderUIModel>,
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
    cardInfo: BookCardInfo,
    state: BookListUIState,
    onEvent: (BookListUIEvent) -> Unit,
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
                BookListTopBar(title = title, onBack = onBack)
                when (state) {
                    is BookListUIState.Loading -> {
                        state.reorder?.let { reorder ->
                            CountAndOrderRow(
                                count = reorder.count,
                                order = state.order,
                                orders = orders,
                                onOrderChange = { onEvent(BookListUIEvent.ChangeOrder(it)) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
                            )
                        }
                        SearchSkeleton()
                    }
                    is BookListUIState.Books -> BookList(
                        state = state,
                        orders = orders,
                        cardInfo = cardInfo,
                        onBookClick = onBookClick,
                        onLoadNextPage = { onEvent(BookListUIEvent.LoadNextPage) },
                        onRetryNextPage = { onEvent(BookListUIEvent.RetryNextPage) },
                        onOrderChange = { onEvent(BookListUIEvent.ChangeOrder(it)) },
                    )
                    is BookListUIState.Empty -> NoBooksMessage(text = emptyText)
                    is BookListUIState.Error -> {
                        if (state.reorder != null) {
                            CountAndOrderRow(
                                count = null,
                                order = state.order,
                                orders = orders,
                                onOrderChange = { onEvent(BookListUIEvent.ChangeOrder(it)) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
                            )
                        }
                        ErrorMessage(
                            error = state.error,
                            onRetryClick = { onEvent(BookListUIEvent.Retry) },
                        )
                    }
                }
            }
        }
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

/** Design states 1, 3 and 4: number of books, cards and footer, all scrolling together. */
@Composable
private fun BookList(
    state: BookListUIState.Books,
    orders: List<BookOrderUIModel>,
    cardInfo: BookCardInfo,
    onBookClick: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    onOrderChange: (BookOrderUIModel) -> Unit,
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
                if (state.showsOrder) {
                    CountAndOrderRow(
                        count = state.shownCount,
                        order = state.order,
                        orders = orders,
                        onOrderChange = onOrderChange,
                    )
                } else {
                    state.shownCount?.let { BookCount(it, Modifier.padding(horizontal = 4.dp)) }
                }
            }
        }
        items(state.books, key = { it.id }) { book ->
            BookCard(book = book, onClick = { onBookClick(book.id) }, cardInfo = cardInfo)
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

/**
 * Number of books and order button (design, section 10). Without a [count], only the button. With a
 * large font the button moves to a second line.
 */
@Composable
private fun CountAndOrderRow(
    count: Int?,
    order: BookOrderUIModel,
    orders: List<BookOrderUIModel>,
    onOrderChange: (BookOrderUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = if (count != null) Arrangement.SpaceBetween else Arrangement.End,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (count != null) BookCount(count, Modifier.padding(horizontal = 4.dp))
        OrderButton(order = order, orders = orders, onOrderChange = onOrderChange)
    }
}

/** Announced politely: after a change of order it tells that the new list has arrived. */
@Composable
private fun BookCount(count: Int, modifier: Modifier = Modifier) {
    Text(
        text = pluralStringResource(R.plurals.authorbooks_count, count, count),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Button with the active order; opens a single-choice menu. Whether it is open is local state. */
@Composable
private fun OrderButton(
    order: BookOrderUIModel,
    orders: List<BookOrderUIModel>,
    onOrderChange: (BookOrderUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(order.labelRes)
    val description = stringResource(R.string.authorbooks_order_description, label.lowercase())
    Box(modifier = modifier) {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = description },
            contentPadding = PaddingValues(start = 12.dp, end = 4.dp),
        ) {
            Text(text = label, modifier = Modifier.clearAndSetSemantics { })
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_swap_vert),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            orders.forEach { option ->
                OrderMenuItem(
                    option = option,
                    isSelected = option == order,
                    onClick = {
                        expanded = false
                        onOrderChange(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun OrderMenuItem(option: BookOrderUIModel, isSelected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(option.labelRes)) },
        onClick = onClick,
        modifier = Modifier
            .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
        leadingIcon = {
            // The space is kept on the other option so that both labels line up.
            if (isSelected) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Spacer(Modifier.size(20.dp))
            }
        },
    )
}

private val BookOrderUIModel.labelRes: Int
    get() = when (this) {
        BookOrderUIModel.NEWEST_FIRST -> R.string.authorbooks_order_newest
        BookOrderUIModel.OLDEST_FIRST -> R.string.authorbooks_order_oldest
        BookOrderUIModel.MOST_POPULAR -> R.string.authorbooks_order_popular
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
