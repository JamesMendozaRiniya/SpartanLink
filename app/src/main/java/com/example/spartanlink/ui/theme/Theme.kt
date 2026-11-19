package com.example.spartanlink.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// SpartanLink Light Theme
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC8102E),
    onPrimary = Color.White,
    secondary = Color(0xFF17233C),
    onSecondary = Color.White,
    tertiary = Color(0xFF25834A),
    onTertiary = Color.White,
    background = Color(0xFFF7F7F7),
    onBackground = Color(0xFF17233C),
    surface = Color.White,
    onSurface = Color(0xFF17233C),
    surfaceVariant = Color(0xFFE9EAF0),
    onSurfaceVariant = Color(0xFF555B68),
    outline = Color(0xFFD9DCE4),
    error = Color(0xFFB3261E),
    onError = Color.White
)

// SpartanLink Dark Theme
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF7188),
    onPrimary = Color(0xFF42000D),
    secondary = Color(0xFFC5CBE0),
    onSecondary = Color(0xFF17233C),
    tertiary = Color(0xFF79D69B),
    onTertiary = Color(0xFF00391B),
    background = Color(0xFF12141B),
    onBackground = Color(0xFFF2F3F7),
    surface = Color(0xFF1D202B),
    onSurface = Color(0xFFF2F3F7),
    surfaceVariant = Color(0xFF303442),
    onSurfaceVariant = Color(0xFFD0D3DF),
    outline = Color(0xFF555B68),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun SpartanLinkTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val view = LocalView.current

    SideEffect {
        val activity = view.context.findActivity()
        val window = activity?.window

        if (window != null) {
            window.statusBarColor = (
                    if (darkTheme) Color(0xFF12141B) else Color.White
                    ).toArgb()

            window.navigationBarColor = (
                    if (darkTheme) Color(0xFF12141B) else Color.White
                    ).toArgb()

            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private fun Context.findActivity(): Activity? {
    var currentContext = this

    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) {
            return currentContext
        }
        currentContext = currentContext.baseContext
    }

    return currentContext as? Activity
}
