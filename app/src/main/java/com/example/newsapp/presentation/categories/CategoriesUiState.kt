package com.example.newsapp.presentation.categories

import com.example.newsapp.domain.model.News
import com.example.newsapp.domain.model.NewsCategory

/**
 * Everything the Categories screen draws.
 *
 * The selected category is kept apart from [newsState], so the category chips
 * always show which one is selected, even while its news is loading or failed.
 *
 * We don't reuse the Home screen's NewsUiState: every state there has
 * currentPage / totalPages for the pagination bar, and this screen has no pagination.
 */
data class CategoriesUiState(
    val selectedCategory: NewsCategory = NewsCategory.GENERAL,
    val newsState: CategoryNewsState = CategoryNewsState.Loading
)

sealed interface CategoryNewsState {

    data object Loading : CategoryNewsState

    data class Success(val news: List<News>) : CategoryNewsState

    /** The request succeeded, but the server has no news for this category. */
    data object Empty : CategoryNewsState

    data class Error(val message: String) : CategoryNewsState
}
