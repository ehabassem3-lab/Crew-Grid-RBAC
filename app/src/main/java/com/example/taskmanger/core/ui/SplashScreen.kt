package com.example.taskmanger.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated splash. Calls [onFinished] once the intro animation is done.
 * It does NOT navigate by itself; the caller decides where to go.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val currentOnFinished by rememberUpdatedState(onFinished)

    val logoScale = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffset = remember { Animatable(28f) }

    LaunchedEffect(Unit) {
        // 1) logo pops in with a bounce
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        // 2) title + tagline fade / slide up together
        coroutineScope {
            launch { textAlpha.animateTo(1f, tween(600)) }
            launch { textOffset.animateTo(0f, tween(600)) }
        }
        // 3) short hold, then hand control back
        delay(900)
        currentOnFinished()
    }

    // Looping effects: pulsing ring, drifting circles, spinning gears
    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.7f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000), RepeatMode.Reverse),
        label = "drift"
    )
    val bigGearRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "bigGear"
    )
    val smallGearRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(tween(3900, easing = LinearEasing), RepeatMode.Restart),
        label = "smallGear"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.secondary)))
            .drawBehind {
                val d = drift
                drawCircle(
                    color = scheme.onPrimary.copy(alpha = 0.10f),
                    radius = 120.dp.toPx(),
                    center = Offset(
                        size.width * 0.9f - 40.dp.toPx() * d,
                        size.height * 0.12f + 30.dp.toPx() * d
                    )
                )
                drawCircle(
                    color = scheme.tertiary.copy(alpha = 0.28f),
                    radius = 80.dp.toPx(),
                    center = Offset(
                        size.width * 0.08f + 30.dp.toPx() * d,
                        size.height * 0.8f - 30.dp.toPx() * d
                    )
                )
                drawCircle(
                    color = scheme.onPrimary.copy(alpha = 0.07f),
                    radius = 170.dp.toPx(),
                    center = Offset(size.width * 0.6f, size.height * 1.02f - 20.dp.toPx() * d)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                // pulsing ring
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer {
                            scaleX = pulse * logoScale.value
                            scaleY = pulse * logoScale.value
                            alpha = (1.7f - pulse) / 0.7f * 0.5f
                        }
                        .border(2.dp, scheme.onPrimary, CircleShape)
                )
                // logo: two meshing gears
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                        .clip(CircleShape)
                        .background(scheme.onPrimary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier
                            .offset(x = (-10).dp, y = 10.dp)
                            .size(66.dp)
                            .graphicsLayer { rotationZ = bigGearRotation }
                    )
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier
                            .offset(x = 20.dp, y = (-20).dp)
                            .size(42.dp)
                            .graphicsLayer { rotationZ = smallGearRotation + 22f }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffset.value.dp.toPx()
                }
            ) {
                Text(
                    text = "Crew Grid",
                    style = MaterialTheme.typography.headlineLarge,
                    color = scheme.onPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Organize. Focus. Done.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onPrimary.copy(alpha = 0.85f)
                )
            }
        }

        LinearProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp)
                .width(120.dp)
                .graphicsLayer { alpha = textAlpha.value },
            color = scheme.onPrimary,
            trackColor = scheme.onPrimary.copy(alpha = 0.25f)
        )
    }
}