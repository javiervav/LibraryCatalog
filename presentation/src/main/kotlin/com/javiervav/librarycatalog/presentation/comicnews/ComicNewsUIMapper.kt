package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsBookModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.shortTitleOf

internal fun ComicNewsBookModel.toUIModel(): ComicNewsBookUIModel = ComicNewsBookUIModel(
    id = id.value,
    title = shortTitleOf(title),
    author = author,
    coverIsbn = coverIsbn,
    localCoverId = localCoverId,
    isNew = isNew,
)

/** Without a total the header only names the list, so the count of new ones is dropped too. */
internal fun ComicNewsStatusModel.toUIModel(): ComicNewsHeaderUIModel = ComicNewsHeaderUIModel(
    totalCount = totalCount,
    newCount = if (totalCount == null) 0 else newCount,
)

/** Content of the screen when the first page fails. */
internal fun ComicNewsError.toContentUIState(): ComicNewsContentUIState = when (this) {
    ComicNewsError.Network -> ComicNewsContentUIState.Error(ErrorUIModel.NoConnection)
    ComicNewsError.Source -> ComicNewsContentUIState.Error(ErrorUIModel.ServiceUnavailable)
    ComicNewsError.ListUnavailable -> ComicNewsContentUIState.ListUnavailable
}
