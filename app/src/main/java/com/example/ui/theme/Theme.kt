package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.AppLanguage
import com.example.data.AppThemeMode

val LocalAppThemeMode = compositionLocalOf { AppThemeMode.LIGHT }
val LocalIsDarkTheme = compositionLocalOf { false }
val LocalOnThemeModeChange = compositionLocalOf<(AppThemeMode) -> Unit> { {} }

val UdbhashShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = LightIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = IconBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFF6FF),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = IconTeal,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightInkPrimary,
    surface = LightSurface,
    onSurface = LightInkPrimary,
    surfaceVariant = LightSoftSurface,
    onSurfaceVariant = LightSlateText,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightCanvas,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSoftSurface,
    surfaceContainerHighest = LightCardBorder,
    outline = LightCardBorder,
    outlineVariant = LightCardBorder,
    error = LightDangerRed,
    onError = Color.White,
    errorContainer = LightDangerBg,
    onErrorContainer = LightDangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E1B4B),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = DarkCyanAccent,
    onSecondary = Color(0xFF0B1220),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFCBD5E1),
    tertiary = DarkCyanAccent,
    onTertiary = Color(0xFF0B1220),
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSoftSurface,
    onSurfaceVariant = DarkSlateText,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSoftSurface,
    surfaceContainerHighest = DarkCardBorder,
    outline = DarkCardBorder,
    outlineVariant = DarkCardBorder,
    error = DarkDangerRed,
    onError = Color.White,
    errorContainer = DarkDangerBg,
    onErrorContainer = DarkDangerRed
)

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    darkTheme: Boolean = themeMode == AppThemeMode.DARK,
    dynamicColor: Boolean = false,
    appLanguage: AppLanguage = AppLanguage.BENGALI,
    onLanguageChange: (AppLanguage) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val resolvedDark = darkTheme || themeMode == AppThemeMode.DARK
    val resolvedMode = if (resolvedDark) AppThemeMode.DARK else AppThemeMode.LIGHT
    udbhashIsDarkMode = resolvedDark

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !resolvedDark
                controller.isAppearanceLightNavigationBars = !resolvedDark
            }
        }
    }

    ProvideAppLocalization(
        language = appLanguage,
        onLanguageChange = onLanguageChange
    ) {
        CompositionLocalProvider(
            LocalAppThemeMode provides resolvedMode,
            LocalIsDarkTheme provides resolvedDark,
            LocalOnThemeModeChange provides onThemeModeChange
        ) {
            MaterialTheme(
                colorScheme = if (resolvedDark) DarkColorScheme else LightColorScheme,
                typography = Typography,
                shapes = UdbhashShapes,
                content = content
            )
        }
    }
}
