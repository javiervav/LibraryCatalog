package com.javiervav.librarycatalog.presentation.common

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

/** Distance from the end of the list at which the next page is requested (ADR-014). */
private const val LOAD_MORE_DISTANCE = 5

/**
 * The UI only detects the end of the list; the ViewModel decides whether to load (ADR-014).
 * The books must be [bookCount] consecutive items of the list, right after its first [leadingItems].
 * A list whose pages can add no book passes [lastLoadedPage], so the end is checked again after each.
 */
@Composable
internal fun LoadMoreEffect(
    listState: LazyListState,
    bookCount: Int,
    onLoadNextPage: () -> Unit,
    leadingItems: Int = 0,
    lastLoadedPage: Int = 0,
) {
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)

    LaunchedEffect(listState, bookCount, leadingItems, lastLoadedPage) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .map { lastVisible -> isNearListEnd(lastVisible, bookCount, leadingItems) }
            .distinctUntilChanged()
            .filter { it }
            .collect { currentOnLoadNextPage() }
    }
}

/** With no books there may be nothing visible, and the end of the list is already reached. */
internal fun isNearListEnd(lastVisibleIndex: Int?, bookCount: Int, leadingItems: Int): Boolean =
    bookCount == 0 ||
        (lastVisibleIndex != null && leadingItems + bookCount - 1 - lastVisibleIndex <= LOAD_MORE_DISTANCE)
