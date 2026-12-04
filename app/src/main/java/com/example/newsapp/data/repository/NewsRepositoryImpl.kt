package com.example.newsapp.data.repository

import com.example.newsapp.BuildConfig
import com.example.newsapp.data.remote.NewsApiService
import com.example.newsapp.data.remote.NewsResponseDto
import com.example.newsapp.domain.repository.NewsRepository

class NewsRepositoryImpl(
    private val api: NewsApiService
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int
    ): NewsResponseDto {
        return api.getTopHeadlines(
            country = country,
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY
        )
    }
}