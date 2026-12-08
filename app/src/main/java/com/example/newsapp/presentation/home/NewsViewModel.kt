package com.example.newsapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NewsViewModel(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(
        NewsUiState.Loading(currentPage = 1)
    )

    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadPage(FIRST_PAGE)
    }

    fun loadNews() {
        loadPage(_uiState.value.currentPage, forceReload = true)
    }

    fun loadPage(page: Int, forceReload: Boolean = false) {
        val state = _uiState.value

        if (loadJob?.isActive == true) return

        if (page < FIRST_PAGE) return
        if (state is NewsUiState.Success && page > state.totalPages) return

        if (!forceReload && state is NewsUiState.Success && page == state.currentPage) return

        val knownTotalPages = state.totalPages

        loadJob = viewModelScope.launch {
            _uiState.value = NewsUiState.Loading(
                currentPage = page,
                totalPages = knownTotalPages
            )

            try {
                val result = repository.getTopHeadlines(
                    country = COUNTRY,
                    page = page,
                    pageSize = PAGE_SIZE
                )

                _uiState.value = NewsUiState.Success(
                    news = result.news,
                    currentPage = page,
                    totalPages = result.totalPages
                )

            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(
                    message = e.message ?: "Unknown error",
                    currentPage = page,
                    totalPages = knownTotalPages
                )
            }
        }
    }

    private companion object {
        const val COUNTRY = "us"
        const val PAGE_SIZE = 20
        const val FIRST_PAGE = 1
    }
}
