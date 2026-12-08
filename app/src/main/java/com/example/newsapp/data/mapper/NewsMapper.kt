package com.example.newsapp.data.mapper

import com.example.newsapp.data.remote.ArticleDto
import com.example.newsapp.domain.model.News

fun ArticleDto.toNews(): News {
    return News(
        title = title.orEmpty(),
        description = description,
        imageUrl = urlToImage,
        source = source.name.orEmpty(),
        publishedAt = publishedAt,
        articleUrl = url
    )
}