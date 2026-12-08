package com.example.newsapp.presentation.home

import com.example.newsapp.domain.model.News
import com.example.newsapp.presentation.NewsUiModel

fun News.toNewsUiModel(): NewsUiModel {
    return NewsUiModel(
        category = "НОВИНИ",
        title = title,
        source = source,
        time = publishedAt
    )
}