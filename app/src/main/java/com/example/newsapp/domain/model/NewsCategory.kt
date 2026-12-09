package com.example.newsapp.domain.model

/**
 * The news categories supported by NewsAPI's /v2/top-headlines endpoint.
 *
 * The domain layer only knows that these categories exist. The exact text sent
 * to the API is chosen in the data layer, and the label shown to the user is
 * chosen in the presentation layer.
 */
enum class NewsCategory {
    GENERAL,
    BUSINESS,
    ENTERTAINMENT,
    HEALTH,
    SCIENCE,
    SPORTS,
    TECHNOLOGY
}
