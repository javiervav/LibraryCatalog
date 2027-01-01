package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import javax.inject.Inject

class GetComicsByThemeUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(
        theme: ComicThemeModel,
        filter: ComicFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> =
        repository.getComicsByTheme(theme, filter, order, page)
}
