package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import javax.inject.Inject

class GetComicNewsPageUseCase @Inject constructor(
    private val repository: ComicNewsRepository,
) {
    suspend operator fun invoke(page: Int): Outcome<ComicNewsPageModel, ComicNewsError> =
        repository.getPage(page)
}
