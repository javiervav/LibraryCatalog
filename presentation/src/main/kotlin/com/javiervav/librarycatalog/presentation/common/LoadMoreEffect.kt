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
 * The books must be the first [bookCount] items of the list.
 */
@Composable
internal fun LoadMoreEffect(listState: LazyListState, bookCount: Int, onLoadNextPage: () -> Unit) {
    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)

    LaunchedEffect(listState, bookCount) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .map { lastVisible -> lastVisible != null && bookCount - 1 - lastVisible <= LOAD_MORE_DISTANCE }
            .distinctUntilChanged()
            .filter { it }
            .collect { currentOnLoadNextPage() }
    }
}
