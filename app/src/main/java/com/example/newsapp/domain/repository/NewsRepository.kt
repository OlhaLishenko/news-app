package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.NewsCategory
import com.example.newsapp.domain.model.PaginatedNews

interface NewsRepository {

    /**
     * Loads one page of top headlines.
     *
     * @param query Optional search text. Null or blank means "no search":
     *              the normal headlines are returned.
     * @param category Optional category. Null means "all categories".
     */
    suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int,
        query: String? = null,
        category: NewsCategory? = null
    ): PaginatedNews
}
