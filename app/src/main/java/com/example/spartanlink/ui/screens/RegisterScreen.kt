
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.viewmodel.AuthViewModel

private val SpartanGreen = Color(0xFF2E7D32)

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var registrationComplete by remember { mutableStateOf(false) }
    var emailVerified by remember { mutableStateOf(false) }

    val isLoading = authViewModel.isLoading
    val errorMessage = authViewModel.errorMessage
    val successMessage = authViewModel.successMessage

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        val compact = maxHeight < 750.dp

        val pagePadding = if (compact) 16.dp else 24.dp
        val headerSpacing = if (compact) 4.dp else 8.dp
        val cardPadding = if (compact) 16.dp else 22.dp
        val fieldSpacing = if (compact) 8.dp else 12.dp
        val sectionSpacing = if (compact) 12.dp else 20.dp
        val fieldHeight = if (compact) 52.dp else 56.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = pagePadding,
                    vertical = if (compact) 8.dp else 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (registrationComplete) {
                    "Verify Your Email"
                } else {
                    "Create Account"
                },
                fontSize = if (compact) 26.sp else 30.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(headerSpacing))

            Text(
                text = if (registrationComplete) {
                    "One more step to get started with SpartanLink."
                } else {
                    "Join SpartanLink and help reunite lost items with their owners."
                },
                fontSize = 13.sp,
                color = colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(sectionSpacing))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(cardPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (registrationComplete) {
                        Icon(
                            imageVector = if (emailVerified) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.MarkEmailRead
                            },
                            contentDescription = null,
                            tint = if (emailVerified) {
                                SpartanGreen
                            } else {
                                colorScheme.primary
                            },
                            modifier = Modifier.size(52.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (emailVerified) {
                                "Email Verified!"
                            } else {
                                "Check Your Inbox"
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (emailVerified) {
                                "Your email has been verified successfully. You can now log in to your account."
                            } else {
                                successMessage
                                    ?: "A verification link has been sent to your email address."
                            },
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )

                        if (!emailVerified) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Check your inbox and spam folder. Open the verification link before continuing.",
                                fontSize = 12.sp,
                                color = colorScheme.onSurface,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    authViewModel.refreshEmailVerification { verified ->
                                        if (verified) {
                                            performAppHaptic(context)
                                            emailVerified = true
                                            onRegisterSuccess()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                enabled = !isLoading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorScheme.primary,
                                    contentColor = colorScheme.onPrimary
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(19.dp),
                                        color = colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        "I've Verified My Email",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    performAppHaptic(context)
                                    authViewModel.resendVerificationEmail {}
                                },
                                enabled = !isLoading
                            ) {
                                Text(
                                    "Resend Verification Email",
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = errorMessage,
                                color = colorScheme.error,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        RegisterFieldLabel("Username")

                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight),
                            placeholder = {
                                Text(
                                    "Enter your username",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = registerFieldColors()
                        )

                        Spacer(modifier = Modifier.height(fieldSpacing))

                        RegisterFieldLabel("Email Address")

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight),
                            placeholder = {
                                Text(
                                    "Enter your email address",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = registerFieldColors()
                        )

                        Spacer(modifier = Modifier.height(fieldSpacing))

                        RegisterFieldLabel("Password")

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight),
                            placeholder = {
                                Text(
                                    "Create a password",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Lock,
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
                                keyboardType = KeyboardType.Password
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = registerFieldColors()
                        )

                        Spacer(modifier = Modifier.height(fieldSpacing))

                        RegisterFieldLabel("Confirm Password")

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fieldHeight),
                            placeholder = {
                                Text(
                                    "Re-enter your password",
                                    fontSize = 13.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        confirmPasswordVisible =
                                            !confirmPasswordVisible
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = if (confirmPasswordVisible) {
                                            "Hide confirm password"
                                        } else {
                                            "Show confirm password"
                                        },
                                        tint = colorScheme.primary
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (confirmPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = registerFieldColors()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Password must contain at least 6 characters.",
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = colorScheme.error
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = errorMessage,
                                        color = colorScheme.error,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        Button(
                            onClick = {
                                authViewModel.registerUser(
                                    username = username,
                                    email = email.trim(),
                                    password = password,
                                    confirmPassword = confirmPassword
                                ) { success ->
                                    if (success) {
                                        performAppHaptic(context)
                                        registrationComplete = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(19.dp),
                                    color = colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Creating account...")
                            } else {
                                Text(
                                    text = "CREATE ACCOUNT",
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 12.dp else 24.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account?",
                    color = colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )

                TextButton(
                    onClick = {
                        performAppHaptic(context)
                        onLoginClick()
                    },
                    contentPadding = PaddingValues(
                        horizontal = 6.dp,
                        vertical = 4.dp
                    )
                ) {
                    Text(
                        text = "Log In",
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "SPARTANLINK",
                color = colorScheme.onSurface.copy(alpha = 0.55f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RegisterFieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun registerFieldColors(): TextFieldColors {
    val colorScheme = MaterialTheme.colorScheme

    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorScheme.primary,
        unfocusedBorderColor = colorScheme.outline,
        focusedTextColor = colorScheme.onSurface,
        unfocusedTextColor = colorScheme.onSurface,
        cursorColor = colorScheme.primary,
        focusedLabelColor = colorScheme.primary,
        unfocusedLabelColor = colorScheme.onSurfaceVariant,
        focusedContainerColor = colorScheme.surface,
        unfocusedContainerColor = colorScheme.surface
    )
}
