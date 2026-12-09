package com.example.newsapp.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newsapp.presentation.NewsUiModel
import com.example.newsapp.ui.theme.NewsBlue
import com.example.newsapp.ui.theme.SecondaryText

/** One row of the news list. Used by both the Home and Categories screens. */
@Composable
fun NewsItemCard(news: NewsUiModel) {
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
