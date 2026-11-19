package com.example.spartanlink.ui.screens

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
import com.example.spartanlink.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val SpartanRed = Color(0xFFC8102E)
private val SuccessGreen = Color(0xFF2E7D32)

private const val WEB_CLIENT_ID =
    "384425172555-f5qf95et0n5ucuqumomifbq6gpct1s7s.apps.googleusercontent.com"

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onLogoutClick: () -> Unit,
    darkModeEnabled: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
                            onLogoutClick()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Box(
            modifier = Modifier
                .size(76.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = SpartanRed,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Account Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Manage your SpartanLink account",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))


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
                    Text("Enter your username", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        tint = SpartanRed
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
                    Text("Enter your email address", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Email,
                        contentDescription = null,
                        tint = SpartanRed
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = settingsFieldColors()
            )

            if (!hasPasswordProvider) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your email is managed through your Google account.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (darkModeEnabled) {
                            "Dark appearance is enabled"
                        } else {
                            "Use the light red-and-white appearance"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = darkModeEnabled,
                    onCheckedChange = onDarkModeChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SpartanRed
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
                    placeholder = "Required to change email or password",
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    visible = currentPasswordVisible,
                    onVisibilityChange = {
                        currentPasswordVisible = it
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                SettingsPasswordField(
                    label = "New Password",
                    placeholder = "Leave blank to keep current password",
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    visible = newPasswordVisible,
                    onVisibilityChange = {
                        newPasswordVisible = it
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                SettingsPasswordField(
                    label = "Confirm New Password",
                    placeholder = "Re-enter your new password",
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
                        SuccessGreen
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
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
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isGoogleLinked) {
                    "Your Google account is connected to SpartanLink."
                } else {
                    "Connect your Google account to enable Google sign-in."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface,
                    containerColor = Color.Transparent,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                if (googleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = SpartanRed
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

            if (googleLinkMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = googleLinkMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        }


        if (isLoading) {
            Spacer(modifier = Modifier.height(18.dp))

            CircularProgressIndicator(
                color = SpartanRed,
                modifier = Modifier.size(28.dp)
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))

            SettingsMessage(
                message = errorMessage,
                isError = true
            )
        }

        if (successMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))

            SettingsMessage(
                message = successMessage,
                isError = false
            )
        }

        Spacer(modifier = Modifier.height(28.dp))


        Button(
            onClick = {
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
                containerColor = SpartanRed,
                contentColor = Color.White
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
            onClick = onLogoutClick,
            enabled = !isLoading && !googleLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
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
                contentColor = SpartanRed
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
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))
    }


    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading && !googleLoading) {
                    showDeleteDialog = false
                    deletePassword = ""
                    googleLinkMessage = null
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = SpartanRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Delete Account?",
                    color = SpartanRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (hasPasswordProvider) {
                            "This action is permanent. Your SpartanLink account and user profile will be deleted. Enter your current password to confirm."
                        } else {
                            "This action is permanent. Your SpartanLink account and user profile will be deleted. You must verify your Google account before deletion."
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
                                        tint = SpartanRed
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = settingsFieldColors()
                        )
                    }

                    if (googleLinkMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = googleLinkMessage!!,
                            color = MaterialTheme.colorScheme.error,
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
                        if (hasPasswordProvider) {
                            authViewModel.deleteAccount(deletePassword) { success ->
                                if (success) {
                                    showDeleteDialog = false
                                    deletePassword = ""
                                    onLogoutClick()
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
                        color = SpartanRed
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isLoading && !googleLoading,
                    onClick = {
                        showDeleteDialog = false
                        deletePassword = ""
                        googleLinkMessage = null
                    }
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = SpartanRed,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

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
    SettingsFieldLabel(label)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = SpartanRed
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
                    tint = SpartanRed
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
        focusedBorderColor = SpartanRed,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        disabledBorderColor = MaterialTheme.colorScheme.outline,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = SpartanRed,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = SpartanRed
    )


@Composable
private fun SettingsMessage(
    message: String,
    isError: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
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
                tint = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = message,
                fontSize = 13.sp,
                color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
