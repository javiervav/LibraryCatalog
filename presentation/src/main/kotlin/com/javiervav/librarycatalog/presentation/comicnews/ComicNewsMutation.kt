package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel

sealed interface ComicNewsMutation {
    data class StatusChanged(val status: ComicNewsStatusModel) : ComicNewsMutation

    data object LoadStarted : ComicNewsMutation

    data class FirstPageLoaded(val page: ComicNewsPageModel) : ComicNewsMutation

    data class FirstPageFailed(val error: ComicNewsError) : ComicNewsMutation

    data object NextPageStarted : ComicNewsMutation

    data class NextPageLoaded(val page: ComicNewsPageModel) : ComicNewsMutation

    data object NextPageFailed : ComicNewsMutation
}
