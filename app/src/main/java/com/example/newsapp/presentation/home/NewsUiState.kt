package com.example.newsapp.presentation.home

import com.example.newsapp.domain.model.News

sealed interface NewsUiState {

    val currentPage: Int
    val totalPages: Int

    data class Loading(
        override val currentPage: Int = 1,
        override val totalPages: Int = 1
    ) : NewsUiState

    data class Success(
        val news: List<News>,
        override val currentPage: Int,
        override val totalPages: Int
    ) : NewsUiState

    /** The request succeeded, but the server found no news (e.g. for a search query). */
    data class Empty(
        val query: String,
        override val currentPage: Int,
        override val totalPages: Int
    ) : NewsUiState

    data class Error(
        val message: String,
        override val currentPage: Int,
        override val totalPages: Int
    ) : NewsUiState
}
