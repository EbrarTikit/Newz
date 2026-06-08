package com.ebrar.newz.data.repository

import com.ebrar.newz.data.remote.dto.NewsResponseDto

interface NewsRepository {
    suspend fun getTopHeadlines(page: Int = 1): NewsResponseDto

    suspend fun searchNews(
        query: String,
        from: String? = null,
        to: String? = null,
        sortBy: String? = null,
        page: Int = 1
    ): NewsResponseDto
}
