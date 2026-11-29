
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.background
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
import com.google.firebase.auth.FirebaseAuth
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic

@Composable
fun ForgotPasswordScreen(
    initialResetCode: String?,
    onBackToLogin: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var resetCodeValid by remember { mutableStateOf(false) }
    var emailSent by remember { mutableStateOf(false) }
    var passwordUpdated by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var resetEmail by remember { mutableStateOf("") }

    val hasResetCode = !initialResetCode.isNullOrBlank()

    LaunchedEffect(initialResetCode) {
        if (hasResetCode) {
            isLoading = true
            message = null

            auth.verifyPasswordResetCode(initialResetCode!!)
                .addOnCompleteListener { task ->
                    isLoading = false

                    if (task.isSuccessful) {
                        resetCodeValid = true
                        resetEmail = task.result
                    } else {
                        resetCodeValid = false
                        message = "This password reset link is invalid or has expired. Please request a new one."
                    }
                }
        }
    }

    SpartanScreenBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val veryCompact = maxHeight < 650.dp
            val compact = maxHeight < 750.dp

            val pagePadding = if (compact) 18.dp else 24.dp

            val fieldHeight = when {
                veryCompact -> 46.dp
                compact -> 48.dp
                else -> 52.dp
            }

            val sectionSpacing = if (compact) 12.dp else 18.dp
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

            val title = when {
                passwordUpdated -> "Password Updated"
                emailSent -> "Check Your Email"
                hasResetCode -> "Reset Password"
                else -> "Forgot Password?"
            }

            val subtitle = when {
                passwordUpdated -> "Your SpartanLink account is ready to use again."
                emailSent -> "Follow the instructions sent to your email address."
                hasResetCode -> "Create a new password for your account."
                else -> "Enter your email address and we'll send you a reset link."
            }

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
                            text = title,
                            color = colorScheme.onPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 38.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = subtitle,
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
                        when {
                            passwordUpdated || emailSent -> {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(54.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = if (passwordUpdated) {
                                        "Password Changed Successfully"
                                    } else {
                                        "Reset Link Sent"
                                    },
                                    color = colorScheme.onSurface,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (passwordUpdated) {
                                        "You can now log in using your new password."
                                    } else {
                                        "If an account exists for this email, a password reset link will be sent. Check your inbox and spam folder."
                                    },
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }

                            hasResetCode -> {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = colorScheme.primary
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Verifying reset link...",
                                        color = colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                } else if (resetCodeValid) {
                                    Text(
                                        text = "New Password",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )

                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = {
                                            newPassword = it
                                            message = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(fieldHeight),
                                        placeholder = {
                                            Text(
                                                "Enter your new password",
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
                                        colors = forgotFieldColors()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Confirm New Password",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )

                                    OutlinedTextField(
                                        value = confirmPassword,
                                        onValueChange = {
                                            confirmPassword = it
                                            message = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(fieldHeight),
                                        placeholder = {
                                            Text(
                                                "Re-enter your new password",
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
                                                        "Hide password"
                                                    } else {
                                                        "Show password"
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
                                        colors = forgotFieldColors()
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Password must contain at least 6 characters.",
                                        modifier = Modifier.fillMaxWidth(),
                                        fontSize = 11.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )

                                    if (message != null) {
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = message!!,
                                            modifier = Modifier.fillMaxWidth(),
                                            color = colorScheme.error,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(sectionSpacing))

                                    Button(
                                        onClick = {
                                            when {
                                                newPassword.length < 6 -> {
                                                    message = "Password must contain at least 6 characters."
                                                }

                                                newPassword != confirmPassword -> {
                                                    message = "Passwords do not match."
                                                }

                                                else -> {
                                                    isLoading = true
                                                    message = null

                                                    auth.confirmPasswordReset(
                                                        initialResetCode!!,
                                                        newPassword
                                                    ).addOnCompleteListener { task ->
                                                        isLoading = false

                                                        if (task.isSuccessful) {
                                                            performAppHaptic(context)
                                                            passwordUpdated = true
                                                        } else {
                                                            message = task.exception?.localizedMessage
                                                                ?: "Unable to reset your password. Please try again."
                                                        }
                                                    }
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
                                                "UPDATE PASSWORD",
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                } else if (message != null) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = colorScheme.error,
                                        modifier = Modifier.size(44.dp)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = message!!,
                                        color = colorScheme.error,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }

                            else -> {
                                Text(
                                    text = "Email Address",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )

                                OutlinedTextField(
                                    value = email,
                                    onValueChange = {
                                        email = it
                                        message = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(fieldHeight),
                                    placeholder = {
                                        Text(
                                            "Enter your registered email",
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
                                    colors = forgotFieldColors()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "If an account exists for this email, a password reset link will be sent.",
                                    modifier = Modifier.fillMaxWidth(),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )

                                if (message != null) {
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = message!!,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colorScheme.error,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(sectionSpacing))

                                Button(
                                    onClick = {
                                        if (email.isBlank()) {
                                            message = "Please enter your email address."
                                            return@Button
                                        }

                                        isLoading = true
                                        message = null

                                        auth.sendPasswordResetEmail(email.trim())
                                            .addOnCompleteListener { task ->
                                                isLoading = false

                                                if (task.isSuccessful) {
                                                    performAppHaptic(context)
                                                    emailSent = true
                                                } else {
                                                    message = task.exception?.localizedMessage
                                                        ?: "Unable to send the reset link. Please try again."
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

                                        Text("Sending...")
                                    } else {
                                        Text(
                                            "SEND RESET LINK",
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(sectionSpacing))

                        TextButton(
                            onClick = {
                                performAppHaptic(context)
                                onBackToLogin()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(
                                text = "Back to Login",
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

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
private fun forgotFieldColors(): TextFieldColors {
    val colorScheme = MaterialTheme.colorScheme

    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colorScheme.primary,
        unfocusedBorderColor = colorScheme.outline,
        focusedTextColor = colorScheme.onSurface,
        unfocusedTextColor = colorScheme.onSurface,
        cursorColor = colorScheme.primary,
        focusedContainerColor = colorScheme.surface,
        unfocusedContainerColor = colorScheme.surface
    )
}
