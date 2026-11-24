package com.example.finalproject.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Light theme only: the Figma design has no dark version (dark mode is a future improvement).
// Dynamic color is not used, so the app always shows our palette instead of the wallpaper colors.
private val LightColorScheme = lightColorScheme(
    primary = NearBlack,                // Button background (black pill)
    onPrimary = White,                  // Button text
    primaryContainer = NearBlack,       // FAB background ("New plan")
    onPrimaryContainer = White,         // FAB icon
    background = White,                 // Screen background
    onBackground = NearBlack,           // Main text
    surface = White,                    // Top bars, sheets, dialogs
    onSurface = NearBlack,              // Text on those surfaces
    surfaceContainerHighest = BlueGray, // Default Card background
    onSurfaceVariant = Gray,            // Secondary text, icons, field labels
)

@Composable
fun FinalProjectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
