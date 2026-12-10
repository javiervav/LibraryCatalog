package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject

class ReorderFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(orderedIds: List<BookId>) = repository.reorderFavorites(orderedIds)
}
