package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveComicNewsStatusUseCase @Inject constructor(
    private val repository: ComicNewsRepository,
) {
    operator fun invoke(): Flow<ComicNewsStatusModel> = repository.observeStatus()
}
