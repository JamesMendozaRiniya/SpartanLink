
package com.example.spartanlink

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.spartanlink.data.ThemePreferences
import com.example.spartanlink.navigation.AppNavigation
import com.example.spartanlink.ui.theme.SpartanLinkTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.navigationBarColor = AndroidColor.rgb(252, 235, 237)

        window.statusBarColor = AndroidColor.rgb(247, 247, 247)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).apply {
            isAppearanceLightNavigationBars = true
            isAppearanceLightStatusBars = true
        }

        val resetCode = getPasswordResetCode(intent)

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()

            val darkMode by ThemePreferences
                .getDarkMode(context)
                .collectAsState(initial = false)

            SpartanLinkTheme(darkTheme = darkMode) {
                AppNavigation(
                    initialResetCode = resetCode,
                    darkModeEnabled = darkMode,
                    onDarkModeChange = { enabled ->
                        scope.launch {
                            ThemePreferences.setDarkMode(
                                context,
                                enabled
                            )
                        }
                    }
                )
            }
        }
    }

    private fun getPasswordResetCode(intent: Intent?): String? {
        val data = intent?.data ?: return null

        val actionLink = data.getQueryParameter("link")
            ?.let { Uri.parse(it) }
            ?: data

        val mode = actionLink.getQueryParameter("mode")
        val code = actionLink.getQueryParameter("oobCode")

        return if (mode == "resetPassword") code else null
    }
}
