package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.presentation.comicnews.ComicNewsBadgeViewModel
import com.javiervav.librarycatalog.presentation.comicnews.ComicNewsScreen
import com.javiervav.librarycatalog.presentation.detail.DetailScreen
import com.javiervav.librarycatalog.presentation.detail.DetailViewModel
import com.javiervav.librarycatalog.presentation.favorites.FavoritesScreen
import com.javiervav.librarycatalog.presentation.membercardimage.MemberCardImageScreen
import com.javiervav.librarycatalog.presentation.membercards.MemberCardsScreen
import com.javiervav.librarycatalog.presentation.newmembercard.NewMemberCardScreen
import com.javiervav.librarycatalog.presentation.search.SearchScreen

/**
 * One back stack per tab and the entries of the app (ADR-036). Only this composable touches the
 * stacks and the active tab (ADR-004, ADR-015).
 */
@Composable
fun AppNavigation() {
    // Obtained outside NavDisplay so that its owner is the activity: the daily check of the comic
    // news is not repeated on rotation or when changing tabs (ADR-061, ADR-063).
    val badgeViewModel = hiltViewModel<ComicNewsBadgeViewModel>()
    val hasUnseenComicNews by badgeViewModel.hasUnseen.collectAsStateWithLifecycle()
    val searchStack = rememberNavBackStack(Search)
    val comicNewsStack = rememberNavBackStack(ComicNews)
    val favoritesStack = rememberNavBackStack(Favorites)
    val memberCardsStack = rememberNavBackStack(MemberCards)
    var currentTab by rememberSaveable { mutableStateOf(TopLevelTab.SEARCH) }
    // "Back to top" request per tab (tab tapped again). UI signal, not saved.
    val scrollToTopRequests = remember { TopLevelTab.entries.associateWith { mutableIntStateOf(0) } }
    // True while the Favorites move mode is on (ADR-056, point 3a): hides the bottom bar. Saved so
    // the bar does not flicker on rotation; the screen reports it again when it is composed.
    var favoritesMoveMode by rememberSaveable { mutableStateOf(false) }
    val popTransition = defaultPopTransitionSpec<NavKey>()

    fun stackOf(tab: TopLevelTab) = when (tab) {
        TopLevelTab.SEARCH -> searchStack
        TopLevelTab.COMIC_NEWS -> comicNewsStack
        TopLevelTab.FAVORITES -> favoritesStack
        TopLevelTab.MEMBER_CARDS -> memberCardsStack
    }

    fun currentStack() = stackOf(currentTab)

    fun openDetail(bookId: String) {
        currentStack().add(Detail(bookId))
    }

    fun selectTab(tab: TopLevelTab) {
        when (tabClickAction(currentTab, tab)) {
            TabClickAction.SwitchTab -> currentTab = tab
            TabClickAction.ScrollToTop -> scrollToTopRequests.getValue(tab).intValue++
            TabClickAction.None -> Unit
        }
    }

    // "Exit through home": the root of any other tab goes back to Search; the
    // root of Search is never reached here (NavDisplay lets the system handle back with one entry).
    fun goBack() {
        when (backAction(currentTab, currentStack().size)) {
            BackAction.PopEntry -> currentStack().removeLastOrNull()
            BackAction.GoToSearch -> currentTab = TopLevelTab.SEARCH
            BackAction.LeaveApp -> Unit
        }
    }

    val entryProvider = entryProvider<NavKey> {
        entry<Search> {
            TopLevelScaffold(
                selectedTab = TopLevelTab.SEARCH,
                onTabClick = ::selectTab,
                hasUnseenComicNews = hasUnseenComicNews,
            ) {
                SearchScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.SEARCH).intValue,
                )
            }
        }
        entry<ComicNews> {
            TopLevelScaffold(
                selectedTab = TopLevelTab.COMIC_NEWS,
                onTabClick = ::selectTab,
                hasUnseenComicNews = hasUnseenComicNews,
            ) {
                ComicNewsScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest =
                        scrollToTopRequests.getValue(TopLevelTab.COMIC_NEWS).intValue,
                )
            }
        }
        entry<Favorites> {
            TopLevelScaffold(
                selectedTab = TopLevelTab.FAVORITES,
                onTabClick = ::selectTab,
                hasUnseenComicNews = hasUnseenComicNews,
                showBottomBar = !favoritesMoveMode,
            ) {
                FavoritesScreen(
                    onBookClick = ::openDetail,
                    onMoveModeChange = { favoritesMoveMode = it },
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.FAVORITES).intValue,
                )
            }
        }
        entry<MemberCards> {
            TopLevelScaffold(
                selectedTab = TopLevelTab.MEMBER_CARDS,
                onTabClick = ::selectTab,
                hasUnseenComicNews = hasUnseenComicNews,
            ) {
                MemberCardsScreen(
                    onImagePicked = { uri -> memberCardsStack.add(NewMemberCard(uri)) },
                    onImageClick = { path -> memberCardsStack.add(MemberCardImage(path)) },
                )
            }
        }
        entry<NewMemberCard> { key ->
            // No bar: second level of the member card stack. Closing and saving both go back to it.
            NewMemberCardScreen(sourceUri = key.sourceUri, onClose = ::goBack, onSaved = ::goBack)
        }
        entry<MemberCardImage> { key ->
            // No bar: second level of the member card stack. The X and back both pop it.
            MemberCardImageScreen(imagePath = key.imagePath, onClose = ::goBack)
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
    val comicNewsEntries = rememberDecoratedNavEntries(
        backStack = comicNewsStack,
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

    val memberCardsEntries = rememberDecoratedNavEntries(
        backStack = memberCardsStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )

    NavDisplay(
        entries = visibleStackTabs(currentTab).flatMap { tab ->
            when (tab) {
                TopLevelTab.SEARCH -> searchEntries
                TopLevelTab.COMIC_NEWS -> comicNewsEntries
                TopLevelTab.FAVORITES -> favoritesEntries
                TopLevelTab.MEMBER_CARDS -> memberCardsEntries
            }
        },
        onBack = ::goBack,
        // Same fade as the top-bar arrow (navigation.md, section 4); unchanged by ADR-036.
        predictivePopTransitionSpec = { _ -> popTransition(this) },
    )
}
