package com.example.taskmanger.features.auth.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthState
import com.example.taskmanger.features.ui.components.AppTextField
import com.example.taskmanger.features.ui.components.AuthScaffold
import com.example.taskmanger.features.ui.components.ErrorBanner
import com.example.taskmanger.features.ui.components.PrimaryButton
import com.example.taskmanger.features.utilities.Resources

@Composable
fun RegisterScreen(
    state: AuthState,
    onAction: (AuthEvent) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val isLoading = state.user is Resources.Loading
    val errorMessage = (state.user as? Resources.Error)?.message
    val canSubmit = state.nameRegister.isNotBlank() &&
            state.emailRegister.isNotBlank() &&
            state.passwordRegister.isNotBlank() &&
            !isLoading
    val focusManager = LocalFocusManager.current

    AuthScaffold(
        title = "Create account",
        subtitle = "Join in and start organizing your work"
    ) {
        AppTextField(
            value = state.nameRegister,
            onValueChange = { onAction(AuthEvent.UpdateRegisterName(it)) },
            label = "Name",
            leadingIcon = Icons.Default.Person,
            enabled = !isLoading
        )

        Spacer(Modifier.height(14.dp))

        AppTextField(
            value = state.emailRegister,
            onValueChange = { onAction(AuthEvent.UpdateRegisterEmail(it)) },
            label = "Email",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        Spacer(Modifier.height(14.dp))

        AppTextField(
            value = state.passwordRegister,
            onValueChange = { onAction(AuthEvent.UpdateRegisterPassword(it)) },
            label = "Password",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            enabled = !isLoading,
            imeAction = ImeAction.Done,
            onImeAction = {
                focusManager.clearFocus()
                if (canSubmit) onAction(AuthEvent.Register)
            }
        )

        ErrorBanner(message = errorMessage)

        Spacer(Modifier.height(24.dp))

        PrimaryButton(
            text = "Register",
            onClick = { onAction(AuthEvent.Register) },
            enabled = canSubmit || isLoading,
            isLoading = isLoading
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onNavigateToLogin, enabled = !isLoading) {
                Text("Login", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
