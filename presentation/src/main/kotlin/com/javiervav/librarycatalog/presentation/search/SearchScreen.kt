package com.javiervav.librarycatalog.presentation.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.drop

/** Maximum content width on wide screens (visual-criteria.md, section 8). */
internal val MaxContentWidth = 640.dp

/**
 * Search screen with state: gets its [SearchViewModel] and collects its state.
 * [scrollToTopRequest] is a counter: the results list goes to the top when it changes after the
 * screen entered the composition (navigation.md, 6.3).
 */
@Composable
fun SearchScreen(
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        modifier = modifier,
        scrollToTopRequest = scrollToTopRequest,
    )
}

/**
 * Search screen without state. The text of the field and the focus are UI element state kept
 * here (ADR-024); the field text is only handed to the ViewModel inside [SearchUIEvent.Search].
 */
@Composable
internal fun SearchScreen(
    state: SearchUIState,
    onEvent: (SearchUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
) {
    val textState = rememberTextFieldState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // The keyboard is shown only the first time the screen enters the composition in the initial
    // state, not when coming back to the tab (design, "Teclado"; navigation.md, 6.4). The flag is
    // UI element state, outside the UIState (ADR-004, ADR-036).
    var keyboardShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!keyboardShown && state is SearchUIState.Initial) {
            keyboardShown = true
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val hideKeyboard = {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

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
                SearchInputBar(
                    textState = textState,
                    focusRequester = focusRequester,
                    onSearch = {
                        // Ignored for an empty or blank field (design, "Interacciones").
                        if (textState.text.isNotBlank()) {
                            onEvent(SearchUIEvent.Search(textState.text.toString()))
                            hideKeyboard()
                        }
                    },
                    onClear = {
                        // Clears only the field; the shown results stay until the next search.
                        textState.clearText()
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    },
                )
                SearchBody(
                    state = state,
                    onEvent = onEvent,
                    onBookClick = onBookClick,
                    onScrollStarted = { hideKeyboard() },
                    scrollToTopRequest = scrollToTopRequest,
                )
            }
        }
    }
}

@Composable
private fun SearchBody(
    state: SearchUIState,
    onEvent: (SearchUIEvent) -> Unit,
    onBookClick: (String) -> Unit,
    onScrollStarted: () -> Unit,
    scrollToTopRequest: Int,
) {
    when (state) {
        SearchUIState.Initial -> InitialMessage()
        is SearchUIState.Loading -> SearchSkeleton()
        is SearchUIState.Results -> {
            // Created inside this branch so that each new search starts at the top, and kept
            // across navigation and rotation by the entry's saveable state (ui-models.md, 4.7).
            val listState = rememberLazyListState()
            val currentRequest by rememberUpdatedState(scrollToTopRequest)
            // Only changes after entering the composition move the list (navigation.md, 6.3).
            LaunchedEffect(listState) {
                snapshotFlow { currentRequest }
                    .drop(1)
                    .collect { listState.scrollToItem(0) }
            }
            SearchResults(
                state = state,
                listState = listState,
                onBookClick = onBookClick,
                onLoadNextPage = { onEvent(SearchUIEvent.LoadNextPage) },
                onRetryNextPage = { onEvent(SearchUIEvent.RetryNextPage) },
                onScrollStarted = onScrollStarted,
            )
        }
        is SearchUIState.Empty -> EmptyMessage(query = state.query)
        is SearchUIState.Error -> ErrorMessage(
            error = state.error,
            onRetryClick = { onEvent(SearchUIEvent.Retry) },
        )
    }
}
