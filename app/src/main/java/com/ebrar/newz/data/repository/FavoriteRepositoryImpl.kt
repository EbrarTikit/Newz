package com.ebrar.newz.data.repository

import com.ebrar.newz.data.local.dao.FavoriteArticleDao
import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val dao: FavoriteArticleDao
) : FavoriteRepository {

    override fun getAllFavorites(): Flow<List<FavoriteArticleEntity>> {
        return dao.getAllFavorites()
    }

    override suspend fun addFavorite(article: FavoriteArticleEntity) {
        dao.insertFavorite(article)
    }

    override suspend fun removeFavorite(article: FavoriteArticleEntity) {
        dao.deleteFavorite(article)
    }

    override fun isFavorite(url: String): Flow<Boolean> {
        return dao.isFavorite(url)
    }
}
