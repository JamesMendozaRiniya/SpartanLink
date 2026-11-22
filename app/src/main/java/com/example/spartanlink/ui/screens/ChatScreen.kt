
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Message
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
    onConfirmHandover: () -> Unit = onStartHandover
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    var messageText by remember { mutableStateOf("") }
    var showHandoverSheet by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val otherPersonName = if (currentUserId == chat.finderId) {
        chat.ownerName
    } else {
        chat.finderName
    }

    val isFinder = currentUserId == chat.finderId

    val hasCurrentUserConfirmed = if (isFinder) {
        chat.finderConfirmed
    } else {
        chat.ownerConfirmed
    }

    val isHandoverCompleted =
        chat.handoverStatus == Chat.HANDOVER_COMPLETED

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
        if (messageText.isNotBlank() && !isSending) {
            performAppHaptic(context)
            onSendMessage(messageText.trim())
            messageText = ""
        }
    }

    SpartanScreenBackground {
        Scaffold(
            containerColor = Color.Transparent
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
            ) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.surface,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                performAppHaptic(context)
                                onBack()
                            },
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.onSurface
                            )
                        }

                        Spacer(Modifier.width(5.dp))

                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = colors.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = otherPersonName.trim()
                                        .firstOrNull()?.uppercase() ?: "?",
                                    color = colors.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = otherPersonName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                                maxLines = 1
                            )

                            Spacer(Modifier.height(2.dp))

                            Text(
                                text = "SpartanLink conversation",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.65f)
                )


                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface,
                    border = BorderStroke(
                        1.dp,
                        colors.outlineVariant.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = colors.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "S",
                                    color = colors.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = "DISCUSSION ABOUT",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(3.dp))

                            Text(
                                text = chat.itemName,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = colors.primaryContainer
                        ) {
                            Text(
                                text = if (chat.chatType == Chat.CLAIM_CHAT) {
                                    "Found"
                                } else {
                                    "Lost"
                                },
                                modifier = Modifier.padding(
                                    horizontal = 13.dp,
                                    vertical = 7.dp
                                ),
                                color = colors.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }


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
                                strokeWidth = 3.dp
                            )
                        }
                    }

                    messages.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(64.dp),
                                    shape = CircleShape,
                                    color = colors.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            tint = colors.onPrimaryContainer,
                                            modifier = Modifier.size(27.dp)
                                        )
                                    }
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

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            state = listState,
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 14.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = messages,
                                key = { it.messageId }
                            ) { message ->

                                val isMine =
                                    message.senderId == currentUserId

                                MessageBubble(
                                    message = message,
                                    isMine = isMine
                                )
                            }
                        }
                    }
                }


                if (!isHandoverCompleted) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(
                            1.dp,
                            colors.outlineVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        OutlinedButton(
                            onClick = {
                                performAppHaptic(context)
                                onStartHandover()
                                showHandoverSheet = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.dp, Color.Transparent),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.primary
                            )
                        ) {
                            Text(
                                text = "Start Handover",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        shape = RoundedCornerShape(13.dp),
                        color = colors.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "✓  Item successfully returned",
                                color = colors.onTertiaryContainer,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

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
                                onValueChange = { messageText = it },
                                modifier = Modifier.weight(1f),
                                placeholder = {
                                    Text(
                                        text = "Write a message...",
                                        color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                shape = RoundedCornerShape(24.dp),
                                minLines = 1,
                                maxLines = 4,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.outlineVariant,
                                    focusedContainerColor = colors.surfaceVariant,
                                    unfocusedContainerColor = colors.surfaceVariant,
                                    focusedTextColor = colors.onSurface,
                                    unfocusedTextColor = colors.onSurface,
                                    cursorColor = colors.primary
                                ),
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Send
                                ),
                                keyboardActions = KeyboardActions(
                                    onSend = { sendCurrentMessage() }
                                )
                            )

                            Button(
                                onClick = { sendCurrentMessage() },
                                enabled = messageText.isNotBlank() && !isSending,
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
        }
    }

    if (showHandoverSheet && !isHandoverCompleted) {
        Dialog(
            onDismissRequest = {
                performAppHaptic(context)
                showHandoverSheet = false
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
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

                        IconButton(
                            onClick = {
                                performAppHaptic(context)
                                showHandoverSheet = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = "ITEM",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(4.dp))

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
                            "Confirm only when the item has been handed over. The item will be marked Returned after both participants confirm."
                        },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (!handoverMessage.isNullOrBlank()) {
                        Text(
                            text = handoverMessage,
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            performAppHaptic(context)
                            onConfirmHandover()
                        },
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


    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = {
                performAppHaptic(context)
                showCompletionDialog = false
            },
            containerColor = colors.surface,
            icon = {
                Surface(
                    modifier = Modifier.size(62.dp),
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
        Surface(
            modifier = Modifier.fillMaxWidth(0.84f),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 5.dp,
                bottomEnd = if (isMine) 5.dp else 18.dp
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
                    colors.outlineVariant.copy(alpha = 0.7f)
                )
            }
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 15.dp,
                    vertical = 11.dp
                )
            ) {
                if (!isMine) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )

                    Spacer(Modifier.height(5.dp))
                }

                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMine) {
                        colors.onPrimary
                    } else {
                        colors.onSurface
                    }
                )
            }
        }

        Text(
            text = formatMessageTime(message.timestamp),
            modifier = Modifier.padding(
                horizontal = 5.dp,
                vertical = 4.dp
            ),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
    }
}

private fun formatMessageTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""

    return SimpleDateFormat(
        "h:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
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
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = colors.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = name.trim()
                            .firstOrNull()?.uppercase() ?: "?",
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = role,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )

                Text(
                    text = name,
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
                modifier = Modifier.size(27.dp),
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
