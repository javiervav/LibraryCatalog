package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.BookId
import kotlinx.coroutines.flow.Flow
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject

class ObserveIsFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(id: BookId): Flow<Boolean> = repository.observeIsFavorite(id)
}
