package com.example.finalproject.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// All our text styles share the same font and letter spacing; only size, line height and weight change.
private fun textStyle(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

// Sizes measured from the Figma Home v1 frame. Styles not listed keep the Material 3 defaults.
// Text color is not set here: it comes from the color scheme (e.g. onSurfaceVariant for gray subtitles).
val Typography = Typography(
    headlineSmall = textStyle(24, 32, FontWeight.SemiBold), // Greeting "Hi, Pao"
    titleLarge = textStyle(18, 24, FontWeight.SemiBold),    // Section headers "Today", "My study plans"
    titleMedium = textStyle(16, 22, FontWeight.SemiBold),   // Card titles "Cell Structure", "Biology"
    bodyLarge = textStyle(16, 24, FontWeight.Normal),       // Form inputs, notes
    bodyMedium = textStyle(14, 20, FontWeight.Normal),      // Subtitles "Ready to study today?"
    bodySmall = textStyle(13, 18, FontWeight.Normal),       // Card details "Biology · Day 3 of 8"
    labelLarge = textStyle(15, 20, FontWeight.SemiBold),    // Button text "New plan"
    labelMedium = textStyle(12, 16, FontWeight.Medium)      // Small meta "2 topics", "65%"
)
