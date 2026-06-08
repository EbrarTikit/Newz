package com.ebrar.newz.ui.newslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebrar.newz.data.local.entity.FavoriteArticleEntity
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
    val query: String = "android",
    val sortBy: String = "publishedAt",
    val fromDate: String? = null,
    val toDate: String? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true,
    val favoriteUrls: Set<String> = emptySet()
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
        loadNews()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _uiState.update { it.copy(favoriteUrls = favorites.map { f -> f.url }.toSet()) }
            }
        }
    }

    fun loadNews() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = getNewsUseCase(
                    query = _uiState.value.query,
                    from = _uiState.value.fromDate,
                    to = _uiState.value.toDate,
                    sortBy = _uiState.value.sortBy,
                    page = 1
                )
                val articles = response.articles?.map { it.toDomain() } ?: emptyList()
                _uiState.update {
                    it.copy(
                        articles = articles,
                        isLoading = false,
                        currentPage = 1,
                        canLoadMore = articles.size >= 20
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadMore() {
        if (_uiState.value.isLoading || !_uiState.value.canLoadMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val nextPage = _uiState.value.currentPage + 1
                val response = getNewsUseCase(
                    query = _uiState.value.query,
                    from = _uiState.value.fromDate,
                    to = _uiState.value.toDate,
                    sortBy = _uiState.value.sortBy,
                    page = nextPage
                )
                val newArticles = response.articles?.map { it.toDomain() } ?: emptyList()
                _uiState.update {
                    it.copy(
                        articles = it.articles + newArticles,
                        isLoading = false,
                        currentPage = nextPage,
                        canLoadMore = newArticles.size >= 20
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onSearch() {
        loadNews()
    }

    fun onSortChange(sortBy: String) {
        _uiState.update { it.copy(sortBy = sortBy) }
        loadNews()
    }

    fun onDateRangeChange(from: String?, to: String?) {
        _uiState.update { it.copy(fromDate = from, toDate = to) }
        loadNews()
    }

    fun toggleFavorite(article: Article) {
        viewModelScope.launch {
            val isFav = _uiState.value.favoriteUrls.contains(article.url)
            toggleFavoriteUseCase(article.toEntity(), isFav)
        }
    }
}
