package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.model.FavoriteModel
import kotlinx.coroutines.flow.Flow
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import javax.inject.Inject

class ObserveFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(): Flow<List<FavoriteModel>> = repository.observeFavorites()
}
