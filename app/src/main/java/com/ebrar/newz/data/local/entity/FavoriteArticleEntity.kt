package com.ebrar.newz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_articles")
data class FavoriteArticleEntity(
    @PrimaryKey val url: String,
    val title: String,
    val description: String?,
    val urlToImage: String?,
    val author: String?,
    val publishedAt: String?,
    val sourceName: String?,
    val content: String?
)
