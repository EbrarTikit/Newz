package com.ebrar.newz.data.repository

import com.ebrar.newz.data.remote.dto.NewsResponseDto

interface NewsRepository {
    suspend fun getNews(
        query: String,
        from: String? = null,
        to: String? = null,
        sortBy: String? = null,
        page: Int = 1
    ): NewsResponseDto
}
