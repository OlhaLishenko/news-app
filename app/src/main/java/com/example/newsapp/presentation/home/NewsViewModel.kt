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

    // Exactly what the user has typed in the search bar. It changes on every
    // keystroke, so the text field always shows the input without delay.
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // The (trimmed) query whose results are on screen. It changes only after
    // the debounce, and pagination / "Try again" always load pages for it.
    private var activeQuery: String = ""

    // The coroutine that is currently fetching a page (null when idle).
    private var loadJob: Job? = null

    // The coroutine that is waiting out the debounce delay (null when idle).
    private var searchJob: Job? = null

    init {
        // The ViewModel survives screen rotation, so loading here means
        // the first page is requested only once.
        loadPage(FIRST_PAGE)
    }

    /**
     * Called on every keystroke. It does NOT call the API right away: it waits
     * [SEARCH_DEBOUNCE_MS]. If the user types again before then, the waiting
     * coroutine is cancelled and the wait starts over, so only the text the user
     * has stopped typing for 500 ms is sent to the server.
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)

            val newQuery = query.trim()
            // Typing "news " after "news" gives the same search: no new request.
            if (newQuery == activeQuery) return@launch

            activeQuery = newQuery
            // A new search always starts from page 1, and we don't know
            // how many pages it has yet.
            startLoading(page = FIRST_PAGE, knownTotalPages = 1)
        }
    }

    /** Reloads the page that is currently selected (used by "Try again"). */
    fun loadNews() {
        loadPage(_uiState.value.currentPage, forceReload = true)
    }

    fun loadPage(page: Int, forceReload: Boolean = false) {
        val state = _uiState.value

        // 1. A request is already running -> ignore the click.
        if (loadJob?.isActive == true) return

        // 2. Page number outside 1..totalPages -> ignore.
        //    (Before the first successful load we don't know totalPages yet.)
        if (page < FIRST_PAGE) return
        if (state is NewsUiState.Success && page > state.totalPages) return

        // 3. User tapped the page that is already shown -> no new request.
        if (!forceReload && state is NewsUiState.Success && page == state.currentPage) return

        // Keep the last known totalPages so the pagination bar stays visible.
        startLoading(page = page, knownTotalPages = state.totalPages)
    }

    /**
     * Requests [page] of [activeQuery] from the server.
     *
     * Any request that is still running is cancelled first. That is how an old
     * search can never overwrite a newer one: if the user searches "apple" and
     * then "android", the "apple" coroutine is cancelled, so even if its response
     * arrives later, the code that would show it never runs.
     */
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
                // The request was cancelled because a newer one replaced it.
                // This is not an error: rethrow it so the coroutine stops quietly
                // and does not show the error screen.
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
