package com.example.spartanlink.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spartanlink.R
import com.example.spartanlink.ui.components.SpartanScreenBackground
import com.example.spartanlink.ui.components.performAppHaptic
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val mascotTapOffset = remember {
        Animatable(0f)
    }

    val infiniteTransition = rememberInfiniteTransition(
        label = "welcomeAnimations"
    )

    val mascotOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotFloat"
    )

    val mascotScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBreathing"
    )

    val underlineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 130f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "underlineMovement"
    )

    val sparkleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkleAnimation"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotGlow"
    )

    val buttonPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buttonPulse"
    )

    val buttonGlow by infiniteTransition.animateFloat(
        initialValue = 7f,
        targetValue = 19f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buttonGlow"
    )

    val buttonGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buttonGlowAlpha"
    )

    SpartanScreenBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 20.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    18.dp,
                    Alignment.CenterVertically
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        translationY = -8.dp.toPx()
                    }
                ) {
                    Text(
                        text = "WELCOME TO",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Box(
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Spartan",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.onBackground
                            )

                            Text(
                                text = "Link!",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.primary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = 1.dp)
                                .width(75.dp)
                                .height(4.dp)
                                .graphicsLayer {
                                    translationX = underlineOffset.dp.toPx()
                                }
                                .background(
                                    colorScheme.primary,
                                    RoundedCornerShape(50)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Bringing Lost Items Back to the Tribe",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier.size(285.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        colorScheme.primary.copy(
                                            alpha = glowAlpha
                                        ),
                                        colorScheme.primary.copy(
                                            alpha = glowAlpha * 0.35f
                                        ),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val gold = Color(0xFFD6A52A)

                        val sparklePositions = listOf(
                            Offset(0.16f, 0.22f),
                            Offset(0.82f, 0.17f),
                            Offset(0.10f, 0.57f),
                            Offset(0.90f, 0.61f),
                            Offset(0.22f, 0.85f),
                            Offset(0.78f, 0.88f)
                        )

                        sparklePositions.forEachIndexed { index, position ->
                            val angle = sparkleProgress + index * 1.05f

                            val movementX = cos(angle) * 5f
                            val movementY = sin(angle) * 5f

                            val center = Offset(
                                x = size.width * position.x + movementX,
                                y = size.height * position.y + movementY
                            )

                            val alpha = (
                                    0.35f +
                                            0.55f * ((sin(angle) + 1f) / 2f)
                                    ).coerceIn(0f, 1f)

                            val radius = if (index % 2 == 0) {
                                5.dp.toPx()
                            } else {
                                3.dp.toPx()
                            }

                            drawCircle(
                                color = gold.copy(alpha = alpha),
                                radius = radius * 0.45f,
                                center = center
                            )

                            drawLine(
                                color = gold.copy(alpha = alpha),
                                start = Offset(
                                    center.x,
                                    center.y - radius * 1.8f
                                ),
                                end = Offset(
                                    center.x,
                                    center.y + radius * 1.8f
                                ),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            drawLine(
                                color = gold.copy(alpha = alpha),
                                start = Offset(
                                    center.x - radius * 1.8f,
                                    center.y
                                ),
                                end = Offset(
                                    center.x + radius * 1.8f,
                                    center.y
                                ),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Image(
                        painter = painterResource(
                            id = R.drawable.spartan_mascot
                        ),
                        contentDescription = "SpartanLink Spartan mascot",
                        modifier = Modifier
                            .size(285.dp)
                            .graphicsLayer {
                                translationY = (
                                        mascotOffset + mascotTapOffset.value
                                        ).dp.toPx()

                                scaleX = mascotScale
                                scaleY = mascotScale
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = {
                                        performAppHaptic(context)

                                        scope.launch {
                                            mascotTapOffset.animateTo(
                                                targetValue = -22f,
                                                animationSpec = tween(
                                                    durationMillis = 130,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )

                                            mascotTapOffset.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.35f,
                                                    stiffness = 350f
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Lost something on campus?",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Find lost belongings and reconnect them " +
                                "with their rightful owners.",
                        fontSize = 14.sp,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                }

                Button(
                    onClick = {
                        performAppHaptic(context)
                        onGetStarted()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 12.dp)
                        .graphicsLayer {
                            translationY = 8.dp.toPx()
                            scaleX = buttonPulse
                            scaleY = buttonPulse
                        }
                        .shadow(
                            elevation = buttonGlow.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = colorScheme.primary.copy(
                                alpha = buttonGlowAlpha
                            ),
                            spotColor = colorScheme.primary.copy(
                                alpha = buttonGlowAlpha
                            )
                        ),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Together, we bring things back home.",
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
