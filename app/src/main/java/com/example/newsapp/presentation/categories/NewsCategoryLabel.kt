package com.example.newsapp.presentation.categories

import com.example.newsapp.domain.model.NewsCategory

/** The name of a category as the user sees it (the app's UI is in Ukrainian). */
fun NewsCategory.label(): String = when (this) {
    NewsCategory.GENERAL -> "Загальні"
    NewsCategory.BUSINESS -> "Бізнес"
    NewsCategory.ENTERTAINMENT -> "Розваги"
    NewsCategory.HEALTH -> "Здоров'я"
    NewsCategory.SCIENCE -> "Наука"
    NewsCategory.SPORTS -> "Спорт"
    NewsCategory.TECHNOLOGY -> "Технології"
}
