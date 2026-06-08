package com.ebrar.newz.domain.model

data class Article(
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val author: String?,
    val publishedAt: String?,
    val sourceName: String?,
    val content: String?
)
