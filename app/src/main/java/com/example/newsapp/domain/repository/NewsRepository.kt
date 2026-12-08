package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.PaginatedNews

interface NewsRepository {

    /**
     * Loads one page of top headlines.
     *
     * @param query Optional search text. Null or blank means "no search":
     *              the normal headlines are returned.
     */
    suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int,
        query: String? = null
    ): PaginatedNews
}
