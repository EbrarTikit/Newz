package com.ebrar.newz.domain.usecase

import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
import com.ebrar.newz.data.repository.FavoriteRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(article: FavoriteArticleEntity, isFavorite: Boolean) {
        if (isFavorite) {
            repository.removeFavorite(article)
        } else {
            repository.addFavorite(article)
        }
    }
}
