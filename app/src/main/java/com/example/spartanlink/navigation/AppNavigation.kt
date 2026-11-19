package com.example.spartanlink.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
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
import com.example.spartanlink.ui.screens.ChatScreen
import com.example.spartanlink.ui.screens.LostItemMessagesScreen
import com.example.spartanlink.ui.screens.ReturnedItemsScreen
import com.example.spartanlink.ui.screens.ClaimsHubScreen
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.viewmodel.AuthViewModel
import com.example.spartanlink.viewmodel.ClaimViewModel
import com.example.spartanlink.viewmodel.ItemViewModel
import com.example.spartanlink.viewmodel.ChatViewModel
import com.example.spartanlink.ui.components.LocalIsOnline
import com.example.spartanlink.util.ConnectivityObserver

@Composable
fun AppNavigation(
    initialResetCode: String? = null,
    darkModeEnabled: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val itemViewModel: ItemViewModel = viewModel()
    val claimViewModel: ClaimViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    val isOnline by remember {
        ConnectivityObserver(context).observe()
    }.collectAsState(initial = true)

    val startDestination = remember(initialResetCode) {
        when {
            !initialResetCode.isNullOrBlank() -> "resetPassword"
            auth.currentUser?.isEmailVerified == true -> "items"
            else -> "welcome"
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf("items", "createItem", "claimsHub")

    CompositionLocalProvider(LocalIsOnline provides isOnline) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    SpartanBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (currentRoute != route) {
                                navController.navigate(route) {
                                    popUpTo("items") {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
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
                            darkModeEnabled = darkModeEnabled,
                            onDarkModeChange = onDarkModeChange,
                            onLogoutClick = {
                                authViewModel.logoutUser { success ->
                                    if (success) {
                                        itemViewModel.clear()
                                        claimViewModel.clear()
                                        chatViewModel.clearMessages()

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

                // Main dashboard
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
                            onFiltersChange = {
                                itemViewModel.updateFilters(it)
                            },
                            onItemClick = { item ->
                                navController.navigate(
                                    "itemDetails/${item.itemId}"
                                )
                            },
                            onCreateClick = {
                                navController.navigate("createItem")
                            },
                            onRetry = {
                                itemViewModel.retry()
                            },
                            onSettingsClick = {
                                navController.navigate("settings") {
                                    launchSingleTop = true
                                }
                            },
                            onReturnedHistoryClick = {
                                navController.navigate("returnedItemsHistory")
                            },
                            snackbarMessage = itemViewModel.errorMessage
                                ?: itemViewModel.successMessage,
                            onSnackbarShown = {
                                itemViewModel.clearMessages()
                            }
                        )
                    }
                }

                // Claims, Messages, and Returned overview
                composable("claimsHub") {
                    RequireLogin(authViewModel, navController) {
                        LaunchedEffect(Unit) {
                            itemViewModel.startObserving()
                            claimViewModel.observeAllClaims()
                            chatViewModel.observeChats()
                        }

                        ClaimsHubScreen(
                            receivedClaims = claimViewModel.receivedClaims,
                            submittedClaims = claimViewModel.submittedClaims,
                            chats = chatViewModel.chats,
                            isLoading = claimViewModel.isLoadingAllClaims,
                            onManageClaims = { itemId ->
                                navController.navigate("itemClaims/$itemId")
                            },
                            onMessageClaimant = { claim ->
                                chatViewModel.openClaimChat(
                                    claim = claim,
                                    finderName = itemViewModel.findItem(claim.itemId)?.userName
                                        ?: itemViewModel.currentUserName
                                ) { chatId ->
                                    navController.navigate("chat/$chatId")
                                }
                            },
                            onChatClick = { chatId ->
                                navController.navigate("chat/$chatId")
                            }
                        )
                    }
                }

                // Returned Items History
                composable("returnedItemsHistory") {
                    RequireLogin(authViewModel, navController) {
                        LaunchedEffect(Unit) {
                            itemViewModel.startObserving()
                            chatViewModel.observeChats()
                        }

                        ReturnedItemsScreen(
                            items = itemViewModel.items,
                            completedChats = chatViewModel.chats,
                            isLoading = chatViewModel.isLoading,
                            onBack = {
                                navController.popBackStack()
                            },
                            onChatClick = { chatId ->
                                navController.navigate("chat/$chatId")
                            }
                        )
                    }
                }

                // Create item
                composable("createItem") {
                    RequireLogin(authViewModel, navController) {
                        CreateItemScreen(
                            userId = itemViewModel.currentUserId,
                            userName = itemViewModel.currentUserName,
                            onSubmit = { item ->
                                itemViewModel.createItem(item)
                            },
                            onViewItem = { itemId ->
                                navController.navigate(
                                    "itemDetails/$itemId"
                                ) {
                                    popUpTo("createItem") {
                                        inclusive = true
                                    }
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            },
                            snackbarMessage = itemViewModel.errorMessage,
                            onSnackbarShown = {
                                itemViewModel.clearMessages()
                            }
                        )
                    }
                }

                // Edit item
                composable(
                    route = "editItem/{itemId}",
                    arguments = listOf(
                        navArgument("itemId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val itemId = entry.arguments
                        ?.getString("itemId").orEmpty()

                    val item = itemViewModel.findItem(itemId)

                    RequireLogin(authViewModel, navController) {
                        LaunchedEffect(Unit) {
                            itemViewModel.startObserving()
                        }

                        if (item == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = SpartanRed
                                )
                            }
                        } else {
                            CreateItemScreen(
                                userId = itemViewModel.currentUserId,
                                userName = itemViewModel.currentUserName,
                                initialItem = item,
                                onSubmit = { edited ->
                                    itemViewModel.updateItem(edited)
                                },
                                onViewItem = {
                                    navController.popBackStack()
                                },
                                onBack = {
                                    navController.popBackStack()
                                },
                                snackbarMessage = itemViewModel.errorMessage,
                                onSnackbarShown = {
                                    itemViewModel.clearMessages()
                                }
                            )
                        }
                    }
                }

                // Item details
                composable(
                    route = "itemDetails/{itemId}",
                    arguments = listOf(
                        navArgument("itemId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val itemId = entry.arguments
                        ?.getString("itemId").orEmpty()

                    val item = itemViewModel.findItem(itemId)

                    val myClaim = claimViewModel.myClaim
                        ?.takeIf { it.itemId == itemId }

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
                            myClaim = myClaim,

                            onBack = {
                                navController.popBackStack()
                            },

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
                                if (item != null) {
                                    when (item.itemType) {
                                        "Lost" -> {
                                            if (
                                                item.userId ==
                                                itemViewModel.currentUserId
                                            ) {
                                                navController.navigate(
                                                    "lostItemMessages/${item.itemId}"
                                                )
                                            } else {
                                                chatViewModel.openLostChat(
                                                    item = item
                                                ) { chatId ->
                                                    navController.navigate(
                                                        "chat/$chatId"
                                                    )
                                                }
                                            }
                                        }

                                        "Found" -> {
                                            if (myClaim != null) {
                                                chatViewModel.openClaimChat(
                                                    claim = myClaim,
                                                    finderName = item.userName
                                                ) { chatId ->
                                                    navController.navigate(
                                                        "chat/$chatId"
                                                    )
                                                }
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "No claim conversation is available yet.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }

                                        else -> {
                                            Toast.makeText(
                                                context,
                                                "Messaging is not available for this item.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            },

                            onViewClaims = {
                                navController.navigate("itemClaims/$itemId")
                            },

                            onEdit = {
                                navController.navigate("editItem/$itemId")
                            },

                            onDelete = {
                                itemViewModel.deleteItem(itemId)
                                navController.popBackStack()
                            },

                            snackbarMessage = chatViewModel.errorMessage
                                ?: claimViewModel.errorMessage
                                ?: claimViewModel.successMessage,

                            onSnackbarShown = {
                                chatViewModel.clearError()
                                claimViewModel.clearMessages()
                                itemViewModel.clearMessages()
                            }
                        )
                    }
                }

                // Owner's Lost-item conversation list
                composable(
                    route = "lostItemMessages/{itemId}",
                    arguments = listOf(
                        navArgument("itemId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val itemId = entry.arguments
                        ?.getString("itemId").orEmpty()

                    val item = itemViewModel.findItem(itemId)

                    RequireLogin(authViewModel, navController) {
                        LaunchedEffect(itemId) {
                            itemViewModel.startObserving()
                            chatViewModel.observeChats()
                        }

                        if (item == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = SpartanRed
                                )
                            }
                        } else if (
                            item.userId != chatViewModel.currentUserId
                        ) {
                            LaunchedEffect(itemId) {
                                Toast.makeText(
                                    context,
                                    "You are not the owner of this item.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.popBackStack()
                            }
                        } else {
                            LostItemMessagesScreen(
                                itemName = item.itemName,
                                chats = chatViewModel.chats.filter {
                                    it.itemId == itemId &&
                                            it.chatType == "Lost"
                                },
                                currentUserId = chatViewModel.currentUserId,
                                isLoading = chatViewModel.isLoading,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onChatClick = { chatId ->
                                    navController.navigate("chat/$chatId")
                                }
                            )
                        }
                    }
                }

                // Item claims
                composable(
                    route = "itemClaims/{itemId}",
                    arguments = listOf(
                        navArgument("itemId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val itemId = entry.arguments
                        ?.getString("itemId").orEmpty()

                    val item = itemViewModel.findItem(itemId)

                    RequireLogin(authViewModel, navController) {
                        LaunchedEffect(itemId) {
                            itemViewModel.startObserving()
                            claimViewModel.observeItemClaims(itemId)
                        }

                        ItemClaimsScreen(
                            item = item,

                            claims = if (
                                claimViewModel.itemClaimsFor == itemId
                            ) {
                                claimViewModel.itemClaims
                            } else {
                                emptyList()
                            },

                            isLoading = claimViewModel.isLoadingClaims,

                            onBack = {
                                navController.popBackStack()
                            },

                            onApprove = { claim ->
                                claimViewModel.approveClaim(claim)
                            },

                            onReject = { claim ->
                                claimViewModel.rejectClaim(claim)
                            },

                            onMessageClaimant = { claim ->
                                chatViewModel.openClaimChat(
                                    claim = claim,
                                    finderName = item?.userName
                                        ?: itemViewModel.currentUserName
                                ) { chatId ->
                                    navController.navigate("chat/$chatId")
                                }
                            },

                            snackbarMessage = claimViewModel.errorMessage
                                ?: claimViewModel.successMessage,

                            onSnackbarShown = {
                                claimViewModel.clearMessages()
                            }
                        )
                    }
                }

                // Individual chat conversation
                composable(
                    route = "chat/{chatId}",
                    arguments = listOf(
                        navArgument("chatId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val chatId = entry.arguments
                        ?.getString("chatId").orEmpty()

                    LaunchedEffect(chatId) {
                        chatViewModel.loadChat(chatId)
                        chatViewModel.observeChats()
                    }

                    val activeChat = chatViewModel.activeChat
                        ?.takeIf { it.chatId == chatId }

                    RequireLogin(authViewModel, navController) {
                        if (activeChat != null) {
                            ChatScreen(
                                chat = activeChat,
                                messages = chatViewModel.messages,
                                currentUserId = chatViewModel.currentUserId,
                                isLoading = chatViewModel.isLoading,
                                isSending = chatViewModel.isSending,
                                isConfirmingHandover =
                                    chatViewModel.isConfirmingHandover,
                                handoverMessage =
                                    chatViewModel.handoverMessage,
                                onBack = {
                                    chatViewModel.clearMessages()
                                    navController.popBackStack()
                                },
                                onSendMessage = { message ->
                                    chatViewModel.sendMessage(message)
                                },
                                onStartHandover = {},
                                onConfirmHandover = {
                                    chatViewModel.confirmHandover { completed ->
                                        val message = if (completed) {
                                            "Handover completed! Item marked as returned."
                                        } else {
                                            "Your confirmation was recorded. Waiting for the other participant."
                                        }

                                        Toast.makeText(
                                            context,
                                            message,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (chatViewModel.isLoading) {
                                    CircularProgressIndicator(
                                        color = SpartanRed
                                    )
                                } else {
                                    Text(
                                        chatViewModel.errorMessage
                                            ?: "Conversation not found."
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpartanBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = Color(0xFF17233C),
        tonalElevation = 4.dp
    ) {
        NavigationBarItem(
            selected = currentRoute == "items",
            onClick = { onNavigate("items") },
            icon = { Text("⌂") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpartanRed,
                selectedTextColor = SpartanRed,
                indicatorColor = Color(0xFFFCE7EC),
                unselectedIconColor = Color(0xFF17233C),
                unselectedTextColor = Color(0xFF17233C)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "createItem",
            onClick = { onNavigate("createItem") },
            icon = { Text("＋") },
            label = { Text("Post") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpartanRed,
                selectedTextColor = SpartanRed,
                indicatorColor = Color(0xFFFCE7EC),
                unselectedIconColor = Color(0xFF17233C),
                unselectedTextColor = Color(0xFF17233C)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "claimsHub",
            onClick = { onNavigate("claimsHub") },
            icon = { Text("▤") },
            label = { Text("Claims") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpartanRed,
                selectedTextColor = SpartanRed,
                indicatorColor = Color(0xFFFCE7EC),
                unselectedIconColor = Color(0xFF17233C),
                unselectedTextColor = Color(0xFF17233C)
            )
        )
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
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }
}

