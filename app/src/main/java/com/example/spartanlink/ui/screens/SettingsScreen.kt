
package com.example.spartanlink.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.spartanlink.ui.components.ScreenHeader
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private const val WEB_CLIENT_ID =
    "384425172555-f5qf95et0n5ucuqumomifbq6gpct1s7s.apps.googleusercontent.com"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onLogoutClick: () -> Unit,
    onAccountDeleted: () -> Unit = {},
    darkModeEnabled: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    val credentialManager = remember {
        CredentialManager.create(context)
    }

    val userProfile = authViewModel.userProfile
    val isLoading = authViewModel.isLoading
    val errorMessage = authViewModel.errorMessage
    val successMessage = authViewModel.successMessage

    val currentUser = FirebaseAuth.getInstance().currentUser

    val hasPasswordProvider = remember {
        currentUser?.providerData?.any {
            it.providerId == "password"
        } == true
    }

    var isGoogleLinked by remember {
        mutableStateOf(
            currentUser?.providerData?.any {
                it.providerId == "google.com"
            } == true
        )
    }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    var deletePasswordVisible by remember { mutableStateOf(false) }

    var googleLoading by remember { mutableStateOf(false) }
    var googleLinkMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authViewModel.loadUserProfile()
    }

    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            username = userProfile.username
            email = userProfile.email
        }
    }

    fun linkGoogleAccount() {
        if (googleLoading || isLoading || isGoogleLinked) return

        val accountEmail = userProfile?.email.orEmpty()

        if (accountEmail.isBlank()) {
            googleLinkMessage =
                "Unable to load your account email. Please try again."
            return
        }

        performAppHaptic(context)

        scope.launch {
            googleLoading = true
            googleLinkMessage = null

            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type ==
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)

                    if (!googleCredential.id.equals(
                            accountEmail,
                            ignoreCase = true
                        )
                    ) {
                        googleLinkMessage =
                            "Please select the Google account matching $accountEmail."
                        googleLoading = false
                        return@launch
                    }

                    authViewModel.linkGoogleAccount(
                        idToken = googleCredential.idToken
                    ) { success ->
                        googleLoading = false

                        if (success) {
                            isGoogleLinked = true
                            googleLinkMessage = null
                        }
                    }
                } else {
                    googleLoading = false
                    googleLinkMessage =
                        "Unsupported Google account credential."
                }
            } catch (e: GetCredentialCancellationException) {
                googleLoading = false
            } catch (e: GetCredentialException) {
                googleLoading = false
                googleLinkMessage =
                    e.localizedMessage ?: "Unable to connect to Google."
            } catch (e: Exception) {
                googleLoading = false
                googleLinkMessage =
                    e.localizedMessage ?: "Google account linking failed."
            }
        }
    }

    fun deleteGoogleAccount() {
        if (googleLoading || isLoading) return

        val accountEmail = currentUser?.email.orEmpty()

        if (accountEmail.isBlank()) {
            googleLinkMessage =
                "Unable to identify your Google account. Please try again."
            return
        }

        scope.launch {
            googleLoading = true
            googleLinkMessage = null

            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type ==
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)

                    if (!googleCredential.id.equals(
                            accountEmail,
                            ignoreCase = true
                        )
                    ) {
                        googleLoading = false
                        googleLinkMessage =
                            "Please select the Google account matching $accountEmail."
                        return@launch
                    }

                    authViewModel.deleteAccountWithGoogle(
                        idToken = googleCredential.idToken
                    ) { success ->
                        googleLoading = false

                        if (success) {
                            showDeleteDialog = false
                            deletePassword = ""
                            onAccountDeleted()
                        }
                    }
                } else {
                    googleLoading = false
                    googleLinkMessage =
                        "Unsupported Google account credential."
                }
            } catch (e: GetCredentialCancellationException) {
                googleLoading = false
            } catch (e: GetCredentialException) {
                googleLoading = false
                googleLinkMessage =
                    e.localizedMessage
                        ?: "Unable to authenticate with Google."
            } catch (e: Exception) {
                googleLoading = false
                googleLinkMessage =
                    e.localizedMessage
                        ?: "Google account verification failed."
            }
        }
    }

    SpartanScreenBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ScreenHeader(
                title = "Account Settings",
                subtitle = "Manage your SpartanLink account",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                onBack = {
                    performAppHaptic(context)
                    onBack()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(
                            color = colors.surface,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = colors.primary,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Your Account",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Manage your personal information and preferences",
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                SettingsSectionCard(
                    title = "Profile Information",
                    subtitle = "Update your personal account details",
                    icon = Icons.Filled.Person
                ) {
                    SettingsFieldLabel("Username")

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Enter your username",
                                color = colors.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = colors.primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = settingsFieldColors()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingsFieldLabel("Email Address")

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            if (hasPasswordProvider) email = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = hasPasswordProvider,
                        placeholder = {
                            Text(
                                "Enter your email address",
                                color = colors.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Email,
                                contentDescription = null,
                                tint = colors.primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = settingsFieldColors()
                    )

                    AnimatedVisibility(
                        visible = !hasPasswordProvider,
                        enter = fadeIn() + slideInVertically { -it / 3 },
                        exit = fadeOut() + slideOutVertically { -it / 3 }
                    ) {
                        Text(
                            text = "Your email is managed through your Google account.",
                            modifier = Modifier.padding(top = 8.dp),
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSectionCard(
                    title = "Appearance",
                    subtitle = "Customize how SpartanLink looks",
                    icon = Icons.Filled.Palette
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dark Mode",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (darkModeEnabled) {
                                    "Dark appearance is enabled"
                                } else {
                                    "Use the light red-and-white appearance"
                                },
                                fontSize = 12.sp,
                                color = colors.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = darkModeEnabled,
                            onCheckedChange = {
                                performAppHaptic(context)
                                onDarkModeChange(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimary,
                                checkedTrackColor = colors.primary,
                                checkedBorderColor = colors.primary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (hasPasswordProvider) {
                    SettingsSectionCard(
                        title = "Password & Security",
                        subtitle = "Change your password securely",
                        icon = Icons.Filled.Lock
                    ) {
                        SettingsPasswordField(
                            label = "Current Password",
                            placeholder = "Enter current password",
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            visible = currentPasswordVisible,
                            onVisibilityChange = {
                                currentPasswordVisible = it
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsPasswordField(
                            label = "New Password",
                            placeholder = "Enter new password",
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            visible = newPasswordVisible,
                            onVisibilityChange = {
                                newPasswordVisible = it
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsPasswordField(
                            label = "Confirm New Password",
                            placeholder = "Confirm new password",
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            visible = confirmPasswordVisible,
                            onVisibilityChange = {
                                confirmPasswordVisible = it
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }

                SettingsSectionCard(
                    title = "Google Account",
                    subtitle = "Manage your Google sign-in connection",
                    icon = Icons.Filled.AccountCircle
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isGoogleLinked) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.Info
                            },
                            contentDescription = null,
                            tint = if (isGoogleLinked) {
                                colors.tertiary
                            } else {
                                colors.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = if (isGoogleLinked) {
                                "Google account connected"
                            } else {
                                "Google account not connected"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isGoogleLinked) {
                            "Your Google account is connected to SpartanLink."
                        } else {
                            "Connect your Google account to enable Google sign-in."
                        },
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { linkGoogleAccount() },
                        enabled = !isLoading && !googleLoading && !isGoogleLinked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.onSurface,
                            disabledContentColor = colors.onSurface,
                            containerColor = Color.Transparent,
                            disabledContainerColor = colors.surfaceVariant
                        )
                    ) {
                        if (googleLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.primary
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text("Connecting to Google...")
                        } else {
                            Icon(
                                imageVector = if (isGoogleLinked) {
                                    Icons.Filled.CheckCircle
                                } else {
                                    Icons.Filled.Link
                                },
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (isGoogleLinked) {
                                    "Google Account Connected"
                                } else {
                                    "Link Google Account"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = googleLinkMessage != null,
                        enter = fadeIn() + slideInVertically { it / 3 },
                        exit = fadeOut() + slideOutVertically { it / 3 }
                    ) {
                        Text(
                            text = googleLinkMessage.orEmpty(),
                            modifier = Modifier.padding(top = 10.dp),
                            color = colors.error,
                            fontSize = 13.sp
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isLoading,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 }
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier
                            .padding(top = 18.dp)
                            .size(28.dp)
                    )
                }

                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 }
                ) {
                    errorMessage?.let {
                        SettingsMessage(
                            message = it,
                            isError = true
                        )
                    }
                }

                AnimatedVisibility(
                    visible = successMessage != null,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 }
                ) {
                    successMessage?.let {
                        SettingsMessage(
                            message = it,
                            isError = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        performAppHaptic(context)

                        val emailChanged =
                            hasPasswordProvider &&
                                    email.trim() != userProfile?.email.orEmpty()

                        if (emailChanged) {
                            authViewModel.updateEmail(
                                newEmail = email,
                                currentPassword = currentPassword
                            ) {}
                        } else {
                            authViewModel.updateUserProfile(
                                username = username,
                                currentPassword = currentPassword,
                                newPassword = newPassword,
                                confirmPassword = confirmPassword
                            ) {}
                        }
                    },
                    enabled = !isLoading && !googleLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isLoading) "Saving..." else "Save Changes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        performAppHaptic(context)
                        onLogoutClick()
                    },
                    enabled = !isLoading && !googleLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Log Out",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        performAppHaptic(context)
                        deletePassword = ""
                        deletePasswordVisible = false
                        googleLinkMessage = null
                        showDeleteDialog = true
                    },
                    enabled = !isLoading && !googleLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteForever,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Delete Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "SPARTANLINK",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = colors.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading && !googleLoading) {
                    performAppHaptic(context)
                    showDeleteDialog = false
                    deletePassword = ""
                    googleLinkMessage = null
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Delete Account?",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (hasPasswordProvider) {
                            "Are you sure you want to permanently delete your SpartanLink account? You will lose access to your account, but existing items, claims, conversations, messages, and transaction history will be preserved. This action cannot be undone. Enter your current password to continue."
                        } else {
                            "Are you sure you want to permanently delete your SpartanLink account? You will lose access to your account, but existing items, claims, conversations, messages, and transaction history will be preserved. This action cannot be undone. Verify your Google account to continue."
                        }
                    )

                    if (hasPasswordProvider) {
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = deletePassword,
                            onValueChange = { deletePassword = it },
                            label = { Text("Current Password") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (deletePasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        deletePasswordVisible =
                                            !deletePasswordVisible
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (deletePasswordVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = if (deletePasswordVisible) {
                                            "Hide password"
                                        } else {
                                            "Show password"
                                        },
                                        tint = colors.primary
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = settingsFieldColors()
                        )
                    }

                    AnimatedVisibility(
                        visible = googleLinkMessage != null,
                        enter = fadeIn() + slideInVertically { it / 3 },
                        exit = fadeOut() + slideOutVertically { it / 3 }
                    ) {
                        Text(
                            text = googleLinkMessage.orEmpty(),
                            modifier = Modifier.padding(top = 12.dp),
                            color = colors.error,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading &&
                            !googleLoading &&
                            (!hasPasswordProvider || deletePassword.isNotBlank()),
                    onClick = {
                        performAppHaptic(context)

                        if (hasPasswordProvider) {
                            authViewModel.deleteAccount(deletePassword) { success ->
                                if (success) {
                                    showDeleteDialog = false
                                    deletePassword = ""
                                    onAccountDeleted()
                                }
                            }
                        } else {
                            deleteGoogleAccount()
                        }
                    }
                ) {
                    Text(
                        text = when {
                            isLoading -> "Deleting..."
                            googleLoading -> "Verifying..."
                            else -> "Delete"
                        },
                        color = colors.primary
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isLoading && !googleLoading,
                    onClick = {
                        performAppHaptic(context)
                        showDeleteDialog = false
                        deletePassword = ""
                        googleLinkMessage = null
                    }
                ) {
                    Text(
                        "Cancel",
                        color = colors.onSurface
                    )
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = colors.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}

@Composable
private fun SettingsFieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun SettingsPasswordField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onVisibilityChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    SettingsFieldLabel(label)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                placeholder,
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
                maxLines = 1
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = colors.primary
            )
        },
        trailingIcon = {
            IconButton(
                onClick = {
                    onVisibilityChange(!visible)
                }
            ) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Filled.VisibilityOff
                    } else {
                        Icons.Filled.Visibility
                    },
                    contentDescription = if (visible) {
                        "Hide password"
                    } else {
                        "Show password"
                    },
                    tint = colors.primary
                )
            }
        },
        singleLine = true,
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        shape = RoundedCornerShape(12.dp),
        colors = settingsFieldColors()
    )
}

@Composable
private fun settingsFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        disabledBorderColor = MaterialTheme.colorScheme.outline,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )

@Composable
private fun SettingsMessage(
    message: String,
    isError: Boolean
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) {
            colors.errorContainer
        } else {
            colors.secondaryContainer
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) {
                    Icons.Filled.ErrorOutline
                } else {
                    Icons.Filled.CheckCircle
                },
                contentDescription = null,
                tint = if (isError) {
                    colors.onErrorContainer
                } else {
                    colors.onSecondaryContainer
                }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = message,
                fontSize = 13.sp,
                color = if (isError) {
                    colors.onErrorContainer
                } else {
                    colors.onSecondaryContainer
                }
            )
        }
    }
}
