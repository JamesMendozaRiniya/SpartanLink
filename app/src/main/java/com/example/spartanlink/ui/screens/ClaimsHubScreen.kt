package com.example.spartanlink.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.ui.theme.SpartanRed

private val HubGreen = Color(0xFF25834A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimsHubScreen(
    receivedClaims: List<Claim>,
    submittedClaims: List<Claim>,
    chats: List<Chat>,
    isLoading: Boolean,
    onManageClaims: (String) -> Unit,
    onMessageClaimant: (Claim) -> Unit,
    onChatClick: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf("Claims", "Messages", "Returned")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Claims & Messages",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = SpartanRed
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) {
                                    SpartanRed
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontWeight = if (selectedTab == index) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                }
                            )
                        }
                    )
                }
            }

            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = SpartanRed)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                when (selectedTab) {
                    0 -> ClaimsTab(
                        receivedClaims = receivedClaims,
                        submittedClaims = submittedClaims,
                        onManageClaims = onManageClaims,
                        onMessageClaimant = onMessageClaimant
                    )

                    1 -> MessagesTab(
                        chats = chats.filter {
                            it.handoverStatus != Chat.HANDOVER_COMPLETED
                        },
                        onChatClick = onChatClick
                    )

                    2 -> ReturnedTab(
                        chats = chats.filter {
                            it.handoverStatus == Chat.HANDOVER_COMPLETED
                        },
                        onChatClick = onChatClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ClaimsTab(
    receivedClaims: List<Claim>,
    submittedClaims: List<Claim>,
    onManageClaims: (String) -> Unit,
    onMessageClaimant: (Claim) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeading("Claims Received")
        }

        if (receivedClaims.isEmpty()) {
            item {
                EmptyMessage("You haven't received any claims yet.")
            }
        } else {
            items(
                items = receivedClaims,
                key = { it.claimId }
            ) { claim ->
                ClaimCard(
                    claim = claim,
                    subtitle = "From: ${claim.claimantName}",
                    actionLabel = "Manage Claims",
                    onAction = {
                        onManageClaims(claim.itemId)
                    },
                    secondaryLabel = "Message",
                    onSecondaryAction = {
                        onMessageClaimant(claim)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeading("Claims Submitted")
        }

        if (submittedClaims.isEmpty()) {
            item {
                EmptyMessage("You haven't submitted any claims yet.")
            }
        } else {
            items(
                items = submittedClaims,
                key = { it.claimId }
            ) { claim ->
                ClaimCard(
                    claim = claim,
                    subtitle = "Your claim",
                    actionLabel = null,
                    onAction = {}
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MessagesTab(
    chats: List<Chat>,
    onChatClick: (String) -> Unit
) {
    if (chats.isEmpty()) {
        EmptyMessage("No conversations yet.")
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = chats,
                key = { it.chatId }
            ) { chat ->
                ConversationCard(
                    chat = chat,
                    onClick = { onChatClick(chat.chatId) }
                )
            }
        }
    }
}

@Composable
private fun ReturnedTab(
    chats: List<Chat>,
    onChatClick: (String) -> Unit
) {
    if (chats.isEmpty()) {
        EmptyMessage("No completed handovers yet.")
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = chats,
                key = { it.chatId }
            ) { chat ->
                ConversationCard(
                    chat = chat,
                    isReturned = true,
                    onClick = { onChatClick(chat.chatId) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
    )
}

@Composable
private fun EmptyMessage(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ClaimCard(
    claim: Claim,
    subtitle: String,
    actionLabel: String?,
    onAction: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryAction: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = claim.itemName,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            if (claim.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = claim.description,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Status: ${claim.status}",
                color = when (claim.status) {
                    Claim.APPROVED -> MaterialTheme.colorScheme.tertiary
                    Claim.REJECTED -> MaterialTheme.colorScheme.error
                    else -> Color(0xFFB7791F)
                },
                fontWeight = FontWeight.SemiBold
            )

            if (actionLabel != null || secondaryLabel != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (actionLabel != null) {
                        Button(
                            onClick = onAction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpartanRed,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = actionLabel,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (secondaryLabel != null) {
                        Button(
                            onClick = onSecondaryAction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = secondaryLabel,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationCard(
    chat: Chat,
    isReturned: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = chat.itemName.ifBlank {
                    "Item Conversation"
                },
                color = SpartanRed,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${chat.finderName} and ${chat.ownerName}",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = if (chat.lastMessage.isBlank()) {
                    "Open conversation"
                } else {
                    chat.lastMessage
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                style = MaterialTheme.typography.bodyMedium
            )

            if (isReturned) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "✓ Handover Completed",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
