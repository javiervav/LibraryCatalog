package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import kotlin.test.Test
import kotlin.test.assertEquals

class MemberCardsReducerTest {
    private fun card(n: Int, name: String = "Card $n") =
        aMemberCardModel(id = MemberCardId("c$n"), name = name, imagePath = "/img/c$n")

    private fun cards(vararg ns: Int): List<MemberCardModel> = ns.map { card(it) }

    private fun loaded(list: List<MemberCardModel>, last: String? = null) =
        MemberCardsMutation.CardsLoaded(list, last?.let { MemberCardId(it) })

    private fun content(
        vararg ns: Int,
        current: String = "c${ns.first()}",
        canAdd: Boolean = ns.size < 5,
        replacing: String? = null,
        dialog: MemberCardsDialogUIModel? = null,
    ) = MemberCardsUIState.Content(
        cards = ns.map { card(it).toUIModel() },
        currentCardId = current,
        canAdd = canAdd,
        replacingCardId = replacing,
        dialog = dialog,
    )

    @Test
    fun `empty list gives Empty from any state`() {
        listOf(MemberCardsUIState.Loading, MemberCardsUIState.Empty, content(1)).forEach {
            assertEquals(MemberCardsUIState.Empty, reduce(it, loaded(emptyList(), "c1")))
        }
    }

    @Test
    fun `first load shows the last shown card when present`() {
        assertEquals(
            content(1, 2, 3, current = "c2"),
            reduce(MemberCardsUIState.Loading, loaded(cards(1, 2, 3), "c2")),
        )
    }

    @Test
    fun `first load with absent last shown shows the first card`() {
        assertEquals(
            content(1, 2, 3, current = "c1"),
            reduce(MemberCardsUIState.Loading, loaded(cards(1, 2, 3), "gone")),
        )
    }

    @Test
    fun `first load with null last shown shows the first card`() {
        assertEquals(
            content(1, 2, current = "c1"),
            reduce(MemberCardsUIState.Loading, loaded(cards(1, 2), null)),
        )
    }

    @Test
    fun `first load with one card has canAdd and no dialog`() {
        val state = reduce(MemberCardsUIState.Loading, loaded(cards(1)))
        assertEquals(content(1, canAdd = true), state)
    }

    @Test
    fun `first load with five cards has canAdd false`() {
        assertEquals(
            content(1, 2, 3, 4, 5, current = "c1", canAdd = false),
            reduce(MemberCardsUIState.Loading, loaded(cards(1, 2, 3, 4, 5))),
        )
    }

    @Test
    fun `Empty to Content shows the last card of the list`() {
        assertEquals(
            content(1, current = "c1"),
            reduce(MemberCardsUIState.Empty, loaded(cards(1), "c9")),
        )
        assertEquals(
            content(1, 2, current = "c2"),
            reduce(MemberCardsUIState.Empty, loaded(cards(1, 2))),
        )
    }

    @Test
    fun `adding a card shows the new one`() {
        assertEquals(
            content(1, 2, 3, current = "c3"),
            reduce(content(1, 2, current = "c1"), loaded(cards(1, 2, 3))),
        )
    }

    @Test
    fun `adding the fifth card shows it and blocks adding`() {
        assertEquals(
            content(1, 2, 3, 4, 5, current = "c5", canAdd = false),
            reduce(content(1, 2, 3, 4, current = "c2"), loaded(cards(1, 2, 3, 4, 5))),
        )
    }

    @Test
    fun `several new cards show the last new one in list order`() {
        assertEquals(
            "c2",
            (reduce(content(1, current = "c1"), loaded(cards(1, 3, 2))) as MemberCardsUIState.Content).currentCardId,
        )
    }

    @Test
    fun `same list keeps the current card`() {
        assertEquals(
            content(1, 2, 3, current = "c2"),
            reduce(content(1, 2, 3, current = "c2"), loaded(cards(1, 2, 3))),
        )
    }

    @Test
    fun `rename emission keeps the current card and updates the name`() {
        val state = reduce(
            content(1, 2, current = "c2"),
            loaded(listOf(card(1), card(2, name = "New"))),
        ) as MemberCardsUIState.Content
        assertEquals("c2", state.currentCardId)
        assertEquals("New", state.cards[1].name)
    }

    @Test
    fun `deleting a middle card shows the one on its right`() {
        assertEquals(
            content(1, 3, current = "c3"),
            reduce(content(1, 2, 3, current = "c2"), loaded(cards(1, 3))),
        )
    }

    @Test
    fun `deleting the first card shows the one on its right`() {
        assertEquals(
            content(2, 3, current = "c2"),
            reduce(content(1, 2, 3, current = "c1"), loaded(cards(2, 3))),
        )
    }

    @Test
    fun `deleting the last card shows the one on its left`() {
        assertEquals(
            content(1, 2, current = "c2"),
            reduce(content(1, 2, 3, current = "c3"), loaded(cards(1, 2))),
        )
    }

    @Test
    fun `deleting a card that is not the current one keeps the current`() {
        assertEquals(
            content(1, 3, current = "c3"),
            reduce(content(1, 2, 3, current = "c3"), loaded(cards(1, 3))),
        )
    }

    @Test
    fun `deleting the only card gives Empty`() {
        assertEquals(MemberCardsUIState.Empty, reduce(content(1), loaded(emptyList())))
    }

    @Test
    fun `deleting from five cards enables add and closes a limit dialog`() {
        assertEquals(
            content(1, 2, 3, 4, current = "c1", canAdd = true),
            reduce(
                content(
                    1, 2, 3, 4, 5,
                    current = "c1",
                    dialog = MemberCardsDialogUIModel.LimitReached,
                ),
                loaded(cards(1, 2, 3, 4)),
            ),
        )
    }

    @Test
    fun `limit dialog stays while the list is full`() {
        val state = content(1, 2, 3, 4, 5, current = "c1", dialog = MemberCardsDialogUIModel.LimitReached)
        assertEquals(state, reduce(state, loaded(cards(1, 2, 3, 4, 5))))
    }

    @Test
    fun `delete and rename dialogs of an absent card are closed`() {
        listOf(
            MemberCardsDialogUIModel.ConfirmDelete("c2", "Card 2"),
            MemberCardsDialogUIModel.Rename("c2", "Card 2"),
        ).forEach { dialog ->
            assertEquals(
                content(1, 3, current = "c3"),
                reduce(content(1, 2, 3, current = "c2", dialog = dialog), loaded(cards(1, 3))),
            )
        }
    }

    @Test
    fun `delete and rename dialogs of a present card stay`() {
        listOf(
            MemberCardsDialogUIModel.ConfirmDelete("c1", "Card 1"),
            MemberCardsDialogUIModel.Rename("c1", "Card 1"),
        ).forEach { dialog ->
            val state = content(1, 2, current = "c1", dialog = dialog)
            assertEquals(state, reduce(state, loaded(cards(1, 2))))
        }
    }

    @Test
    fun `replacing id is cleared when its card disappears and kept otherwise`() {
        assertEquals(
            content(1, current = "c1", replacing = null),
            reduce(content(1, 2, current = "c1", replacing = "c2"), loaded(cards(1))),
        )
        assertEquals(
            content(1, 2, current = "c1", replacing = "c2"),
            reduce(content(1, 2, current = "c1", replacing = "c2"), loaded(cards(1, 2))),
        )
    }

    @Test
    fun `CardShown selects a present card`() {
        assertEquals(
            content(1, 2, current = "c2"),
            reduce(content(1, 2, current = "c1"), MemberCardsMutation.CardShown("c2")),
        )
    }

    @Test
    fun `CardShown with an absent id changes nothing`() {
        val state = content(1, 2, current = "c1")
        assertEquals(state, reduce(state, MemberCardsMutation.CardShown("zz")))
    }

    @Test
    fun `LimitDialogShown opens only when add is blocked`() {
        val full = content(1, 2, 3, 4, 5, current = "c1")
        assertEquals(
            full.copy(dialog = MemberCardsDialogUIModel.LimitReached),
            reduce(full, MemberCardsMutation.LimitDialogShown),
        )
        val room = content(1, 2, current = "c1")
        assertEquals(room, reduce(room, MemberCardsMutation.LimitDialogShown))
    }

    @Test
    fun `DeleteDialogShown and RenameDialogShown carry the current name`() {
        val state = content(1, 2, current = "c1")
        assertEquals(
            state.copy(dialog = MemberCardsDialogUIModel.ConfirmDelete("c2", "Card 2")),
            reduce(state, MemberCardsMutation.DeleteDialogShown("c2")),
        )
        assertEquals(
            state.copy(dialog = MemberCardsDialogUIModel.Rename("c2", "Card 2")),
            reduce(state, MemberCardsMutation.RenameDialogShown("c2")),
        )
    }

    @Test
    fun `dialogs for an absent id are ignored`() {
        val state = content(1, current = "c1")
        assertEquals(state, reduce(state, MemberCardsMutation.DeleteDialogShown("zz")))
        assertEquals(state, reduce(state, MemberCardsMutation.RenameDialogShown("zz")))
    }

    @Test
    fun `DialogDismissed clears the dialog`() {
        assertEquals(
            content(1, current = "c1"),
            reduce(
                content(1, current = "c1", dialog = MemberCardsDialogUIModel.Rename("c1", "Card 1")),
                MemberCardsMutation.DialogDismissed,
            ),
        )
    }

    @Test
    fun `ReplaceStarted sets the id only for a present card`() {
        val state = content(1, 2, current = "c1")
        assertEquals(state.copy(replacingCardId = "c2"), reduce(state, MemberCardsMutation.ReplaceStarted("c2")))
        assertEquals(state, reduce(state, MemberCardsMutation.ReplaceStarted("zz")))
    }

    @Test
    fun `ReplaceFinished clears only the matching id`() {
        val state = content(1, 2, current = "c1", replacing = "c2")
        assertEquals(state.copy(replacingCardId = null), reduce(state, MemberCardsMutation.ReplaceFinished("c2")))
        assertEquals(state, reduce(state, MemberCardsMutation.ReplaceFinished("c1")))
    }

    @Test
    fun `Loading and Empty ignore every other mutation`() {
        val others = listOf(
            MemberCardsMutation.CardShown("c1"),
            MemberCardsMutation.LimitDialogShown,
            MemberCardsMutation.DeleteDialogShown("c1"),
            MemberCardsMutation.RenameDialogShown("c1"),
            MemberCardsMutation.DialogDismissed,
            MemberCardsMutation.ReplaceStarted("c1"),
            MemberCardsMutation.ReplaceFinished("c1"),
        )
        listOf(MemberCardsUIState.Loading, MemberCardsUIState.Empty).forEach { state ->
            others.forEach { assertEquals(state, reduce(state, it)) }
        }
    }
}
