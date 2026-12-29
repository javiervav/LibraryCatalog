package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.presentation.common.shortTitleOf
import kotlin.test.assertIs

/** Single-block card with no copies by default (ui-models.md, 5c.1). */
internal fun aSingleBlockCard(
    id: String,
    title: String = id,
    check: AvailabilityCheckUIModel = AvailabilityCheckUIModel.NotChecked,
    group: ShelfMarkGroupUIModel? = null,
    coverIsbn: String? = null,
    localCoverId: String? = null,
) = FavoriteUIModel(
    id = id,
    title = title,
    shortTitle = shortTitleOf(title),
    copies = FavoriteCopiesUIModel.SingleBlock(group, check),
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
)

/** The check of a single-block card; fails the test if the card has several blocks. */
internal val FavoriteUIModel.check: AvailabilityCheckUIModel
    get() = assertIs<FavoriteCopiesUIModel.SingleBlock>(copies).check
