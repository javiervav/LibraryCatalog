package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import javax.inject.Inject

class MarkComicNewsSeenUseCase @Inject constructor(
    private val repository: ComicNewsRepository,
) {
    suspend operator fun invoke() = repository.markAllSeen()
}
