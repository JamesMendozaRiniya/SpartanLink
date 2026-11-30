
package com.example.spartanlink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spartanlink.data.ChatRepository
import com.example.spartanlink.data.friendlyFirestoreMessage
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.data.model.Message
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var chats by mutableStateOf<List<Chat>>(emptyList())
        private set

    var messages by mutableStateOf<List<Message>>(emptyList())
        private set

    var activeChat by mutableStateOf<Chat?>(null)
        private set

    var activeChatId by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSending by mutableStateOf(false)
        private set

    var isConfirmingHandover by mutableStateOf(false)
        private set

    var isReleasingItem by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var handoverMessage by mutableStateOf<String?>(null)
        private set

    var releaseMessage by mutableStateOf<String?>(null)
        private set

    private var chatsJob: Job? = null
    private var messagesJob: Job? = null

    val currentUserId: String?
        get() = auth.currentUser?.uid

    val currentUserName: String
        get() = auth.currentUser?.displayName
            ?: auth.currentUser?.email
            ?: "User"

    fun observeChats() {
        val observingUserId = currentUserId

        chatsJob?.cancel()
        chatsJob = null

        chats = emptyList()
        isLoading = false
        errorMessage = null

        if (observingUserId.isNullOrBlank()) {
            errorMessage = "Please log in to view messages."
            return
        }

        isLoading = true

        chatsJob = viewModelScope.launch {
            repository.observeChats()
                .catch { error ->
                    if (currentUserId == observingUserId) {
                        chats = emptyList()
                        errorMessage = friendlyFirestoreMessage(
                            error as? Exception ?: Exception(error),
                            "Failed to load conversations."
                        )
                        isLoading = false
                    }
                }
                .collect { result ->
                    if (currentUserId != observingUserId) {
                        chats = emptyList()
                        isLoading = false
                        return@collect
                    }

                    chats = result.filter { chat ->
                        observingUserId in chat.participantIds &&
                                (
                                        chat.finderId == observingUserId ||
                                                chat.ownerId == observingUserId
                                        )
                    }

                    isLoading = false

                    val currentChatId = activeChatId

                    if (currentChatId != null) {
                        activeChat = chats.firstOrNull {
                            it.chatId == currentChatId
                        } ?: activeChat
                    }
                }
        }
    }

    fun loadChat(chatId: String) {
        if (activeChatId == chatId && activeChat != null) {
            observeMessages(chatId)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val chat = repository.getChat(chatId)

                if (chat == null) {
                    errorMessage = "Conversation not found."
                } else {
                    activeChat = chat
                    activeChatId = chatId
                    observeMessages(chatId)
                }
            } catch (e: Exception) {
                errorMessage = friendlyFirestoreMessage(
                    e,
                    "Failed to load conversation."
                )
            } finally {
                isLoading = false
            }
        }
    }

    fun observeMessages(chatId: String) {
        messagesJob?.cancel()

        activeChatId = chatId
        messages = emptyList()
        errorMessage = null
        isLoading = true

        messagesJob = viewModelScope.launch {
            repository.observeMessages(chatId)
                .catch { error ->
                    errorMessage = friendlyFirestoreMessage(
                        error as? Exception ?: Exception(error),
                        "Failed to load messages."
                    )
                    isLoading = false
                }
                .collect { result ->
                    messages = result
                    isLoading = false
                }
        }
    }

    fun openClaimChat(
        claim: Claim,
        finderName: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            errorMessage = null

            try {
                val chatId = repository.getOrCreateChat(
                    claim = claim,
                    finderName = finderName
                )

                onSuccess(chatId)
            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Failed to open conversation."

                android.util.Log.e(
                    "ChatViewModel",
                    "Open chat failed",
                    e
                )
            }
        }
    }

    fun openLostChat(
        item: Item,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            errorMessage = null

            try {
                val chatId = repository.getOrCreateLostChat(
                    item = item,
                    contactName = currentUserName
                )

                onSuccess(chatId)
            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Failed to contact the item owner."

                android.util.Log.e(
                    "ChatViewModel",
                    "Open Lost chat failed",
                    e
                )
            }
        }
    }

    fun sendMessage(messageText: String) {
        val chatId = activeChatId ?: return

        if (isSending || messageText.isBlank()) return

        viewModelScope.launch {
            isSending = true
            errorMessage = null

            try {
                repository.sendMessage(
                    chatId = chatId,
                    senderName = currentUserName,
                    messageText = messageText
                )
            } catch (e: Exception) {
                errorMessage = friendlyFirestoreMessage(
                    e,
                    "Failed to send message."
                )
            } finally {
                isSending = false
            }
        }
    }

    fun confirmHandover(
        onSuccess: (Boolean) -> Unit = {}
    ) {
        val chatId = activeChatId ?: return

        if (isConfirmingHandover) return

        viewModelScope.launch {
            isConfirmingHandover = true
            errorMessage = null
            handoverMessage = null

            try {
                val isCompleted = repository.confirmHandover(chatId)

                handoverMessage = if (isCompleted) {
                    "Handover completed! The item has been marked as returned."
                } else {
                    "Your confirmation has been recorded. Waiting for the other participant."
                }

                activeChat = repository.getChat(chatId)

                onSuccess(isCompleted)

            } catch (e: Exception) {
                errorMessage = friendlyFirestoreMessage(
                    e,
                    "Failed to confirm handover."
                )

                android.util.Log.e(
                    "ChatViewModel",
                    "Handover confirmation failed",
                    e
                )
            } finally {
                isConfirmingHandover = false
            }
        }
    }

    fun releaseClaimedItem() {
        val chatId = activeChatId ?: return

        if (isReleasingItem) return

        viewModelScope.launch {
            isReleasingItem = true
            errorMessage = null
            releaseMessage = null

            try {
                repository.releaseClaimedItem(chatId)

                releaseMessage =
                    "Item successfully released. It is now available for other users to claim."

                activeChat = repository.getChat(chatId)

                observeChats()

                android.util.Log.i(
                    "ChatViewModel",
                    "Item successfully released. chatId=$chatId"
                )

            } catch (e: Exception) {
                errorMessage = friendlyFirestoreMessage(
                    e,
                    "Failed to release the claimed item."
                )

                android.util.Log.e(
                    "ChatViewModel",
                    "Item release failed",
                    e
                )
            } finally {
                isReleasingItem = false
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun clearHandoverMessage() {
        handoverMessage = null
    }

    fun clearReleaseMessage() {
        releaseMessage = null
    }

    fun clearMessages() {
        messagesJob?.cancel()
        messagesJob = null

        messages = emptyList()
        activeChat = null
        activeChatId = null
        errorMessage = null
        handoverMessage = null
        releaseMessage = null
    }

    fun clearChats() {
        chatsJob?.cancel()
        chatsJob = null

        chats = emptyList()
        isLoading = false
        errorMessage = null
    }

    override fun onCleared() {
        chatsJob?.cancel()
        messagesJob?.cancel()
        super.onCleared()
    }
}
