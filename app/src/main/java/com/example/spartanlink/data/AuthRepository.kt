package com.example.spartanlink.data

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val username: String,
    val email: String
)

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    suspend fun registerUser(
        username: String,
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(
                email,
                password
            ).await()

            val user = authResult.user
                ?: throw Exception("User ID not found.")

            val userProfile = hashMapOf(
                "uid" to user.uid,
                "username" to username,
                "email" to email,
                "createdAt" to System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(user.uid)
                .set(userProfile)
                .await()

            user.sendEmailVerification().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(
                email,
                password
            ).await()

            Result.success(Unit)
        } catch (e: Exception) {
            auth.signOut()

            Result.failure(
                Exception("Incorrect email or password. Please try again.")
            )
        }
    }


    suspend fun signInWithGoogle(
        idToken: String
    ): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)

            val authResult = auth.signInWithCredential(credential).await()

            val user = authResult.user
                ?: throw Exception("Google user not found.")

            val userDocument = firestore.collection("users")
                .document(user.uid)
                .get()
                .await()

            if (!userDocument.exists()) {
                val username = user.displayName
                    ?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "User"

                val userProfile = hashMapOf(
                    "uid" to user.uid,
                    "username" to username,
                    "email" to user.email.orEmpty(),
                    "createdAt" to System.currentTimeMillis()
                )

                firestore.collection("users")
                    .document(user.uid)
                    .set(userProfile)
                    .await()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            auth.signOut()
            Result.failure(e)
        }
    }


    suspend fun linkGoogleAccount(
        idToken: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("Please log in with your email and password first.")

            val credential = GoogleAuthProvider.getCredential(idToken, null)

            user.linkWithCredential(credential).await()

            val updatedUser = auth.currentUser
                ?: throw Exception("User account not found.")

            firestore.collection("users")
                .document(updatedUser.uid)
                .update(
                    "email",
                    updatedUser.email.orEmpty()
                )
                .await()

            Result.success(Unit)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(
                Exception("This Google account is already linked to another account.")
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshEmailVerification(): Result<Boolean> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            user.reload().await()

            val isVerified = auth.currentUser?.isEmailVerified == true

            if (isVerified) {
                auth.signOut()
            }

            Result.success(isVerified)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(): Result<UserProfile> {
        return try {
            val userId = auth.currentUser?.uid
                ?: throw Exception("No signed-in user found.")

            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            if (!document.exists()) {
                throw Exception("User profile not found.")
            }

            val profile = UserProfile(
                username = document.getString("username") ?: "",
                email = document.getString("email")
                    ?: auth.currentUser?.email.orEmpty()
            )

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        username: String,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            val userId = user.uid

            if (newPassword.isNotBlank()) {
                val email = user.email
                    ?: throw Exception("User email not found.")

                val credential = EmailAuthProvider.getCredential(
                    email,
                    currentPassword
                )

                user.reauthenticate(credential).await()
                user.updatePassword(newPassword).await()
            }

            firestore.collection("users")
                .document(userId)
                .update("username", username.trim())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmail(
        newEmail: String,
        currentPassword: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            val oldEmail = user.email
                ?: throw Exception("Current email not found.")

            val credential = EmailAuthProvider.getCredential(
                oldEmail,
                currentPassword
            )

            user.reauthenticate(credential).await()
            user.verifyBeforeUpdateEmail(newEmail.trim()).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshUserEmail(): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            user.reload().await()

            val updatedEmail = auth.currentUser?.email
                ?: throw Exception("Email not found.")

            firestore.collection("users")
                .document(user.uid)
                .update("email", updatedEmail)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            user.sendEmailVerification().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun deleteAccount(
        currentPassword: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            val email = user.email
                ?: throw Exception("User email not found.")

            val credential = EmailAuthProvider.getCredential(
                email,
                currentPassword
            )

            user.reauthenticate(credential).await()

            firestore.collection("users")
                .document(user.uid)
                .delete()
                .await()

            user.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun deleteAccountWithGoogle(
        idToken: String
    ): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw Exception("No signed-in user found.")

            val credential = GoogleAuthProvider.getCredential(
                idToken,
                null
            )


            user.reauthenticate(credential).await()


            firestore.collection("users")
                .document(user.uid)
                .delete()
                .await()


            user.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logoutUser(): Result<Unit> {
        return try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
