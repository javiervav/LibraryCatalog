package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.presentation.common.toUIModel

// authors and year are stored but not shown: card B3 has neither (design, 2026-12-09).
internal fun FavoriteModel.toUIModel(check: AvailabilityCheckUIModel): FavoriteUIModel =
    FavoriteUIModel(
        id = id.value,
        title = title,
        shelfMarks = shelfMarks.toGroupUIModels(),
        check = check,
    )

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
