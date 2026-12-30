package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.TabTopBar
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import kotlinx.coroutines.flow.drop

/**
 * Comic news screen with state: gets its [ComicNewsViewModel] and collects its state. The grid goes
 * to the top when [scrollToTopRequest], a counter, changes after the screen entered the composition
 * (navigation.md, 6.3).
 */
@Composable
fun ComicNewsScreen(
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
    viewModel: ComicNewsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ComicNewsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        modifier = modifier,
        scrollToTopRequest = scrollToTopRequest,
    )
}

/** Comic news screen without state. */
@Composable
internal fun ComicNewsScreen(
    state: ComicNewsUIState,
    onEvent: (ComicNewsUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
) {
    LaunchedEffect(Unit) { onEvent(ComicNewsUIEvent.Shown) }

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
                TabTopBar(title = stringResource(R.string.comicnews_title))
                ComicNewsBody(state, onEvent, onBookClick, scrollToTopRequest)
            }
        }
    }
}

@Composable
private fun ComicNewsBody(
    state: ComicNewsUIState,
    onEvent: (ComicNewsUIEvent) -> Unit,
    onBookClick: (String) -> Unit,
    scrollToTopRequest: Int,
) {
    val columns = comicNewsColumns(LocalDensity.current.fontScale)

    when (val content = state.content) {
        ComicNewsContentUIState.Loading -> ComicNewsSkeleton(columns)
        is ComicNewsContentUIState.Books -> {
            // Kept across navigation and rotation by the entry's saveable state.
            val gridState = rememberLazyGridState()
            val currentRequest by rememberUpdatedState(scrollToTopRequest)
            LaunchedEffect(gridState) {
                snapshotFlow { currentRequest }
                    .drop(1)
                    .collect { gridState.scrollToItem(0) }
            }
            ComicNewsGrid(
                content = content,
                header = state.header,
                columns = columns,
                gridState = gridState,
                onBookClick = onBookClick,
                onLoadNextPage = { onEvent(ComicNewsUIEvent.LoadNextPage) },
                onRetryNextPage = { onEvent(ComicNewsUIEvent.RetryNextPage) },
            )
        }
        ComicNewsContentUIState.Empty -> ComicNewsMessage(
            title = stringResource(R.string.comicnews_empty_title),
            text = stringResource(R.string.comicnews_empty_text),
        )
        ComicNewsContentUIState.ListUnavailable -> ComicNewsMessage(
            title = stringResource(R.string.comicnews_unavailable_title),
            text = stringResource(R.string.comicnews_unavailable_text),
        )
        is ComicNewsContentUIState.Error -> ComicNewsError(
            error = content.error,
            onRetryClick = { onEvent(ComicNewsUIEvent.Retry) },
        )
    }
}
