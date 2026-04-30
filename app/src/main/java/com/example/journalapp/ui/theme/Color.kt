package com.example.journalapp.ui.theme

import androidx.compose.ui.graphics.Color

// Cloudmorphism Color Palette
val BackgroundDark = Color(0xFF1A1A1B)
val SurfaceDark = Color(0xFF333F44)
val AccentColor = Color(0xFF37AA9C)
val HighlightColor = Color(0xFF94F3E4)

// Functional Colors
val OnBackground = Color(0xFFFFFFFF)
val OnSurface = Color(0xFFE0E0E0)
val OnAccent = Color(0xFF1A1A1B)

// Transparency variants for glass/cloud effects
val SurfaceAlpha80 = SurfaceDark.copy(alpha = 0.8f)
val SurfaceAlpha60 = SurfaceDark.copy(alpha = 0.6f)
val AccentAlpha20 = AccentColor.copy(alpha = 0.2f)
val HighlightAlpha40 = HighlightColor.copy(alpha = 0.4f)

// Emotion Colors (Adjusted for the new theme)
val MoodHappy = Color(0xFF94F3E4) // Using highlight for positive
val MoodSad = Color(0xFF607D8B)
val MoodAngry = Color(0xFFE57373)
val MoodNeutral = Color(0xFF37AA9C) // Using accent for neutral
val MoodAnxious = Color(0xFF9575CD)

// Gradients
val CloudGradient = listOf(AccentColor, HighlightColor)
val BackgroundGradient = listOf(BackgroundDark, Color(0xFF2C2C2E))
val SurfaceGradient = listOf(SurfaceDark, Color(0xFF3E4A50))
