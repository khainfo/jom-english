package com.jomenglish.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object JomColors {
    val Green = Color(0xFF2E9E5B)      // padi green
    val Yellow = Color(0xFFFFC83D)     // like the Jalur Gemilang star
    val Orange = Color(0xFFF08A24)     // "try this sound again", softer than red
    val Blue = Color(0xFF1F5FBF)
    val DeepBlue = Color(0xFF123B7A)   // small text on Yellow
    val Red = Color(0xFFE5484D)
    val Cream = Color(0xFFFFF8E7)
    val Ink = Color(0xFF1E2A32)
    val Soft = Color(0xFFE8F5EC)
}

private val colors = lightColorScheme(
    primary = JomColors.Green,
    onPrimary = Color.White,
    secondary = JomColors.Yellow,
    onSecondary = JomColors.Ink,
    tertiary = JomColors.Blue,
    background = JomColors.Cream,
    onBackground = JomColors.Ink,
    surface = Color.White,
    onSurface = JomColors.Ink,
    surfaceVariant = JomColors.Soft,
    error = JomColors.Red,
)

private val type = Typography(
    displayLarge = TextStyle(fontSize = 64.sp, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 19.sp),
    bodyMedium = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun JomTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
