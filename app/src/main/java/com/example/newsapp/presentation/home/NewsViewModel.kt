
package com.example.newsapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var activeQuery: String = ""
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    init {
        loadPage(FIRST_PAGE)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)

            val newQuery = query.trim()
            if (newQuery == activeQuery) return@launch

            activeQuery = newQuery
            startLoading(page = FIRST_PAGE, knownTotalPages = 1)
        }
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

        startLoading(page = page, knownTotalPages = state.totalPages)
    }

    private fun startLoading(page: Int, knownTotalPages: Int) {
        loadJob?.cancel()

        val query = activeQuery

        loadJob = viewModelScope.launch {
            _uiState.value = NewsUiState.Loading(
                currentPage = page,
                totalPages = knownTotalPages
            )

            try {
                val result = repository.getTopHeadlines(
                    country = COUNTRY,
                    page = page,
                    pageSize = PAGE_SIZE,
                    query = query
                )

                _uiState.value = if (result.news.isEmpty()) {
                    NewsUiState.Empty(
                        query = query,
                        currentPage = page,
                        totalPages = result.totalPages
                    )
                } else {
                    NewsUiState.Success(
                        news = result.news,
                        currentPage = page,
                        totalPages = result.totalPages
                    )
                }

            } catch (e: CancellationException) {
                throw e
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
        const val SEARCH_DEBOUNCE_MS = 500L
    }
}
