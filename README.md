# News App

A simple Android application for browsing the latest news, searching by keywords, and filtering articles by category.

## Features

- Browse the latest news.
- Search news by keywords.
- Navigate through paginated results.
- Filter news by categories.
- Navigate between Home and Categories screens.

## Tech Stack

- Kotlin
- Jetpack Compose
- Retrofit
- Kotlin Coroutines & StateFlow
- MVVM Architecture

## Project Structure

- `data` — remote data sources, repositories, and mappers.
- `domain` — models, repository interfaces, and use cases.
- `presentation` — UI screens and ViewModels.
- `di` — dependency injection.

## Setup

1. Clone the repository.

2. Get an API key from [NewsAPI](https://newsapi.org/).

3. Add your API key to `local.properties`:

   `NEWS_API_KEY=your_api_key`

4. Open the project in Android Studio.

5. Sync Gradle and run the application.

## API

News data is provided by [NewsAPI](https://newsapi.org/).