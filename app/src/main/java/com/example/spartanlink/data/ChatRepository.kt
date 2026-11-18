package com.example.spartanlink.data

import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.data.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val auth = FirebaseAuth.getInstance()
    private val chatsCollection = firestore.collection("chats")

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
        val existingChat = chatDocument.get().await()

        if (!existingChat.exists()) {
            val chat = Chat(
                chatId = chatId,
                claimId = claim.claimId,
                itemId = claim.itemId,
                itemName = claim.itemName,
                finderId = claim.itemOwnerId,
                finderName = finderName,
                ownerId = claim.claimantId,
                ownerName = claim.claimantName,
                participantIds = listOf(
                    claim.itemOwnerId,
                    claim.claimantId
                ),
                chatType = Chat.CLAIM_CHAT,
                createdAt = System.currentTimeMillis()
            )

            chatDocument.set(chat).await()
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
        val existingChat = chatDocument.get().await()

        if (!existingChat.exists()) {
            val chat = Chat(
                chatId = chatId,
                claimId = "",
                itemId = item.itemId,
                itemName = item.itemName,
                finderId = currentUser.uid,
                finderName = contactName,
                ownerId = item.userId,
                ownerName = item.userName,
                participantIds = listOf(
                    currentUser.uid,
                    item.userId
                ),
                chatType = "Lost",
                createdAt = System.currentTimeMillis()
            )

            chatDocument.set(chat).await()
        }

        return chatId
    }

    // Retrieves the complete conversation using its ID.
    suspend fun getChat(chatId: String): Chat? {
        require(chatId.isNotBlank()) {
            "Chat ID cannot be empty."
        }

        val document = chatsCollection.document(chatId).get().await()

        return document.toObject(Chat::class.java)
            ?.copy(chatId = document.id)
    }

    // Observes conversations involving the logged-in user.
    fun observeChats(): Flow<List<Chat>> = callbackFlow {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            close(Exception("Please log in to view messages."))
            return@callbackFlow
        }

        val registration = chatsCollection
            .whereArrayContains("participantIds", userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val chats = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(Chat::class.java)
                                ?.copy(chatId = document.id)
                        }
                        .sortedByDescending { it.lastMessageAt }

                    trySend(chats)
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

    // Sends a message and updates the conversation preview atomically.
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
        val messageDocument = chatDocument
            .collection("messages")
            .document()

        val timestamp = System.currentTimeMillis()

        val message = Message(
            messageId = messageDocument.id,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            message = text,
            timestamp = timestamp
        )

        val batch = firestore.batch()

        batch.set(messageDocument, message)

        batch.update(
            chatDocument,
            mapOf(
                "lastMessage" to text,
                "lastMessageAt" to timestamp
            )
        )

        batch.commit().await()
    }
}
