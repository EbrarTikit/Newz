package com.ebrar.newz.domain.usecase

import com.ebrar.newz.data.remote.dto.NewsResponseDto
import com.ebrar.newz.data.repository.NewsRepository
import javax.inject.Inject

class GetNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(
        query: String,
        from: String? = null,
        to: String? = null,
        sortBy: String? = null,
        page: Int = 1
    ): NewsResponseDto {
        return repository.getNews(query, from, to, sortBy, page)
    }
}
