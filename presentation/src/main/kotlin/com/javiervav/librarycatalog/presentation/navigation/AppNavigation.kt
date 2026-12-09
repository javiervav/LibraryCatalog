package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.presentation.detail.DetailScreen
import com.javiervav.librarycatalog.presentation.detail.DetailViewModel
import com.javiervav.librarycatalog.presentation.search.SearchScreen

/** Single back stack and entries of the app. Only this composable touches the stack (ADR-015). */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Search)
    val popTransition = defaultPopTransitionSpec<NavKey>()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        // Predictive back reuses the pop fade of the back arrow, without the default shrink.
        predictivePopTransitionSpec = { _ -> popTransition(this) },
        entryProvider = entryProvider {
            entry<Search> {
                SearchScreen(
                    onBookClick = { bookId -> backStack.add(Detail(bookId)) },
                )
            }
            entry<Detail> { key ->
                val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory> { factory ->
                    factory.create(BookId(key.bookId))
                }
                DetailScreen(
                    viewModel = viewModel,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
