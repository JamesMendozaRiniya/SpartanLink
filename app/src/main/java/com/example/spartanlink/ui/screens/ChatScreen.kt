
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Message
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ChatWarning = Color(0xFFB7791F)

@Composable
fun ChatScreen(
    chat: Chat,
    messages: List<Message>,
    currentUserId: String?,
    isLoading: Boolean,
    isSending: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onStartHandover: () -> Unit,
    isConfirmingHandover: Boolean = false,
    handoverMessage: String? = null,
    onConfirmHandover: () -> Unit = onStartHandover,
    isReleasingItem: Boolean = false,
    releaseMessage: String? = null,
    onReleaseItem: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var messageText by remember { mutableStateOf("") }
    var showHandoverSheet by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }
    var showReleaseDialog by remember { mutableStateOf(false) }

    val isFinder = currentUserId == chat.finderId

    val otherPersonName = if (isFinder) {
        chat.ownerName
    } else {
        chat.finderName
    }

    val hasCurrentUserConfirmed = if (isFinder) {
        chat.finderConfirmed
    } else {
        chat.ownerConfirmed
    }

    val isHandoverCompleted =
        chat.handoverStatus == Chat.HANDOVER_COMPLETED

    val canReleaseItem =
        isFinder &&
                chat.chatType == Chat.CLAIM_CHAT &&
                chat.otherUserDeleted &&
                !isHandoverCompleted

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(isHandoverCompleted, showHandoverSheet) {
        if (isHandoverCompleted && showHandoverSheet) {
            performAppHaptic(context)
            showHandoverSheet = false
            showCompletionDialog = true
        }
    }

    fun sendCurrentMessage() {
        if (
            !chat.otherUserDeleted &&
            messageText.isNotBlank() &&
            !isSending
        ) {
            performAppHaptic(context)
            onSendMessage(messageText.trim())
            messageText = ""
        }
    }

    SpartanScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0)
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
            ) {
                ChatTopBar(
                    name = otherPersonName,
                    isOtherUserDeleted = chat.otherUserDeleted,
                    onBack = {
                        performAppHaptic(context)
                        onBack()
                    }
                )

                DiscussionItemCard(chat = chat)

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colors.primary,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }

                    messages.isEmpty() -> {
                        EmptyConversation(
                            modifier = Modifier.weight(1f)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            state = listState,
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 18.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            item {
                                ConversationDateLabel()
                            }

                            items(
                                items = messages,
                                key = { it.messageId }
                            ) { message ->
                                MessageBubble(
                                    message = message,
                                    isMine = message.senderId == currentUserId
                                )
                            }
                        }
                    }
                }

                when {
                    isHandoverCompleted -> {
                        CompletedHandoverBanner()
                    }

                    canReleaseItem -> {
                        ReleaseItemActionCard(
                            isReleasingItem = isReleasingItem,
                            onClick = {
                                performAppHaptic(context)
                                showReleaseDialog = true
                            }
                        )

                        if (!releaseMessage.isNullOrBlank()) {
                            ReleaseSuccessMessage(
                                message = releaseMessage
                            )
                        }
                    }

                    !chat.otherUserDeleted -> {
                        HandoverActionCard(
                            hasCurrentUserConfirmed = hasCurrentUserConfirmed,
                            onClick = {
                                performAppHaptic(context)
                                onStartHandover()
                                showHandoverSheet = true
                            }
                        )
                    }
                }

                MessageComposer(
                    messageText = messageText,
                    onMessageChange = { messageText = it },
                    onSend = { sendCurrentMessage() },
                    isSending = isSending,
                    enabled = !chat.otherUserDeleted
                )
            }
        }
    }

    if (showHandoverSheet && !isHandoverCompleted) {
        HandoverDialog(
            chat = chat,
            isFinder = isFinder,
            hasCurrentUserConfirmed = hasCurrentUserConfirmed,
            isConfirmingHandover = isConfirmingHandover,
            handoverMessage = handoverMessage,
            currentUserId = currentUserId,
            onDismiss = {
                performAppHaptic(context)
                showHandoverSheet = false
            },
            onConfirm = {
                performAppHaptic(context)
                onConfirmHandover()
            }
        )
    }

    if (showReleaseDialog && canReleaseItem) {
        AlertDialog(
            onDismissRequest = {
                if (!isReleasingItem) {
                    showReleaseDialog = false
                }
            },
            containerColor = colors.surface,
            icon = {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = colors.errorContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "↻",
                            color = colors.onErrorContainer,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "Release Claimed Item?",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "The claimant's account has been deleted and the handover is incomplete. Releasing this item will change its status back to Available so other users can claim it. The existing conversation and claim records will be preserved.",
                    color = colors.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(
                    enabled = !isReleasingItem,
                    onClick = {
                        performAppHaptic(context)
                        showReleaseDialog = false
                    }
                ) {
                    Text(
                        text = "Keep Claimed",
                        color = colors.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isReleasingItem,
                    onClick = {
                        performAppHaptic(context)
                        onReleaseItem()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    if (isReleasingItem) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.onError,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Release Item",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        )
    }

    LaunchedEffect(releaseMessage) {
        if (!releaseMessage.isNullOrBlank()) {
            showReleaseDialog = false
        }
    }

    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = {
                performAppHaptic(context)
                showCompletionDialog = false
            },
            containerColor = colors.surface,
            icon = {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = colors.tertiaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✓",
                            color = colors.onTertiaryContainer,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "Item returned!",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Both participants confirmed the handover. This item has been marked as returned.",
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        performAppHaptic(context)
                        showCompletionDialog = false
                    }
                ) {
                    Text(
                        text = "Done",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun ReleaseItemActionCard(
    isReleasingItem: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(
            1.dp,
            colors.error.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        colors.errorContainer,
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↻",
                    color = colors.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Claimant account deleted",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = "You can release this item to make it available again.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = onClick,
                enabled = !isReleasingItem,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 9.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError
                )
            ) {
                if (isReleasingItem) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        color = colors.onError,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Release",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReleaseSuccessMessage(
    message: String
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "✓",
                color = colors.onTertiaryContainer,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.width(9.dp))

            Text(
                text = message,
                color = colors.onTertiaryContainer,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ChatTopBar(
    name: String,
    isOtherUserDeleted: Boolean,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onSurface
                )
            }

            Spacer(Modifier.width(6.dp))

            PersonAvatar(name = name, size = 45.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = name.ifBlank { "Conversation" },
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (isOtherUserDeleted) {
                        "Account Deleted"
                    } else {
                        "SpartanLink conversation"
                    },
                    color = if (isOtherUserDeleted) {
                        colors.error
                    } else {
                        colors.onSurfaceVariant
                    },
                    fontWeight = if (isOtherUserDeleted) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.primary.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "CHAT",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(
                        horizontal = 9.dp,
                        vertical = 6.dp
                    )
                )
            }
        }
    }

    HorizontalDivider(
        color = colors.outlineVariant.copy(alpha = 0.6f)
    )
}

@Composable
private fun PersonAvatar(
    name: String,
    size: Dp
) {
    val colors = MaterialTheme.colorScheme

    val initial = name.trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "?"

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = colors.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun DiscussionItemCard(chat: Chat) {
    val colors = MaterialTheme.colorScheme
    val isFoundItem = chat.chatType == Chat.CLAIM_CHAT

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(
            1.dp,
            colors.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemPhoto(
                base64 = chat.itemPhotoBase64,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(14.dp)),
                requestedSize = 200
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "DISCUSSION ABOUT",
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    text = chat.itemName.ifBlank { "Item Conversation" },
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (isFoundItem) {
                        "Coordinate the return of this found item"
                    } else {
                        "Discuss details about this lost item"
                    },
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = if (isFoundItem) {
                    colors.tertiaryContainer
                } else {
                    colors.primaryContainer
                }
            ) {
                Text(
                    text = if (isFoundItem) "FOUND" else "LOST",
                    color = if (isFoundItem) {
                        colors.onTertiaryContainer
                    } else {
                        colors.onPrimaryContainer
                    },
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 7.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun ConversationDateLabel() {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceVariant.copy(alpha = 0.75f)
        ) {
            Text(
                text = "MESSAGES",
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(
                    horizontal = 13.dp,
                    vertical = 6.dp
                )
            )
        }
    }
}

@Composable
private fun EmptyConversation(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        colors.primaryContainer,
                        RoundedCornerShape(25.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(31.dp)
                )
            }

            Text(
                text = "Start a conversation",
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Send a message to discuss this item.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun MessageBubble(
    message: Message,
    isMine: Boolean
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) {
            Alignment.End
        } else {
            Alignment.Start
        }
    ) {
        if (!isMine && message.senderName.isNotBlank()) {
            Text(
                text = message.senderName,
                modifier = Modifier.padding(
                    start = 5.dp,
                    bottom = 5.dp
                ),
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(0.84f),
            shape = RoundedCornerShape(
                topStart = 19.dp,
                topEnd = 19.dp,
                bottomStart = if (isMine) 19.dp else 5.dp,
                bottomEnd = if (isMine) 5.dp else 19.dp
            ),
            color = if (isMine) {
                colors.primary
            } else {
                colors.surface
            },
            border = if (isMine) {
                null
            } else {
                BorderStroke(
                    1.dp,
                    colors.outlineVariant.copy(alpha = 0.65f)
                )
            },
            shadowElevation = if (isMine) 0.dp else 1.dp
        ) {
            Text(
                text = message.message,
                modifier = Modifier.padding(
                    horizontal = 15.dp,
                    vertical = 12.dp
                ),
                color = if (isMine) {
                    colors.onPrimary
                } else {
                    colors.onSurface
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = formatMessageTime(message.timestamp),
            modifier = Modifier.padding(
                horizontal = 5.dp,
                vertical = 5.dp
            ),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun HandoverActionCard(
    hasCurrentUserConfirmed: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(
            1.dp,
            colors.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        colors.primary.copy(alpha = 0.1f),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↔",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (hasCurrentUserConfirmed) {
                        "Confirmation submitted"
                    } else {
                        "Confirm item handover"
                    },
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = if (hasCurrentUserConfirmed) {
                        "Waiting for the other participant"
                    } else {
                        "Confirm once the item has been exchanged"
                    },
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(onClick = onClick) {
                Text(
                    text = if (hasCurrentUserConfirmed) "View" else "Open",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CompletedHandoverBanner() {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp),
        shape = RoundedCornerShape(15.dp),
        color = colors.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 13.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✓",
                color = colors.onTertiaryContainer,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.width(9.dp))

            Text(
                text = "Item successfully returned",
                color = colors.onTertiaryContainer,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun MessageComposer(
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    enabled: Boolean
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        shadowElevation = 5.dp
    ) {
        Column {
            HorizontalDivider(
                color = colors.outlineVariant.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = onMessageChange,
                    modifier = Modifier.weight(1f),
                    enabled = enabled && !isSending,
                    placeholder = {
                        Text(
                            text = if (enabled) {
                                "Write a message..."
                            } else {
                                "Messaging unavailable — account deleted"
                            },
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    shape = RoundedCornerShape(23.dp),
                    minLines = 1,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        disabledBorderColor = colors.outlineVariant.copy(alpha = 0.5f),
                        focusedContainerColor = colors.surfaceVariant,
                        unfocusedContainerColor = colors.surfaceVariant,
                        disabledContainerColor = colors.surfaceVariant.copy(alpha = 0.5f),
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.primary
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { onSend() }
                    )
                )

                Button(
                    onClick = onSend,
                    enabled = enabled && messageText.isNotBlank() && !isSending,
                    modifier = Modifier.size(50.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        disabledContainerColor = colors.surfaceVariant,
                        disabledContentColor = colors.onSurfaceVariant
                    )
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            color = colors.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HandoverDialog(
    chat: Chat,
    isFinder: Boolean,
    hasCurrentUserConfirmed: Boolean,
    isConfirmingHandover: Boolean,
    handoverMessage: String?,
    currentUserId: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Confirm Handover",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )

                        Text(
                            text = "Both participants must confirm.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    color = colors.primary.copy(alpha = 0.08f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ITEM",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = chat.itemName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (chat.chatType == Chat.CLAIM_CHAT) {
                                "Found item"
                            } else {
                                "Lost item"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primary
                        )
                    }
                }

                HandoverParticipantRow(
                    role = if (isFinder) "Finder (You)" else "Finder",
                    name = chat.finderName,
                    isConfirmed = chat.finderConfirmed
                )

                HandoverParticipantRow(
                    role = if (!isFinder) "Owner (You)" else "Owner",
                    name = chat.ownerName,
                    isConfirmed = chat.ownerConfirmed
                )

                Text(
                    text = if (hasCurrentUserConfirmed) {
                        "You have confirmed. Waiting for the other participant."
                    } else {
                        "Confirm only when the item has physically been handed over. The item will be marked Returned after both participants confirm."
                    },
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                if (!handoverMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp),
                        color = colors.errorContainer
                    ) {
                        Text(
                            text = handoverMessage,
                            modifier = Modifier.padding(11.dp),
                            color = colors.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Button(
                    onClick = onConfirm,
                    enabled = !hasCurrentUserConfirmed &&
                            !isConfirmingHandover &&
                            currentUserId != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        disabledContainerColor = colors.surfaceVariant,
                        disabledContentColor = colors.onSurfaceVariant
                    )
                ) {
                    if (isConfirmingHandover) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colors.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (hasCurrentUserConfirmed) {
                                "You already confirmed"
                            } else {
                                "Confirm Handover"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HandoverParticipantRow(
    role: String,
    name: String,
    isConfirmed: Boolean
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PersonAvatar(
                name = name,
                size = 42.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = role,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )

                Text(
                    text = name.ifBlank { "Participant" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                Text(
                    text = if (isConfirmed) {
                        "Confirmed"
                    } else {
                        "Not yet confirmed"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isConfirmed) {
                        colors.tertiary
                    } else {
                        ChatWarning
                    }
                )
            }

            Surface(
                modifier = Modifier.size(29.dp),
                shape = CircleShape,
                color = if (isConfirmed) {
                    colors.tertiary
                } else {
                    colors.surface
                },
                border = if (isConfirmed) {
                    null
                } else {
                    BorderStroke(1.5.dp, colors.outline)
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isConfirmed) {
                        Text(
                            text = "✓",
                            color = colors.onTertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun formatMessageTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""

    return SimpleDateFormat(
        "h:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
