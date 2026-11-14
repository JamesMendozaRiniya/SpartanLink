package com.example.spartanlink.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spartanlink.R

private val SpartanRed = Color(0xFFC8102E)
private val SpartanNavy = Color(0xFF17243B)
private val ScreenBackground = Color(0xFFF6F7FC)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground),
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
                    color = SpartanRed,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(3.dp))


                Box(
                    modifier = Modifier.wrapContentWidth()
                ) {
                    Text(
                        text = "SpartanLink!",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SpartanNavy
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 1.dp)
                            .width(75.dp)
                            .height(4.dp)
                            .graphicsLayer {
                                translationX =
                                    underlineOffset.dp.toPx()
                            }
                            .background(
                                SpartanRed,
                                RoundedCornerShape(50)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Bringing Lost Items Back to the Tribe",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SpartanNavy,
                    textAlign = TextAlign.Center
                )
            }


            Image(
                painter = painterResource(
                    id = R.drawable.spartan_mascot
                ),
                contentDescription = "SpartanLink Spartan mascot",
                modifier = Modifier
                    .size(285.dp)
                    .graphicsLayer {
                        translationY = mascotOffset.dp.toPx()
                    }
            )


            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Lost something on campus?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpartanNavy,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Find lost belongings and reconnect them " +
                            "with their rightful owners.",
                    fontSize = 14.sp,
                    color = Color(0xFF777777),
                    textAlign = TextAlign.Center,
                    lineHeight = 21.sp
                )
            }


            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 12.dp)
                    .graphicsLayer {
                        translationY = 8.dp.toPx()
                    },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SpartanRed,
                    contentColor = Color.White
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
                color = Color(0xFF777777),
                textAlign = TextAlign.Center
            )
        }
    }
}
