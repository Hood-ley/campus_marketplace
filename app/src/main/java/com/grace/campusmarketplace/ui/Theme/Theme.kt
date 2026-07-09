package com.grace.campusmarketplace.ui.Theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PremiumAccent,
    secondary = PremiumAccent,
    tertiary = Grey,

    background = PremiumDarkBackground,
    surface = PremiumDarkSurface,

    onPrimary = White,
    onSecondary = White,
    onTertiary = White,

    onBackground = White,
    onSurface = White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4A148C),
    secondary = Color(0xFF4A148C),
    tertiary = Grey,

    background = Color(0xFFF5F5F5),
    surface = Color.White,

    onPrimary = White,
    onSecondary = White,
    onTertiary = Black,

    onBackground = Black,
    onSurface = Black
)

@Composable
fun CampusMarketplaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // keeps your custom colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}