package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import javax.inject.Inject

class SearchBooksUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(query: String, page: Int): Outcome<SearchPageModel, CatalogError> =
        repository.searchBooks(query, page)
}
