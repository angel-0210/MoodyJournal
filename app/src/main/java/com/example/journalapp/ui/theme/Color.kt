package com.example.journalapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Premium Wellness Palette 2026
val DeepOcean = Color(0xFF0F172A)
val CalmBlue = Color(0xFF38BDF8)
val SoftLavender = Color(0xFFC084FC)
val MintWellness = Color(0xFF4ADE80)
val SunsetOrange = Color(0xFFFB923C)
val RoseBloom = Color(0xFFF472B6)

val BackgroundDark = Color(0xFF020617)
val CardBackgroundDark = Color(0xFF1E293B).copy(alpha = 0.7f)
val SurfaceVariantDark = Color(0xFF334155).copy(alpha = 0.5f)

val BackgroundLight = Color(0xFFF8FAFC)
val CardBackgroundLight = Color(0xFFFFFFFF).copy(alpha = 0.8f)

// Gradients
val WellnessGradient = Brush.verticalGradient(
    colors = listOf(CalmBlue, SoftLavender)
)

val EnergyGradient = Brush.horizontalGradient(
    colors = listOf(SunsetOrange, RoseBloom)
)

val CalmGradient = Brush.linearGradient(
    colors = listOf(DeepOcean, CalmBlue)
)

// Emotional Colors
val MoodHappy = Color(0xFFFDE047)
val MoodCalm = Color(0xFF7DD3FC)
val MoodAnxious = Color(0xFFFDA4AF)
val MoodSad = Color(0xFF94A3B8)
val MoodNeutral = Color(0xFFCBD5E1)
val MoodAngry = Color(0xFFEF4444)
val MoodEnergetic = Color(0xFFFDBA74)

// UI Accents
val GlassBorder = Color.White.copy(alpha = 0.3f)
val CloudGradient = listOf(CalmBlue, SoftLavender)
