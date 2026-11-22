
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.components.AvatarCircle
import com.example.spartanlink.ui.components.ConnectionBanner
import com.example.spartanlink.ui.components.ItemPhoto
import com.example.spartanlink.ui.components.SpartanButton
import com.example.spartanlink.ui.components.SpartanOutlinedButton
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.StatusBadge
import com.example.spartanlink.ui.components.TypeBadge
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.ui.components.rememberMessageHost
import com.example.spartanlink.ui.theme.LostAmber
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.util.DateUtils

@Composable
fun ItemDetailsScreen(
    item: Item?,
    isLoading: Boolean,
    currentUserId: String,
    myClaim: Claim?,
    onBack: () -> Unit,
    onSubmitClaim: (description: String, contactNumber: String) -> Unit,
    onOpenMessages: () -> Unit,
    onViewClaims: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    snackbarMessage: String? = null,
    onSnackbarShown: () -> Unit = {}
) {
    val context = LocalContext.current

    var showClaimDialog by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val snackbarHostState =
        rememberMessageHost(snackbarMessage, onSnackbarShown)

    if (item == null) {
        SpartanScreenBackground {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(snackbarHostState)
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "This item is no longer available.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SpartanButton(
                            text = "Go Back",
                            onClick = {
                                performAppHaptic(context)
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth(0.6f)
                        )
                    }
                }
            }
        }

        return
    }

    val isOwner = item.userId == currentUserId
    val isAvailable = item.status == Item.AVAILABLE

    SpartanScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isOwner) {
                        if (item.itemType == Item.FOUND) {
                            SpartanButton(
                                text = "View Claims",
                                onClick = {
                                    performAppHaptic(context)
                                    onViewClaims()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            SpartanButton(
                                text = "View Messages",
                                onClick = {
                                    performAppHaptic(context)
                                    onOpenMessages()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (isAvailable) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SpartanOutlinedButton(
                                    text = "Edit",
                                    onClick = {
                                        performAppHaptic(context)
                                        onEdit()
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                SpartanOutlinedButton(
                                    text = "Delete",
                                    onClick = {
                                        performAppHaptic(context)
                                        showDeleteDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else if (item.itemType == Item.FOUND) {
                        when {
                            myClaim?.status == Claim.APPROVED ||
                                    myClaim?.status == Claim.PENDING -> SpartanButton(
                                text = "Message Finder",
                                onClick = {
                                    performAppHaptic(context)
                                    onOpenMessages()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            myClaim?.status == Claim.REJECTED -> SpartanButton(
                                text = "Claim Rejected",
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            )

                            isAvailable -> SpartanButton(
                                text = "Claim Item",
                                onClick = {
                                    performAppHaptic(context)
                                    showClaimDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            else -> SpartanButton(
                                text = "No Longer Available",
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        SpartanButton(
                            text = if (isAvailable) {
                                "Contact Owner"
                            } else {
                                "No Longer Available"
                            },
                            onClick = {
                                performAppHaptic(context)
                                onOpenMessages()
                            },
                            enabled = isAvailable,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                ConnectionBanner()

                Box(
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    ItemPhoto(
                        base64 = item.photoBase64,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        requestedSize = 900
                    )

                    Surface(
                        onClick = {
                            performAppHaptic(context)
                            onBack()
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.92f
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .size(40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TypeBadge(item.itemType)
                    StatusBadge(item.status)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.itemName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${item.location} · ${DateUtils.formatDate(item.dateReported)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Category: ${item.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarCircle(item.userName)

                        Spacer(modifier = Modifier.size(12.dp))

                        Column {
                            Text(
                                text = "Posted by",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val posterName = item.userName.ifBlank {
                                "Student"
                            }

                            Text(
                                text = if (isOwner) {
                                    "You ($posterName)"
                                } else {
                                    posterName
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!isOwner && myClaim != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    MyClaimNotice(myClaim)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showClaimDialog) {
        ClaimDialog(
            itemName = item.itemName,
            onDismiss = {
                performAppHaptic(context)
                showClaimDialog = false
            },
            onSubmit = { description, contact ->
                performAppHaptic(context)
                showClaimDialog = false
                onSubmitClaim(description, contact)
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    "Delete this report?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "This removes \"${item.itemName}\" for everyone. It can't be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        performAppHaptic(context)
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        "Cancel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun MyClaimNotice(claim: Claim) {
    val colors = MaterialTheme.colorScheme

    val (background, foreground, message) = when (claim.status) {
        Claim.APPROVED -> Triple(
            colors.primaryContainer,
            colors.onPrimaryContainer,
            "Your claim was approved. Message the finder to arrange the handover."
        )

        Claim.REJECTED -> Triple(
            colors.errorContainer,
            colors.onErrorContainer,
            "Your claim wasn't approved by the finder."
        )

        else -> Triple(
            colors.secondaryContainer,
            colors.onSecondaryContainer,
            "Claim pending. The finder is reviewing your ownership details."
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = background
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            color = foreground,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ClaimDialog(
    itemName: String,
    onDismiss: () -> Unit,
    onSubmit: (description: String, contactNumber: String) -> Unit
) {
    var details by remember {
        mutableStateOf("")
    }

    var contact by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Claim \"$itemName\"",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Describe details only the owner would know, like marks, " +
                            "what's inside, or a serial number. The finder reviews this " +
                            "before handing anything over.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = {
                        details = it.take(500)
                        error = null
                    },
                    label = {
                        Text("Ownership details")
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors()
                )

                OutlinedTextField(
                    value = contact,
                    onValueChange = {
                        contact = it.take(20)
                    },
                    label = {
                        Text("Contact number (optional)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors()
                )

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (details.trim().length < 10) {
                        error = "Please give a bit more detail (at least 10 characters)."
                    } else {
                        onSubmit(details.trim(), contact.trim())
                    }
                }
            ) {
                Text(
                    "Submit Claim",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "Cancel",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
