package com.example.taskmanger.features.navigation.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.taskmanger.core.routes.AppRoutes
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardEvent
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardViewModel
import com.example.taskmanger.features.ui.components.HeaderBackground
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.InfoRow
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.utilities.Resources

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    viewModel: ManagerDashboardViewModel = hiltViewModel(),

    ) {
    val state = authViewModel.state.collectAsStateWithLifecycle().value
    val scheme = MaterialTheme.colorScheme
    val user = (state.user as? Resources.Success)?.data
    val isLoading = state.user is Resources.Loading

    val departmentState = viewModel.state.collectAsStateWithLifecycle()
    val department = (departmentState.value.department as? Resources.Success)?.data

    LaunchedEffect(user?.departmentId) {
        user?.departmentId?.let { departmentId ->
            viewModel.doAction(
                ManagerDashboardEvent.LoadDepartmentById(departmentId)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        HeaderBackground(Modifier.height(280.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = Dimens.Section),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Reveal(index = 0, pop = true) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(scheme.onPrimary.copy(alpha = 0.20f))
                            .border(2.dp, scheme.onPrimary.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.name?.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = scheme.onPrimary
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Reveal(index = 1) {
                    Text(
                        text = "Hello, ${user?.name ?: "there"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.onPrimary
                    )
                }
                Reveal(index = 2) {
                    Text(
                        text = "Welcome to Task Manager",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // The Scaffold's bottom bar already insets this content, so no navigationBarsPadding here.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = Dimens.ScreenPadding)
        ) {
            Spacer(Modifier.height(210.dp))

            Reveal(index = 3) {
                AppCard {
                    SectionTitle("Your profile")
                    Spacer(Modifier.height(16.dp))

                    if (user != null) {
                        Reveal(index = 4) {
                            InfoRow(Icons.Default.Person, "Name", user.name, Tone.Primary)
                        }
                        Spacer(Modifier.height(Dimens.Gap))
                        Reveal(index = 5) {
                            InfoRow(Icons.Default.Email, "Email", user.email, Tone.Secondary)
                        }
                        Spacer(Modifier.height(Dimens.Gap))
                        Reveal(index = 6) {
                            InfoRow(
                                Icons.Default.Star,
                                "Role",
                                user.role.name.lowercase().replaceFirstChar { it.uppercase() },
                                Tone.Tertiary
                            )
                        }
                        Spacer(Modifier.height(Dimens.Gap))
                        Reveal(index = 7) {

                            InfoRow(
                                icon = Icons.Default.Home,
                                label = "Department",
                                value = if (user.role.name == UserRole.DIRECTOR.name)
                                    "Director Of All Departments"
                                else department?.name
                                    ?: "UNKNOWN",


                                tone = Tone.Primary,
                            )
                        }
                    } else {
                        Text(
                            text = "No profile loaded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Section))

            Reveal(index = 8) {
                AppButton(
                    text = "Log out",
                    onClick = { authViewModel.doAction(AuthEvent.Logout) },
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    tone = Tone.Error,
                    filled = false,
                    enabled = !isLoading
                )
            }

            Spacer(Modifier.height(Dimens.Section))
        }
    }
}
