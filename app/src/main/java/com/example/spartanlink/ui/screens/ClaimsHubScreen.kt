
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.spartanlink.ui.components.ScreenHeader
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.ConnectionBanner

@Composable
fun ClaimsHubScreen(
    receivedClaims: List<Claim>,
    submittedClaims: List<Claim>,
    chats: List<Chat>,
    isLoading: Boolean,
    onManageClaims: (String) -> Unit,
    onMessageClaimant: (Claim) -> Unit,
    onChatClick: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val colors = MaterialTheme.colorScheme

    val activeChats = chats.filter {
        it.handoverStatus != Chat.HANDOVER_COMPLETED
    }

    val returnedChats = chats.filter {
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

                Spacer(Modifier.height(8.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    containerColor = Color.Transparent,
                    contentColor = colors.primary,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(
                                positions[selectedTab]
                            ),
                            color = colors.primary,
                            height = 2.dp
                        )
                    },
                    divider = {
                        HorizontalDivider(
                            color = colors.outline.copy(alpha = 0.35f),
                            thickness = 0.7.dp
                        )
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
                                    vertical = 13.dp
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

                                Spacer(Modifier.size(6.dp))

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
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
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
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = 28.dp
        ),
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
                    title = "No claims received",
                    message = "When someone claims one of your posted items, their request will appear here."
                )
            }
        } else {
            items(
                items = receivedClaims,
                key = { it.claimId }
            ) { claim ->
                ClaimCard(
                    claim = claim,
                    subtitle = "From: ${claim.claimantName}",
                    actionLabel = "Manage Claim",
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
            Spacer(Modifier.height(8.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )

            Spacer(Modifier.height(12.dp))

            SectionHeading(
                title = "Claims Submitted",
                subtitle = "Requests you have sent",
                count = submittedClaims.size
            )
        }

        if (submittedClaims.isEmpty()) {
            item {
                EmptyMessage(
                    title = "No submitted claims",
                    message = "Items you submit a claim for will appear here so you can track their status."
                )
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
    }
}


@Composable
private fun MessagesTab(
    chats: List<Chat>,
    onChatClick: (String) -> Unit
) {
    if (chats.isEmpty()) {
        EmptyMessage(
            title = "No conversations yet",
            message = "Your conversations with other students will appear here."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeading(
                    title = "Your Conversations",
                    subtitle = "Continue discussing your items",
                    count = chats.size
                )
            }

            items(
                items = chats,
                key = { it.chatId }
            ) { chat ->
                ConversationCard(
                    chat = chat,
                    onClick = {
                        onChatClick(chat.chatId)
                    }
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
            title = "No returned items yet",
            message = "Items successfully handed back to their owners will appear here."
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeading(
                    title = "Returned Items",
                    subtitle = "Your successfully completed handovers",
                    count = chats.size
                )
            }

            items(
                items = chats,
                key = { it.chatId }
            ) { chat ->
                ConversationCard(
                    chat = chat,
                    isReturned = true,
                    onClick = {
                        onChatClick(chat.chatId)
                    }
                )
            }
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
            .padding(top = 6.dp, bottom = 4.dp)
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
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(
                    horizontal = 22.dp,
                    vertical = 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(
                        color = colors.primary.copy(alpha = 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "—",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(Modifier.height(15.dp))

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
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(
            1.dp,
            colors.outline.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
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

                Spacer(Modifier.size(8.dp))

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
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 10.dp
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
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 10.dp
                            ),
                            border = BorderStroke(
                                1.dp,
                                colors.outline
                            ),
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
            colors.tertiary.copy(alpha = 0.14f),
            colors.tertiary,
            "Approved"
        )

        Claim.REJECTED -> Triple(
            colors.error.copy(alpha = 0.13f),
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
    isReturned: Boolean = false,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val accentColor = if (isReturned) {
        colors.tertiary
    } else {
        colors.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(
            1.dp,
            colors.outline.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isReturned) "✓" else "M",
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(Modifier.size(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = chat.itemName.ifBlank {
                            "Item Conversation"
                        },
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${chat.finderName} and ${chat.ownerName}",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.size(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isReturned) "Returned" else "Active",
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Spacer(Modifier.height(13.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(11.dp),
                color = colors.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            chat.lastMessage.isNotBlank() -> chat.lastMessage
                            isReturned -> "View completed conversation"
                            else -> "No messages yet. Start a conversation."
                        },
                        modifier = Modifier.weight(1f),
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.size(8.dp))

                    Text(
                        text = "›",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            if (isReturned) {
                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                color = colors.tertiary,
                                shape = CircleShape
                            )
                    )

                    Spacer(Modifier.size(7.dp))

                    Text(
                        text = "Handover successfully completed",
                        color = colors.tertiary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
