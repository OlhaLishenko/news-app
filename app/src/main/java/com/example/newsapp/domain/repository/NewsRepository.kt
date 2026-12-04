package com.example.newsapp.domain.repository

import com.example.newsapp.data.remote.NewsResponseDto

interface NewsRepository {

    suspend fun getTopHeadlines(
        country: String,
        page: Int,
        pageSize: Int
    ): NewsResponseDto
}