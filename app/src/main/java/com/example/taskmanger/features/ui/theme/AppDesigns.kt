package com.example.taskmanger.features.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.material3.RadioButton
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

/** Shakes sideways with a firm haptic tap whenever [error] becomes non-null. */
fun Modifier.shakeOnError(error: String?): Modifier = composed {
    val shake = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(error) {
        if (error != null) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            for (target in listOf(-18f, 16f, -12f, 8f, -4f, 0f)) {
                shake.animateTo(target, tween(durationMillis = 55))
            }
        }
    }
    this.offset { IntOffset(shake.value.roundToInt(), 0) }
}

/** Error banner that slides open and closed, keeping its text while it fades out. */
@Composable
fun AnimatedErrorBanner(message: String?) {
    var last by remember { mutableStateOf("") }
    LaunchedEffect(message) { if (message != null) last = message }
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
        exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
    ) {
        StatusBanner(
            message = message ?: last,
            tone = Tone.Error,
            icon = Icons.Default.Warning,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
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
    loading: Boolean = false,
    compact: Boolean = false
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
        .then(
            if (compact) Modifier.height(40.dp) else Modifier
                .fillMaxWidth()
                .height(54.dp)
        )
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

/* ------------------------------------------------------------------ */
/*  Loading, empty and error states                                    */
/* ------------------------------------------------------------------ */

/** Sweeping highlight used by skeleton placeholders while data loads. */
fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "shimmer_x"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface
    this.background(
        Brush.linearGradient(
            colors = listOf(base, highlight, base),
            start = Offset(x, 0f),
            end = Offset(x + 300f, 0f)
        )
    )
}

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = AppShapes.Small) {
    Box(
        modifier
            .clip(shape)
            .shimmer()
    )
}

/** Circle with the first letter of a name, tinted by [tone]. */
@Composable
fun Avatar(
    name: String,
    tone: Tone,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tone.container()),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().firstOrNull()?.uppercase() ?: "?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = tone.onContainer()
        )
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Reveal(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconBadge(icon, Tone.Primary, size = 64.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,


                )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Reveal(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            AppButton(text = "Retry", onClick = onRetry, tone = Tone.Primary, filled = false)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Feedback and selection                                             */
/* ------------------------------------------------------------------ */

/** Inline message (success, error, info) tinted by [tone]. */
@Composable
fun StatusBanner(
    message: String,
    tone: Tone,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Medium)
            .background(tone.container())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tone.onContainer(),
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = tone.onContainer()
        )
    }
}

/** A tappable row with a radio button. The tint and border animate when it becomes selected. */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) scheme.primaryContainer.copy(alpha = 0.55f)
        else scheme.surfaceVariant.copy(alpha = 0.35f),
        animationSpec = Motion.spec(Motion.Fast),
        label = "selectable_bg"
    )
    val outline by animateColorAsState(
        targetValue = if (selected) scheme.primary else Color.Transparent,
        animationSpec = Motion.spec(Motion.Fast),
        label = "selectable_border"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Medium)
            .pressable(onClick = onClick)
            .background(container)
            .border(1.5.dp, outline, AppShapes.Medium)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        content()
    }
}

/** Small pill showing a status in its tone color. */
@Composable
fun StatusChip(text: String, tone: Tone, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .clip(CircleShape)
            .background(tone.container())
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = tone.onContainer()
    )
}

/** Quoted feedback from a manager or director. */
@Composable
fun FeedbackBox(label: String, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Screen header                                                      */
/* ------------------------------------------------------------------ */

/** Large page title with a subtitle and an optional trailing action. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Reveal(index = 0) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.height(2.dp))
            Reveal(index = 1) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (action != null) {
            Spacer(Modifier.width(12.dp))
            action()
        }
    }
}

/** Round tonal icon button for header actions. */
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/** Card with a rounded ripple and the shared press-shrink. Use for any tappable card. */
@Composable
fun AppClickableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "card_press"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = AppShapes.Large,
        interactionSource = source,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(20.dp), content = content)
    }
}
