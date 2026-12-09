package com.example.newsapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    /**
     * @param query Keywords to search for in the headlines.
     *              When it is null, Retrofit leaves the "q" parameter out of the URL,
     *              so the request returns the normal (unfiltered) top headlines.
     * @param category One of NewsAPI's categories ("business", "sports", ...).
     *                 Null works like [query]: the "category" parameter is left out.
     */
    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("apiKey") apiKey: String,
        @Query("q") query: String? = null,
        @Query("category") category: String? = null
    ): NewsResponseDto
}