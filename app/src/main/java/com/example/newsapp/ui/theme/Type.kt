package com.example.newsapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import com.example.newsapp.R

// Set of Material typography styles to start with

val PtSerif = FontFamily(
    Font(
        resId = R.font.ptserif_regular,
        weight = FontWeight.Normal
    ),
    Font(
        resId = R.font.ptserif_italic,
        weight = FontWeight.Normal,
        style = FontStyle.Italic
    ),
    Font(
        resId = R.font.ptserif_bold,
        weight = FontWeight.Bold
    ),
    Font(
        resId = R.font.ptserif_bolditalic,
        weight = FontWeight.Bold,
        style = FontStyle.Italic
    )
)

val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = PtSerif),
        displayMedium = displayMedium.copy(fontFamily = PtSerif),
        displaySmall = displaySmall.copy(fontFamily = PtSerif),

        headlineLarge = headlineLarge.copy(fontFamily = PtSerif),
        headlineMedium = headlineMedium.copy(fontFamily = PtSerif),
        headlineSmall = headlineSmall.copy(fontFamily = PtSerif),

        titleLarge = titleLarge.copy(fontFamily = PtSerif),
        titleMedium = titleMedium.copy(fontFamily = PtSerif),
        titleSmall = titleSmall.copy(fontFamily = PtSerif),

        bodyLarge = bodyLarge.copy(fontFamily = PtSerif),
        bodyMedium = bodyMedium.copy(fontFamily = PtSerif),
        bodySmall = bodySmall.copy(fontFamily = PtSerif),

        labelLarge = labelLarge.copy(fontFamily = PtSerif),
        labelMedium = labelMedium.copy(fontFamily = PtSerif),
        labelSmall = labelSmall.copy(fontFamily = PtSerif)
    )
}