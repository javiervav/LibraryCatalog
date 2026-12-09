package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import javax.inject.Inject

class GetBookDetailUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(id: BookId): Outcome<BookDetailModel, CatalogError> =
        repository.getBookDetail(id)
}
