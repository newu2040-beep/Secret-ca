package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Pastel Themes
val LavenderLight = lightColorScheme(
    primary = Color(0xFF9D85D1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5DFF2),
    onPrimaryContainer = Color(0xFF4E3D77),
    secondary = Color(0xFF6D5A9C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE3F2),
    onSecondaryContainer = Color(0xFF2D2833),
    background = Color(0xFFF3F0F7),
    onBackground = Color(0xFF2D2833),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF4E3D77),
    error = Color(0xFFFF7070)
)

val LavenderDark = darkColorScheme(
    primary = Color(0xFFD4B3F7),
    onPrimary = Color(0xFF2C247A),
    primaryContainer = Color(0xFF433D91),
    onPrimaryContainer = Color(0xFFE5DFF2),
    secondary = Color(0xFFABC7FF),
    onSecondary = Color(0xFF062960),
    secondaryContainer = Color(0xFF244279),
    onSecondaryContainer = Color(0xFFEAE3F2),
    background = Color(0xFF1B1B1F),
    onBackground = Color(0xFFE4E2E6),
    surface = Color(0xFF1B1B1F),
    onSurface = Color(0xFFE4E2E6),
)

@Composable
fun SecretCalcVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce pastel Immersive UI
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> LavenderDark
        else -> LavenderLight
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
