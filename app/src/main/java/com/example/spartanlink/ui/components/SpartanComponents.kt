package com.example.spartanlink.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.theme.BorderGray
import com.example.spartanlink.ui.theme.FieldGray
import com.example.spartanlink.ui.theme.FoundGreen
import com.example.spartanlink.ui.theme.FoundGreenBg
import com.example.spartanlink.ui.theme.LostAmber
import com.example.spartanlink.ui.theme.LostAmberBg
import com.example.spartanlink.ui.theme.MutedText
import com.example.spartanlink.ui.theme.NeutralBadgeBg
import com.example.spartanlink.ui.theme.PlaceholderGray
import com.example.spartanlink.ui.theme.SpartanNavy
import com.example.spartanlink.ui.theme.SpartanRed
import com.example.spartanlink.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val ButtonShape = RoundedCornerShape(16.dp)

@Composable
fun SpartanButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = SpartanRed,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFD7DAE2),
            disabledContentColor = FieldGray
        )
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SpartanOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = ButtonShape,
        border = BorderStroke(1.dp, if (enabled) SpartanRed else BorderGray),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = SpartanRed,
            disabledContentColor = FieldGray
        )
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) SpartanRed else Color.White,
        contentColor = if (selected) Color.White else SpartanNavy,
        border = if (selected) null else BorderStroke(1.dp, BorderGray)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PillBadge(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = background,
        contentColor = foreground
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TypeBadge(itemType: String, modifier: Modifier = Modifier) {
    if (itemType == Item.LOST) {
        PillBadge(itemType, LostAmberBg, LostAmber, modifier)
    } else {
        PillBadge(itemType, FoundGreenBg, FoundGreen, modifier)
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    when (status) {
        Item.RETURNED -> PillBadge(status, FoundGreenBg, FoundGreen, modifier)
        Item.CLAIMED -> PillBadge(status, LostAmberBg, LostAmber, modifier)
        else -> PillBadge(status, NeutralBadgeBg, MutedText, modifier)
    }
}

@Composable
fun ClaimStatusBadge(status: String, modifier: Modifier = Modifier) {
    when (status) {
        Claim.APPROVED -> PillBadge(status, FoundGreenBg, FoundGreen, modifier)
        Claim.REJECTED -> PillBadge(status, Color(0xFFFBE9EB), SpartanRed, modifier)
        else -> PillBadge(status, LostAmberBg, LostAmber, modifier)
    }
}

@Composable
fun ItemPhoto(
    base64: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    requestedSize: Int = 400
) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, base64, requestedSize) {
        value = if (base64.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.Default) {
                ImageUtils.decodeBase64(base64, requestedSize)?.asImageBitmap()
            }
        }
    }

    Box(
        modifier = modifier.background(PlaceholderGray),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap

        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.ImageIcon,
                contentDescription = null,
                tint = FieldGray.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun AvatarCircle(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .background(PlaceholderGray, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().firstOrNull()?.uppercase() ?: "?",
            color = SpartanNavy,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ScreenTitleBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = SpartanNavy
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = SpartanNavy
        )
    }
}

@Composable
fun spartanFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SpartanRed,
    unfocusedBorderColor = BorderGray,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedLabelColor = SpartanRed,
    cursorColor = SpartanRed,
    focusedTextColor = SpartanNavy,
    unfocusedTextColor = SpartanNavy
)

@Composable
fun rememberMessageHost(message: String?, onShown: () -> Unit): SnackbarHostState {
    val host = remember { SnackbarHostState() }
    val latestOnShown by rememberUpdatedState(onShown)

    LaunchedEffect(message) {
        if (message != null) {
            host.showSnackbar(message)
            latestOnShown()
        }
    }

    return host
}
