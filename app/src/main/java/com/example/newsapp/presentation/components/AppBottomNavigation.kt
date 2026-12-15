package com.example.newsapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newsapp.ui.theme.SecondaryText

/** The two top-level screens of the app (the tabs of the bottom bar). */
enum class AppTab {
    HOME,
    CATEGORIES
}

/**
 * The bottom bar shared by both screens.
 * It only draws the tabs; switching screens is done by the caller in [onTabSelected].
 */
@Composable
fun AppBottomNavigation(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    Column {
        HorizontalDivider(color = Color(0xFFEDEFF2))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavigationItem(
                icon = "⌂",
                iconSize = 26.sp,
                label = "Головна",
                selected = selectedTab == AppTab.HOME,
                onClick = { onTabSelected(AppTab.HOME) }
            )

            BottomNavigationItem(
                icon = "▦",
                iconSize = 24.sp,
                label = "Категорії",
                selected = selectedTab == AppTab.CATEGORIES,
                onClick = { onTabSelected(AppTab.CATEGORIES) }
            )
        }
    }
}

@Composable
private fun BottomNavigationItem(
    icon: String,
    iconSize: TextUnit,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    // The selected tab is black, the other one is grey.
    val color = if (selected) Color.Black else SecondaryText

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(text = icon, fontSize = iconSize, color = color)
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Medium else null,
            color = color
        )
    }
}
