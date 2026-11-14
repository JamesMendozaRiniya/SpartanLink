package com.example.spartanlink

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.spartanlink.navigation.AppNavigation
import com.example.spartanlink.ui.theme.SpartanLinkTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val resetCode = getPasswordResetCode(intent)

        setContent {
            SpartanLinkTheme {
                AppNavigation(
                    initialResetCode = resetCode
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

        return if (mode == "resetPassword") {
            code
        } else {
            null
        }
    }
}

