
package com.example.spartanlink.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.ui.theme.FoundGreen
import com.example.spartanlink.ui.theme.FoundGreenBg
import com.example.spartanlink.ui.theme.LostAmber
import com.example.spartanlink.ui.theme.LostAmberBg
import com.example.spartanlink.ui.theme.MutedText
import com.example.spartanlink.ui.theme.NeutralBadgeBg
import com.example.spartanlink.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val ButtonShape = RoundedCornerShape(16.dp)

// SCREEN BACKGROUND

@Composable
fun SpartanScreenBackground(
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val primary = colors.primary
            val secondary = colors.primaryContainer

            // TOP FLOWING LAYER
            val topWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.19f)
                cubicTo(
                    size.width * 0.78f,
                    size.height * 0.25f,
                    size.width * 0.43f,
                    size.height * 0.10f,
                    0f,
                    size.height * 0.23f
                )
                close()
            }

            drawPath(
                path = topWave,
                color = primary.copy(alpha = 0.13f)
            )

            val topAccent = Path().apply {
                moveTo(0f, size.height * 0.15f)
                cubicTo(
                    size.width * 0.30f,
                    size.height * 0.04f,
                    size.width * 0.65f,
                    size.height * 0.29f,
                    size.width,
                    size.height * 0.13f
                )
                lineTo(size.width, size.height * 0.20f)
                cubicTo(
                    size.width * 0.64f,
                    size.height * 0.36f,
                    size.width * 0.29f,
                    size.height * 0.12f,
                    0f,
                    size.height * 0.25f
                )
                close()
            }

            drawPath(
                path = topAccent,
                color = secondary.copy(alpha = 0.30f)
            )

            // MIDDLE FLOWING LAYER
            val middleWave = Path().apply {
                moveTo(0f, size.height * 0.36f)
                cubicTo(
                    size.width * 0.34f,
                    size.height * 0.25f,
                    size.width * 0.64f,
                    size.height * 0.48f,
                    size.width,
                    size.height * 0.34f
                )
                lineTo(size.width, size.height * 0.43f)
                cubicTo(
                    size.width * 0.65f,
                    size.height * 0.57f,
                    size.width * 0.31f,
                    size.height * 0.34f,
                    0f,
                    size.height * 0.46f
                )
                close()
            }

            drawPath(
                path = middleWave,
                color = primary.copy(alpha = 0.075f)
            )

            // LOWER FLOWING LAYER
            val bottomWave = Path().apply {
                moveTo(0f, size.height * 0.69f)
                cubicTo(
                    size.width * 0.29f,
                    size.height * 0.58f,
                    size.width * 0.67f,
                    size.height * 0.81f,
                    size.width,
                    size.height * 0.65f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            drawPath(
                path = bottomWave,
                color = primary.copy(alpha = 0.12f)
            )

            val bottomAccent = Path().apply {
                moveTo(0f, size.height * 0.82f)
                cubicTo(
                    size.width * 0.32f,
                    size.height * 0.69f,
                    size.width * 0.65f,
                    size.height * 0.93f,
                    size.width,
                    size.height * 0.77f
                )
                lineTo(size.width, size.height * 0.88f)
                cubicTo(
                    size.width * 0.65f,
                    size.height,
                    size.width * 0.31f,
                    size.height * 0.79f,
                    0f,
                    size.height * 0.93f
                )
                close()
            }

            drawPath(
                path = bottomAccent,
                color = secondary.copy(alpha = 0.27f)
            )

            // SOFT SPARTAN RED ACCENT CURVES
            val upperCurve = Path().apply {
                moveTo(0f, size.height * 0.29f)
                cubicTo(
                    size.width * 0.34f,
                    size.height * 0.19f,
                    size.width * 0.68f,
                    size.height * 0.39f,
                    size.width,
                    size.height * 0.27f
                )
            }

            drawPath(
                path = upperCurve,
                color = primary.copy(alpha = 0.24f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 1.5.dp.toPx()
                )
            )

            val lowerCurve = Path().apply {
                moveTo(0f, size.height * 0.76f)
                cubicTo(
                    size.width * 0.32f,
                    size.height * 0.64f,
                    size.width * 0.67f,
                    size.height * 0.86f,
                    size.width,
                    size.height * 0.72f
                )
            }

            drawPath(
                path = lowerCurve,
                color = primary.copy(alpha = 0.22f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 1.5.dp.toPx()
                )
            )
        }

        content()
    }
}

// PRIMARY BUTTON

@Composable
fun SpartanButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceVariant,
            disabledContentColor = colors.onSurfaceVariant
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}

// OUTLINED BUTTON

@Composable
fun SpartanOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = ButtonShape,
        border = BorderStroke(
            1.dp,
            if (enabled) colors.primary else colors.outline
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = colors.primary,
            disabledContentColor = colors.onSurfaceVariant
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold
        )
    }
}

// FILTER CHIP

@Composable
fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, colors.outline)
        }
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 9.dp
            ),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

// BADGE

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
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 3.dp
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// LOST / FOUND TYPE BADGE

@Composable
fun TypeBadge(
    itemType: String,
    modifier: Modifier = Modifier
) {
    if (itemType == Item.LOST) {
        PillBadge(
            itemType,
            LostAmberBg,
            LostAmber,
            modifier
        )
    } else {
        PillBadge(
            itemType,
            FoundGreenBg,
            FoundGreen,
            modifier
        )
    }
}

// ITEM STATUS BADGE

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    when (status) {
        Item.RETURNED -> PillBadge(
            status,
            FoundGreenBg,
            FoundGreen,
            modifier
        )

        Item.CLAIMED -> PillBadge(
            status,
            LostAmberBg,
            LostAmber,
            modifier
        )

        else -> PillBadge(
            status,
            NeutralBadgeBg,
            MutedText,
            modifier
        )
    }
}

// CLAIM STATUS BADGE

@Composable
fun ClaimStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    when (status) {
        Claim.APPROVED -> PillBadge(
            status,
            FoundGreenBg,
            FoundGreen,
            modifier
        )

        Claim.REJECTED -> PillBadge(
            status,
            colors.errorContainer,
            colors.onErrorContainer,
            modifier
        )

        else -> PillBadge(
            status,
            LostAmberBg,
            LostAmber,
            modifier
        )
    }
}

// ITEM PHOTO

@Composable
fun ItemPhoto(
    base64: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    requestedSize: Int = 400
) {
    val colors = MaterialTheme.colorScheme

    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        base64,
        requestedSize
    ) {
        value = if (base64.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.Default) {
                ImageUtils.decodeBase64(
                    base64,
                    requestedSize
                )?.asImageBitmap()
            }
        }
    }

    Box(
        modifier = modifier.background(colors.surfaceVariant),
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
                tint = colors.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

// AVATAR

@Composable
fun AvatarCircle(
    name: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(44.dp)
            .background(
                colors.surfaceVariant,
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().firstOrNull()?.uppercase() ?: "?",
            color = colors.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

// STANDARD PAGE HEADER

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onSurface
                )
            }

            Spacer(Modifier.width(4.dp))
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        trailing?.invoke()
    }
}

// STANDARD TITLE BAR

@Composable
fun ScreenTitleBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = colors.onSurface
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// STANDARD TEXT FIELD COLORS

@Composable
fun spartanFieldColors(): TextFieldColors {
    val colors = MaterialTheme.colorScheme

    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outline,
        disabledBorderColor = colors.outline.copy(alpha = 0.5f),

        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        disabledContainerColor = colors.surfaceVariant,

        focusedLabelColor = colors.primary,
        unfocusedLabelColor = colors.onSurfaceVariant,

        cursorColor = colors.primary,

        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        disabledTextColor = colors.onSurfaceVariant,

        focusedPlaceholderColor = colors.onSurfaceVariant,
        unfocusedPlaceholderColor = colors.onSurfaceVariant
    )
}

@Composable
fun rememberMessageHost(
    message: String?,
    onShown: () -> Unit
): SnackbarHostState {
    val host = remember {
        SnackbarHostState()
    }

    val latestOnShown by rememberUpdatedState(onShown)

    LaunchedEffect(message) {
        if (message != null) {
            host.showSnackbar(message)
            latestOnShown()
        }
    }

    return host
}
