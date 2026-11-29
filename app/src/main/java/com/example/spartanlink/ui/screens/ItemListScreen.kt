package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.DateRange
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.data.model.ItemFilters
import com.example.spartanlink.ui.components.ConnectionBanner
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.ScreenHeader
import com.example.spartanlink.ui.components.SpartanButton
import com.example.spartanlink.ui.components.SpartanOutlinedButton
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.StatusBadge
import com.example.spartanlink.ui.components.TypeBadge
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.ui.components.rememberMessageHost
import com.example.spartanlink.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ItemListScreen(
    userName: String,
    items: List<Item>,
    totalItems: Int,
    isLoading: Boolean,
    loadError: String?,
    filters: ItemFilters,
    onFiltersChange: (ItemFilters) -> Unit,
    onItemClick: (Item) -> Unit,
    onCreateClick: () -> Unit,
    onRetry: () -> Unit,
    onSettingsClick: (() -> Unit)? = null,
    snackbarMessage: String? = null,
    onSnackbarShown: () -> Unit = {},
    onReturnedHistoryClick: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    onNotificationsClick: (() -> Unit)? = null
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    val snackbarHostState = rememberMessageHost(
        snackbarMessage,
        onSnackbarShown
    )

    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    SpartanScreenBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        performAppHaptic(context)
                        onCreateClick()
                    },
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Report Item",
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Clean Home Header
                ScreenHeader(
                    title = if (userName.isBlank()) {
                        "Hello!"
                    } else {
                        "Hello, $userName!"
                    },
                    subtitle = "Find belongings reported around campus.",
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (onNotificationsClick != null) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotificationCount > 0) {
                                            Badge(
                                                containerColor = colorScheme.primary
                                            ) {
                                                Text(
                                                    text = if (unreadNotificationCount > 99) {
                                                        "99+"
                                                    } else {
                                                        unreadNotificationCount.toString()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Surface(
                                        onClick = {
                                            performAppHaptic(context)
                                            onNotificationsClick()
                                        },
                                        modifier = Modifier.size(42.dp),
                                        shape = CircleShape,
                                        color = colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            colorScheme.outline
                                        )
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Notifications,
                                                contentDescription = "Notifications",
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (onSettingsClick != null) {
                                Surface(
                                    onClick = {
                                        performAppHaptic(context)
                                        onSettingsClick()
                                    },
                                    modifier = Modifier.size(42.dp),
                                    shape = CircleShape,
                                    color = colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        colorScheme.outline
                                    )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = "Settings",
                                            tint = colorScheme.onSurface,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                )

                ConnectionBanner()

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = {
                        performAppHaptic(context)
                        onReturnedHistoryClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Returned Items History",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )

                            Text(
                                text = "View successfully returned items",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open returned items history",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = filters.query,
                    onValueChange = {
                        onFiltersChange(filters.copy(query = it))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    placeholder = {
                        Text(
                            text = "Search items, places, descriptions...",
                            color = colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (filters.query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onFiltersChange(filters.copy(query = ""))
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    maxLines = 1,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outline,
                        focusedTextColor = colorScheme.onSurface,
                        unfocusedTextColor = colorScheme.onSurface,
                        cursorColor = colorScheme.primary,
                        focusedPlaceholderColor = colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = colorScheme.onSurfaceVariant,
                        focusedContainerColor = colorScheme.surface,
                        unfocusedContainerColor = colorScheme.surface
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ItemFilters.TYPE_ALL,
                            Item.LOST,
                            Item.FOUND,
                            ItemFilters.TYPE_MINE
                        ).forEach { type ->
                            ThemedPillChip(
                                label = type,
                                selected = filters.type == type,
                                onClick = {
                                    performAppHaptic(context)
                                    onFiltersChange(
                                        filters.copy(type = type)
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(8.dp))

                    Surface(
                        onClick = {
                            performAppHaptic(context)
                            showFilterSheet = true
                        },
                        shape = CircleShape,
                        color = if (filters.hasAdvancedFilters) {
                            colorScheme.primaryContainer
                        } else {
                            colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (filters.hasAdvancedFilters) {
                                colorScheme.primary
                            } else {
                                colorScheme.outline
                            }
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "More filters",
                                tint = if (filters.hasAdvancedFilters) {
                                    colorScheme.onPrimaryContainer
                                } else {
                                    colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                if (filters.isActive && totalItems > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${items.size} of $totalItems shown",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )

                        TextButton(
                            onClick = {
                                performAppHaptic(context)
                                onFiltersChange(ItemFilters())
                            }
                        ) {
                            Text(
                                "Clear filters",
                                color = colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when {
                    isLoading && totalItems == 0 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colorScheme.primary
                            )
                        }
                    }

                    loadError != null && totalItems == 0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = loadError,
                                color = colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            SpartanButton(
                                text = "Try Again",
                                onClick = {
                                    performAppHaptic(context)
                                    onRetry()
                                },
                                modifier = Modifier.fillMaxWidth(0.6f)
                            )
                        }
                    }

                    items.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (totalItems == 0) {
                                    "No reports yet"
                                } else {
                                    "No items match your search"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (totalItems == 0) {
                                    "Be the first to report a lost or found item."
                                } else {
                                    "Try different words or clear your filters."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(
                                top = 4.dp,
                                bottom = 96.dp
                            )
                        ) {
                            items(
                                items = items,
                                key = { it.itemId }
                            ) { item ->
                                ItemCard(
                                    item = item,
                                    onClick = {
                                        performAppHaptic(context)
                                        onItemClick(item)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showFilterSheet = false
            },
            containerColor = colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "Filter listings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf(ItemFilters.CATEGORY_ALL) + Item.CATEGORIES)
                        .forEach { category ->
                            ThemedPillChip(
                                label = category,
                                selected = filters.category == category,
                                onClick = {
                                    performAppHaptic(context)
                                    onFiltersChange(
                                        filters.copy(category = category)
                                    )
                                }
                            )
                        }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Date lost / found",
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateRange.entries.forEach { range ->
                        ThemedPillChip(
                            label = range.label,
                            selected = filters.dateRange == range,
                            onClick = {
                                performAppHaptic(context)
                                onFiltersChange(
                                    filters.copy(dateRange = range)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SpartanOutlinedButton(
                        text = "Reset",
                        onClick = {
                            performAppHaptic(context)
                            onFiltersChange(
                                filters.copy(
                                    category = ItemFilters.CATEGORY_ALL,
                                    dateRange = DateRange.ANY
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    SpartanButton(
                        text = "Show results",
                        onClick = {
                            performAppHaptic(context)
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemedPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) {
            colors.primaryContainer
        } else {
            colors.surface
        },
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outline
        )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = 15.dp,
                vertical = 9.dp
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            color = if (selected) {
                colors.onPrimaryContainer
            } else {
                colors.onSurface
            },
            maxLines = 1
        )
    }
}

@Composable
fun ItemCard(
    item: Item,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemPhoto(
                base64 = item.photoBase64,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp)),
                requestedSize = 200
            )

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TypeBadge(item.itemType)

                    if (item.status != Item.AVAILABLE) {
                        StatusBadge(item.status)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.itemName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.location} · ${DateUtils.formatDate(item.dateReported)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant
            )
        }
    }
}
