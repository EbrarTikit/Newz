package com.ebrar.newz.ui.newsdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebrar.newz.data.mapper.toEntity
import com.ebrar.newz.data.repository.FavoriteRepository
import com.ebrar.newz.domain.model.Article
import com.ebrar.newz.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewsDetailUiState(
    val article: Article? = null,
    val isFavorite: Boolean = false
)

@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val favoriteRepository: FavoriteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsDetailUiState())
    val uiState: StateFlow<NewsDetailUiState> = _uiState.asStateFlow()

    fun setArticle(article: Article) {
        _uiState.update { it.copy(article = article) }
        observeFavorite(article.url)
    }

    private fun observeFavorite(url: String) {
        viewModelScope.launch {
            favoriteRepository.isFavorite(url).collect { isFav ->
                _uiState.update { it.copy(isFavorite = isFav) }
            }
        }
    }

    fun toggleFavorite() {
        val article = _uiState.value.article ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(article.toEntity(), _uiState.value.isFavorite)
        }
    }
}
