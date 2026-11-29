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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spartanlink.ui.components.SpartanScreenBackground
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

    SpartanScreenBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val veryCompact = maxHeight < 650.dp
            val compact = maxHeight < 750.dp

            val pagePadding = if (compact) 18.dp else 24.dp

            val fieldSpacing = when {
                veryCompact -> 4.dp
                compact -> 5.dp
                else -> 7.dp
            }

            val sectionSpacing = when {
                veryCompact -> 8.dp
                compact -> 10.dp
                else -> 14.dp
            }

            val fieldHeight = when {
                veryCompact -> 46.dp
                compact -> 48.dp
                else -> 52.dp
            }

            val buttonHeight = if (compact) 46.dp else 50.dp

            val heroHeight = when {
                veryCompact -> 115.dp
                compact -> 135.dp
                else -> 150.dp
            }

            val contentVerticalPadding = if (compact) 8.dp else 12.dp
            val bodyMinHeight = (
                    maxHeight - heroHeight - contentVerticalPadding * 2
                    ).coerceAtLeast(0.dp)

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
                            Brush.linearGradient(
                                colors = listOf(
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
                                Color.White.copy(alpha = 0.08f),
                                CircleShape
                            )
                    )

                    Box(
                        modifier = Modifier
                            .size(105.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-35).dp, y = 38.dp)
                            .background(
                                Color.White.copy(alpha = 0.07f),
                                CircleShape
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = pagePadding)
                    ) {
                        Text(
                            text = if (registrationComplete) {
                                "Verify Your Email"
                            } else {
                                "Create Account"
                            },
                            color = colorScheme.onPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 38.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (registrationComplete) {
                                "One more step to get started with SpartanLink."
                            } else {
                                "Join SpartanLink and help reunite lost items with their owners."
                            },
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
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = bodyMinHeight)
                            .padding(
                                horizontal = pagePadding,
                                vertical = contentVerticalPadding
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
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
                                modifier = Modifier.size(48.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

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

                            Spacer(modifier = Modifier.height(6.dp))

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

                                Spacer(modifier = Modifier.height(14.dp))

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
                                        .height(buttonHeight),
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
                                        fontSize = 13.sp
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
                                        fontSize = 13.sp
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
                                        fontSize = 13.sp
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
                                        fontSize = 13.sp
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

                            Spacer(modifier = Modifier.height(6.dp))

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
                                        modifier = Modifier.padding(8.dp),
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
                                    .height(buttonHeight),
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

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Already have an account?",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )

                            Text(
                                text = "Log In",
                                color = colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        performAppHaptic(context)
                                        onLoginClick()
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
private fun RegisterFieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        fontSize = 12.sp,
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
