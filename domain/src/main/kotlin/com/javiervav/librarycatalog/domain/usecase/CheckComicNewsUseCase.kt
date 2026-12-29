package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import javax.inject.Inject

class CheckComicNewsUseCase @Inject constructor(
    private val repository: ComicNewsRepository,
) {
    suspend operator fun invoke(): Outcome<Unit, ComicNewsError> = repository.checkForNews()
}
