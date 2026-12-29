package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.presentation.common.shortTitleOf
import com.javiervav.librarycatalog.presentation.common.toUIModel

// authors and year are stored but not shown: card B3 has neither (design, 2026-12-09).
/** [check] is used only if the card has one block; a multiple-block card has none (ADR-040). */
internal fun FavoriteModel.toUIModel(check: AvailabilityCheckUIModel): FavoriteUIModel =
    FavoriteUIModel(
        id = id.value,
        title = title,
        shortTitle = shortTitleOf(title),
        copies = shelfMarks.toCopiesUIModel(check),
        coverIsbn = coverIsbn,
        localCoverId = localCoverId,
    )

/**
 * Class of the card from the saved copies: no blocks or one block is [FavoriteCopiesUIModel.SingleBlock];
 * two or more is [FavoriteCopiesUIModel.MultipleBlocks] with the block of the first saved copy
 * and the number of saved copies that are not in it. Depends on the set of copies, not on their order,
 * except for which block comes first.
 */
internal fun List<ShelfMarkModel>.toCopiesUIModel(check: AvailabilityCheckUIModel): FavoriteCopiesUIModel {
    val groups = toGroupUIModels()
    return if (groups.size <= 1) {
        FavoriteCopiesUIModel.SingleBlock(group = groups.firstOrNull(), check = check)
    } else {
        FavoriteCopiesUIModel.MultipleBlocks(first = groups[0], moreCopies = size - groups[0].copies)
    }
}

/** Groups equal (callNumber, location) pairs, in order of first appearance. */
internal fun List<ShelfMarkModel>.toGroupUIModels(): List<ShelfMarkGroupUIModel> =
    groupingBy { it }.eachCount().map { (shelfMark, count) ->
        ShelfMarkGroupUIModel(
            callNumber = shelfMark.callNumber,
            location = shelfMark.location,
            copies = count,
        )
    }

internal fun Outcome<Boolean, CatalogError>.toCheckUIModel(): AvailabilityCheckUIModel =
    when (this) {
        is Outcome.Success ->
            if (value) AvailabilityCheckUIModel.Available else AvailabilityCheckUIModel.Unavailable
        is Outcome.Failure -> when (error) {
            CatalogError.NotFound -> AvailabilityCheckUIModel.NotInCatalog
            CatalogError.Network, CatalogError.Source ->
                AvailabilityCheckUIModel.Failed(error.toUIModel())
        }
    }
