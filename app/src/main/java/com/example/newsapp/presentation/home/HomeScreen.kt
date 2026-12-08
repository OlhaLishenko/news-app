package com.example.newsapp.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.presentation.NewsUiModel
import com.example.newsapp.presentation.home.NewsUiState

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val NewsBlue = Color(0xFF3159D9)
private val SecondaryText = Color(0xFF78808D)

private val sampleNews: List<NewsUiModel> = listOf(
    NewsUiModel(
        "ТЕХНОЛОГІЇ",
        "Українські стартапи представили нові сервіси для бізнесу",
        "Tech Ukraine",
        "10 хв тому"
    ),
    NewsUiModel(
        "ЕКОНОМІКА",
        "Нацбанк оновив прогноз інфляції на наступний рік",
        "Економічна правда",
        "25 хв тому"
    ),
    NewsUiModel(
        "СПОРТ",
        "Збірна України готується до відбору на чемпіонат",
        "Спорт Онлайн",
        "40 хв тому"
    ),
    NewsUiModel(
        "КУЛЬТУРА",
        "У Львові відкрилася виставка сучасного мистецтва",
        "Культура UA",
        "1 год тому"
    ),
    NewsUiModel(
        "ПОЛІТИКА",
        "Парламент розглядає законопроєкт про реформи",
        "Новини України",
        "2 год тому"
    ),
    NewsUiModel(
        "ТЕХНОЛОГІЇ",
        "Нові технології змінюють український ринок",
        "Tech Ukraine",
        "3 год тому"
    )
)

@Composable
fun HomeScreen(viewModel: NewsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // The query lives in the ViewModel, so it survives screen rotation
    // and the ViewModel can decide when to send it to the server.
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val currentDate = LocalDate.now()
    val formattedDate = currentDate.format(
        DateTimeFormatter.ofPattern("d MMMM", Locale("uk"))
    )

    val news = (uiState as? NewsUiState.Success)
        ?.news
        ?.map { it.toNewsUiModel() }
        .orEmpty()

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
            BottomNavigation()
            Text("Bottom bar")
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Новини",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = formattedDate,
                    fontSize = 12.sp,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search
            SearchBar(
                query = searchQuery,
                onQueryChange = viewModel::onSearchQueryChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            // News list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                when (uiState) {
                    is NewsUiState.Loading -> {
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

                    is NewsUiState.Success -> {
                        // The server has already filtered the news by the query.
                        items(news) { item ->
                            NewsItemCard(news = item)
                        }
                    }

                    is NewsUiState.Empty -> {
                        val emptyState = uiState as NewsUiState.Empty
                        item {
                            Text(
                                text = if (emptyState.query.isBlank()) {
                                    "Новин не знайдено"
                                } else {
                                    "За запитом «${emptyState.query}» новин не знайдено"
                                },
                                modifier = Modifier.padding(16.dp),
                                color = SecondaryText
                            )
                        }
                    }

                    is NewsUiState.Error -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Не вдалося завантажити новини")

                                Button(onClick = { viewModel.loadNews() }) {
                                    Text("Спробувати ще раз")
                                }
                            }
                        }
                    }
                }
            }

            // Pagination
            Pagination(
                currentPage = uiState.currentPage,
                totalPages = uiState.totalPages,
                enabled = uiState !is NewsUiState.Loading,
                onPageChange = { page -> viewModel.loadPage(page) }
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        placeholder = {
            Text(
                text = "Пошук новин",
                fontSize = 14.sp,
                color = SecondaryText
            )
        },
        leadingIcon = {
            Text(
                text = "⌕",
                fontSize = 24.sp,
                color = SecondaryText
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFF4F5F7),
            focusedContainerColor = Color(0xFFF4F5F7),
            unfocusedBorderColor = Color(0xFFE9EBEF),
            focusedBorderColor = NewsBlue
        )
    )
}

@Composable
private fun NewsItemCard(news: NewsUiModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = news.category,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = NewsBlue
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = news.title,
            fontSize = 15.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF171717)
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "${news.source} · ${news.time}",
            fontSize = 12.sp,
            color = SecondaryText
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(color = Color(0xFFEDEFF2))
    }
}

@Composable
private fun Pagination(
    currentPage: Int,
    totalPages: Int,
    enabled: Boolean,
    onPageChange: (Int) -> Unit
) {
    val canGoBack = enabled && currentPage > 1
    val canGoForward = enabled && currentPage < totalPages

    // Show at most 3 page numbers (same as the original design),
    // keeping the current page in the middle when possible.
    // Example with 5 pages: page 1 -> [1,2,3], page 3 -> [2,3,4], page 5 -> [3,4,5].
    val visibleCount = minOf(MAX_VISIBLE_PAGES, totalPages)
    val firstVisible = (currentPage - 1)
        .coerceAtMost(totalPages - visibleCount + 1)
        .coerceAtLeast(1)
    val visiblePages = firstVisible until firstVisible + visibleCount

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "‹",
            fontSize = 24.sp,
            color = if (canGoBack) Color.Black else SecondaryText,
            modifier = Modifier.clickable(enabled = canGoBack) {
                onPageChange(currentPage - 1)
            }
        )

        Spacer(modifier = Modifier.width(20.dp))

        visiblePages.forEach { page ->
            Surface(
                modifier = Modifier
                    .size(width = 38.dp, height = 40.dp)
                    .clickable(enabled = enabled && page != currentPage) {
                        onPageChange(page)
                    },
                shape = RoundedCornerShape(10.dp),
                color = if (currentPage == page) Color.Black else Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = page.toString(),
                        color = if (currentPage == page) Color.White else Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "›",
            fontSize = 24.sp,
            color = if (canGoForward) Color.Black else SecondaryText,
            modifier = Modifier.clickable(enabled = canGoForward) {
                onPageChange(currentPage + 1)
            }
        )
    }
}

private const val MAX_VISIBLE_PAGES = 3

@Composable
private fun BottomNavigation() {
    Column {
        HorizontalDivider(color = Color(0xFFEDEFF2))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { }
            ) {
                Text(text = "⌂", fontSize = 26.sp, color = Color.Black)
                Text(
                    text = "Головна",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { }
            ) {
                Text(text = "▦", fontSize = 24.sp, color = SecondaryText)
                Text(
                    text = "Категорії",
                    fontSize = 11.sp,
                    color = SecondaryText
                )
            }
        }
    }
}