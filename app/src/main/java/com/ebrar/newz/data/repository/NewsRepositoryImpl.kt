package com.ebrar.newz.data.repository

import com.ebrar.newz.BuildConfig
import com.ebrar.newz.data.remote.api.NewsApiService
import com.ebrar.newz.data.remote.dto.NewsResponseDto
import com.ebrar.newz.domain.model.PAGE_SIZE
import javax.inject.Inject

class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApiService
) : NewsRepository {

    override suspend fun getTopHeadlines(page: Int): NewsResponseDto {
        val response = api.getTopHeadlines(
            pageSize = PAGE_SIZE,
            page = page,
            apiKey = BuildConfig.NEWS_API_KEY
        )
        if (response.status != "ok") {
            throw Exception(response.message ?: "API error: ${response.code}")
        }
        return response
    }

    override suspend fun searchNews(
        query: String,
        from: String?,
        to: String?,
        sortBy: String?,
        page: Int
    ): NewsResponseDto {
        val response = api.getEverything(
            query = query,
            from = from,
            to = to,
            sortBy = sortBy,
            pageSize = PAGE_SIZE,
            page = page,
            apiKey = BuildConfig.NEWS_API_KEY
        )
        if (response.status != "ok") {
            throw Exception(response.message ?: "API error: ${response.code}")
        }
        return response
    }
}
