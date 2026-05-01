package com.example.journalapp.ui.theme

import androidx.compose.ui.graphics.Color

// Premium Calm Palette
val DeepMidnight = Color(0xFF0F172A) // Deep blue-black
val SoftSlate = Color(0xFF1E293B)    // Slate for surfaces
val GlassWhite = Color(0x1AFFFFFF)   // Very transparent white
val GlassBorder = Color(0x33FFFFFF)  // Subtle border for glass effects

// Accent Colors
val EtherealBlue = Color(0xFF38BDF8) // Bright, calming blue
val SoftLavender = Color(0xFFC084FC) // Gentle purple
val MintGlow = Color(0xFF4ADE80)    // Fresh green

// Functional Colors
val OnBackground = Color(0xFFF8FAFC)
val OnSurface = Color(0xFFE2E8F0)
val OnAccent = Color(0xFF0F172A)

// Transparency variants for glass/cloud effects
val SurfaceAlpha80 = SoftSlate.copy(alpha = 0.8f)
val SurfaceAlpha60 = SoftSlate.copy(alpha = 0.6f)
val AccentAlpha20 = EtherealBlue.copy(alpha = 0.2f)
val HighlightAlpha40 = SoftLavender.copy(alpha = 0.4f)

// Emotion Colors (Redefined for calm aesthetics)
val MoodHappy = Color(0xFFFACC15) // Warm Yellow
val MoodSad = Color(0xFF60A5FA)   // Calming Blue
val MoodAngry = Color(0xFFF87171) // Soft Red
val MoodNeutral = Color(0xFF94A3B8) // Neutral Slate
val MoodAnxious = Color(0xFFA78BFA) // Gentle Lavender

// Gradients
val CloudGradient = listOf(EtherealBlue, SoftLavender)
val BackgroundGradient = listOf(DeepMidnight, Color(0xFF1E1E2E))
val SurfaceGradient = listOf(SoftSlate, Color(0xFF334155))
val AccentGlowGradient = listOf(EtherealBlue.copy(alpha = 0.3f), Color.Transparent)
