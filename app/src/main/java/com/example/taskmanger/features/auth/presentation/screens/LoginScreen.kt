package com.example.taskmanger.features.auth.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.R
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthState
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.ui.components.AppTextField
import com.example.taskmanger.features.ui.components.AuthScaffold
import com.example.taskmanger.features.ui.components.ErrorBanner
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.utilities.Resources
import kotlin.math.roundToInt

@Composable
fun LoginScreen(
    state: AuthState,
    onAction: (AuthEvent) -> Unit,
    onNavigateToRegister: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isLoading = state.user is Resources.Loading
    val errorMessage = (state.user as? Resources.Error)?.message

    val canSubmit = state.emailLogin.isNotBlank() &&
            state.passwordLogin.isNotBlank() &&
            !isLoading

    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current

    var lastError = remember { errorMessage.orEmpty() }

    val shake = remember { Animatable(0f) }


    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            lastError = errorMessage

            haptics.performHapticFeedback(
                HapticFeedbackType.LongPress
            )

            for (target in listOf(-18f, 16f, -12f, 8f, -4f, 0f)) {
                shake.animateTo(
                    target,
                    tween(durationMillis = 55)
                )
            }
        }
    }

    AuthScaffold(
        title = "Welcome back",
        subtitle = "Sign in to keep your tasks on track"
    ) {
        Column(
            modifier = Modifier.offset {
                IntOffset(shake.value.roundToInt(), 0)
            }
        ) {
            Reveal(index = 0) {
                AppTextField(
                    value = state.emailLogin,
                    onValueChange = {
                        onAction(AuthEvent.UpdateLoginEmail(it))
                    },
                    label = "Email",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !isLoading
                )
            }

            Spacer(Modifier.height(Dimens.Gap))

            Reveal(index = 1) {
                AppTextField(
                    value = state.passwordLogin,
                    onValueChange = {
                        onAction(AuthEvent.UpdateLoginPassword(it))
                    },
                    label = "Password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    enabled = !isLoading,
                    imeAction = ImeAction.Done,
                    onImeAction = {
                        focusManager.clearFocus()
                        onAction(AuthEvent.Login)
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(Motion.spec(Motion.Fast)) +
                    expandVertically(Motion.spec(Motion.Medium)),
            exit = fadeOut(Motion.spec(Motion.Fast)) +
                    shrinkVertically(Motion.spec(Motion.Fast))
        ) {
            ErrorBanner(message = errorMessage ?: lastError)
        }

        Spacer(Modifier.height(Dimens.Section))

        Reveal(index = 2) {
            AppButton(

                text = "Log in",
                onClick = {
                    focusManager.clearFocus()
                    onAction(AuthEvent.Login)
                },
                enabled = canSubmit,
                loading = isLoading
            )
        }

        Spacer(Modifier.height(12.dp))

        Reveal(index = 3) {
            AppButton(
                text = "Continue with Google ",
                onClick = {
                    focusManager.clearFocus()
                    onAction(AuthEvent.GoogleLogin)
                },
                enabled = !isLoading,
                loading = false
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(
                onClick = onNavigateToRegister,
                enabled = !isLoading
            ) {
                Text(
                    "Register",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
