package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.newsapp.presentation.categories.CategoriesScreen
import com.example.newsapp.presentation.categories.CategoriesViewModel
import com.example.newsapp.presentation.categories.CategoriesViewModelFactory
import com.example.newsapp.presentation.components.AppTab
import com.example.newsapp.presentation.home.HomeScreen
import com.example.newsapp.presentation.home.NewsViewModel
import com.example.newsapp.presentation.home.NewsViewModelFactory
import com.example.newsapp.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val container = (application as NewsApplication).container

        val newsFactory = NewsViewModelFactory(container.newsRepository)
        val categoriesFactory = CategoriesViewModelFactory(container.newsRepository)

        setContent {
            MyApplicationTheme {
                // Which tab is open. rememberSaveable keeps it across screen rotation.
                var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }

                // On Categories, the system Back button returns to Home
                // instead of closing the app.
                BackHandler(enabled = selectedTab != AppTab.HOME) {
                    selectedTab = AppTab.HOME
                }

                // Both ViewModels belong to the Activity, not to the screen, so
                // switching tabs keeps each screen's state (Home's page and search,
                // the selected category) instead of loading everything again.
                when (selectedTab) {
                    AppTab.HOME -> {
                        val newsViewModel: NewsViewModel = viewModel(factory = newsFactory)

                        // The first page is loaded in NewsViewModel.init,
                        // so it is not reloaded (and reset to page 1) on rotation.
                        HomeScreen(
                            viewModel = newsViewModel,
                            onTabSelected = { selectedTab = it }
                        )
                    }

                    AppTab.CATEGORIES -> {
                        // Created the first time the tab is opened, then reused.
                        val categoriesViewModel: CategoriesViewModel =
                            viewModel(factory = categoriesFactory)

                        CategoriesScreen(
                            viewModel = categoriesViewModel,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                }
            }
        }
    }
}
