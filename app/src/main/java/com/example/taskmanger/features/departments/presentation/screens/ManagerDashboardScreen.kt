package com.example.taskmanger.features.departments.presentation.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.presentation.viewmodel.AuthViewModel
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardEvent
import com.example.taskmanger.features.departments.presentation.viewmodel.ManagerDashboardViewModel
import com.example.taskmanger.features.ui.theme.AppClickableCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.ErrorState
import com.example.taskmanger.features.ui.theme.HeaderIconButton
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.pressable
import com.example.taskmanger.features.utilities.Resources

@Composable
fun ManagerDashboardScreen(
    viewModel: ManagerDashboardViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    // When null, the department card is informational and not tappable.
    onDepartmentsClick: (() -> Unit)? = null,
    onEmployeesClick: () -> Unit = {},
    onTasksClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val authState = authViewModel.state.collectAsStateWithLifecycle().value
    val user = (authState.user as? Resources.Success)?.data

    LaunchedEffect(user?.departmentId) {
        user?.departmentId?.let { departmentId ->
            viewModel.doAction(
                ManagerDashboardEvent.LoadDepartmentById(departmentId)
            )
        }
    }

    val isLoading = state.department is Resources.Loading

    // The refresh button spins while the department is loading.
    val spin = rememberInfiniteTransition(label = "refresh_spin")
    val spinAngle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "refresh_angle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Section)
    ) {

        ScreenHeader(
            title = "Dashboard",
            subtitle = "Welcome back, ${user?.name?.substringBefore(' ') ?: "Manager"}",
            action = {
                HeaderIconButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    onClick = {
                        user?.departmentId?.let { departmentId ->
                            viewModel.doAction(
                                ManagerDashboardEvent.LoadDepartmentById(departmentId)
                            )
                        }
                    },
                    modifier = Modifier.rotate(if (isLoading) spinAngle else 0f)
                )
            }
        )

        Reveal(index = 2) {
            when (val result = state.department) {

                Resources.Idle,
                Resources.Loading -> {
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = AppShapes.Large
                    )
                }

                is Resources.Error -> {
                    ErrorState(
                        message = result.message ?: "Failed to load department",
                        onRetry = { viewModel.doAction(ManagerDashboardEvent.Refresh) }
                    )
                }

                is Resources.Success -> {
                    val department = result.data
                    if (department != null) {
                        ManagerDepartmentCard(
                            department = department,
                            onClick = onDepartmentsClick
                        )
                    } else {
                        ErrorState(
                            message = "Department information is unavailable",
                            onRetry = { viewModel.doAction(ManagerDashboardEvent.Refresh) }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
            Reveal(index = 3) {
                DashboardActionCard(
                    title = "Employees",
                    description = "View and manage employees in your department",
                    icon = Icons.Default.Groups,
                    tone = Tone.Secondary,
                    onClick = onEmployeesClick
                )
            }

            Reveal(index = 4) {
                DashboardActionCard(
                    title = "Task Management",
                    description = "Create tasks and assign them to employees",
                    icon = Icons.Default.TaskAlt,
                    tone = Tone.Tertiary,
                    onClick = onTasksClick
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// =====================================================
// Department hero card (shows the department NAME, never its id)
// =====================================================

@Composable
private fun ManagerDepartmentCard(
    department: DepartmentEntity,
    onClick: (() -> Unit)?
) {
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Large)
            .let { base -> if (onClick != null) base.pressable(onClick = onClick) else base }
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.onPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "My department",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f)
                )

                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = scheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }

            Text(
                text = department.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimary
            )

            if (department.description.isNotBlank()) {
                Text(
                    text = department.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

// =====================================================
// Dashboard action card
// =====================================================

@Composable
private fun DashboardActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    tone: Tone,
    onClick: () -> Unit
) {
    AppClickableCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tone = tone, size = 48.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimens.Gap)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
