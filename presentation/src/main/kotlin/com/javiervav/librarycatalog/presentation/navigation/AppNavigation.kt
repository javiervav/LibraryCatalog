package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.booklist.BookListScreen
import com.javiervav.librarycatalog.presentation.booklist.BookListSource
import com.javiervav.librarycatalog.presentation.booklist.BookListViewModel
import com.javiervav.librarycatalog.presentation.booklist.emptyTextRes
import com.javiervav.librarycatalog.presentation.booklist.filterOptions
import com.javiervav.librarycatalog.presentation.booklist.orders
import com.javiervav.librarycatalog.presentation.comicnews.ComicNewsBadgeViewModel
import com.javiervav.librarycatalog.presentation.comicnews.ComicNewsScreen
import com.javiervav.librarycatalog.presentation.common.BookCardInfo
import com.javiervav.librarycatalog.presentation.common.ChildrenThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.common.toModel
import com.javiervav.librarycatalog.presentation.detail.DetailScreen
import com.javiervav.librarycatalog.presentation.detail.DetailViewModel
import com.javiervav.librarycatalog.presentation.explore.ExploreScreen
import com.javiervav.librarycatalog.presentation.favorites.FavoritesScreen
import com.javiervav.librarycatalog.presentation.membercardimage.MemberCardImageScreen
import com.javiervav.librarycatalog.presentation.membercards.MemberCardsScreen
import com.javiervav.librarycatalog.presentation.newmembercard.NewMemberCardScreen
import com.javiervav.librarycatalog.presentation.search.SearchScreen
import java.util.UUID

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
    val exploreStack = rememberNavBackStack(Explore)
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
        TopLevelTab.EXPLORE -> exploreStack
        TopLevelTab.COMIC_NEWS -> comicNewsStack
        TopLevelTab.FAVORITES -> favoritesStack
        TopLevelTab.MEMBER_CARDS -> memberCardsStack
    }

    fun currentStack() = stackOf(currentTab)

    // A new visitId on every opening: the screen is loaded again even if it is already in the
    // stack (ADR-067). Created here, never inside an entry, where it would change on recomposition.
    fun openDetail(bookId: String) {
        val stack = currentStack()
        if (canOpenDetail(stack.lastOrNull())) stack.add(Detail(bookId, UUID.randomUUID().toString()))
    }

    fun openAuthorBooks(authorId: String, authorName: String) {
        val stack = currentStack()
        if (canOpenBookList(stack.lastOrNull())) {
            stack.add(AuthorBooks(authorId, authorName, UUID.randomUUID().toString()))
        }
    }

    fun openThemeList(target: ThemeTargetUIModel) {
        val stack = currentStack()
        if (!canOpenBookList(stack.lastOrNull())) return
        themeListKey(target, UUID.randomUUID().toString())?.let { stack.add(it) }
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
        entry<Explore> {
            TopLevelScaffold(
                selectedTab = TopLevelTab.EXPLORE,
                onTabClick = ::selectTab,
                hasUnseenComicNews = hasUnseenComicNews,
            ) {
                ExploreScreen(
                    onThemeClick = ::openThemeList,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.EXPLORE).intValue,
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
            DetailScreen(
                viewModel = viewModel,
                onBack = ::goBack,
                onAuthorClick = ::openAuthorBooks,
                // The pills of the detail are all comic themes for now.
                onThemeClick = { themeId ->
                    openThemeList(ThemeTargetUIModel.Comics(ComicThemeUIModel.valueOf(themeId)))
                },
            )
        }
        entry<AuthorBooks> { key ->
            // No bar: second level of the active stack, like the detail.
            val source = BookListSource.Author(AuthorId(key.authorId))
            val viewModel = hiltViewModel<BookListViewModel, BookListViewModel.Factory> { factory ->
                factory.create(source)
            }
            BookListScreen(
                title = key.authorName,
                emptyText = stringResource(R.string.authorbooks_empty, key.authorName),
                orders = source.orders,
                filterOptions = source.filterOptions,
                cardInfo = BookCardInfo.YEAR,
                viewModel = viewModel,
                onBookClick = ::openDetail,
                onBack = ::goBack,
            )
        }
        entry<ThemeBooks> { key ->
            // No bar: second level of the active stack, opened from Explore or from a detail.
            val theme = ComicThemeUIModel.valueOf(key.themeId)
            val source = BookListSource.Theme(theme.toModel())
            val viewModel = hiltViewModel<BookListViewModel, BookListViewModel.Factory> { factory ->
                factory.create(source)
            }
            BookListScreen(
                title = stringResource(theme.labelRes),
                emptyText = stringResource(R.string.themebooks_empty),
                orders = source.orders,
                filterOptions = source.filterOptions,
                cardInfo = BookCardInfo.AUTHOR_ABOVE_YEAR,
                viewModel = viewModel,
                onBookClick = ::openDetail,
                onBack = ::goBack,
            )
        }
        entry<ChildrenThemeBooks> { key ->
            // No bar, like the list of a comic theme.
            val theme = ChildrenThemeUIModel.valueOf(key.themeId)
            ChildrenBooksScreen(
                list = ChildrenListModel.Theme(theme.toModel()),
                title = stringResource(theme.labelRes),
                onBookClick = ::openDetail,
                onBack = ::goBack,
            )
        }
        entry<ChildrenComicBooks> { key ->
            // themeListKey makes this key only for a theme with a children's list (ADR-082).
            val theme = ComicThemeUIModel.valueOf(key.themeId)
            ChildrenBooksScreen(
                list = ChildrenListModel.Comics(theme.toModel()),
                title = stringResource(theme.labelRes),
                onBookClick = ::openDetail,
                onBack = ::goBack,
            )
        }
    }

    val searchEntries = rememberTabEntries(searchStack, entryProvider)
    val exploreEntries = rememberTabEntries(exploreStack, entryProvider)
    val comicNewsEntries = rememberTabEntries(comicNewsStack, entryProvider)
    val favoritesEntries = rememberTabEntries(favoritesStack, entryProvider)
    val memberCardsEntries = rememberTabEntries(memberCardsStack, entryProvider)

    NavDisplay(
        entries = visibleStackTabs(currentTab).flatMap { tab ->
            when (tab) {
                TopLevelTab.SEARCH -> searchEntries
                TopLevelTab.EXPLORE -> exploreEntries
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

/** A list of books for children (explorar-infantil.md, sections 5 and 7.3). */
@Composable
private fun ChildrenBooksScreen(
    list: ChildrenListModel,
    title: String,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
) {
    val source = BookListSource.Children(list)
    val viewModel = hiltViewModel<BookListViewModel, BookListViewModel.Factory> { factory ->
        factory.create(source)
    }
    BookListScreen(
        title = title,
        emptyText = stringResource(source.emptyTextRes),
        orders = source.orders,
        filterOptions = source.filterOptions,
        cardInfo = BookCardInfo.AUTHOR_ABOVE_YEAR,
        viewModel = viewModel,
        onBookClick = onBookClick,
        onBack = onBack,
    )
}

/**
 * The entries of one tab. Each call remembers its own decorators (ADR-036): an inactive tab keeps
 * its ViewModels and saveable state because its keys stay in its own stack.
 */
@Composable
private fun rememberTabEntries(
    backStack: NavBackStack<NavKey>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> = rememberDecoratedNavEntries(
    backStack = backStack,
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
    ),
    entryProvider = entryProvider,
)
