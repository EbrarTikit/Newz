package com.ebrar.newz.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebrar.newz.data.mapper.toDomain
import com.ebrar.newz.data.mapper.toEntity
import com.ebrar.newz.domain.model.Article
import com.ebrar.newz.domain.usecase.GetFavoritesUseCase
import com.ebrar.newz.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val articles: List<Article> = emptyList(),
    val query: String = "",
    val sortBy: String = "publishedAt",
    val fromDate: String? = null,
    val toDate: String? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private var allFavorites: List<Article> = emptyList()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase().collect { entities ->
                allFavorites = entities.map { it.toDomain() }
                applyFilters()
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        applyFilters()
    }

    fun onSortChange(sortBy: String) {
        _uiState.update { it.copy(sortBy = sortBy) }
        applyFilters()
    }

    fun onDateRangeChange(from: String?, to: String?) {
        _uiState.update { it.copy(fromDate = from, toDate = to) }
        applyFilters()
    }

    fun removeFavorite(article: Article) {
        viewModelScope.launch {
            toggleFavoriteUseCase(article.toEntity(), true)
        }
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = allFavorites

        if (state.query.isNotBlank()) {
            filtered = filtered.filter {
                it.title.contains(state.query, ignoreCase = true) ||
                        (it.description?.contains(state.query, ignoreCase = true) == true)
            }
        }

        if (state.fromDate != null) {
            filtered = filtered.filter { article ->
                article.publishedAt?.let { it >= state.fromDate } ?: false
            }
        }
        if (state.toDate != null) {
            filtered = filtered.filter { article ->
                article.publishedAt?.let { it <= state.toDate } ?: false
            }
        }

        filtered = when (state.sortBy) {
            "publishedAt" -> filtered.sortedByDescending { it.publishedAt }
            else -> filtered
        }

        _uiState.update { it.copy(articles = filtered) }
    }
}
