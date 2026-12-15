package com.moviehub.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun MovieHubSplashScreen(
    onIgnitionFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val edgeGlowAlpha = remember { Animatable(0f) }
    val movieReveal = remember { Animatable(0f) }
    val hubReveal = remember { Animatable(0f) }
    val sweepProgress = remember { Animatable(0f) }
    val containerAlpha = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splashLoader")
    val loaderOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loaderOffset"
    )

    LaunchedEffect(Unit) {
        AppLaunchCoordinator.notifyHeaderRevealReady()
        AppLaunchCoordinator.updateHomeRevealProgress(1f)

        val minHoldJob = launch { delay(1400L) }

        edgeGlowAlpha.animateTo(1f, tween(durationMillis = 380, easing = FastOutSlowInEasing))
        movieReveal.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        hubReveal.animateTo(1f, tween(durationMillis = 340, easing = FastOutSlowInEasing))
        sweepProgress.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))

        withTimeoutOrNull(AppIgnitionTokens.OpticalHoldSafetyCeilingMs) {
            combine(
                AppLaunchCoordinator.isHomeDataReady,
                AppLaunchCoordinator.destinationMode
            ) { homeReady, mode ->
                homeReady || mode == LaunchDestinationMode.ONBOARDING || mode == LaunchDestinationMode.PIN_LOCK
            }.first { it }
        }
        minHoldJob.join()

        containerAlpha.animateTo(0f, tween(durationMillis = 320, easing = LinearEasing))
        AppLaunchCoordinator.notifyIgnitionFinished()
        onIgnitionFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer { alpha = containerAlpha.value },
        contentAlignment = Alignment.Center
    ) {
        // Subtle dark-red vertical cinematic light streaks near screen edges
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = edgeGlowAlpha.value }
        ) {
            val leftStreakWidth = size.width * 0.16f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x55B80D16),
                        Color(0x22800008),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = leftStreakWidth
                ),
                topLeft = Offset.Zero,
                size = Size(leftStreakWidth, size.height)
            )
            val rightStart = size.width * 0.84f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x22800008),
                        Color(0x55B80D16)
                    ),
                    startX = rightStart,
                    endX = size.width
                ),
                topLeft = Offset(rightStart, 0f),
                size = Size(size.width - rightStart, size.height)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "MOVIE ",
                    style = TextStyle(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFD5DCE8)
                            )
                        ),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    ),
                    modifier = Modifier.graphicsLayer {
                        alpha = movieReveal.value
                        translationX = (1f - movieReveal.value) * -18f
                    }
                )
                Text(
                    text = "HUB",
                    style = TextStyle(
                        color = Color(0xFFE50914),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    ),
                    modifier = Modifier.graphicsLayer {
                        alpha = hubReveal.value
                        translationX = (1f - hubReveal.value) * 14f
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal red light sweep beneath the wordmark
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(2.dp)
                    .graphicsLayer { alpha = sweepProgress.value }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFE50914),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Thin horizontal red indeterminate loading line (no circular spinner)
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .clipToBounds()
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val barWidth = size.width * 0.36f
                    val startX = loaderOffset * size.width
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFE50914),
                                Color(0xFFFF4D57),
                                Color.Transparent
                            ),
                            startX = startX,
                            endX = startX + barWidth
                        ),
                        topLeft = Offset(startX, 0f),
                        size = Size(barWidth, size.height)
                    )
                }
            }
        }
    }
}
