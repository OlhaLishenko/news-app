package com.example.newsapp.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.NewsCategory
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoriesViewModel(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    // The coroutine that is currently fetching news (null when idle).
    private var loadJob: Job? = null

    init {
        // Like NewsViewModel: loading here means rotation does not reload.
        loadNews(_uiState.value.selectedCategory)
    }

    fun onCategorySelected(category: NewsCategory) {
        val state = _uiState.value

        // Tapping the category that is already shown does nothing,
        // unless its last load failed (then it works like "Try again").
        if (category == state.selectedCategory && state.newsState !is CategoryNewsState.Error) {
            return
        }

        loadNews(category)
    }

    /** Reloads the selected category (used by "Try again"). */
    fun retry() {
        loadNews(_uiState.value.selectedCategory)
    }

    /**
     * Any request that is still running is cancelled first, so if the user taps
     * "Sports" and then quickly "Health", a late "Sports" response can never
     * replace the "Health" news.
     */
    private fun loadNews(category: NewsCategory) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(selectedCategory = category, newsState = CategoryNewsState.Loading)
            }

            val newsState = try {
                val result = repository.getTopHeadlines(
                    country = COUNTRY,
                    page = FIRST_PAGE,
                    pageSize = PAGE_SIZE,
                    category = category
                )

                if (result.news.isEmpty()) {
                    CategoryNewsState.Empty
                } else {
                    CategoryNewsState.Success(result.news)
                }
            } catch (e: CancellationException) {
                // A newer request replaced this one: stop quietly, no error screen.
                throw e
            } catch (e: Exception) {
                CategoryNewsState.Error(e.message ?: "Unknown error")
            }

            _uiState.update { it.copy(newsState = newsState) }
        }
    }

    private companion object {
        const val COUNTRY = "us"
        const val FIRST_PAGE = 1
        const val PAGE_SIZE = 20
    }
}
