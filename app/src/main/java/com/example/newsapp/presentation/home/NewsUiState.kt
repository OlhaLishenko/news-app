package com.example.newsapp.presentation.home

import com.example.newsapp.domain.model.News

sealed interface NewsUiState {

    data object Loading : NewsUiState

    data class Success(
        val news: List<News>
    ) : NewsUiState

    data class Error(
        val message: String
    ) : NewsUiState
}