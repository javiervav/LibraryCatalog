package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

/** Design states 2 to 6: header, grid of books and footer. */
@Composable
internal fun ComicNewsGrid(
    content: ComicNewsContentUIState.Books,
    header: ComicNewsHeaderUIModel,
    columns: Int,
    gridState: LazyGridState,
    onBookClick: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)
    val bookCount = content.books.size

    // The UI only detects the end; the ViewModel decides whether to load (ADR-014). Keyed by the
    // loaded page, not by the number of books: a page with no new ids adds none, and the next one
    // still has to be asked for.
    LaunchedEffect(gridState, content.lastLoadedPage) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .map { isNearComicNewsEnd(it, bookCount) }
            .distinctUntilChanged()
            .filter { it }
            .collect { currentOnLoadNextPage() }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) { Header(header) }
        items(content.books, key = { it.id }) { book ->
            BookCell(book = book, onClick = { onBookClick(book.id) })
        }
        when (content.nextPage) {
            NextPageUIState.Idle -> Unit
            NextPageUIState.Loading -> item(key = "footer-loading", span = { GridItemSpan(maxLineSpan) }) {
                LoadingMoreIndicator()
            }
            NextPageUIState.Failed -> item(key = "footer-error", span = { GridItemSpan(maxLineSpan) }) {
                NextPageError(onRetryClick = onRetryNextPage)
            }
        }
    }
}

/** "Cómic de adultos · 83 cómics · 2 nuevos"; without a total, only the name of the list. */
@Composable
private fun Header(header: ComicNewsHeaderUIModel) {
    var text = stringResource(R.string.comicnews_list_name)
    header.totalCount?.let { total ->
        val totalText = pluralStringResource(R.plurals.comicnews_total, total, total)
        text = stringResource(R.string.comicnews_header_join, text, totalText)
        if (header.newCount > 0) {
            val newText =
                pluralStringResource(R.plurals.comicnews_new_count, header.newCount, header.newCount)
            text = stringResource(R.string.comicnews_header_join, text, newText)
        }
    }
    Text(
        text = text,
        modifier = Modifier.padding(top = 4.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The whole cell opens the detail and reads as one unit (design, "Accesibilidad"). */
@Composable
private fun BookCell(book: ComicNewsBookUIModel, onClick: () -> Unit) {
    val base = if (book.author != null) {
        stringResource(R.string.comicnews_book_description, book.title, book.author)
    } else {
        stringResource(R.string.comicnews_book_description_no_author, book.title)
    }
    val description = if (book.isNew) {
        stringResource(R.string.comicnews_book_description_new, stringResource(R.string.comicnews_new), base)
    } else {
        base
    }
    val openDetailLabel = stringResource(R.string.comicnews_action_open_detail)
    Box(contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                // Same cap as the cover, so title and author stay under it on wide screens.
                .widthIn(max = CoverDefaults.NewsMaxWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(CoverDefaults.CornerRadius))
                .clickable(onClickLabel = openDetailLabel, onClick = onClick)
                .semantics { contentDescription = description },
        ) {
            Column(modifier = Modifier.clearAndSetSemantics { }) {
                CoverImage(
                    coverIsbn = book.coverIsbn,
                    localCoverId = book.localCoverId,
                    size = CoverSize.NEWS,
                    topStartLabel = if (book.isNew) {
                        {
                            NewBadge(
                                Modifier.padding(
                                    start = CoverDefaults.NewsBadgeInset,
                                    top = CoverDefaults.NewsBadgeInset,
                                ),
                            )
                        }
                    } else {
                        null
                    },
                )
                Text(
                    text = book.title,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (book.author != null) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Design state 5. */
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

/** Design state 6. The loaded books stay; automatic loading stops until "Reintentar". */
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
                text = stringResource(R.string.comicnews_next_page_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        FilledTonalButton(onClick = onRetryClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.comicnews_action_retry))
        }
    }
}
