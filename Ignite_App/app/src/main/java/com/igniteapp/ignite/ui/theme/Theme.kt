package com.igniteapp.ignite.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IgniteColorScheme = lightColorScheme(
    // Core brand roles
    primary = PrimaryBlue,               // Main brand color
    onPrimary = Color.White,             // Text/icons on primary

    secondary = SecondaryDarkBlue,       // Accent color
    onSecondary = Color.White,          // Text/icons on accent

    tertiary = TertiaryLightBlue,        // Supporting accent
    onTertiary = Color.Gray,            // Text/icons on tertiary

    primaryContainer = ContrastGreen,
    onPrimaryContainer = SecondaryDarkBlue,          // Text/icons on tertiary

    // Layout surfaces
    background = Color.White,            // App background
    onBackground = Color.Black,            // Text on background
)

@Composable
fun IgniteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IgniteColorScheme,
        typography = Typography,
        content = content
    )
}