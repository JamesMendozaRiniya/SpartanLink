
package com.example.spartanlink.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.components.AvatarCircle
import com.example.spartanlink.ui.components.ClaimStatusBadge
import com.example.spartanlink.ui.components.ScreenTitleBar
import com.example.spartanlink.ui.components.SpartanButton
import com.example.spartanlink.ui.components.SpartanOutlinedButton
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.StatusBadge
import com.example.spartanlink.ui.components.performAppHaptic
import com.example.spartanlink.ui.components.rememberMessageHost
import com.example.spartanlink.ui.theme.FoundGreen
import com.example.spartanlink.ui.theme.LostAmber
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.util.DateUtils

@Composable
fun ItemClaimsScreen(
    item: Item?,
    claims: List<Claim>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onApprove: (Claim) -> Unit,
    onReject: (Claim) -> Unit,
    onMessageClaimant: (Claim) -> Unit,
    snackbarMessage: String? = null,
    onSnackbarShown: () -> Unit = {}
) {
    var claimToApprove by remember {
        mutableStateOf<Claim?>(null)
    }

    val context = LocalContext.current
    val snackbarHostState = rememberMessageHost(snackbarMessage, onSnackbarShown)

    val itemIsAvailable = item?.status == Item.AVAILABLE

    SpartanScreenBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                ScreenTitleBar(
                    title = "Claims",
                    onBack = {
                        performAppHaptic(context)
                        onBack()
                    }
                )

                if (item != null) {
                    Row(
                        modifier = Modifier.padding(
                            start = 12.dp,
                            bottom = 12.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.itemName.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        StatusBadge(item.status)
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
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    claims.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No claims yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "When someone claims this item, you'll review it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(
                                items = claims,
                                key = { it.claimId }
                            ) { claim ->
                                ClaimCard(
                                    claim = claim,
                                    canDecide = itemIsAvailable &&
                                            claim.status == Claim.PENDING,
                                    onApprove = {
                                        claimToApprove = claim
                                    },
                                    onReject = {
                                        onReject(claim)
                                    },
                                    onMessage = {
                                        performAppHaptic(context)
                                        onMessageClaimant(claim)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val pending = claimToApprove

    if (pending != null) {
        AlertDialog(
            onDismissRequest = {
                claimToApprove = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    "Approve this claim?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Only approve if ${pending.claimantName}'s details match the item. " +
                            "The item will be marked Claimed and no one else can claim it."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        claimToApprove = null
                        onApprove(pending)
                    }
                ) {
                    Text(
                        "Approve",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        claimToApprove = null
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
private fun ClaimCard(
    claim: Claim,
    canDecide: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onMessage: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(claim.claimantName)

                Spacer(modifier = Modifier.size(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = claim.claimantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val contact = if (claim.contactNumber.isNotBlank()) {
                        " · ${claim.contactNumber}"
                    } else {
                        ""
                    }

                    Text(
                        text = "Claimed ${DateUtils.formatTimestamp(claim.createdAt)}$contact",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ClaimStatusBadge(claim.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Ownership details",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = claim.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpartanOutlinedButton(
                    text = "Message",
                    onClick = onMessage,
                    modifier = Modifier.weight(1f)
                )

                if (canDecide) {
                    SpartanOutlinedButton(
                        text = "Reject",
                        onClick = onReject,
                        modifier = Modifier.weight(1f)
                    )

                    SpartanButton(
                        text = "Approve",
                        onClick = onApprove,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
