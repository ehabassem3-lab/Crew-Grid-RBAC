package com.example.taskmanger.features.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

/* ------------------------------------------------------------------ */
/*  Tokens                                                             */
/* ------------------------------------------------------------------ */

/** One set of timings and one easing curve for the whole app. */
object Motion {
    const val Fast = 180
    const val Medium = 360
    const val Slow = 520

    /** Delay between siblings when a list or column reveals itself. */
    const val Stagger = 55

    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> spec(duration: Int = Medium, delay: Int = 0): FiniteAnimationSpec<T> =
        tween(durationMillis = duration, delayMillis = delay, easing = Emphasized)
}

object Dimens {
    val ScreenPadding = 20.dp
    val Gap = 14.dp
    val Section = 24.dp
}

object AppShapes {
    val Small = RoundedCornerShape(14.dp)
    val Medium = RoundedCornerShape(20.dp)
    val Large = RoundedCornerShape(28.dp)
}

/* ------------------------------------------------------------------ */
/*  Color: screens pick a Tone, never a raw color                      */
/* ------------------------------------------------------------------ */

enum class Tone { Primary, Secondary, Tertiary, Error }

/** Soft background for badges and chips. */
@Composable
fun Tone.container(): Color {
    val s = MaterialTheme.colorScheme
    return when (this) {
        Tone.Primary -> s.primaryContainer
        Tone.Secondary -> s.secondaryContainer
        Tone.Tertiary -> s.tertiaryContainer
        Tone.Error -> s.errorContainer
    }
}

/** Icon or text color that sits on [container]. */
@Composable
fun Tone.onContainer(): Color {
    val s = MaterialTheme.colorScheme
    return when (this) {
        Tone.Primary -> s.onPrimaryContainer
        Tone.Secondary -> s.onSecondaryContainer
        Tone.Tertiary -> s.onTertiaryContainer
        Tone.Error -> s.onErrorContainer
    }
}

/** Strong fill for buttons and emphasis. */
@Composable
fun Tone.solid(): Color {
    val s = MaterialTheme.colorScheme
    return when (this) {
        Tone.Primary -> s.primary
        Tone.Secondary -> s.secondary
        Tone.Tertiary -> s.tertiary
        Tone.Error -> s.error
    }
}

@Composable
fun Tone.onSolid(): Color {
    val s = MaterialTheme.colorScheme
    return when (this) {
        Tone.Primary -> s.onPrimary
        Tone.Secondary -> s.onSecondary
        Tone.Tertiary -> s.onTertiary
        Tone.Error -> s.onError
    }
}

/* ------------------------------------------------------------------ */
/*  Motion helpers                                                     */
/* ------------------------------------------------------------------ */

/**
 * The app's one entrance animation: fade plus a short rise.
 * Give siblings increasing [index] values to stagger them top to bottom.
 * It replays every time the screen enters composition, so switching tabs feels alive.
 */
@Composable
fun Reveal(
    modifier: Modifier = Modifier,
    index: Int = 0,
    pop: Boolean = false,
    content: @Composable () -> Unit
) {
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    val delay = index * Motion.Stagger
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = fadeIn(Motion.spec(Motion.Medium, delay)) +
                (if (pop) scaleIn(Motion.spec(Motion.Medium, delay), initialScale = 0.8f)
                else slideInVertically(Motion.spec(Motion.Medium, delay)) { it / 8 })
    ) {
        content()
    }
}

/** Scales slightly while pressed, with a springy release. Use on any tappable surface. */
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "press_scale"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = source,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/* ------------------------------------------------------------------ */
/*  Components                                                         */
/* ------------------------------------------------------------------ */

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(20.dp)) { content() }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun IconBadge(
    icon: ImageVector,
    tone: Tone,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(AppShapes.Small)
            .background(tone.container()),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tone.onContainer(),
            modifier = Modifier.size(size / 2)
        )
    }
}

/** Label and value next to an icon badge. */
@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    tone: Tone,
    modifier: Modifier = Modifier,
    emphasizeValue: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        IconBadge(icon, tone)
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (emphasizeValue) FontWeight.Bold else null,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Filled or outlined button with the shared press feedback. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tone: Tone = Tone.Primary,
    filled: Boolean = true,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "button_scale"
    )
    val solid = tone.solid()
    val onSolid = tone.onSolid()

    val buttonModifier = modifier
        .fillMaxWidth()
        .height(54.dp)
        .graphicsLayer { scaleX = scale; scaleY = scale }

    val label: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Crossfade(
            targetState = loading,
            animationSpec = Motion.spec(Motion.Fast),
            label = "button_loading"
        ) { isLoading ->
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(text, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (filled) {
        Button(
            onClick = { if (!loading) onClick() },
            modifier = buttonModifier,
            enabled = enabled || loading,
            shape = AppShapes.Medium,
            colors = ButtonDefaults.buttonColors(containerColor = solid, contentColor = onSolid),
            interactionSource = source,
            content = label
        )
    } else {
        OutlinedButton(
            onClick = { if (!loading) onClick() },
            modifier = buttonModifier,
            enabled = enabled || loading,
            shape = AppShapes.Medium,
            border = BorderStroke(1.5.dp, solid),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = solid),
            interactionSource = source,
            content = label
        )
    }
}
