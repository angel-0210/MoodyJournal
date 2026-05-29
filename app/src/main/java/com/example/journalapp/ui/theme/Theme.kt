package com.example.journalapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CloudLightColorScheme = lightColorScheme(
    primary = CalmBlue,
    onPrimary = Color.White,
    primaryContainer = SoftLavender.copy(alpha = 0.2f),
    onPrimaryContainer = DeepOcean,
    secondary = RoseBloom,
    onSecondary = Color.White,
    background = BackgroundLight,
    onBackground = DeepOcean,
    surface = Color.White,
    onSurface = DeepOcean,
    outline = CalmBlue.copy(alpha = 0.3f)
)

private val CloudColorScheme = darkColorScheme(
    primary = CalmBlue,
    onPrimary = Color.White,
    primaryContainer = SoftLavender.copy(alpha = 0.2f),
    onPrimaryContainer = Color.White,
    secondary = RoseBloom,
    onSecondary = Color.White,
    background = BackgroundDark,
    onBackground = Color.White,
    surface = CardBackgroundDark,
    onSurface = Color.White,
    outline = CalmBlue.copy(alpha = 0.5f)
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
