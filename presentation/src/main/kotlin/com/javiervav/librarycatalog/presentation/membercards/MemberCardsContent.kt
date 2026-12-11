package com.javiervav.librarycatalog.presentation.membercards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.StoredImage

/** Dots of the page indicator: 6 dp, the current one in `primary`, the others `outline` at 45 %. */
private val DotSize = 6.dp
private const val INACTIVE_DOT_ALPHA = 0.45f

/**
 * Design states 3, 4, 5 and 6: name, pager with the images, dots (two or more cards) and the two
 * text buttons. The name, the dots and the buttons follow the card the pager shows
 * (ui-models.md, 5d.7).
 */
@Composable
internal fun MemberCardsContent(
    state: MemberCardsUIState.Content,
    onEvent: (MemberCardsUIEvent) -> Unit,
    onReplaceClick: (cardId: String) -> Unit,
    onImageClick: (imagePath: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cards = state.cards
    val pagerState = rememberPagerState(initialPage = initialPage(cards, state.currentCardId)) { cards.size }
    CardsPagerSync(state, pagerState, onEvent)

    val visible = cards[visibleCardIndex(cards.size, pagerState.currentPage)]
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = visible.name,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            pageSpacing = 16.dp,
            key = { page -> cards.getOrNull(page)?.id ?: page },
        ) { page ->
            val card = cards[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                StoredImage(
                    imagePath = card.imagePath,
                    contentDescription = card.name,
                    showSkeleton = state.replacingCardId == card.id,
                    onClick = { onImageClick(card.imagePath) },
                    unreadable = { MemberCardImageError(onChooseAnotherClick = { onReplaceClick(card.id) }) },
                )
            }
        }
        if (cards.size >= 2) {
            PageDots(count = cards.size, current = visibleCardIndex(cards.size, pagerState.currentPage))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardActionButton(
                iconRes = R.drawable.ic_edit,
                textRes = R.string.membercards_rename,
                onClick = { onEvent(MemberCardsUIEvent.RenameClicked(visible.id)) },
                modifier = Modifier.weight(1f, fill = false),
            )
            CardActionButton(
                iconRes = R.drawable.ic_delete,
                textRes = R.string.membercards_delete,
                onClick = { onEvent(MemberCardsUIEvent.DeleteClicked(visible.id)) },
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/**
 * The two directions between the state and the pager, which must not feed each other
 * (ui-models.md, 5d.7):
 * - state to pager: when `currentCardId` changes (add, delete), scroll without animation to that
 *   card, unless the pager already shows it or the person is swiping;
 * - pager to state: `CardShown` only when the pager settles on a page with another card id, so
 *   each settled card is reported once (and written once as the last shown), not on each
 *   recomposition. The pager's starting page is not reported when the state wants another card:
 *   a saved pager restored after "Nueva tarjeta" would otherwise undo the new card's selection.
 */
@Composable
private fun CardsPagerSync(
    state: MemberCardsUIState.Content,
    pagerState: PagerState,
    onEvent: (MemberCardsUIEvent) -> Unit,
) {
    val latestCards by rememberUpdatedState(state.cards)
    val latestOnEvent by rememberUpdatedState(onEvent)
    val latestCurrentCardId by rememberUpdatedState(state.currentCardId)

    LaunchedEffect(state.currentCardId) {
        val page = pageToScrollTo(
            cards = latestCards,
            currentCardId = state.currentCardId,
            currentPage = pagerState.currentPage,
            isScrollInProgress = pagerState.isScrollInProgress,
        )
        if (page != null) pagerState.scrollToPage(page)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { settledCardId(latestCards, pagerState.settledPage) }
            .cardShownIds { latestCurrentCardId }
            .collect { id -> latestOnEvent(MemberCardsUIEvent.CardShown(id)) }
    }
}

/** One dot per card. Position is also spoken ("Tarjeta 2 de 3"), not only shown by colour. */
@Composable
private fun PageDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.membercards_position_description, current + 1, count)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) { index ->
            val active = index == current
            Box(
                Modifier
                    .size(DotSize)
                    .alpha(if (active) 1f else INACTIVE_DOT_ALPHA)
                    .background(
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

/** Text button of 48 dp with its icon, in `primary` (never red: design, section 3). */
@Composable
private fun CardActionButton(
    iconRes: Int,
    textRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Icon(
            imageVector = ImageVector.vectorResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(stringResource(textRes))
    }
}

/** Design state 5, in the image slot: neutral icon (not red), message and "Elegir otra imagen". */
@Composable
private fun MemberCardImageError(onChooseAnotherClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_error),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.membercards_image_error_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.membercards_image_error_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        FilledTonalButton(
            onClick = onChooseAnotherClick,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.membercards_image_error_action))
        }
    }
}
