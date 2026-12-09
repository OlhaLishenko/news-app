package com.example.newsapp.presentation.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.domain.model.NewsCategory
import com.example.newsapp.presentation.components.AppBottomNavigation
import com.example.newsapp.presentation.components.AppTab
import com.example.newsapp.presentation.components.NewsItemCard
import com.example.newsapp.presentation.home.toNewsUiModel
import com.example.newsapp.ui.theme.NewsBlue
import com.example.newsapp.ui.theme.SecondaryText

@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel,
    onTabSelected: (AppTab) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Same frame as the Home screen: grey top strip, white background, shared bottom bar.
    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column(
                modifier = Modifier
                    .height(20.dp)
                    .fillMaxWidth()
                    .background(Color.Gray)
            ) { }
        },
        bottomBar = {
            AppBottomNavigation(
                selectedTab = AppTab.CATEGORIES,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp)
        ) {
            Text(
                text = "Категорії",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            CategorySelector(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::onCategorySelected
            )

            Spacer(modifier = Modifier.height(16.dp))

            CategoryNewsList(
                newsState = uiState.newsState,
                selectedCategory = uiState.selectedCategory,
                onRetry = viewModel::retry,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** A horizontally scrollable row with one chip per category. */
@Composable
private fun CategorySelector(
    selectedCategory: NewsCategory,
    onCategorySelected: (NewsCategory) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // NewsCategory.entries is the list of all values of the enum.
        items(NewsCategory.entries) { category ->
            CategoryChip(
                text = category.label(),
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)

    // Selected: black with white text, like the current page in Home's pagination.
    // Not selected: light grey, like Home's search bar.
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Color.Black else Color(0xFFF4F5F7))
            .border(1.dp, if (selected) Color.Black else Color(0xFFE9EBEF), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else Color.Black
        )
    }
}

@Composable
private fun CategoryNewsList(
    newsState: CategoryNewsState,
    selectedCategory: NewsCategory,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        when (newsState) {
            is CategoryNewsState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NewsBlue)
                    }
                }
            }

            is CategoryNewsState.Success -> {
                // Domain News -> UI model, with the category name shown above each title.
                val label = selectedCategory.label().uppercase()
                items(newsState.news) { news ->
                    NewsItemCard(news = news.toNewsUiModel(category = label))
                }
            }

            is CategoryNewsState.Empty -> {
                item {
                    Text(
                        text = "У категорії «${selectedCategory.label()}» новин не знайдено",
                        modifier = Modifier.padding(16.dp),
                        color = SecondaryText
                    )
                }
            }

            is CategoryNewsState.Error -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Не вдалося завантажити новини")

                        Button(onClick = onRetry) {
                            Text("Спробувати ще раз")
                        }
                    }
                }
            }
        }
    }
}
