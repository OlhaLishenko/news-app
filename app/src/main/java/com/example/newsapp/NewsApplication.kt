package com.example.newsapp

import android.app.Application
import com.example.newsapp.di.AppContainer
import com.example.newsapp.di.DefaultAppContainer

class NewsApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultAppContainer()
    }
}