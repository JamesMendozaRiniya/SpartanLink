
package com.example.spartanlink.data

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val username: String,
    val email: String
)

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private fun privateProfile(userId: String) =
        firestore.collection("users").document(userId)

    private fun publicProfile(userId: String) =
        firestore.collection("publicProfiles").document(userId)

    private fun validateUsername(username: String): String {
        val cleanedUsername = username.trim()

        require(cleanedUsername.isNotBlank()) {
            "Username cannot be empty."
        }

        require(cleanedUsername.length <= 50) {
            "Username must not exceed 50 characters."
        }

        return cleanedUsername
    }

    private suspend fun syncPublicProfile(
        userId: String,
        username: String
    ) {
        val cleanedUsername = validateUsername(username)

        val publicData = hashMapOf<String, Any>(
            "uid" to userId,
            "username" to cleanedUsername,
            "updatedAt" to System.currentTimeMillis()
        )

        publicProfile(userId).set(publicData).await()
    }

    private suspend fun ensurePublicProfile(userId: String) {
        val userDocument = privateProfile(userId)
            .get()
            .await()

        val username = userDocument.getString("username")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.displayName
                ?.trim()
                ?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.email
                ?.substringBefore("@")
                ?.takeIf { it.isNotBlank() }
            ?: "User"

        syncPublicProfile(
            userId = userId,
            username = username
        )
    }

    private suspend fun deleteAccountData(user: FirebaseUser) {
        val userId = user.uid

        val privateSnapshot = privateProfile(userId)
            .get()
            .await()

        val publicSnapshot = publicProfile(userId)
            .get()
            .await()

        val itemsSnapshot = firestore.collection("items")
            .whereEqualTo("userId", userId)
            .get()
            .await()

        val claimsSnapshot = firestore.collection("claims")
            .whereEqualTo("itemOwnerId", userId)
            .get()
            .await()

        val claimedItemIds = claimsSnapshot.documents
            .mapNotNull { it.getString("itemId") }
            .toSet()

        val itemsToDelete = mutableListOf<DocumentSnapshot>()
        val itemsToPreserve = mutableListOf<DocumentSnapshot>()

        for (item in itemsSnapshot.documents) {
            val itemId = item.id

            val status = item.getString("status")
                ?.trim()
                ?.lowercase()

            val claimedBy = item.getString("claimedBy")
                ?.trim()
                .orEmpty()

            val hasClaim = itemId in claimedItemIds
            val isAvailable = status == "available"
            val hasNoClaimant = claimedBy.isBlank()

            if (hasClaim || !isAvailable || !hasNoClaimant) {
                itemsToPreserve.add(item)
            } else {
                itemsToDelete.add(item)
            }
        }

        val originalUsername = publicSnapshot.getString("username")
            ?.takeIf { it.isNotBlank() }
            ?: privateSnapshot.getString("username")
                ?.takeIf { it.isNotBlank() }
            ?: user.displayName
                ?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
            ?: "User"

        try {
            itemsToDelete.chunked(450).forEach { chunk ->
                val batch = firestore.batch()

                chunk.forEach { document ->
                    batch.delete(document.reference)
                }

                batch.commit().await()
            }

            itemsToPreserve.chunked(450).forEach { chunk ->
                val batch = firestore.batch()

                chunk.forEach { document ->
                    batch.update(
                        document.reference,
                        "ownerDeleted",
                        true
                    )
                }

                batch.commit().await()
            }

            val deletedPublicProfile = hashMapOf<String, Any>(
                "uid" to userId,
                "username" to originalUsername,
                "updatedAt" to System.currentTimeMillis(),
                "deleted" to true
            )

            val profileBatch = firestore.batch()

            profileBatch.delete(privateProfile(userId))

            profileBatch.set(
                publicProfile(userId),
                deletedPublicProfile
            )

            profileBatch.commit().await()

            user.delete().await()

        } catch (e: Exception) {
            try {
                itemsSnapshot.documents.chunked(450).forEach { chunk ->
                    val rollbackBatch = firestore.batch()

                    chunk.forEach { document ->
                        val originalData = document.data

                        if (originalData != null) {
                            rollbackBatch.set(
                                document.reference,
                                originalData
                            )
                        }
                    }

                    rollbackBatch.commit().await()
                }

                val rollbackBatch = firestore.batch()

                if (privateSnapshot.exists()) {
                    rollbackBatch.set(
                        privateProfile(userId),
                        privateSnapshot.data ?: emptyMap<String, Any>()
                    )
                }

                if (publicSnapshot.exists()) {
                    rollbackBatch.set(
                        publicProfile(userId),
                        publicSnapshot.data ?: emptyMap<String, Any>()
                    )
                } else {
                    rollbackBatch.delete(publicProfile(userId))
                }

                rollbackBatch.commit().await()

            } catch (rollbackError: Exception) {
                e.addSuppressed(rollbackError)
            }

            throw e
        }
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    suspend fun registerUser(
        username: String,
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            val cleanedUsername = validateUsername(username)

            val authResult = auth.createUserWithEmailAndPassword(
                email,
                password
            ).await()

            val user = authResult.user
                ?: throw Exception("User ID not found.")

            val userProfile = hashMapOf<String, Any>(
                "uid" to user.uid,
                "username" to cleanedUsername,
                "email" to email,
                "createdAt" to System.currentTimeMillis()
            )

            val publicData = hashMapOf<String, Any>(
                "uid" to user.uid,
                "username" to cleanedUsername,
                "updatedAt" to System.currentTimeMillis()
            )

            val batch = firestore.batch()

            batch.set(privateProfile(user.uid), userProfile)
            batch.set(publicProfile(user.uid), publicData)

            batch.commit().await()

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
            val authResult = auth.signInWithEmailAndPassword(
                email,
                password
            ).await()

            val user = authResult.user
                ?: throw Exception("User account not found.")

            try {
                ensurePublicProfile(user.uid)
            } catch (e: Exception) {
                auth.signOut()
                throw Exception(
                    "Login succeeded, but your public profile could not be synchronized. Please check your internet connection and try again.",
                    e
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            auth.signOut()

            val message = if (
                e.message?.contains(
                    "public profile",
                    ignoreCase = true
                ) == true
            ) {
                e.message!!
            } else {
                "Incorrect email or password. Please try again."
            }

            Result.failure(Exception(message))
        }
    }

    suspend fun signInWithGoogle(
        idToken: String
    ): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(
                idToken,
                null
            )

            val authResult = auth.signInWithCredential(
                credential
            ).await()

            val user = authResult.user
                ?: throw Exception("Google user not found.")

            val userDocument = privateProfile(user.uid)
                .get()
                .await()

            if (!userDocument.exists()) {
                val username = (
                        user.displayName
                            ?.takeIf { it.isNotBlank() }
                            ?: user.email?.substringBefore("@")
                            ?: "User"
                        ).trim().take(50)

                val userProfile = hashMapOf<String, Any>(
                    "uid" to user.uid,
                    "username" to username,
                    "email" to user.email.orEmpty(),
                    "createdAt" to System.currentTimeMillis()
                )

                val publicData = hashMapOf<String, Any>(
                    "uid" to user.uid,
                    "username" to username,
                    "updatedAt" to System.currentTimeMillis()
                )

                val batch = firestore.batch()

                batch.set(privateProfile(user.uid), userProfile)
                batch.set(publicProfile(user.uid), publicData)

                batch.commit().await()
            } else {
                ensurePublicProfile(user.uid)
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
                ?: throw Exception(
                    "Please log in with your email and password first."
                )

            val credential = GoogleAuthProvider.getCredential(
                idToken,
                null
            )

            user.linkWithCredential(credential).await()

            val updatedUser = auth.currentUser
                ?: throw Exception("User account not found.")

            privateProfile(updatedUser.uid)
                .update(
                    "email",
                    updatedUser.email.orEmpty()
                )
                .await()

            Result.success(Unit)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(
                Exception(
                    "This Google account is already linked to another account."
                )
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

            val document = privateProfile(userId)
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
            val cleanedUsername = validateUsername(username)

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

            val privateData = hashMapOf<String, Any>(
                "username" to cleanedUsername
            )

            val publicData = hashMapOf<String, Any>(
                "uid" to userId,
                "username" to cleanedUsername,
                "updatedAt" to System.currentTimeMillis()
            )

            val batch = firestore.batch()

            batch.update(privateProfile(userId), privateData)
            batch.set(publicProfile(userId), publicData)

            batch.commit().await()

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

            privateProfile(user.uid)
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

            deleteAccountData(user)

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

            deleteAccountData(user)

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
