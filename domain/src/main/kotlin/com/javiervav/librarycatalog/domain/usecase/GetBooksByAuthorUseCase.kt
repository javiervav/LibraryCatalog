package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import javax.inject.Inject

class GetBooksByAuthorUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(authorId: AuthorId, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError> =
        repository.getBooksByAuthor(authorId, order, page)
}
