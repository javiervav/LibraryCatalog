package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import javax.inject.Inject

class GetBooksByAuthorUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(
        authorId: AuthorId,
        excluded: BookId,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> =
        repository.getBooksByAuthor(authorId, excluded, page)
}
