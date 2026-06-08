package com.ebrar.newz.ui.newslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebrar.newz.data.mapper.toDomain
import com.ebrar.newz.data.mapper.toEntity
import com.ebrar.newz.data.repository.FavoriteRepository
import com.ebrar.newz.domain.model.Article
import com.ebrar.newz.domain.usecase.GetNewsUseCase
import com.ebrar.newz.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewsListUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val sortBy: String = "publishedAt",
    val fromDate: String? = null,
    val toDate: String? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true,
    val favoriteUrls: Set<String> = emptySet(),
    val isSearchMode: Boolean = false
)

@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val getNewsUseCase: GetNewsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsListUiState())
    val uiState: StateFlow<NewsListUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
        loadTopHeadlines()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _uiState.update { it.copy(favoriteUrls = favorites.map { f -> f.url }.toSet()) }
            }
        }
    }

    private fun loadTopHeadlines(page: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = getNewsUseCase.getTopHeadlines(page)
                val articles = response.articles?.map { it.toDomain() } ?: emptyList()
                _uiState.update {
                    it.copy(
                        articles = if (page == 1) articles else it.articles + articles,
                        isLoading = false,
                        currentPage = page,
                        canLoadMore = articles.size >= 20,
                        isSearchMode = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun searchNews(page: Int = 1) {
        val query = _uiState.value.query.trim()
        val hasDateFilter = _uiState.value.fromDate != null || _uiState.value.toDate != null
        if (query.isBlank() && !hasDateFilter) {
            loadTopHeadlines()
            return
        }
        val searchQuery = query.ifBlank { "news" }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = getNewsUseCase.search(
                    query = searchQuery,
                    from = _uiState.value.fromDate,
                    to = _uiState.value.toDate,
                    sortBy = _uiState.value.sortBy,
                    page = page
                )
                val articles = response.articles?.map { it.toDomain() } ?: emptyList()
                _uiState.update {
                    it.copy(
                        articles = if (page == 1) articles else it.articles + articles,
                        isLoading = false,
                        currentPage = page,
                        canLoadMore = articles.size >= 20,
                        isSearchMode = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadMore() {
        if (_uiState.value.isLoading || !_uiState.value.canLoadMore) return
        val nextPage = _uiState.value.currentPage + 1
        if (_uiState.value.isSearchMode) {
            searchNews(nextPage)
        } else {
            loadTopHeadlines(nextPage)
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onSearch() {
        searchNews()
    }

    fun onSortChange(sortBy: String) {
        _uiState.update { it.copy(sortBy = sortBy) }
        if (_uiState.value.isSearchMode) {
            searchNews()
        }
    }

    fun onDateRangeChange(from: String?, to: String?) {
        _uiState.update { it.copy(fromDate = from, toDate = to) }
        searchNews()
    }

    fun toggleFavorite(article: Article) {
        viewModelScope.launch {
            val isFav = _uiState.value.favoriteUrls.contains(article.url)
            toggleFavoriteUseCase(article.toEntity(), isFav)
        }
    }
}
