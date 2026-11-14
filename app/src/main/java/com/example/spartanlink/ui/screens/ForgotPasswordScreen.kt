package com.example.spartanlink.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth

private val ForgotRed = Color(0xFFC8102E)
private val ForgotNavy = Color(0xFF17243B)
private val ForgotBackground = Color(0xFFF6F7FC)
private val ForgotGray = Color(0xFF777777)

@Composable
fun ForgotPasswordScreen(
    initialResetCode: String? = null,
    onBackToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    var isResetMode by remember {
        mutableStateOf(!initialResetCode.isNullOrBlank())
    }

    var isCodeValid by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }

    LaunchedEffect(initialResetCode) {
        val code = initialResetCode

        if (!code.isNullOrBlank()) {
            isLoading = true
            message = "Verifying your password reset link..."

            auth.verifyPasswordResetCode(code)
                .addOnCompleteListener { task ->
                    isLoading = false

                    if (task.isSuccessful) {
                        email = task.result
                        isCodeValid = true
                        isResetMode = true
                        message = ""
                    } else {
                        isCodeValid = false
                        isSuccess = false
                        message =
                            "This password reset link is invalid or has expired. Please request a new one."
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgotBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "SPARTANLINK",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ForgotRed,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = ForgotRed,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isResetMode) {
                "Reset Password"
            } else {
                "Forgot Password?"
            },
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = ForgotNavy
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isResetMode) {
                "Create a new password for your SpartanLink account."
            } else {
                "Don't worry! Enter your registered email address and we'll send you a reset link."
            },
            fontSize = 14.sp,
            color = ForgotGray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 5.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                if (!isResetMode) {


                    ForgotFieldLabel("Email Address")

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            message = ""
                            isSuccess = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Enter your email address")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = ForgotNavy
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = forgotFieldColors()
                    )

                } else if (isCodeValid) {


                    ForgotFieldLabel("Registered Email")

                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = ForgotNavy
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = ForgotNavy,
                            disabledLabelColor = ForgotNavy,
                            disabledBorderColor = Color.LightGray
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))


                    ForgotFieldLabel("New Password")

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            message = ""
                            isSuccess = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Enter new password")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = ForgotNavy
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
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = "Toggle password visibility",
                                    tint = ForgotNavy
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

                    Spacer(modifier = Modifier.height(16.dp))


                    ForgotFieldLabel("Confirm New Password")

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            message = ""
                            isSuccess = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Confirm your new password")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = ForgotNavy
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
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = "Toggle confirm password visibility",
                                    tint = ForgotNavy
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

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Password must contain at least 6 characters.",
                        fontSize = 12.sp,
                        color = ForgotGray,
                        modifier = Modifier.fillMaxWidth()
                    )
                }


                if (message.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSuccess) {
                            Color(0xFFE8F5E9)
                        } else {
                            Color(0xFFFFEBEE)
                        }
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp,
                            color = if (isSuccess) {
                                Color(0xFF2E7D32)
                            } else {
                                ForgotRed
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))


                if (!isSuccess) {
                    Button(
                        onClick = {
                            if (!isResetMode) {

                                if (email.isBlank()) {
                                    message = "Please enter your email address."
                                    isSuccess = false
                                    return@Button
                                }

                                if (!android.util.Patterns.EMAIL_ADDRESS
                                        .matcher(email.trim())
                                        .matches()
                                ) {
                                    message = "Please enter a valid email address."
                                    isSuccess = false
                                    return@Button
                                }

                                isLoading = true
                                message = ""

                                val actionCodeSettings =
                                    ActionCodeSettings.newBuilder()
                                        .setUrl(
                                            "https://spartanlink-2106c.firebaseapp.com"
                                        )
                                        .setHandleCodeInApp(true)
                                        .setAndroidPackageName(
                                            "com.example.spartanlink",
                                            false,
                                            null
                                        )
                                        .build()

                                auth.sendPasswordResetEmail(
                                    email.trim(),
                                    actionCodeSettings
                                ).addOnCompleteListener { task ->
                                    isLoading = false

                                    if (task.isSuccessful) {
                                        isSuccess = true
                                        message =
                                            "Password reset link sent. Please check your email and open the link on this device."
                                    } else {
                                        isSuccess = false
                                        message =
                                            task.exception?.localizedMessage
                                                ?: "Unable to send reset email. Please try again."
                                    }
                                }

                            } else {

                                if (!isCodeValid ||
                                    initialResetCode.isNullOrBlank()
                                ) {
                                    message =
                                        "Your reset link is invalid or expired. Please request a new one."
                                    isSuccess = false
                                    return@Button
                                }

                                if (newPassword.isBlank() ||
                                    confirmPassword.isBlank()
                                ) {
                                    message =
                                        "Please fill in both password fields."
                                    isSuccess = false
                                    return@Button
                                }

                                if (newPassword.length < 6) {
                                    message =
                                        "Password must contain at least 6 characters."
                                    isSuccess = false
                                    return@Button
                                }

                                if (newPassword != confirmPassword) {
                                    message = "Passwords do not match."
                                    isSuccess = false
                                    return@Button
                                }

                                isLoading = true
                                message = ""

                                auth.confirmPasswordReset(
                                    initialResetCode,
                                    newPassword
                                ).addOnCompleteListener { task ->
                                    isLoading = false

                                    if (task.isSuccessful) {
                                        isSuccess = true
                                        isCodeValid = false
                                        message =
                                            "Your password has been reset successfully. You can now log in with your new password."
                                    } else {
                                        isSuccess = false
                                        message =
                                            task.exception?.localizedMessage
                                                ?: "Unable to reset password. Please request a new link."
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !isLoading &&
                                (!isResetMode || isCodeValid),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForgotRed
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isResetMode) {
                                    "RESET PASSWORD"
                                } else {
                                    "SEND RESET LINK"
                                },
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }


                if (isResetMode && !isCodeValid && !isLoading) {
                    TextButton(
                        onClick = {
                            isResetMode = false
                            isCodeValid = false
                            isSuccess = false
                            message = ""
                            newPassword = ""
                            confirmPassword = ""
                        }
                    ) {
                        Text(
                            text = "Request a New Link",
                            color = ForgotRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }


                TextButton(
                    onClick = onBackToLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Back to Login",
                        color = ForgotNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "SECURE YOUR SPARTANLINK ACCOUNT",
            fontSize = 11.sp,
            color = ForgotGray,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ForgotFieldLabel(label: String) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = ForgotNavy
    )
}

@Composable
private fun forgotFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = ForgotNavy,
        unfocusedTextColor = ForgotNavy,
        cursorColor = ForgotRed,
        focusedBorderColor = ForgotRed,
        unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = ForgotRed,
        unfocusedLabelColor = ForgotNavy
    )
