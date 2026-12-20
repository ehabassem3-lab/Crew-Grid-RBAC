package com.example.taskmanger.core.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanger.features.ui.theme.AnimatedErrorBanner
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.Reveal

/**
 * Gradient header with softly drifting circles. Everything is drawn from the
 * current color scheme, so it adapts to light / dark automatically.
 * Put text on it using `colorScheme.onPrimary`.
 */
@Composable
fun HeaderBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "header")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.secondary)))
            .drawBehind {
                val d = drift
                drawCircle(
                    color = scheme.onPrimary.copy(alpha = 0.10f),
                    radius = 90.dp.toPx(),
                    center = Offset(
                        size.width * 0.88f - 30.dp.toPx() * d,
                        size.height * 0.22f + 20.dp.toPx() * d
                    )
                )
                drawCircle(
                    color = scheme.tertiary.copy(alpha = 0.30f),
                    radius = 56.dp.toPx(),
                    center = Offset(
                        size.width * 0.10f + 28.dp.toPx() * d,
                        size.height * 0.68f - 24.dp.toPx() * d
                    )
                )
                drawCircle(
                    color = scheme.onPrimary.copy(alpha = 0.07f),
                    radius = 130.dp.toPx(),
                    center = Offset(size.width * 0.55f - 20.dp.toPx() * d, size.height * 1.05f)
                )
            },
        content = content
    )
}

/**
 * Shared frame for Login and Register: CrewGrid logo and wordmark on top,
 * the screen title below, and the form inside a card.
 */
@Composable
fun AuthScaffold(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Theme background first, so the tinted gradient never shows the window behind it.
            .background(scheme.background)
            .background(
                Brush.verticalGradient(
                    colors = listOf(scheme.primary.copy(alpha = 0.14f), scheme.background),
                    endY = 1100f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = Dimens.ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            Reveal(index = 0, pop = true) { CrewGridLogo() }

            Spacer(Modifier.height(12.dp))

            Reveal(index = 1) { CrewGridWordmark() }

            Spacer(Modifier.height(28.dp))

            Reveal(index = 2) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Reveal(index = 3) {
                AppCard {
                    Column { content() }
                }
            }

            Spacer(Modifier.height(Dimens.Section))
        }
    }
}

/** A gear that turns slowly, so the logo is always gently alive. */
@Composable
private fun CrewGridLogo() {
    val scheme = MaterialTheme.colorScheme
    val spin = rememberInfiniteTransition(label = "gear")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gear_angle"
    )

    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = "CrewGrid",
            tint = scheme.onPrimary,
            modifier = Modifier
                .size(42.dp)
                .rotate(angle)
        )
    }
}

@Composable
private fun CrewGridWordmark() {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = scheme.onBackground)) { append("Crew") }
            withStyle(SpanStyle(color = scheme.primary)) { append("Grid") }
        },
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
}

/** Text field with a leading icon, tinted focus state and an eye toggle for passwords. */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        isError = isError,
        singleLine = true,
        label = { Text(label) },
        shape = AppShapes.Medium,
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Crossfade(targetState = passwordVisible, label = "password_eye") { visible ->
                        Icon(
                            imageVector = if (visible) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = if (visible) "Hide password" else "Show password"
                        )
                    }
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation()
        else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { onImeAction?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outlineVariant,
            focusedLabelColor = scheme.primary,
            focusedLeadingIconColor = scheme.primary,
            unfocusedLeadingIconColor = scheme.onSurfaceVariant,
            focusedContainerColor = scheme.primaryContainer.copy(alpha = 0.25f),
            unfocusedContainerColor = scheme.surfaceVariant.copy(alpha = 0.35f),
            cursorColor = scheme.primary
        )
    )
}

/** Kept for existing call sites. It is now the shared AppButton, so it looks and feels the same. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = isLoading
    )
}

/** Kept for existing call sites. It is now the shared animated error banner. */
@Composable
fun ErrorBanner(message: String?, modifier: Modifier = Modifier) {
    Box(modifier) { AnimatedErrorBanner(message) }
}
