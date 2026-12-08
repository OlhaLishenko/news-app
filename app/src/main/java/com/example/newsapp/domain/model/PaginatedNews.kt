package com.example.newsapp.domain.model

/**
 * One page of news returned by the server, plus the information
 * needed to build the pagination UI.
 */
data class PaginatedNews(
    val news: List<News>,
    val page: Int,
    val pageSize: Int,
    val totalResults: Int
) {
    /**
     * Number of pages = totalResults / pageSize, rounded UP.
     * Example: 45 results, 20 per page -> 3 pages (20 + 20 + 5).
     * Always at least 1, so the UI can show page "1" even for an empty result.
     */
    val totalPages: Int
        get() = if (pageSize <= 0) {
            1
        } else {
            ((totalResults + pageSize - 1) / pageSize).coerceAtLeast(1)
        }
}
