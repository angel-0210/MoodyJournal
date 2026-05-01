package com.example.journalapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CloudLightColorScheme = lightColorScheme(
    primary = EtherealBlue,
    onPrimary = OnAccent,
    primaryContainer = SoftLavender.copy(alpha = 0.2f),
    onPrimaryContainer = OnBackground,
    secondary = SoftSlate,
    onSecondary = OnSurface,
    background = Color(0xFFF8FAFC),
    onBackground = DeepMidnight,
    surface = Color(0xFFFFFFFF),
    onSurface = DeepMidnight,
    outline = EtherealBlue.copy(alpha = 0.3f)
)

private val CloudColorScheme = darkColorScheme(
    primary = EtherealBlue,
    onPrimary = OnAccent,
    primaryContainer = SoftLavender.copy(alpha = 0.2f),
    onPrimaryContainer = OnBackground,
    secondary = SoftSlate,
    onSecondary = OnSurface,
    background = DeepMidnight,
    onBackground = OnBackground,
    surface = SoftSlate,
    onSurface = OnSurface,
    outline = EtherealBlue.copy(alpha = 0.5f)
)

@Composable
fun JournalAppTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
//    dynamicColor: Boolean = false, // Disable dynamic color to maintain consistent cloudmorphism
    content: @Composable () -> Unit
) {

    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val cloudColorScheme = if (darkTheme) CloudColorScheme else CloudLightColorScheme
    MaterialTheme(
        colorScheme = cloudColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
//        darkTheme = darkTheme,
//        dynamicColor = dynamicColor
    )
}
