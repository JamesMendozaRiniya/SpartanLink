package com.example.spartanlink.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC8102E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDADF),
    onPrimaryContainer = Color(0xFF41000B),

    secondary = Color(0xFF17233C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E5F0),
    onSecondaryContainer = Color(0xFF17233C),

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
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD78391),
    onPrimary = Color(0xFF35151D),
    primaryContainer = Color(0xFF482C35),
    onPrimaryContainer = Color(0xFFFFD9DE),

    secondary = Color(0xFFB7C0D2),
    onSecondary = Color(0xFF252B38),
    secondaryContainer = Color(0xFF343B4A),
    onSecondaryContainer = Color(0xFFE0E5F0),

    tertiary = Color(0xFF8BCBA0),
    onTertiary = Color(0xFF173A25),

    background = Color(0xFF171A22),
    onBackground = Color(0xFFE5E7ED),

    surface = Color(0xFF222733),
    onSurface = Color(0xFFE5E7ED),

    surfaceVariant = Color(0xFF303746),
    onSurfaceVariant = Color(0xFFA3ACBC),

    outline = Color(0xFF414958),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF4A2528),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Suppress("UNUSED_PARAMETER")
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
            val systemBarColor = colorScheme.surface.toArgb()

            @Suppress("DEPRECATION")
            run {
                window.statusBarColor = systemBarColor
                window.navigationBarColor = systemBarColor
            }

            val insetsController =
                WindowCompat.getInsetsController(window, view)

            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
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

    while (true) {
        when (currentContext) {
            is Activity -> return currentContext
            is ContextWrapper -> {
                currentContext = currentContext.baseContext
            }
            else -> return null
        }
    }
}
