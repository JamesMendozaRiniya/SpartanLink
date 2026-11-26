package com.example.spartanlink.data

import android.util.Log
import com.example.spartanlink.data.model.Notification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificationRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun notificationsCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("notifications")

    /**
     * Observes notifications for whichever account is currently signed in.
     * The Firestore listener is replaced whenever FirebaseAuth changes users.
     */
    fun observeNotifications(): Flow<List<Notification>> = callbackFlow {
        var registration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            registration?.remove()
            registration = null

            val userId = firebaseAuth.currentUser?.uid
            if (userId == null) {
                trySend(emptyList())
                return@AuthStateListener
            }

            registration = notificationsCollection(userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("NotificationRepository", "Could not observe notifications", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val notifications = snapshot?.documents?.mapNotNull { document ->
                        document.toObject(Notification::class.java)
                            ?.copy(notificationId = document.id)
                    } ?: emptyList()

                    trySend(notifications)
                }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            auth.removeAuthStateListener(authListener)
            registration?.remove()
        }
    }

    /** Observes unread count for whichever account is currently signed in. */
    fun observeUnreadCount(): Flow<Int> = callbackFlow {
        var registration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            registration?.remove()
            registration = null

            val userId = firebaseAuth.currentUser?.uid
            if (userId == null) {
                trySend(0)
                return@AuthStateListener
            }

            registration = notificationsCollection(userId)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("NotificationRepository", "Could not observe unread count", error)
                        trySend(0)
                        return@addSnapshotListener
                    }

                    trySend(snapshot?.size() ?: 0)
                }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            auth.removeAuthStateListener(authListener)
            registration?.remove()
        }
    }

    suspend fun markAsRead(notificationId: String) {
        val userId = auth.currentUser?.uid
            ?: throw Exception("Please log in to update notifications.")

        require(notificationId.isNotBlank()) {
            "Notification ID cannot be empty."
        }

        notificationsCollection(userId)
            .document(notificationId)
            .update("isRead", true)
            .await()
    }

    suspend fun markAllAsRead() {
        val userId = auth.currentUser?.uid
            ?: throw Exception("Please log in to update notifications.")

        val unreadNotifications = notificationsCollection(userId)
            .whereEqualTo("isRead", false)
            .get()
            .await()

        if (unreadNotifications.isEmpty) return

        val batch = firestore.batch()
        unreadNotifications.documents.forEach { document ->
            batch.update(document.reference, "isRead", true)
        }
        batch.commit().await()
    }
}
