package com.example.taskmanger.features.departments.presentation.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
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
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.pressable
import com.example.taskmanger.features.utilities.Resources
import java.util.Calendar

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

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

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
            .padding(Dimens.ScreenPadding)
            // Keeps the chat button off the last cards.
            .padding(bottom = 72.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Section)
    ) {

        ScreenHeader(
            title = "Dashboard",
            subtitle = "$greeting, ${user?.name?.substringBefore(' ') ?: "Manager"}",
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
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
                SectionTitle("Your department")

                // Fades between loading, error and the loaded card instead of snapping.
                Crossfade(
                    targetState = state.department,
                    animationSpec = Motion.spec(Motion.Medium),
                    label = "department_state"
                ) { result ->
                    when (result) {
                        Resources.Idle,
                        Resources.Loading -> SkeletonBlock(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            shape = AppShapes.Large
                        )

                        is Resources.Error -> ErrorState(
                            message = result.message ?: "Failed to load department",
                            onRetry = { viewModel.doAction(ManagerDashboardEvent.Refresh) }
                        )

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
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
            Reveal(index = 3) { SectionTitle("Quick actions") }

            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
                Reveal(index = 4, modifier = Modifier.weight(1f)) {
                    ActionTile(
                        title = "Employees",
                        description = "Manage your team",
                        icon = Icons.Default.Groups,
                        tone = Tone.Secondary,
                        onClick = onEmployeesClick
                    )
                }
                Reveal(index = 5, modifier = Modifier.weight(1f)) {
                    ActionTile(
                        title = "Tasks",
                        description = "Create and assign",
                        icon = Icons.Default.TaskAlt,
                        tone = Tone.Tertiary,
                        onClick = onTasksClick
                    )
                }
            }
        }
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
    val soft = scheme.onPrimary.copy(alpha = 0.08f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Large)
            .let { base -> if (onClick != null) base.pressable(onClick = onClick) else base }
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
    ) {
        // Soft circles in the corner give the card some depth.
        Canvas(Modifier.matchParentSize()) {
            drawCircle(soft, radius = size.height * 0.75f, center = Offset(size.width, 0f))
            drawCircle(
                soft,
                radius = size.height * 0.4f,
                center = Offset(size.width * 0.8f, size.height)
            )
        }

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
// Quick action tile
// =====================================================

@Composable
private fun ActionTile(
    title: String,
    description: String,
    icon: ImageVector,
    tone: Tone,
    onClick: () -> Unit
) {
    AppClickableCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            IconBadge(icon = icon, tone = tone, size = 48.dp)
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(Dimens.Gap))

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
}