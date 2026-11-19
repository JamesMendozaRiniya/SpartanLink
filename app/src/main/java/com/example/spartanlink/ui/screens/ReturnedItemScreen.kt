package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Chat
import com.example.spartanlink.data.model.Item
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ReturnedBackground = Color(0xFFF7F7F8)
private val ReturnedWhite = Color.White
private val ReturnedRed = Color(0xFFC8102E)
private val ReturnedNavy = Color(0xFF17243A)
private val ReturnedMuted = Color(0xFF777777)
private val ReturnedBorder = Color(0xFFE1E3E8)
private val ReturnedGreen = Color(0xFF168A45)
private val ReturnedGreenBackground = Color(0xFFE8F5EC)
private val ReturnedPlaceholder = Color(0xFFE5E7EF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnedItemsScreen(
    items: List<Item>,
    completedChats: List<Chat>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onChatClick: (String) -> Unit
) {
    val returnedChats = completedChats
        .filter { it.handoverStatus == Chat.HANDOVER_COMPLETED }
        .sortedByDescending { it.completedAt ?: 0L }

    val itemsById = items.associateBy { it.itemId }

    Scaffold(
        containerColor = ReturnedBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Returned Items History",
                        color = ReturnedNavy,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ReturnedRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ReturnedWhite,
                    titleContentColor = ReturnedNavy
                )
            )
        }
    ) { paddingValues ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ReturnedRed)
                }
            }

            returnedChats.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(72.dp),
                            shape = CircleShape,
                            color = Color(0xFFFBE9EB)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "📦",
                                    style = androidx.compose.material3.MaterialTheme.typography.displaySmall
                                )
                            }
                        }

                        Text(
                            text = "No Returned Items Yet",
                            color = ReturnedNavy,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Items will appear here once both users confirm that the handover is complete.",
                            color = ReturnedMuted,
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Successfully returned items",
                            color = ReturnedMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(
                        items = returnedChats,
                        key = { it.chatId }
                    ) { chat ->
                        val returnedItem = itemsById[chat.itemId]

                        ReturnedItemCard(
                            chat = chat,
                            item = returnedItem,
                            onClick = {
                                onChatClick(chat.chatId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnedItemCard(
    chat: Chat,
    item: Item?,
    onClick: () -> Unit
) {
    val returnedDate = chat.completedAt?.let { timestamp ->
        SimpleDateFormat(
            "MMM dd, yyyy",
            Locale.getDefault()
        ).format(Date(timestamp))
    } ?: "Date unavailable"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ReturnedWhite
        ),
        border = BorderStroke(1.dp, ReturnedBorder),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ReturnedPlaceholder),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📦",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item?.itemName?.takeIf { it.isNotBlank() }
                            ?: chat.itemName.ifBlank { "Returned Item" },
                        color = ReturnedNavy,
                        fontWeight = FontWeight.Bold,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = item?.itemType ?: "Item",
                        color = ReturnedMuted,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Returned on $returnedDate",
                        color = ReturnedMuted,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
            }

            HorizontalDivider(color = ReturnedBorder)

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Finder: ${chat.finderName.ifBlank { "Unknown" }}",
                    color = ReturnedNavy,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Owner: ${chat.ownerName.ifBlank { "Unknown" }}",
                    color = ReturnedNavy,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }

            Surface(
                color = ReturnedGreenBackground,
                shape = RoundedCornerShape(50.dp)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = ReturnedGreen,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = "Handover Completed",
                        color = ReturnedGreen,
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Tap to view conversation",
                color = ReturnedRed,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall
            )
        }
    }
}
