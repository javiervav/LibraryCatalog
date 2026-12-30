package com.javiervav.librarycatalog.presentation.favorites

/**
 * Joins the spoken parts of a card into one sentence list: "Title. Signatura X. Sala Y. State."
 * Blank parts are skipped. The visible punctuation (colons) is never part of the parts.
 */
internal fun spokenDescription(parts: List<String>): String =
    parts.filter { it.isNotBlank() }.joinToString(separator = ". ", postfix = ".")

/** The texts a favorite row is read with; the card takes them from the string resources. */
internal interface SpokenTexts {
    val noCopies: String
    val callNumberMissing: String
    val locationMissing: String
    val seeAvailabilityInDetail: String

    fun copies(count: Int): String
    fun callNumber(value: String): String
    fun location(value: String): String
    fun moreCopies(count: Int): String
}

/**
 * Body of a favorite row as it is read: the title, the block shown (or that there are no copies)
 * and then, with one block, the status of its check ([statusText]) or, with several, how many more
 * copies there are and where to see their availability.
 */
internal fun spokenCardDescription(
    title: String,
    copies: FavoriteCopiesUIModel,
    statusText: String?,
    texts: SpokenTexts,
): String {
    val shown = when (copies) {
        is FavoriteCopiesUIModel.SingleBlock -> copies.group
        is FavoriteCopiesUIModel.MultipleBlocks -> copies.first
    }
    val closing = when (copies) {
        is FavoriteCopiesUIModel.SingleBlock -> listOfNotNull(statusText)
        is FavoriteCopiesUIModel.MultipleBlocks ->
            listOf(texts.moreCopies(copies.moreCopies), texts.seeAvailabilityInDetail)
    }
    return spokenDescription(listOf(title, spokenBlock(shown, texts)) + closing)
}

/** "Signatura X. Sala Y" of the block, after its number of copies if there are two or more. */
private fun spokenBlock(group: ShelfMarkGroupUIModel?, texts: SpokenTexts): String {
    if (group == null) return texts.noCopies
    return listOfNotNull(
        if (group.copies >= 2) texts.copies(group.copies) else null,
        group.callNumber?.let(texts::callNumber) ?: texts.callNumberMissing,
        group.location?.let(texts::location) ?: texts.locationMissing,
    ).joinToString(separator = ". ")
}
