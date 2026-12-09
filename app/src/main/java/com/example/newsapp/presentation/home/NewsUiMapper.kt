package com.example.newsapp.presentation.home

import com.example.newsapp.domain.model.News
import com.example.newsapp.presentation.NewsUiModel

/**
 * @param category The label shown above the title. Home keeps the default
 *                 "ГОЛОВНЕ"; the Categories screen passes the selected category.
 *                 (NewsAPI's top-headlines response has no per-article category,
 *                 so Home shows one general label instead of guessing.)
 */
fun News.toNewsUiModel(category: String = "ГОЛОВНЕ"): NewsUiModel {
    return NewsUiModel(
        category = category,
        title = title,
        source = source,
        time = publishedAt
    )
}
