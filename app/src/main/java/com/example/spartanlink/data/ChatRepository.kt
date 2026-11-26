package com.example.spartanlink.data

import android.util.Log
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.data.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val auth = FirebaseAuth.getInstance()
    private val chatsCollection = firestore.collection("chats")

    // Retrieves the public username from publicProfiles/{uid}.
    private suspend fun getUsernameOrNull(userId: String): String? {
        if (userId.isBlank()) return null

        return try {
            val document = firestore.collection("publicProfiles")
                .document(userId)
                .get()
                .await()

            document.getString("username")
                ?.trim()
                ?.takeIf { it.isNotBlank() && !it.contains("@") }
        } catch (e: Exception) {
            Log.w(
                "ChatRepository",
                "Could not retrieve public username for $userId",
                e
            )
            null
        }
    }

    private suspend fun getUsername(
        userId: String,
        fallback: String = "Unknown"
    ): String {
        return getUsernameOrNull(userId) ?: fallback
    }

    private fun needsNameRepair(name: String?): Boolean {
        val value = name?.trim().orEmpty()

        return value.isBlank() ||
                value.equals("Unknown", ignoreCase = true) ||
                value.contains("@")
    }

    private fun safeDisplayName(name: String?): String {
        val value = name?.trim().orEmpty()

        return if (needsNameRepair(value)) {
            "Unknown"
        } else {
            value
        }
    }

    // Only fetches names that are missing, Unknown, or email addresses.
    // If both need repair, retrieves them simultaneously.
    private suspend fun resolveChatNames(chat: Chat): Chat =
        coroutineScope {

            val finderNeedsRepair = needsNameRepair(chat.finderName)
            val ownerNeedsRepair = needsNameRepair(chat.ownerName)

            if (!finderNeedsRepair && !ownerNeedsRepair) {
                return@coroutineScope chat
            }

            val finderDeferred = if (finderNeedsRepair) {
                async {
                    getUsernameOrNull(chat.finderId)
                }
            } else {
                null
            }

            val ownerDeferred = if (ownerNeedsRepair) {
                async {
                    getUsernameOrNull(chat.ownerId)
                }
            } else {
                null
            }

            val finderUsername = finderDeferred?.await()
            val ownerUsername = ownerDeferred?.await()

            val resolvedFinderName =
                finderUsername ?: safeDisplayName(chat.finderName)

            val resolvedOwnerName =
                ownerUsername ?: safeDisplayName(chat.ownerName)

            val updates = mutableMapOf<String, Any>()

            if (
                finderUsername != null &&
                finderUsername != chat.finderName
            ) {
                updates["finderName"] = finderUsername
            }

            if (
                ownerUsername != null &&
                ownerUsername != chat.ownerName
            ) {
                updates["ownerName"] = ownerUsername
            }

            if (updates.isNotEmpty()) {
                try {
                    chatsCollection.document(chat.chatId)
                        .update(updates)
                        .await()
                } catch (e: Exception) {
                    Log.w(
                        "ChatRepository",
                        "Could not save corrected names for ${chat.chatId}",
                        e
                    )
                }
            }

            chat.copy(
                finderName = resolvedFinderName,
                ownerName = resolvedOwnerName
            )
        }

    // Creates one consistent conversation for each claim.
    suspend fun getOrCreateChat(
        claim: Claim,
        finderName: String
    ): String {
        require(claim.claimId.isNotBlank()) {
            "Claim ID cannot be empty."
        }

        require(
            claim.itemOwnerId.isNotBlank() &&
                    claim.claimantId.isNotBlank()
        ) {
            "Chat participants are missing."
        }

        val chatId = "claim_${claim.claimId}"
        val chatDocument = chatsCollection.document(chatId)

        val resolvedFinderName = getUsername(
            claim.itemOwnerId,
            finderName
        )

        val resolvedOwnerName = getUsername(
            claim.claimantId,
            claim.claimantName
        )

        val existingChat = chatDocument.get().await()

        if (!existingChat.exists()) {
            val chat = Chat(
                chatId = chatId,
                claimId = claim.claimId,
                itemId = claim.itemId,
                itemName = claim.itemName,
                finderId = claim.itemOwnerId,
                finderName = resolvedFinderName,
                ownerId = claim.claimantId,
                ownerName = resolvedOwnerName,
                participantIds = listOf(
                    claim.itemOwnerId,
                    claim.claimantId
                ),
                chatType = Chat.CLAIM_CHAT,
                createdAt = System.currentTimeMillis()
            )

            chatDocument.set(chat).await()
        } else {
            val existing = existingChat.toObject(Chat::class.java)
                ?: throw Exception("Could not load conversation.")

            resolveChatNames(existing.copy(chatId = chatId))
        }

        return chatId
    }

    // Creates or retrieves a direct conversation for a Lost item.
    suspend fun getOrCreateLostChat(
        item: Item,
        contactName: String
    ): String {
        val currentUser = auth.currentUser
            ?: throw Exception("Please log in to contact the owner.")

        require(item.itemId.isNotBlank()) {
            "Item ID cannot be empty."
        }

        require(item.userId.isNotBlank()) {
            "Item owner information is missing."
        }

        require(item.itemType == Item.LOST) {
            "Direct messaging is only available for Lost items."
        }

        require(item.userId != currentUser.uid) {
            "You cannot message yourself."
        }

        val chatId = "lost_${item.itemId}_${currentUser.uid}"
        val chatDocument = chatsCollection.document(chatId)

        val resolvedFinderName = getUsername(
            currentUser.uid,
            contactName
        )

        val resolvedOwnerName = getUsername(
            item.userId,
            item.userName
        )

        val existingChat = chatDocument.get().await()

        if (!existingChat.exists()) {
            val chat = Chat(
                chatId = chatId,
                claimId = "",
                itemId = item.itemId,
                itemName = item.itemName,
                finderId = currentUser.uid,
                finderName = resolvedFinderName,
                ownerId = item.userId,
                ownerName = resolvedOwnerName,
                participantIds = listOf(
                    currentUser.uid,
                    item.userId
                ),
                chatType = "Lost",
                createdAt = System.currentTimeMillis()
            )

            chatDocument.set(chat).await()
        } else {
            val existing = existingChat.toObject(Chat::class.java)
                ?: throw Exception("Could not load conversation.")

            resolveChatNames(existing.copy(chatId = chatId))
        }

        return chatId
    }

    // Retrieves the complete conversation using its ID.
    suspend fun getChat(chatId: String): Chat? {
        require(chatId.isNotBlank()) {
            "Chat ID cannot be empty."
        }

        val document = chatsCollection.document(chatId)
            .get()
            .await()

        val chat = document.toObject(Chat::class.java)
            ?.copy(chatId = document.id)

        return chat?.let { resolveChatNames(it) }
    }

    // Observes conversations and resolves names efficiently.
    fun observeChats(): Flow<List<Chat>> = callbackFlow {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            close(Exception("Please log in to view messages."))
            return@callbackFlow
        }

        var latestSnapshotVersion = 0

        val registration = chatsCollection
            .whereArrayContains("participantIds", userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    latestSnapshotVersion++
                    val currentVersion = latestSnapshotVersion

                    val rawChats = snapshot.documents.mapNotNull { document ->
                        document.toObject(Chat::class.java)
                            ?.copy(chatId = document.id)
                    }

                    // Resolve multiple conversations simultaneously.
                    launch {
                        try {
                            val resolvedChats = coroutineScope {
                                rawChats.map { chat ->
                                    async {
                                        resolveChatNames(chat)
                                    }
                                }.awaitAll()
                            }.sortedByDescending { it.lastMessageAt }

                            // Ignore outdated results from older snapshots.
                            if (currentVersion == latestSnapshotVersion) {
                                trySend(resolvedChats)
                            }
                        } catch (e: Exception) {
                            Log.e(
                                "ChatRepository",
                                "Could not resolve conversation names",
                                e
                            )

                            if (currentVersion == latestSnapshotVersion) {
                                trySend(
                                    rawChats.map { chat ->
                                        chat.copy(
                                            finderName = safeDisplayName(chat.finderName),
                                            ownerName = safeDisplayName(chat.ownerName)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

        awaitClose {
            registration.remove()
        }
    }

    // Observes messages in real time.
    fun observeMessages(chatId: String): Flow<List<Message>> =
        callbackFlow {

            val userId = auth.currentUser?.uid

            if (userId == null) {
                close(Exception("Please log in to view messages."))
                return@callbackFlow
            }

            val messagesCollection = chatsCollection
                .document(chatId)
                .collection("messages")

            val registration = messagesCollection
                .orderBy("timestamp")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val messages = snapshot.documents
                            .mapNotNull { document ->
                                document.toObject(Message::class.java)
                                    ?.copy(messageId = document.id)
                            }

                        trySend(messages)
                    }
                }

            awaitClose {
                registration.remove()
            }
        }

    // Sends the message and updates the chat preview first.
    // Notification creation is separate so notification-rule failures
    // cannot cause the actual message to disappear.
    suspend fun sendMessage(
        chatId: String,
        senderName: String,
        messageText: String
    ) {
        val senderId = auth.currentUser?.uid
            ?: throw Exception("Please log in to send messages.")

        val text = messageText.trim()

        require(text.isNotBlank()) {
            "Message cannot be empty."
        }

        val chatDocument = chatsCollection.document(chatId)

        // Retrieve the conversation to identify the recipient.
        val chatSnapshot = chatDocument.get().await()

        val chat = chatSnapshot.toObject(Chat::class.java)
            ?: throw Exception("Conversation not found.")

        require(senderId in chat.participantIds) {
            "You are not a participant in this conversation."
        }

        val recipientId = chat.participantIds
            .firstOrNull { it != senderId }
            ?: throw Exception("Message recipient not found.")

        val messageDocument = chatDocument
            .collection("messages")
            .document()

        val timestamp = System.currentTimeMillis()

        val resolvedSenderName = getUsername(
            senderId,
            safeDisplayName(senderName)
        )

        val message = Message(
            messageId = messageDocument.id,
            chatId = chatId,
            senderId = senderId,
            senderName = resolvedSenderName,
            message = text,
            timestamp = timestamp
        )

        // FIRST: Save the actual message and chat preview.
        // These two writes must succeed for the message to be sent.
        val messageBatch = firestore.batch()

        messageBatch.set(messageDocument, message)

        messageBatch.update(
            chatDocument,
            mapOf(
                "lastMessage" to text,
                "lastMessageAt" to timestamp
            )
        )

        messageBatch.commit().await()

        Log.d(
            "ChatRepository",
            "Message successfully saved: ${messageDocument.id}"
        )

        // SECOND: Create the recipient notification separately.
        // Diagnostic logs below help identify which value is rejected by Firestore Rules.
        // If this fails, the already-saved message remains in the chat.
        try {
            val notificationDocument = firestore
                .collection("users")
                .document(recipientId)
                .collection("notifications")
                .document()

            // Use an explicit map so Firestore field names are exact.
            // In particular, the Boolean field must be stored as "isRead".
            // This avoids JavaBean getter-name mapping differences for Kotlin Boolean properties.
            val notificationData = hashMapOf<String, Any>(
                "notificationId" to notificationDocument.id,
                "userId" to recipientId,
                "title" to "New message from $resolvedSenderName",
                "message" to text,
                "type" to "message",
                "relatedId" to chatId,
                "senderId" to senderId,
                "createdAt" to timestamp,
                "isRead" to false
            )

            Log.d(
                "ChatRepository",
                "NOTIFICATION_DIAGNOSTIC path=${notificationDocument.path}, " +
                        "authUid=${auth.currentUser?.uid}, senderId=$senderId, " +
                        "recipientId=$recipientId, chatId=$chatId, " +
                        "chatSnapshotId=${chatSnapshot.id}, " +
                        "participants=${chat.participantIds}, " +
                        "fields=${notificationData.keys}, " +
                        "createdAtRuntimeType=${timestamp::class.java.simpleName}, " +
                        "isRead=${notificationData["isRead"]}"
            )

            notificationDocument.set(notificationData).await()

            Log.i(
                "ChatRepository",
                "NOTIFICATION_WRITE_SUCCESS document=${notificationDocument.path}"
            )
        } catch (e: Exception) {
            Log.e(
                "ChatRepository",
                "NOTIFICATION_WRITE_FAILED recipientId=$recipientId chatId=$chatId " +
                        "senderId=$senderId errorType=${e::class.java.simpleName} " +
                        "errorMessage=${e.message}",
                e
            )
        }
    }

    // Confirms the handover for the currently logged-in participant.
    // The item becomes Returned only after both participants confirm.
    suspend fun confirmHandover(chatId: String): Boolean {
        val currentUserId = auth.currentUser?.uid
            ?: throw Exception("Please log in to confirm the handover.")

        require(chatId.isNotBlank()) {
            "Chat ID cannot be empty."
        }

        val chatDocument = chatsCollection.document(chatId)

        return firestore.runTransaction { transaction ->

            val chatSnapshot = transaction.get(chatDocument)

            val chat = chatSnapshot.toObject(Chat::class.java)
                ?: throw Exception("Conversation not found.")

            require(currentUserId in chat.participantIds) {
                "You are not a participant in this conversation."
            }

            if (chat.handoverStatus == Chat.HANDOVER_COMPLETED) {
                return@runTransaction true
            }

            val isFinder = currentUserId == chat.finderId
            val isOwner = currentUserId == chat.ownerId

            require(isFinder || isOwner) {
                "You are not authorized to confirm this handover."
            }

            val updatedFinderConfirmed =
                chat.finderConfirmed || isFinder

            val updatedOwnerConfirmed =
                chat.ownerConfirmed || isOwner

            val bothConfirmed =
                updatedFinderConfirmed && updatedOwnerConfirmed

            val updates = mutableMapOf<String, Any>(
                "finderConfirmed" to updatedFinderConfirmed,
                "ownerConfirmed" to updatedOwnerConfirmed
            )

            if (bothConfirmed) {
                require(chat.itemId.isNotBlank()) {
                    "Item information is missing from this conversation."
                }

                val itemDocument = firestore
                    .collection("items")
                    .document(chat.itemId)

                val itemSnapshot = transaction.get(itemDocument)

                val item = itemSnapshot.toObject(Item::class.java)
                    ?: throw Exception("Item not found.")

                require(item.userId == chat.ownerId) {
                    "Item ownership does not match this conversation."
                }

                if (chat.chatType == Chat.CLAIM_CHAT) {
                    require(item.status == Item.CLAIMED) {
                        "This found item is not currently claimed."
                    }

                    require(item.claimedBy == chat.ownerId) {
                        "The claimant does not match this conversation."
                    }
                } else if (chat.chatType == "Lost") {
                    require(item.itemType == Item.LOST) {
                        "This is not a Lost item."
                    }

                    require(item.status == Item.AVAILABLE) {
                        "This Lost item is no longer available."
                    }
                } else {
                    throw Exception("Unsupported conversation type.")
                }

                val completedAt = System.currentTimeMillis()

                updates["handoverStatus"] = Chat.HANDOVER_COMPLETED
                updates["completedAt"] = completedAt

                transaction.update(
                    itemDocument,
                    mapOf(
                        "status" to Item.RETURNED,
                        "handoverChatId" to chatId
                    )
                )
            }

            transaction.update(chatDocument, updates)

            bothConfirmed
        }.await()
    }
}