package com.example.newsapp.di

import com.example.newsapp.data.remote.NewsApiService
import com.example.newsapp.data.repository.NewsRepositoryImpl
import com.example.newsapp.domain.repository.NewsRepository
import com.example.newsapp.data.remote.RetrofitInstance

interface AppContainer {
    val newsRepository: NewsRepository
}

class DefaultAppContainer : AppContainer {

    private val api: NewsApiService = RetrofitInstance.api

    override val newsRepository: NewsRepository by lazy {
        NewsRepositoryImpl(api)
    }
}