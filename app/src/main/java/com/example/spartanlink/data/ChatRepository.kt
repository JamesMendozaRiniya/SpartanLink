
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

    private suspend fun isAccountDeleted(userId: String): Boolean {
        if (userId.isBlank()) return false

        return try {
            firestore.collection("publicProfiles")
                .document(userId)
                .get()
                .await()
                .getBoolean("deleted") == true
        } catch (e: Exception) {
            Log.w(
                "ChatRepository",
                "Could not check deleted account status for $userId",
                e
            )
            false
        }
    }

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

    private suspend fun resolveChatNames(chat: Chat): Chat =
        coroutineScope {
            val finderNeedsRepair = needsNameRepair(chat.finderName)
            val ownerNeedsRepair = needsNameRepair(chat.ownerName)

            val currentUserId = auth.currentUser?.uid.orEmpty()

            val otherUserId = when (currentUserId) {
                chat.finderId -> chat.ownerId
                chat.ownerId -> chat.finderId
                else -> ""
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

            val deletedDeferred = async {
                isAccountDeleted(otherUserId)
            }

            val finderUsername = finderDeferred?.await()
            val ownerUsername = ownerDeferred?.await()
            val otherUserDeleted = deletedDeferred.await()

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
                ownerName = resolvedOwnerName,
                otherUserDeleted = otherUserDeleted
            )
        }

    private suspend fun syncChatItemPhoto(
        chat: Chat,
        item: Item
    ): Chat {
        val photoUrl = item.photoUrl
        val photoBase64 = item.photoBase64

        if (
            chat.itemPhotoUrl == photoUrl &&
            chat.itemPhotoBase64 == photoBase64
        ) {
            return chat
        }

        val updates = mapOf(
            "itemPhotoUrl" to photoUrl,
            "itemPhotoBase64" to photoBase64
        )

        try {
            chatsCollection.document(chat.chatId)
                .update(updates)
                .await()
        } catch (e: Exception) {
            Log.w(
                "ChatRepository",
                "Could not update item photo for chat ${chat.chatId}",
                e
            )
        }

        return chat.copy(
            itemPhotoUrl = photoUrl,
            itemPhotoBase64 = photoBase64
        )
    }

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

        val itemSnapshot = firestore.collection("items")
            .document(claim.itemId)
            .get()
            .await()

        val item = itemSnapshot.toObject(Item::class.java)

        val existingChat = chatDocument.get().await()

        if (!existingChat.exists()) {
            require(!isAccountDeleted(claim.itemOwnerId)) {
                "You cannot start a conversation with a deleted account."
            }

            require(!isAccountDeleted(claim.claimantId)) {
                "You cannot start a conversation with a deleted account."
            }

            val chat = Chat(
                chatId = chatId,
                claimId = claim.claimId,
                itemId = claim.itemId,
                itemName = claim.itemName,
                itemPhotoUrl = item?.photoUrl,
                itemPhotoBase64 = item?.photoBase64,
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

            var updatedChat = existing.copy(chatId = chatId)

            if (item != null) {
                updatedChat = syncChatItemPhoto(updatedChat, item)
            }

            resolveChatNames(updatedChat)
        }

        return chatId
    }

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
            require(!isAccountDeleted(item.userId)) {
                "You cannot start a conversation with a deleted account."
            }

            val chat = Chat(
                chatId = chatId,
                claimId = "",
                itemId = item.itemId,
                itemName = item.itemName,
                itemPhotoUrl = item.photoUrl,
                itemPhotoBase64 = item.photoBase64,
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

            val updatedChat = syncChatItemPhoto(
                existing.copy(chatId = chatId),
                item
            )

            resolveChatNames(updatedChat)
        }

        return chatId
    }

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

                    launch {
                        try {
                            val resolvedChats = coroutineScope {
                                rawChats.map { chat ->
                                    async {
                                        resolveChatNames(chat)
                                    }
                                }.awaitAll()
                            }.sortedByDescending { it.lastMessageAt }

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

        val chatSnapshot = chatDocument.get().await()

        val chat = chatSnapshot.toObject(Chat::class.java)
            ?: throw Exception("Conversation not found.")

        require(senderId in chat.participantIds) {
            "You are not a participant in this conversation."
        }

        val recipientId = chat.participantIds
            .firstOrNull { it != senderId }
            ?: throw Exception("Message recipient not found.")

        require(!isAccountDeleted(recipientId)) {
            "You cannot send messages to a deleted account."
        }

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

        try {
            val notificationDocument = firestore
                .collection("users")
                .document(recipientId)
                .collection("notifications")
                .document()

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

    /**
     * Releases a claimed Found item when its claimant has deleted their account.
     *
     * The finder may release the item even if they already confirmed the handover.
     * The only handover restriction is that it must not be Completed.
     *
     * The claim, chat, and messages are intentionally preserved.
     */
    suspend fun releaseClaimedItem(chatId: String) {
        val currentUserId = auth.currentUser?.uid
            ?: throw Exception("Please log in to release this item.")

        require(chatId.isNotBlank()) {
            "Chat ID cannot be empty."
        }

        val chatDocument = chatsCollection.document(chatId)
        val itemsCollection = firestore.collection("items")
        val claimsCollection = firestore.collection("claims")
        val profilesCollection = firestore.collection("publicProfiles")

        firestore.runTransaction { transaction ->


            val chatSnapshot = transaction.get(chatDocument)

            val chat = chatSnapshot.toObject(Chat::class.java)
                ?: throw Exception("Conversation not found.")


            require(currentUserId == chat.finderId) {
                "Only the finder can release this claimed item."
            }

            require(chat.chatType == Chat.CLAIM_CHAT) {
                "Only claimed Found items can be released."
            }

            require(chat.itemId.isNotBlank() && chat.claimId.isNotBlank()) {
                "Item or claim information is missing."
            }

            require(chat.ownerId.isNotBlank()) {
                "Claimant information is missing."
            }

            require(chatId == "claim_${chat.claimId}") {
                "This conversation does not match the claim."
            }


            require(chat.handoverStatus != Chat.HANDOVER_COMPLETED) {
                "This handover has already been completed. The item cannot be released."
            }


            val itemDocument = itemsCollection.document(chat.itemId)
            val claimDocument = claimsCollection.document(chat.claimId)

            val itemSnapshot = transaction.get(itemDocument)
            val claimSnapshot = transaction.get(claimDocument)

            val item = itemSnapshot.toObject(Item::class.java)
                ?: throw Exception("Item not found.")

            val claim = claimSnapshot.toObject(Claim::class.java)
                ?: throw Exception("Claim not found.")


            val finderProfileDocument =
                profilesCollection.document(chat.finderId)

            val claimantProfileDocument =
                profilesCollection.document(chat.ownerId)

            val finderProfileSnapshot =
                transaction.get(finderProfileDocument)

            val claimantProfileSnapshot =
                transaction.get(claimantProfileDocument)


            require(finderProfileSnapshot.exists()) {
                "Your account profile could not be verified."
            }

            require(finderProfileSnapshot.getBoolean("deleted") != true) {
                "Your account is no longer active."
            }


            require(claimantProfileSnapshot.exists()) {
                "The claimant's account status could not be verified."
            }

            require(claimantProfileSnapshot.getBoolean("deleted") == true) {
                "The claimant's account is still active. This item cannot be released."
            }


            require(claim.itemId == chat.itemId) {
                "Claim item does not match this conversation."
            }

            require(claim.itemOwnerId == chat.finderId) {
                "Claim finder does not match this conversation."
            }

            require(claim.claimantId == chat.ownerId) {
                "Claimant does not match this conversation."
            }

            require(claim.status == Claim.APPROVED) {
                "Only approved claims can be released."
            }


            require(item.userId == chat.finderId) {
                "You are not the owner of this item."
            }

            require(item.itemType == Item.FOUND) {
                "Only Found items can be released."
            }

            require(item.status == Item.CLAIMED) {
                "This item is no longer in the Claimed status."
            }

            require(item.claimedBy == chat.ownerId) {
                "This item is not reserved for this claimant."
            }

            transaction.update(
                itemDocument,
                mapOf(
                    "status" to Item.AVAILABLE,
                    "claimedBy" to null
                )
            )

            true
        }.await()

        Log.i(
            "ChatRepository",
            "Claimed item released successfully. chatId=$chatId, finderId=$currentUserId"
        )
    }

    suspend fun confirmHandover(chatId: String): Boolean {
        val currentUserId = auth.currentUser?.uid
            ?: throw Exception("Please log in to confirm the handover.")

        require(chatId.isNotBlank()) {
            "Chat ID cannot be empty."
        }

        val chatDocument = chatsCollection.document(chatId)
        val itemsCollection = firestore.collection("items")
        val claimsCollection = firestore.collection("claims")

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

            require(chat.itemId.isNotBlank()) {
                "Item information is missing from this conversation."
            }

            val itemDocument = itemsCollection.document(chat.itemId)

            val itemSnapshot = transaction.get(itemDocument)

            val item = itemSnapshot.toObject(Item::class.java)
                ?: throw Exception("Item not found.")

            var claimToApprove = false

            if (chat.chatType == Chat.CLAIM_CHAT) {

                require(chat.claimId.isNotBlank()) {
                    "Claim information is missing from this conversation."
                }

                val claimDocument = claimsCollection.document(chat.claimId)
                val claimSnapshot = transaction.get(claimDocument)

                val claim = claimSnapshot.toObject(Claim::class.java)
                    ?: throw Exception("Claim not found.")

                require(claim.itemId == chat.itemId) {
                    "Claim item does not match this conversation."
                }

                require(claim.itemOwnerId == chat.finderId) {
                    "Claim finder does not match this conversation."
                }

                require(claim.claimantId == chat.ownerId) {
                    "Claimant does not match this conversation."
                }

                require(item.userId == chat.finderId) {
                    "Item ownership does not match this conversation."
                }

                require(item.itemType == Item.FOUND) {
                    "This is not a Found item."
                }

                when (claim.status) {
                    Claim.PENDING -> {
                        require(isFinder) {
                            "The finder must confirm first to approve and reserve this claim."
                        }

                        require(item.status == Item.AVAILABLE) {
                            "This Found item is no longer available."
                        }

                        require(item.claimedBy.isNullOrBlank()) {
                            "This item is already reserved for another claimant."
                        }

                        claimToApprove = true
                    }

                    Claim.APPROVED -> {
                        require(item.status == Item.CLAIMED) {
                            "This found item is not currently claimed."
                        }

                        require(item.claimedBy == chat.ownerId) {
                            "The claimant does not match this conversation."
                        }
                    }

                    Claim.REJECTED -> {
                        throw Exception("This claim has been rejected.")
                    }

                    else -> {
                        throw Exception("This claim has an unsupported status.")
                    }
                }

            } else if (chat.chatType == "Lost") {

                require(item.userId == chat.ownerId) {
                    "Item ownership does not match this conversation."
                }

                require(item.itemType == Item.LOST) {
                    "This is not a Lost item."
                }

                require(item.status == Item.AVAILABLE) {
                    "This Lost item is no longer available."
                }

            } else {
                throw Exception("Unsupported conversation type.")
            }

            val updatedFinderConfirmed =
                chat.finderConfirmed || isFinder

            val updatedOwnerConfirmed =
                chat.ownerConfirmed || isOwner

            val bothConfirmed =
                updatedFinderConfirmed && updatedOwnerConfirmed

            if (claimToApprove) {
                transaction.update(
                    claimsCollection.document(chat.claimId),
                    "status",
                    Claim.APPROVED
                )
            }

            if (claimToApprove || bothConfirmed) {
                val itemUpdates = mutableMapOf<String, Any>()

                if (bothConfirmed) {
                    itemUpdates["status"] = Item.RETURNED
                    itemUpdates["handoverChatId"] = chatId
                } else if (claimToApprove) {
                    itemUpdates["status"] = Item.CLAIMED
                    itemUpdates["claimedBy"] = chat.ownerId
                }

                transaction.update(itemDocument, itemUpdates)
            }

            val chatUpdates = mutableMapOf<String, Any>(
                "finderConfirmed" to updatedFinderConfirmed,
                "ownerConfirmed" to updatedOwnerConfirmed
            )

            if (bothConfirmed) {
                chatUpdates["handoverStatus"] = Chat.HANDOVER_COMPLETED
                chatUpdates["completedAt"] = System.currentTimeMillis()
            }

            transaction.update(chatDocument, chatUpdates)

            bothConfirmed
        }.await()
    }
}
