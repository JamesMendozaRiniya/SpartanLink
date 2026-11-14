package com.example.spartanlink.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spartanlink.data.AuthRepository
import com.example.spartanlink.data.UserProfile
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var userProfile by mutableStateOf<UserProfile?>(null)
        private set

    fun isUserLoggedIn(): Boolean {
        return repository.isUserLoggedIn()
    }

    fun showError(message: String) {
        errorMessage = message
        successMessage = null
    }

    fun signInWithGoogle(
        idToken: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.signInWithGoogle(idToken)

            isLoading = false

            if (result.isFailure) {
                errorMessage = result.exceptionOrNull()?.localizedMessage
                    ?: "Unable to sign in with Google."
            }

            onResult(result.isSuccess)
        }
    }

    fun linkGoogleAccount(
        idToken: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.linkGoogleAccount(idToken)

            isLoading = false

            if (result.isSuccess) {
                successMessage = "Google account linked successfully."
            } else {
                errorMessage = result.exceptionOrNull()?.localizedMessage
                    ?: "Unable to link your Google account."
            }

            onResult(result.isSuccess)
        }
    }

    fun loadUserProfile() {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = repository.getUserProfile()

            userProfile = result.getOrNull()

            isLoading = false
        }
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        if (username.isBlank()) {
            showError("Please enter your username.")
            onResult(false)
            return
        }

        if (email.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            showError("Please enter a valid email address.")
            onResult(false)
            return
        }

        if (password.length < 6) {
            showError("Password must be at least 6 characters.")
            onResult(false)
            return
        }

        if (password != confirmPassword) {
            showError("Passwords do not match.")
            onResult(false)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.registerUser(
                username = username.trim(),
                email = email.trim(),
                password = password
            )

            isLoading = false

            if (result.isSuccess) {
                successMessage =
                    "Account created! A verification link has been sent to your email. Please verify your email before logging in."
                errorMessage = null
            } else {
                errorMessage =
                    "Unable to create account. Please try again."
            }

            onResult(result.isSuccess)
        }
    }

    fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        if (email.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            showError("Please enter a valid email address.")
            onResult(false)
            return
        }

        if (password.isBlank()) {
            showError("Please enter your password.")
            onResult(false)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.loginUser(
                email = email.trim(),
                password = password
            )

            isLoading = false

            errorMessage = if (result.isFailure) {
                result.exceptionOrNull()?.message
                    ?: "Incorrect email or password. Please try again."
            } else {
                null
            }

            onResult(result.isSuccess)
        }
    }

    fun resendVerificationEmail(
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.resendVerificationEmail()

            isLoading = false

            if (result.isSuccess) {
                successMessage =
                    "A new verification email has been sent."
            } else {
                errorMessage =
                    "Unable to send verification email. Please try again."
            }

            onResult(result.isSuccess)
        }
    }

    fun refreshEmailVerification(
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.refreshEmailVerification()

            isLoading = false

            if (result.isSuccess) {
                if (result.getOrNull() == true) {
                    successMessage =
                        "Your email has been verified successfully. You can now log in."
                    errorMessage = null
                } else {
                    errorMessage =
                        "Your email is not verified yet. Please check your inbox and click the verification link."
                }
            } else {
                errorMessage =
                    result.exceptionOrNull()?.localizedMessage
                        ?: "Unable to check email verification. Please try again."
            }

            onResult(result.getOrNull() == true)
        }
    }

    fun updateUserProfile(
        username: String,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        if (username.isBlank()) {
            showError("Username cannot be empty.")
            onResult(false)
            return
        }

        if (newPassword.isNotBlank()) {
            if (currentPassword.isBlank()) {
                showError("Enter your current password.")
                onResult(false)
                return
            }

            if (newPassword.length < 6) {
                showError("New password must be at least 6 characters.")
                onResult(false)
                return
            }

            if (newPassword != confirmPassword) {
                showError("New passwords do not match.")
                onResult(false)
                return
            }
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.updateUserProfile(
                username = username,
                currentPassword = currentPassword,
                newPassword = newPassword
            )

            isLoading = false

            if (result.isSuccess) {
                userProfile = userProfile?.copy(
                    username = username.trim()
                )
                successMessage =
                    "Account information updated successfully."
                errorMessage = null
            } else {
                errorMessage = if (newPassword.isNotBlank()) {
                    "Unable to update account. Check your current password and try again."
                } else {
                    "Unable to update username. Please try again."
                }
            }

            onResult(result.isSuccess)
        }
    }

    fun updateEmail(
        newEmail: String,
        currentPassword: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        if (newEmail.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()
        ) {
            showError("Please enter a valid email address.")
            onResult(false)
            return
        }

        if (currentPassword.isBlank()) {
            showError("Please enter your current password.")
            onResult(false)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.updateEmail(
                newEmail = newEmail.trim(),
                currentPassword = currentPassword
            )

            isLoading = false

            if (result.isSuccess) {
                successMessage =
                    "Verification link sent to your new email address. Please verify it to complete the change."
                errorMessage = null
            } else {
                errorMessage =
                    "Unable to update email. Check your current password and try again."
            }

            onResult(result.isSuccess)
        }
    }

    fun refreshUserEmail(
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.refreshUserEmail()

            if (result.isSuccess) {
                val profileResult = repository.getUserProfile()
                userProfile = profileResult.getOrNull()
                successMessage = "Email address updated successfully."
            } else {
                errorMessage =
                    "Unable to refresh your email address. Please try again."
            }

            isLoading = false
            onResult(result.isSuccess)
        }
    }

    fun deleteAccount(
        currentPassword: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        if (currentPassword.isBlank()) {
            showError("Please enter your current password.")
            onResult(false)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.deleteAccount(currentPassword)

            isLoading = false

            if (result.isSuccess) {
                userProfile = null
                errorMessage = null
                successMessage = null
            } else {
                errorMessage =
                    "Unable to delete account. Please check your current password and try again."
            }

            onResult(result.isSuccess)
        }
    }


    fun deleteAccountWithGoogle(
        idToken: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.deleteAccountWithGoogle(idToken)

            isLoading = false

            if (result.isSuccess) {
                userProfile = null
                errorMessage = null
                successMessage = null
            } else {
                errorMessage =
                    result.exceptionOrNull()?.localizedMessage
                        ?: "Unable to delete account. Please try again."
            }

            onResult(result.isSuccess)
        }
    }

    fun logoutUser(onResult: (Boolean) -> Unit) {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            val result = repository.logoutUser()

            userProfile = null
            isLoading = false

            onResult(result.isSuccess)
        }
    }
}
