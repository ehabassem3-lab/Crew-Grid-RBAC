package com.example.taskmanger.features.chat.presentation.screens


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Motion

/**
 * The chat entry point.
 * Pops in with a spring, wiggles its icon once, shrinks while pressed,
 * and shows its label only when [expanded].
 */
@Composable
fun ChatFab(
    visible: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Starts hidden so the entrance also plays the first time.
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible

    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "fab_press"
    )

    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            wiggle.animateTo(-14f, tween(durationMillis = 90, delayMillis = 500))
            for (angle in listOf(12f, -8f, 4f, 0f)) {
                wiggle.animateTo(angle, tween(durationMillis = 90))
            }
        }
    }

    val haptics = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme

    AnimatedVisibility(
        visibleState = visibility,
        modifier = modifier,
        enter = scaleIn(
            spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
            initialScale = 0.4f
        ) + fadeIn(Motion.spec(Motion.Fast)),
        exit = scaleOut(Motion.spec(Motion.Fast), targetScale = 0.4f) +
                fadeOut(Motion.spec(Motion.Fast))
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
                .shadow(
                    elevation = 10.dp,
                    shape = AppShapes.Medium,
                    ambientColor = scheme.primary,
                    spotColor = scheme.primary
                )
                .clip(AppShapes.Medium)
                .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
                .clickable(
                    interactionSource = source,
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = "Open chats"
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
                .defaultMinSize(minWidth = 60.dp, minHeight = 60.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = if (expanded) null else "Open chats",
                tint = scheme.onPrimary,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = wiggle.value }
            )
            AnimatedVisibility(
                visible = expanded,
                enter = expandHorizontally(Motion.spec(Motion.Medium)) +
                        fadeIn(Motion.spec(Motion.Medium)),
                exit = shrinkHorizontally(Motion.spec(Motion.Fast)) +
                        fadeOut(Motion.spec(Motion.Fast))
            ) {
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onPrimary,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp)
                )
            }
        }
    }
}