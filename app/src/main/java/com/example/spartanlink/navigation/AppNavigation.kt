package com.example.spartanlink.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.example.spartanlink.ui.screens.WelcomeScreen
import com.example.spartanlink.ui.screens.LoginScreen
import com.example.spartanlink.ui.screens.RegisterScreen
import com.example.spartanlink.ui.screens.SettingsScreen
import com.example.spartanlink.ui.screens.ForgotPasswordScreen
import com.example.spartanlink.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    initialResetCode: String? = null
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val auth = FirebaseAuth.getInstance()

    val startDestination = remember(initialResetCode) {
        when {
            !initialResetCode.isNullOrBlank() -> "resetPassword"
            auth.currentUser?.isEmailVerified == true -> "settings"
            else -> "welcome"
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable("welcome") {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate("login")
                }
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginClick = {
                    navController.navigate("settings") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onSignUpClick = {
                    navController.navigate("register")
                },
                onForgotPasswordClick = {
                    navController.navigate("forgotPassword")
                }
            )
        }


        composable("forgotPassword") {
            ForgotPasswordScreen(
                initialResetCode = null,
                onBackToLogin = {
                    navController.navigate("login") {
                        launchSingleTop = true
                    }
                }
            )
        }


        composable("resetPassword") {
            ForgotPasswordScreen(
                initialResetCode = initialResetCode,
                onBackToLogin = {
                    navController.navigate("login") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.navigate("login") {
                        popUpTo("register") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("settings") {
            if (authViewModel.isUserLoggedIn()) {
                SettingsScreen(
                    authViewModel = authViewModel,
                    onLogoutClick = {
                        authViewModel.logoutUser { success ->
                            if (success) {
                                navController.navigate("welcome") {
                                    popUpTo("welcome") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("welcome") {
                        popUpTo("settings") {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }
}
