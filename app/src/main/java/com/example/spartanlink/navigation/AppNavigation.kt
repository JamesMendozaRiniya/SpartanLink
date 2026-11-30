
package com.example.spartanlink.navigation

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.components.LocalIsOnline
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.ui.screens.ChatScreen
import com.example.spartanlink.ui.screens.ClaimsHubScreen
import com.example.spartanlink.ui.screens.CreateItemScreen
import com.example.spartanlink.ui.screens.ForgotPasswordScreen
import com.example.spartanlink.ui.screens.ItemClaimsScreen
import com.example.spartanlink.ui.screens.ItemDetailsScreen
import com.example.spartanlink.ui.screens.ItemListScreen
import com.example.spartanlink.ui.screens.LoginScreen
import com.example.spartanlink.ui.screens.LostItemMessagesScreen
import com.example.spartanlink.ui.screens.RegisterScreen
import com.example.spartanlink.ui.screens.SettingsScreen
import com.example.spartanlink.ui.screens.WelcomeScreen
import com.example.spartanlink.ui.screens.NotificationScreen
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.util.ConnectivityObserver
import com.example.spartanlink.viewmodel.AuthViewModel
import com.example.spartanlink.viewmodel.ChatViewModel
import com.example.spartanlink.viewmodel.ClaimViewModel
import com.example.spartanlink.viewmodel.ItemViewModel
import com.example.spartanlink.viewmodel.NotificationViewModel
import com.google.firebase.auth.FirebaseAuth

private const val SCREEN_ANIMATION_DURATION = 300
private const val CLAIMS_HUB_ROUTE = "claimsHub?initialTab={initialTab}"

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
    val notificationViewModel: NotificationViewModel = viewModel()

    val notifications by notificationViewModel.notifications.collectAsState()
    val unreadNotificationCount by notificationViewModel.unreadCount.collectAsState()
    val notificationsLoading by notificationViewModel.isLoading.collectAsState()
    val notificationError by notificationViewModel.errorMessage.collectAsState()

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

    val showBottomBar = currentRoute in setOf(
        "items",
        "createItem",
        CLAIMS_HUB_ROUTE
    )

    CompositionLocalProvider(LocalIsOnline provides isOnline) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    SpartanBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            when (route) {
                                "items" -> {
                                    if (currentRoute != "items") {
                                        val returnedToHome =
                                            navController.popBackStack(
                                                route = "items",
                                                inclusive = false
                                            )

                                        if (!returnedToHome) {
                                            navController.navigate("items") {
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }

                                "createItem" -> {
                                    if (currentRoute != "createItem") {
                                        navController.navigate("createItem") {
                                            popUpTo("items") {
                                                inclusive = false
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }

                                "claimsHub" -> {
                                    navController.navigate(
                                        "claimsHub?initialTab=0"
                                    ) {
                                        popUpTo("items") {
                                            inclusive = false
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = false
                                    }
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
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),

                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth ->
                            fullWidth * 35 / 100
                        },
                        animationSpec = tween(
                            durationMillis = SCREEN_ANIMATION_DURATION,
                            easing = FastOutSlowInEasing
                        )
                    ) +
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 240,
                                    easing = FastOutSlowInEasing
                                )
                            ) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(
                                    durationMillis = SCREEN_ANIMATION_DURATION,
                                    easing = FastOutSlowInEasing
                                )
                            )
                },

                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth ->
                            -fullWidth * 35 / 100
                        },
                        animationSpec = tween(
                            durationMillis = SCREEN_ANIMATION_DURATION,
                            easing = FastOutSlowInEasing
                        )
                    ) +
                            fadeOut(
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                )
                            ) +
                            scaleOut(
                                targetScale = 0.98f,
                                animationSpec = tween(
                                    durationMillis = SCREEN_ANIMATION_DURATION,
                                    easing = FastOutSlowInEasing
                                )
                            )
                },

                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth ->
                            -fullWidth * 35 / 100
                        },
                        animationSpec = tween(
                            durationMillis = SCREEN_ANIMATION_DURATION,
                            easing = FastOutSlowInEasing
                        )
                    ) +
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 240,
                                    easing = FastOutSlowInEasing
                                )
                            ) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(
                                    durationMillis = SCREEN_ANIMATION_DURATION,
                                    easing = FastOutSlowInEasing
                                )
                            )
                },

                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth ->
                            fullWidth * 35 / 100
                        },
                        animationSpec = tween(
                            durationMillis = SCREEN_ANIMATION_DURATION,
                            easing = FastOutSlowInEasing
                        )
                    ) +
                            fadeOut(
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                )
                            ) +
                            scaleOut(
                                targetScale = 0.98f,
                                animationSpec = tween(
                                    durationMillis = SCREEN_ANIMATION_DURATION,
                                    easing = FastOutSlowInEasing
                                )
                            )
                }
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
                                        chatViewModel.clearChats()

                                        navController.navigate("welcome") {
                                            popUpTo(navController.graph.id) {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            },

                            onAccountDeleted = {
                                itemViewModel.clear()
                                claimViewModel.clear()
                                chatViewModel.clearMessages()
                                chatViewModel.clearChats()

                                navController.navigate("welcome") {
                                    popUpTo(navController.graph.id) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },

                            onBack = {
                                navController.popBackStack()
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
                            totalItems = itemViewModel.items.count {
                                it.status != Item.RETURNED
                            },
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
                            onReturnedHistoryClick = {
                                navController.navigate("claimsHub?initialTab=2") {
                                    launchSingleTop = true
                                }
                            },
                            onSettingsClick = {
                                navController.navigate("settings") {
                                    launchSingleTop = true
                                }
                            },
                            unreadNotificationCount = unreadNotificationCount,
                            onNotificationsClick = {
                                navController.navigate("notifications") {
                                    launchSingleTop = true
                                }
                            },
                            snackbarMessage = itemViewModel.errorMessage
                                ?: itemViewModel.successMessage,
                            onSnackbarShown = {
                                itemViewModel.clearMessages()
                            }
                        )
                    }
                }

                composable("notifications") {
                    RequireLogin(authViewModel, navController) {
                        NotificationScreen(
                            notifications = notifications,
                            unreadCount = unreadNotificationCount,
                            isLoading = notificationsLoading,
                            errorMessage = notificationError,
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onNotificationClick = { notification ->
                                notificationViewModel.markAsRead(
                                    notification.notificationId
                                )

                                if (
                                    notification.type == "message" &&
                                    notification.relatedId.isNotBlank()
                                ) {
                                    navController.navigate(
                                        "chat/${notification.relatedId}"
                                    )
                                }
                            },
                            onMarkAllAsRead = {
                                notificationViewModel.markAllAsRead()
                            }
                        )
                    }
                }

                composable(
                    route = CLAIMS_HUB_ROUTE,
                    arguments = listOf(
                        navArgument("initialTab") {
                            type = NavType.IntType
                            defaultValue = 0
                        }
                    )
                ) { entry ->
                    val initialTab =
                        entry.arguments?.getInt("initialTab") ?: 0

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
                            currentUserId = chatViewModel.currentUserId.orEmpty(),
                            isLoading = claimViewModel.isLoadingAllClaims ||
                                    chatViewModel.isLoading,
                            initialSelectedTab = initialTab,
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
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable("createItem") {
                    RequireLogin(authViewModel, navController) {
                        CreateItemScreen(
                            userId = itemViewModel.currentUserId,
                            userName = itemViewModel.currentUserName,
                            onSubmit = { item ->
                                performAppHaptic(context)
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
                                    if (item.ownerDeleted) {
                                        Toast.makeText(
                                            context,
                                            "This item is no longer accepting claims because its owner deleted their account.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        claimViewModel.submitClaim(
                                            item = item,
                                            claimantName = itemViewModel.currentUserName,
                                            description = description,
                                            contactNumber = contact
                                        )
                                    }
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
                                performAppHaptic(context)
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
                                performAppHaptic(context)
                                claimViewModel.approveClaim(claim)
                            },

                            onReject = { claim ->
                                performAppHaptic(context)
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
                                isReleasingItem =
                                    chatViewModel.isReleasingItem,
                                releaseMessage =
                                    chatViewModel.releaseMessage,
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
                                },
                                onReleaseItem = {
                                    chatViewModel.releaseClaimedItem()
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
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    val navItems = listOf(
        Triple("items", Icons.Default.Home, "Home"),
        Triple("createItem", Icons.Default.Add, "Post"),
        Triple("claimsHub", Icons.Default.Assignment, "Claims")
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        shadowElevation = 3.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(66.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (route, icon, label) ->

                val selected = currentRoute == route ||
                        (route == "claimsHub" &&
                                currentRoute == CLAIMS_HUB_ROUTE)

                val iconColor by animateColorAsState(
                    targetValue = if (selected) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                    animationSpec = tween(200),
                    label = "navigationIconColor"
                )

                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = tween(200),
                    label = "navigationIconScale"
                )

                val labelColor by animateColorAsState(
                    targetValue = if (selected) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                    animationSpec = tween(200),
                    label = "navigationLabelColor"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            if (
                                currentRoute != route ||
                                (route == "claimsHub" &&
                                        currentRoute == CLAIMS_HUB_ROUTE)
                            ) {
                                performAppHaptic(context)
                                onNavigate(route)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier
                            .size(24.dp)
                            .scale(iconScale),
                        tint = iconColor
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        color = labelColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(120))
                    ) {
                        Surface(
                            modifier = Modifier.size(
                                width = 22.dp,
                                height = 3.dp
                            ),
                            shape = CircleShape,
                            color = colors.primary
                        ) {}
                    }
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
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }
}
