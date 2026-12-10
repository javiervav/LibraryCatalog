package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject

class CheckFavoriteAvailabilityUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(id: BookId): Outcome<Boolean, CatalogError> =
        repository.checkAvailability(id)
}
