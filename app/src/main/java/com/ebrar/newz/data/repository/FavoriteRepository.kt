package com.ebrar.newz.data.repository

import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getAllFavorites(): Flow<List<FavoriteArticleEntity>>
    suspend fun addFavorite(article: FavoriteArticleEntity)
    suspend fun removeFavorite(article: FavoriteArticleEntity)
    fun isFavorite(url: String): Flow<Boolean>
}
