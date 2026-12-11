package com.javiervav.librarycatalog.presentation.membercards

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow

/**
 * Pure rules that tie the pager to the state (ui-models.md, 5d.7). The state decides the card to
 * show (`currentCardId`); the pager only follows it and reports the card it settles on.
 */

/** Page of [cardId], or `null` if no card has that id. */
internal fun pageOf(cards: List<MemberCardUIModel>, cardId: String): Int? =
    cards.indexOfFirst { it.id == cardId }.takeIf { it >= 0 }

/** Page the pager is created on: the one of [currentCardId], or the first. */
internal fun initialPage(cards: List<MemberCardUIModel>, currentCardId: String): Int =
    pageOf(cards, currentCardId) ?: 0

/**
 * Page the pager must scroll to (without animation) after `currentCardId` changed, or `null` if
 * it must stay. It stays when it already shows that card, when the card is not in the list and
 * while the person is swiping: that swipe will settle and report its own card, so the pager is
 * never pulled back from under the finger.
 */
internal fun pageToScrollTo(
    cards: List<MemberCardUIModel>,
    currentCardId: String,
    currentPage: Int,
    isScrollInProgress: Boolean,
): Int? {
    if (isScrollInProgress) return null
    val target = pageOf(cards, currentCardId) ?: return null
    return target.takeIf { it != currentPage }
}

/** Id of the card on the page the pager has settled on; `null` if the page has no card. */
internal fun settledCardId(cards: List<MemberCardUIModel>, settledPage: Int): String? =
    cards.getOrNull(settledPage)?.id

/**
 * Turns the card ids of the settled page into `CardShown` ids: one per card the pager settles on,
 * and none while the id does not change. A deleted card that leaves the same page on another card
 * does change the id, so it is reported. This is what keeps the pager and the state from feeding
 * each other: the event arrives when the page is already settled and repeats are dropped.
 *
 * The first value is the page the pager starts on, not something the person did. It is dropped
 * when it differs from [stateCardId] (the card the state wants shown): that happens when the
 * pager comes back with its saved page (for example after "Nueva tarjeta") while the state already
 * selected the new card. Reporting it would put the old card back before the pager scrolls to the
 * new one. If it equals the state card it is harmless and goes through as before.
 */
internal fun Flow<String?>.cardShownIds(stateCardId: () -> String): Flow<String> = flow {
    var first = true
    filterNotNull().distinctUntilChanged().collect { id ->
        val isStartPosition = first
        first = false
        if (!isStartPosition || id == stateCardId()) emit(id)
    }
}

/** Index in [cards] of the card the name, dots and buttons refer to, whatever the pager reports. */
internal fun visibleCardIndex(cardCount: Int, currentPage: Int): Int =
    currentPage.coerceIn(0, (cardCount - 1).coerceAtLeast(0))
