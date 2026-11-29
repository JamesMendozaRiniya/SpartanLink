
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

private const val WEB_CLIENT_ID =
    "384425172555-f5qf95et0n5ucuqumomifbq6gpct1s7s.apps.googleusercontent.com"

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val credentialManager = remember {
        CredentialManager.create(context)
    }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var googleLoading by remember { mutableStateOf(false) }

    val isLoading = authViewModel.isLoading
    val errorMessage = authViewModel.errorMessage

    fun signInWithGoogle() {
        if (googleLoading || isLoading) return

        performAppHaptic(context)

        scope.launch {
            googleLoading = true
            validationError = null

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

                    authViewModel.signInWithGoogle(
                        idToken = googleCredential.idToken
                    ) { success ->
                        googleLoading = false

                        if (success) {
                            onLoginClick()
                        }
                    }
                } else {
                    googleLoading = false
                    validationError =
                        "Google account selection returned an unsupported credential."
                }
            } catch (e: GetCredentialException) {
                googleLoading = false

                if (e !is GetCredentialCancellationException) {
                    validationError =
                        e.localizedMessage ?: "Unable to sign in with Google."
                }
            } catch (e: Exception) {
                googleLoading = false
                validationError =
                    e.localizedMessage ?: "Google sign-in failed. Please try again."
            }
        }
    }

    SpartanScreenBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val veryCompact = maxHeight < 600.dp
            val compact = maxHeight < 700.dp

            val pagePadding = when {
                veryCompact -> 18.dp
                compact -> 20.dp
                else -> 24.dp
            }

            val heroHeight = when {
                veryCompact -> 115.dp
                compact -> 135.dp
                else -> 150.dp
            }

            val fieldHeight = if (compact) 48.dp else 52.dp

            val sectionSpacing = when {
                veryCompact -> 6.dp
                compact -> 8.dp
                else -> 10.dp
            }

            val fieldSpacing = if (compact) 5.dp else 7.dp

            val bodyMinHeight = (maxHeight - heroHeight).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight)
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 30.dp,
                                bottomEnd = 30.dp
                            )
                        )
                        .background(
                            brush = Brush.linearGradient(
                                listOf(
                                    colorScheme.primary,
                                    lerp(
                                        colorScheme.primary,
                                        Color.Black,
                                        0.30f
                                    )
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 55.dp, y = (-55).dp)
                            .background(
                                colorScheme.onPrimary.copy(alpha = 0.08f),
                                CircleShape
                            )
                    )

                    Box(
                        modifier = Modifier
                            .size(105.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-35).dp, y = 38.dp)
                            .background(
                                colorScheme.onPrimary.copy(alpha = 0.10f),
                                CircleShape
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = pagePadding)
                    ) {
                        Text(
                            text = "Welcome Back",
                            color = colorScheme.onPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 38.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Bringing lost items back to the tribe",
                            color = colorScheme.onPrimary.copy(alpha = 0.92f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = bodyMinHeight)
                            .padding(
                                horizontal = pagePadding,
                                vertical = if (compact) 20.dp else 28.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LoginFieldLabel("Email Address")

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                validationError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight)
                                .shadow(
                                    2.dp,
                                    RoundedCornerShape(14.dp)
                                ),
                            placeholder = {
                                Text(
                                    "Enter your email address",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loginFieldColors()
                        )

                        Spacer(modifier = Modifier.height(fieldSpacing))

                        LoginFieldLabel("Password")

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                validationError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight)
                                .shadow(
                                    2.dp,
                                    RoundedCornerShape(14.dp)
                                ),
                            placeholder = {
                                Text(
                                    "Enter your password",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        passwordVisible = !passwordVisible
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = if (passwordVisible) {
                                            "Hide password"
                                        } else {
                                            "Show password"
                                        },
                                        tint = colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loginFieldColors()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    performAppHaptic(context)
                                    onForgotPasswordClick()
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 0.dp
                                )
                            ) {
                                Text(
                                    text = "Forgot Password?",
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        val displayedError = validationError ?: errorMessage

                        if (displayedError != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.errorContainer
                            ) {
                                Text(
                                    text = displayedError,
                                    modifier = Modifier.padding(8.dp),
                                    color = colorScheme.onErrorContainer,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(sectionSpacing))
                        }

                        Button(
                            onClick = {
                                performAppHaptic(context)
                                validationError = null

                                when {
                                    email.isBlank() -> {
                                        validationError =
                                            "Please enter your email address."
                                    }

                                    password.isBlank() -> {
                                        validationError =
                                            "Please enter your password."
                                    }

                                    else -> {
                                        authViewModel.loginUser(
                                            email = email.trim(),
                                            password = password
                                        ) { success ->
                                            if (success) {
                                                onLoginClick()
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = !isLoading && !googleLoading,
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 3.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )

                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Logging in...")
                            } else {
                                Text(
                                    text = "LOGIN",
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = colorScheme.outlineVariant
                            )

                            Text(
                                text = "  OR  ",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )

                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = colorScheme.outlineVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        OutlinedButton(
                            onClick = {
                                signInWithGoogle()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = !isLoading && !googleLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colorScheme.surface,
                                contentColor = colorScheme.onSurface
                            )
                        ) {
                            if (googleLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = colorScheme.primary
                                )

                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Connecting to Google...")
                            } else {
                                Text(
                                    text = "Continue with Google",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                2.dp,
                                Alignment.CenterHorizontally
                            )
                        ) {
                            Text(
                                text = "Don't have an account?",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )

                            Text(
                                text = "Sign Up",
                                color = colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        performAppHaptic(context)
                                        onSignUpClick()
                                    }
                                    .padding(
                                        start = 2.dp,
                                        top = 8.dp,
                                        bottom = 8.dp
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "S P A R T A N L I N K",
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginFieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun loginFieldColors(): TextFieldColors {
    val colorScheme = MaterialTheme.colorScheme

    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorScheme.primary,
        unfocusedBorderColor = colorScheme.outlineVariant,
        focusedTextColor = colorScheme.onSurface,
        unfocusedTextColor = colorScheme.onSurface,
        cursorColor = colorScheme.primary,
        focusedLabelColor = colorScheme.primary,
        unfocusedLabelColor = colorScheme.onSurfaceVariant,
        focusedContainerColor = colorScheme.surface,
        unfocusedContainerColor = colorScheme.surface
    )
}
