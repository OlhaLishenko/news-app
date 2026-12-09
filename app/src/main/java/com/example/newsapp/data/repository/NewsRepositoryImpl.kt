package com.example.newsapp.data.repository

import com.example.newsapp.BuildConfig
import com.example.newsapp.data.mapper.toNews
import com.example.newsapp.data.remote.NewsApiService
import com.example.newsapp.domain.model.NewsCategory
import com.example.newsapp.domain.model.PaginatedNews
import com.example.newsapp.domain.repository.NewsRepository

class NewsRepositoryImpl(
    private val api: NewsApiService
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int,
        query: String?,
        category: NewsCategory?
    ): PaginatedNews {

        val response = api.getTopHeadlines(
            country = country,
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY,
            // "" or "   " is not a real search: send null so "q" is not added to the URL.
            query = query?.trim()?.takeIf { it.isNotEmpty() },
            category = category?.toApiValue()
        )

        return PaginatedNews(
            news = response.articles.map { article ->
                article.toNews()
            },
            page = page,
            pageSize = pageSize,
            // NewsAPI (free/developer plan) returns an error when you request
            // results beyond the first 100, so we never offer pages past that.
            totalResults = minOf(response.totalResults, MAX_ACCESSIBLE_RESULTS)
        )
    }

    /** The exact value NewsAPI expects in the "category" query parameter. */
    private fun NewsCategory.toApiValue(): String = when (this) {
        NewsCategory.GENERAL -> "general"
        NewsCategory.BUSINESS -> "business"
        NewsCategory.ENTERTAINMENT -> "entertainment"
        NewsCategory.HEALTH -> "health"
        NewsCategory.SCIENCE -> "science"
        NewsCategory.SPORTS -> "sports"
        NewsCategory.TECHNOLOGY -> "technology"
    }

    private companion object {
        const val MAX_ACCESSIBLE_RESULTS = 100
    }
}
