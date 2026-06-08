package com.ebrar.newz.domain.usecase

import com.ebrar.newz.data.remote.dto.NewsResponseDto
import com.ebrar.newz.data.repository.NewsRepository
import javax.inject.Inject

class GetNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend fun getTopHeadlines(page: Int = 1): NewsResponseDto {
        return repository.getTopHeadlines(page)
    }

    suspend fun search(
        query: String,
        from: String? = null,
        to: String? = null,
        sortBy: String? = null,
        page: Int = 1
    ): NewsResponseDto {
        return repository.searchNews(query, from, to, sortBy, page)
    }
}
