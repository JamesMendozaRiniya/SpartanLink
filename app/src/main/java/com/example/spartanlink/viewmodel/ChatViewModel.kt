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

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var handoverMessage by mutableStateOf<String?>(null)
        private set

    private var chatsJob: Job? = null
    private var messagesJob: Job? = null

    val currentUserId: String?
        get() = auth.currentUser?.uid

    val currentUserName: String
        get() = auth.currentUser?.displayName
            ?: auth.currentUser?.email
            ?: "User"

    // Observe all conversations belonging to the logged-in user.
    fun observeChats() {
        chatsJob?.cancel()

        isLoading = true
        errorMessage = null

        chatsJob = viewModelScope.launch {
            repository.observeChats()
                .catch { error ->
                    errorMessage = friendlyFirestoreMessage(
                        error as? Exception ?: Exception(error),
                        "Failed to load conversations."
                    )
                    isLoading = false
                }
                .collect { result ->
                    chats = result
                    isLoading = false

                    // Keep the active conversation updated in real time.
                    val currentChatId = activeChatId
                    if (currentChatId != null) {
                        activeChat = result.firstOrNull {
                            it.chatId == currentChatId
                        } ?: activeChat
                    }
                }
        }
    }

    // Load the complete conversation using its ID.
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

    // Observe messages in a selected conversation.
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

    // Open or create the conversation for a specific claim.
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

    // Open or create a direct conversation for a Lost item.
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

    // Send a message to the active conversation.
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

    // Confirm handover for the currently logged-in participant.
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

                // Refresh the active conversation after confirmation.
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

    // Clear chat error message.
    fun clearError() {
        errorMessage = null
    }

    // Clear handover feedback message.
    fun clearHandoverMessage() {
        handoverMessage = null
    }

    // Stop observing the current conversation.
    fun clearMessages() {
        messagesJob?.cancel()
        messagesJob = null

        messages = emptyList()
        activeChat = null
        activeChatId = null
        errorMessage = null
        handoverMessage = null
    }

    override fun onCleared() {
        chatsJob?.cancel()
        messagesJob?.cancel()
        super.onCleared()
    }
}
