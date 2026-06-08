package com.ebrar.newz.data.mapper

import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
import com.ebrar.newz.data.remote.dto.ArticleDto
import com.ebrar.newz.domain.model.Article

fun ArticleDto.toDomain(): Article {
    return Article(
        title = title.orEmpty(),
        description = description,
        url = url.orEmpty(),
        urlToImage = urlToImage,
        author = author,
        publishedAt = publishedAt,
        sourceName = source?.name,
        content = content
    )
}

fun Article.toEntity(): FavoriteArticleEntity {
    return FavoriteArticleEntity(
        url = url,
        title = title,
        description = description,
        urlToImage = urlToImage,
        author = author,
        publishedAt = publishedAt,
        sourceName = sourceName,
        content = content
    )
}

fun FavoriteArticleEntity.toDomain(): Article {
    return Article(
        title = title,
        description = description,
        url = url,
        urlToImage = urlToImage,
        author = author,
        publishedAt = publishedAt,
        sourceName = sourceName,
        content = content
    )
}
