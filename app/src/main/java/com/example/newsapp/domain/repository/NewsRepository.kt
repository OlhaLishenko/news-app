package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.NewsCategory
import com.example.newsapp.domain.model.PaginatedNews

interface NewsRepository {
    suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int,
        query: String? = null,
        category: NewsCategory? = null
    ): PaginatedNews
}
