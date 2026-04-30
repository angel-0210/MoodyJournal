package com.example.journalapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CloudColorScheme = darkColorScheme(
    primary = AccentColor,
    onPrimary = OnAccent,
    primaryContainer = HighlightColor,
    onPrimaryContainer = OnAccent,
    secondary = SurfaceDark,
    onSecondary = OnSurface,
    background = BackgroundDark,
    onBackground = OnBackground,
    surface = SurfaceDark,
    onSurface = OnSurface,
    outline = HighlightColor.copy(alpha = 0.5f)
)

@Composable
fun JournalAppTheme(
    darkTheme: Boolean = true, // Force dark theme for Cloudmorphism look
    dynamicColor: Boolean = false, // Disable dynamic color to maintain consistent cloudmorphism
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CloudColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
