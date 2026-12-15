package com.example.newsapp.domain.model

data class PaginatedNews(
    val news: List<News>,
    val page: Int,
    val pageSize: Int,
    val totalResults: Int
) {
    val totalPages: Int
        get() = if (pageSize <= 0) {
            1
        } else {
            ((totalResults + pageSize - 1) / pageSize).coerceAtLeast(1)
        }
}
