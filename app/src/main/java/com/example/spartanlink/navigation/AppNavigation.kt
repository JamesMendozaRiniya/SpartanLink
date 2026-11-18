package com.example.spartanlink.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.example.spartanlink.ui.screens.WelcomeScreen
import com.example.spartanlink.ui.screens.LoginScreen
import com.example.spartanlink.ui.screens.RegisterScreen
import com.example.spartanlink.ui.screens.SettingsScreen
import com.example.spartanlink.ui.screens.ForgotPasswordScreen
import com.example.spartanlink.ui.screens.CreateItemScreen
import com.example.spartanlink.ui.screens.ItemClaimsScreen
import com.example.spartanlink.ui.screens.ItemDetailsScreen
import com.example.spartanlink.ui.screens.ItemListScreen
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.viewmodel.AuthViewModel
import com.example.spartanlink.viewmodel.ClaimViewModel
import com.example.spartanlink.viewmodel.ItemViewModel
import com.example.spartanlink.ui.components.LocalIsOnline
import com.example.spartanlink.util.ConnectivityObserver

@Composable
fun AppNavigation(
    initialResetCode: String? = null
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val itemViewModel: ItemViewModel = viewModel()
    val claimViewModel: ClaimViewModel = viewModel()
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val isOnline by remember { ConnectivityObserver(context).observe() }
        .collectAsState(initial = true)

    val startDestination = remember(initialResetCode) {
        when {
            !initialResetCode.isNullOrBlank() -> "resetPassword"
            auth.currentUser?.isEmailVerified == true -> "items"
            else -> "welcome"
        }
    }

    CompositionLocalProvider(LocalIsOnline provides isOnline) {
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
                        navController.navigate("items") {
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
                                    itemViewModel.clear()
                                    claimViewModel.clear()

                                    navController.navigate("welcome") {
                                        popUpTo(navController.graph.id) {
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

            composable("items") {
                RequireLogin(authViewModel, navController) {
                    LaunchedEffect(Unit) {
                        itemViewModel.refreshCurrentUser()
                        itemViewModel.startObserving()
                    }

                    ItemListScreen(
                        userName = itemViewModel.currentUserName,
                        items = itemViewModel.filteredItems,
                        totalItems = itemViewModel.items.size,
                        isLoading = itemViewModel.isLoading,
                        loadError = itemViewModel.loadError,
                        filters = itemViewModel.filters,
                        onFiltersChange = { itemViewModel.updateFilters(it) },
                        onItemClick = { item ->
                            navController.navigate("itemDetails/${item.itemId}")
                        },
                        onCreateClick = { navController.navigate("createItem") },
                        onRetry = { itemViewModel.retry() },
                        // Temporary entry point to Settings until Member 1's main navigation exists.
                        onSettingsClick = {
                            navController.navigate("settings") { launchSingleTop = true }
                        },
                        snackbarMessage = itemViewModel.errorMessage ?: itemViewModel.successMessage,
                        onSnackbarShown = { itemViewModel.clearMessages() }
                    )
                }
            }

            composable("createItem") {
                RequireLogin(authViewModel, navController) {
                    CreateItemScreen(
                        userId = itemViewModel.currentUserId,
                        userName = itemViewModel.currentUserName,
                        onSubmit = { item -> itemViewModel.createItem(item) },
                        onViewItem = { itemId ->
                            navController.navigate("itemDetails/$itemId") {
                                popUpTo("createItem") { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() },
                        snackbarMessage = itemViewModel.errorMessage,
                        onSnackbarShown = { itemViewModel.clearMessages() }
                    )
                }
            }

            composable(
                route = "editItem/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { entry ->
                val itemId = entry.arguments?.getString("itemId").orEmpty()
                val item = itemViewModel.findItem(itemId)

                RequireLogin(authViewModel, navController) {
                    LaunchedEffect(Unit) { itemViewModel.startObserving() }

                    if (item == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SpartanRed)
                        }
                    } else {
                        CreateItemScreen(
                            userId = itemViewModel.currentUserId,
                            userName = itemViewModel.currentUserName,
                            initialItem = item,
                            onSubmit = { edited -> itemViewModel.updateItem(edited) },
                            onViewItem = { navController.popBackStack() },
                            onBack = { navController.popBackStack() },
                            snackbarMessage = itemViewModel.errorMessage,
                            onSnackbarShown = { itemViewModel.clearMessages() }
                        )
                    }
                }
            }

            composable(
                route = "itemDetails/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { entry ->
                val itemId = entry.arguments?.getString("itemId").orEmpty()
                val item = itemViewModel.findItem(itemId)

                RequireLogin(authViewModel, navController) {
                    LaunchedEffect(itemId) {
                        itemViewModel.refreshCurrentUser()
                        itemViewModel.startObserving()
                        claimViewModel.observeMyClaim(itemId)
                    }

                    ItemDetailsScreen(
                        item = item,
                        isLoading = itemViewModel.isLoading,
                        currentUserId = itemViewModel.currentUserId,
                        myClaim = claimViewModel.myClaim?.takeIf { it.itemId == itemId },
                        onBack = { navController.popBackStack() },
                        onSubmitClaim = { description, contact ->
                            if (item != null) {
                                claimViewModel.submitClaim(
                                    item = item,
                                    claimantName = itemViewModel.currentUserName,
                                    description = description,
                                    contactNumber = contact
                                )
                            }
                        },

                        onOpenMessages = {
                            Toast.makeText(context, "Messaging is coming soon.", Toast.LENGTH_SHORT).show()
                        },
                        onViewClaims = { navController.navigate("itemClaims/$itemId") },
                        onEdit = { navController.navigate("editItem/$itemId") },
                        onDelete = {
                            itemViewModel.deleteItem(itemId)
                            navController.popBackStack()
                        },
                        snackbarMessage = claimViewModel.errorMessage
                            ?: claimViewModel.successMessage
                            ?: itemViewModel.errorMessage,
                        onSnackbarShown = {
                            claimViewModel.clearMessages()
                            itemViewModel.clearMessages()
                        }
                    )
                }
            }

            composable(
                route = "itemClaims/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { entry ->
                val itemId = entry.arguments?.getString("itemId").orEmpty()

                RequireLogin(authViewModel, navController) {
                    LaunchedEffect(itemId) {
                        itemViewModel.startObserving()
                        claimViewModel.observeItemClaims(itemId)
                    }

                    ItemClaimsScreen(
                        item = itemViewModel.findItem(itemId),
                        claims = if (claimViewModel.itemClaimsFor == itemId) {
                            claimViewModel.itemClaims
                        } else {
                            emptyList()
                        },
                        isLoading = claimViewModel.isLoadingClaims,
                        onBack = { navController.popBackStack() },
                        onApprove = { claim -> claimViewModel.approveClaim(claim) },
                        onReject = { claim -> claimViewModel.rejectClaim(claim) },
                        // TODO(Member 3): open the chat with this claimant.
                        onMessageClaimant = {
                            Toast.makeText(context, "Messaging is coming soon.", Toast.LENGTH_SHORT).show()
                        },
                        snackbarMessage = claimViewModel.errorMessage ?: claimViewModel.successMessage,
                        onSnackbarShown = { claimViewModel.clearMessages() }
                    )
                }
            }
        }
    }
}

@Composable
private fun RequireLogin(
    authViewModel: AuthViewModel,
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    if (authViewModel.isUserLoggedIn()) {
        content()
    } else {
        LaunchedEffect(Unit) {
            navController.navigate("welcome") {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }
}
