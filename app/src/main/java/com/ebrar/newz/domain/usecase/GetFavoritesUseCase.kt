package com.ebrar.newz.domain.usecase

import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
import com.ebrar.newz.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<FavoriteArticleEntity>> {
        return repository.getAllFavorites()
    }
}
