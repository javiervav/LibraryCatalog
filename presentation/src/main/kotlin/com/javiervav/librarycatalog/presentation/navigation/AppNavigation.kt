package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.presentation.detail.DetailScreen
import com.javiervav.librarycatalog.presentation.detail.DetailViewModel
import com.javiervav.librarycatalog.presentation.favorites.FavoritesScreen
import com.javiervav.librarycatalog.presentation.search.SearchScreen

/**
 * One back stack per tab and the entries of the app (ADR-036). Only this composable touches the
 * stacks and the active tab (ADR-004, ADR-015).
 */
@Composable
fun AppNavigation() {
    val searchStack = rememberNavBackStack(Search)
    val favoritesStack = rememberNavBackStack(Favorites)
    var currentTab by rememberSaveable { mutableStateOf(TopLevelTab.SEARCH) }
    // "Back to top" request per tab (tab tapped again). UI signal, not saved.
    val scrollToTopRequests = remember { TopLevelTab.entries.associateWith { mutableIntStateOf(0) } }
    val popTransition = defaultPopTransitionSpec<NavKey>()

    fun currentStack() = if (currentTab == TopLevelTab.SEARCH) searchStack else favoritesStack

    fun openDetail(bookId: String) {
        currentStack().add(Detail(bookId))
    }

    fun selectTab(tab: TopLevelTab) {
        if (tab == currentTab) scrollToTopRequests.getValue(tab).intValue++ else currentTab = tab
    }

    // "Exit through home": the root of Favorites goes back to Search; the root of Search is never
    // reached here (NavDisplay lets the system handle back with one entry).
    fun goBack() {
        val stack = currentStack()
        if (stack.size > 1) {
            stack.removeLastOrNull()
        } else if (currentTab != TopLevelTab.SEARCH) {
            currentTab = TopLevelTab.SEARCH
        }
    }

    val entryProvider = entryProvider<NavKey> {
        entry<Search> {
            TopLevelScaffold(selectedTab = TopLevelTab.SEARCH, onTabClick = ::selectTab) {
                SearchScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.SEARCH).intValue,
                )
            }
        }
        entry<Favorites> {
            TopLevelScaffold(selectedTab = TopLevelTab.FAVORITES, onTabClick = ::selectTab) {
                FavoritesScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.FAVORITES).intValue,
                )
            }
        }
        entry<Detail> { key ->
            val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory> { factory ->
                factory.create(BookId(key.bookId))
            }
            DetailScreen(viewModel = viewModel, onBack = ::goBack)
        }
    }

    // One set of decorators per stack (ADR-036): the inactive tab keeps its ViewModels and
    // saveable state because its keys stay in its own stack.
    val searchEntries = rememberDecoratedNavEntries(
        backStack = searchStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )
    val favoritesEntries = rememberDecoratedNavEntries(
        backStack = favoritesStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )

    NavDisplay(
        entries = if (currentTab == TopLevelTab.SEARCH) searchEntries else searchEntries + favoritesEntries,
        onBack = ::goBack,
        // Same fade as the top-bar arrow (navigation.md, section 4); unchanged by ADR-036.
        predictivePopTransitionSpec = { _ -> popTransition(this) },
    )
}
