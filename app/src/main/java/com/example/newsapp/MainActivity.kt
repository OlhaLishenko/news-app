package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.newsapp.presentation.home.HomeScreen
import com.example.newsapp.presentation.home.NewsViewModel
import com.example.newsapp.presentation.home.NewsViewModelFactory
import com.example.newsapp.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val container = (application as NewsApplication).container

        val factory = NewsViewModelFactory(
            container.newsRepository
        )

        setContent {
            MyApplicationTheme {
                val newsViewModel: NewsViewModel = viewModel(
                    factory = factory
                )

                LaunchedEffect(Unit) {
                    newsViewModel.loadNews()
                }

                HomeScreen(viewModel = newsViewModel)
            }
        }
    }
}