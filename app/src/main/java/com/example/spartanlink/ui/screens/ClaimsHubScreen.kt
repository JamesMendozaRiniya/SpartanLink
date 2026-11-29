package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.ui.components.ConnectionBanner
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.ScreenHeader
import com.example.spartanlink.ui.components.SpartanScreenBackground

@Composable
fun ClaimsHubScreen(
    receivedClaims: List<Claim>,
    submittedClaims: List<Claim>,
    chats: List<Chat>,
    currentUserId: String,
    isLoading: Boolean,
    onManageClaims: (String) -> Unit,
    onMessageClaimant: (Claim) -> Unit,
    onChatClick: (String) -> Unit,
    onBack: () -> Unit = {},
    initialSelectedTab: Int = 0
) {
    var selectedTab by remember(initialSelectedTab) {
        mutableIntStateOf(initialSelectedTab.coerceIn(0, 2))
    }

    val colors = MaterialTheme.colorScheme

    val userChats = if (currentUserId.isBlank()) {
        emptyList()
    } else {
        chats.filter { currentUserId in it.participantIds }
    }

    val activeChats = userChats.filter {
        it.handoverStatus != Chat.HANDOVER_COMPLETED
    }

    val returnedChats = userChats.filter {
        it.handoverStatus == Chat.HANDOVER_COMPLETED
    }

    val tabs = listOf(
        "Claims" to (receivedClaims.size + submittedClaims.size),
        "Messages" to activeChats.size,
        "Returned" to returnedChats.size
    )

    SpartanScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Spacer(Modifier.height(12.dp))

                ScreenHeader(
                    title = "Claims & Messages",
                    subtitle = "Manage your activity",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(Modifier.height(8.dp))
                ConnectionBanner()
                Spacer(Modifier.height(10.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    containerColor = Color.Transparent,
                    contentColor = colors.primary,
                    divider = {
                        HorizontalDivider(
                            color = colors.outline.copy(alpha = 0.25f),
                            thickness = 0.7.dp
                        )
                    },
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentSize(Alignment.BottomStart)
                                    .offset(x = tabPositions[selectedTab].left)
                                    .width(tabPositions[selectedTab].width)
                                    .height(3.dp)
                                    .background(
                                        colors.primary,
                                        RoundedCornerShape(
                                            topStart = 3.dp,
                                            topEnd = 3.dp
                                        )
                                    )
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, tab ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            selectedContentColor = colors.primary,
                            unselectedContentColor = colors.onSurfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 4.dp,
                                    vertical = 14.dp
                                ),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tab.first,
                                    fontWeight = if (selectedTab == index) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Medium
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )

                                Spacer(Modifier.width(6.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = if (selectedTab == index) {
                                        colors.primary.copy(alpha = 0.12f)
                                    } else {
                                        colors.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = tab.second.toString(),
                                        modifier = Modifier.padding(
                                            horizontal = 7.dp,
                                            vertical = 3.dp
                                        ),
                                        color = if (selectedTab == index) {
                                            colors.primary
                                        } else {
                                            colors.onSurfaceVariant
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (isLoading) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = colors.primary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Loading your activity...",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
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
                                chats = activeChats,
                                onChatClick = onChatClick
                            )

                            2 -> ReturnedTab(
                                chats = returnedChats,
                                onChatClick = onChatClick
                            )
                        }
                    }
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
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeading(
                title = "Claims Received",
                subtitle = "People claiming items you posted",
                count = receivedClaims.size
            )
        }

        if (receivedClaims.isEmpty()) {
            item {
                EmptyMessage(
                    symbol = "IN",
                    title = "No claims received",
                    message = "When someone claims one of your posted items, their request will appear here."
                )
            }
        } else {
            items(receivedClaims, key = { it.claimId }) { claim ->
                ClaimCard(
                    claim = claim,
                    subtitle = "From: ${claim.claimantName}",
                    actionLabel = "Manage Claim",
                    onAction = { onManageClaims(claim.itemId) },
                    secondaryLabel = "Message",
                    onSecondaryAction = { onMessageClaimant(claim) }
                )
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(14.dp))
            SectionHeading(
                title = "Claims Submitted",
                subtitle = "Requests you have sent",
                count = submittedClaims.size
            )
        }

        if (submittedClaims.isEmpty()) {
            item {
                EmptyMessage(
                    symbol = "OUT",
                    title = "No submitted claims",
                    message = "Items you submit a claim for will appear here so you can track their status."
                )
            }
        } else {
            items(submittedClaims, key = { it.claimId }) { claim ->
                ClaimCard(
                    claim = claim,
                    subtitle = "Your claim",
                    actionLabel = null,
                    onAction = {}
                )
            }
        }
    }
}

@Composable
private fun MessagesTab(
    chats: List<Chat>,
    onChatClick: (String) -> Unit
) {
    if (chats.isEmpty()) {
        EmptyMessage(
            symbol = "CHAT",
            title = "No conversations yet",
            message = "Your conversations with other students will appear here when you discuss a lost or found item."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeading(
                    title = "Your Conversations",
                    subtitle = "Pick up where you left off",
                    count = chats.size
                )
            }

            items(chats, key = { it.chatId }) { chat ->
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
        EmptyMessage(
            symbol = "DONE",
            title = "No returned items yet",
            message = "Once both participants confirm a handover, the completed item conversation will be saved here."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ReturnedOverviewCard(count = chats.size)
                Spacer(Modifier.height(6.dp))
                SectionHeading(
                    title = "Handover History",
                    subtitle = "Your successfully completed exchanges",
                    count = chats.size
                )
            }

            items(chats, key = { it.chatId }) { chat ->
                ReturnedConversationCard(
                    chat = chat,
                    onClick = { onChatClick(chat.chatId) }
                )
            }
        }
    }
}

@Composable
private fun ReturnedOverviewCard(count: Int) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.tertiary.copy(alpha = 0.09f)
        ),
        border = BorderStroke(
            1.dp,
            colors.tertiary.copy(alpha = 0.2f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(colors.tertiary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DONE",
                    color = colors.tertiary,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Successful handovers",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Items reunited with their owners",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = count.toString(),
                color = colors.tertiary,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String,
    count: Int
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 5.dp, bottom = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceVariant
            ) {
                Text(
                    text = count.toString(),
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 6.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun EmptyMessage(
    symbol: String,
    title: String,
    message: String
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colors.surface,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 22.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .background(
                        color = colors.primary.copy(alpha = 0.09f),
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = symbol,
                    color = colors.primary,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = message,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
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
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = claim.itemName,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.width(8.dp))
                ClaimStatusBadge(status = claim.status)
            }

            if (claim.description.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = claim.description,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (actionLabel != null || secondaryLabel != null) {
                Spacer(Modifier.height(15.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (actionLabel != null) {
                        Button(
                            onClick = onAction,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 11.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text(
                                text = actionLabel,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (secondaryLabel != null) {
                        OutlinedButton(
                            onClick = onSecondaryAction,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 11.dp
                            ),
                            border = BorderStroke(1.dp, colors.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.onSurface
                            )
                        ) {
                            Text(
                                text = secondaryLabel,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClaimStatusBadge(status: String) {
    val colors = MaterialTheme.colorScheme

    val (backgroundColor, textColor, label) = when (status) {
        Claim.APPROVED -> Triple(
            colors.tertiary.copy(alpha = 0.13f),
            colors.tertiary,
            "Approved"
        )

        Claim.REJECTED -> Triple(
            colors.error.copy(alpha = 0.12f),
            colors.error,
            "Rejected"
        )

        else -> Triple(
            colors.surfaceVariant,
            colors.onSurfaceVariant,
            status.ifBlank { "Pending" }
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor
    ) {
        Text(
            text = label,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 6.dp
            )
        )
    }
}

@Composable
private fun ConversationCard(
    chat: Chat,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemPhoto(
                    base64 = chat.itemPhotoBase64,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    requestedSize = 200
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = chat.itemName.ifBlank { "Item Conversation" },
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = conversationParticipants(chat),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Active",
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.6f))
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LATEST MESSAGE",
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = chat.lastMessage.ifBlank {
                            "No messages yet. Start a conversation."
                        },
                        color = colors.onSurface,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))
                Text(
                    text = "›",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}

@Composable
private fun ReturnedConversationCard(
    chat: Chat,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(
            1.dp,
            colors.tertiary.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemPhoto(
                    base64 = chat.itemPhotoBase64,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    requestedSize = 200
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = chat.itemName.ifBlank { "Returned Item" },
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = conversationParticipants(chat),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp),
                color = colors.tertiary.copy(alpha = 0.09f)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 12.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                colors.tertiary.copy(alpha = 0.15f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            color = colors.tertiary,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Handover Completed",
                            color = colors.tertiary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Both participants confirmed the return",
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = "View ›",
                        color = colors.tertiary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (chat.lastMessage.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = chat.lastMessage,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun conversationParticipants(chat: Chat): String {
    val finder = chat.finderName.ifBlank { "Finder" }
    val owner = chat.ownerName.ifBlank { "Claimant" }
    return "$finder  ·  $owner"
}
