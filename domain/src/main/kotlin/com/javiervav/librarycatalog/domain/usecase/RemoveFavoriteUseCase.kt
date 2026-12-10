package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject

class RemoveFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(id: BookId) = repository.removeFavorite(id)
}
