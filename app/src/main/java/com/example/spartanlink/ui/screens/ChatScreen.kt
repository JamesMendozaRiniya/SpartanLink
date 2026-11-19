package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Message
import com.example.spartanlink.ui.components.ScreenTitleBar
import com.example.spartanlink.ui.theme.BorderGray
import com.example.spartanlink.ui.theme.MutedText
import com.example.spartanlink.ui.theme.ScreenBackground
import com.example.spartanlink.ui.theme.SpartanNavy
import com.example.spartanlink.ui.theme.SpartanRed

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

    // Show the success popup only when the handover completes
    // while the handover panel is open.
    LaunchedEffect(isHandoverCompleted, showHandoverSheet) {
        if (isHandoverCompleted && showHandoverSheet) {
            showHandoverSheet = false
            showCompletionDialog = true
        }
    }

    Scaffold(
        containerColor = ScreenBackground
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            ScreenTitleBar(
                title = otherPersonName,
                onBack = onBack
            )

            // Item information
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "About this item",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedText
                    )

                    Text(
                        text = chat.itemName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SpartanNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Conversation messages
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = SpartanRed
                        )
                    }
                }

                messages.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No messages yet. Start the conversation!",
                            color = MutedText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = messages,
                            key = { it.messageId }
                        ) { message ->

                            val isMine =
                                message.senderId == currentUserId

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) {
                                    Arrangement.End
                                } else {
                                    Arrangement.Start
                                }
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(0.82f),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isMine) {
                                        SpartanNavy
                                    } else {
                                        Color.White
                                    },
                                    border = if (isMine) {
                                        null
                                    } else {
                                        BorderStroke(1.dp, BorderGray)
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (isMine) {
                                                "You"
                                            } else {
                                                message.senderName
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMine) {
                                                Color.White.copy(alpha = 0.75f)
                                            } else {
                                                MutedText
                                            }
                                        )

                                        Spacer(
                                            modifier = Modifier.height(4.dp)
                                        )

                                        Text(
                                            text = message.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isMine) {
                                                Color.White
                                            } else {
                                                SpartanNavy
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Start Handover button above the message input
            if (!isHandoverCompleted) {
                Button(
                    onClick = {
                        onStartHandover()
                        showHandoverSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = SpartanRed
                    ),
                    border = BorderStroke(1.dp, SpartanRed)
                ) {
                    Text(
                        text = "Start Handover with $otherPersonName",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text(
                    text = "Handover completed • Item returned",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    color = Color(0xFF168A45),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Message input and send button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text("Type a message...")
                    },
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (messageText.isNotBlank() && !isSending) {
                                onSendMessage(messageText.trim())
                                messageText = ""
                            }
                        }
                    )
                )

                Button(
                    onClick = {
                        if (messageText.isNotBlank() && !isSending) {
                            onSendMessage(messageText.trim())
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank() && !isSending,
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpartanRed
                    )
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Send")
                    }
                }
            }
        }
    }

    // Handover bottom sheet
    if (showHandoverSheet && !isHandoverCompleted) {
        Dialog(
            onDismissRequest = {
                showHandoverSheet = false
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp
                    ),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Handover",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = SpartanNavy
                            )

                            Button(
                                onClick = {
                                    showHandoverSheet = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = SpartanNavy
                                )
                            ) {
                                Text("✕")
                            }
                        }

                        // Item details
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = chat.itemName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SpartanNavy
                                )

                                Text(
                                    text = if (chat.chatType == Chat.CLAIM_CHAT) {
                                        "Found item"
                                    } else {
                                        "Lost item"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF168A45)
                                )
                            }
                        }

                        // Finder status
                        HandoverParticipantRow(
                            role = if (isFinder) "Finder (You)" else "Finder",
                            name = chat.finderName,
                            isConfirmed = chat.finderConfirmed
                        )

                        // Owner status
                        HandoverParticipantRow(
                            role = if (!isFinder) "Owner (You)" else "Owner",
                            name = chat.ownerName,
                            isConfirmed = chat.ownerConfirmed
                        )

                        Text(
                            text = if (hasCurrentUserConfirmed) {
                                "You confirmed. Waiting for the other participant to confirm."
                            } else {
                                "Both of you must confirm. The item is marked Returned once both confirm."
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = MutedText,
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (!handoverMessage.isNullOrBlank()) {
                            Text(
                                text = handoverMessage,
                                color = SpartanNavy,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = onConfirmHandover,
                            enabled = !hasCurrentUserConfirmed &&
                                    !isConfirmingHandover &&
                                    currentUserId != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpartanRed,
                                disabledContainerColor = Color(0xFFD6DCE5),
                                disabledContentColor = SpartanNavy
                            )
                        ) {
                            if (isConfirmingHandover) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (hasCurrentUserConfirmed) {
                                        "You confirmed"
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
    }

    // Completion success popup
    if (showCompletionDialog) {
        Dialog(
            onDismissRequest = {
                showCompletionDialog = false
            }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF159B50)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = "Item returned!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF168A45)
                    )

                    Text(
                        text = "Both of you confirmed the handover.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )

                    Button(
                        onClick = {
                            showCompletionDialog = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpartanRed
                        )
                    ) {
                        Text(
                            text = "Done",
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(50),
                color = Color(0xFFE6EAF2)
            ) {}

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = role,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )

                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = SpartanNavy
                )

                Text(
                    text = if (isConfirmed) "Confirmed" else "Not yet confirmed",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isConfirmed) {
                        Color(0xFF168A45)
                    } else {
                        Color(0xFFB7791F)
                    }
                )
            }

            Surface(
                modifier = Modifier.size(26.dp),
                shape = RoundedCornerShape(50),
                color = if (isConfirmed) {
                    Color(0xFF159B50)
                } else {
                    Color.White
                },
                border = if (isConfirmed) {
                    null
                } else {
                    BorderStroke(1.5.dp, Color(0xFFB8C4D8))
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (isConfirmed) {
                        Text(
                            text = "✓",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
