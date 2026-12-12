package com.meucontrole.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenPrimary = Color(0xFF1B7A4D)
private val GreenDark = Color(0xFF145C3A)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F2E4),
    secondary = Color(0xFF2E7D32),
    tertiary = Color(0xFF00838F),
    background = Color(0xFFF6F8F7),
    surface = Color.White,
    error = Color(0xFFC62828)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF06281A),
    primaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF4ADE80),
    tertiary = Color(0xFF22D3EE),
    background = Color(0xFF101613),
    surface = Color(0xFF1A211D),
    error = Color(0xFFEF5350)
)

@Composable
fun MeuControleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}

val ExpenseRed = Color(0xFFE53935)
val IncomeGreen = Color(0xFF2E9E5B)
