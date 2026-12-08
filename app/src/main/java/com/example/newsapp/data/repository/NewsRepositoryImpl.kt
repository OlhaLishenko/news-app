package com.example.newsapp.data.repository

import com.example.newsapp.BuildConfig
import com.example.newsapp.data.mapper.toNews
import com.example.newsapp.data.remote.NewsApiService
import com.example.newsapp.domain.model.News
import com.example.newsapp.domain.repository.NewsRepository

class NewsRepositoryImpl(
    private val api: NewsApiService
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int
    ): List<News> {

        val response = api.getTopHeadlines(
            country = country,
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY
        )

        return response.articles.map { article ->
            article.toNews()
        }
    }
}