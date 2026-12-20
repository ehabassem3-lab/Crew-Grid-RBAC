package com.example.taskmanger.features.team.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.team.presentation.events.EmployeeManagementEvent
import com.example.taskmanger.features.team.presentation.viewmodel.EmployeeManagementViewModel
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.ErrorState
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.delay

@Composable
fun EmployeeManagementScreen(
    viewModel: EmployeeManagementViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val departmentId = state.departmentId

    // The result banner sits at the top where it can be seen, and the success one
    // tucks itself away after a few seconds.
    val assignment = state.assignEmployee
    var successDismissed by remember(assignment) { mutableStateOf(false) }
    LaunchedEffect(assignment) {
        if (assignment is Resources.Success) {
            delay(3_000)
            successDismissed = true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {

        // Header and assignment feedback
        item {
            Column {
                Reveal(index = 0) {
                    ScreenHeader(
                        title = "My Team",
                        subtitle = "Assign Task To Your Employees",
                        action = {}
                    )
                }

                Spacer(Modifier.height(4.dp))



                AnimatedVisibility(
                    visible = assignment is Resources.Success && !successDismissed,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = "Employee assigned successfully!",
                            tone = Tone.Primary,
                            icon = Icons.Default.CheckCircle
                        )
                    }
                }

                AnimatedVisibility(
                    visible = assignment is Resources.Error,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = (assignment as? Resources.Error)?.message
                                ?: "Failed to assign employee.",
                            tone = Tone.Error,
                            icon = Icons.Default.Error
                        )
                    }
                }
            }
        }

        // =========================
        // Department Team
        // =========================

        item {
            val count = (state.departmentEmployees as? Resources.Success)?.data?.size
            SectionTitle(
                if (count != null) "Department employees · $count" else "Department employees"
            )
        }

        when (val result = state.departmentEmployees) {

            Resources.Idle,
            Resources.Loading -> {
                items(3) { EmployeeSkeletonCard() }
            }

            is Resources.Success -> {
                val employees = result.data.orEmpty()

                if (employees.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Groups,
                            title = "No employees yet",
                            message = "Assign available employees below to build your team."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = employees,
                        key = { _, employee -> "team_${employee.uid}" }
                    ) { index, employee ->
                        Reveal(index = if (index < 6) index else 0) {
                            EmployeeCard(employee = employee)
                        }
                    }
                }
            }

            is Resources.Error -> {
                item {
                    ErrorState(
                        message = result.message ?: "Failed to load department employees.",
                        onRetry = {
                            departmentId?.let {
                                viewModel.doAction(
                                    EmployeeManagementEvent.LoadDepartmentEmployees(it)
                                )
                            }
                        }
                    )
                }
            }
        }

        // =========================
        // Available Employees
        // =========================

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HorizontalDivider(
                    modifier = Modifier.padding(bottom = Dimens.Gap),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                val count = (state.availableEmployees as? Resources.Success)?.data?.size
                SectionTitle(
                    if (count != null) "Available employees · $count" else "Available employees"
                )

                Text(
                    text = "Assign unassigned employees to your department.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (val result = state.availableEmployees) {

            Resources.Idle,
            Resources.Loading -> {
                items(2) { EmployeeSkeletonCard() }
            }

            is Resources.Success -> {
                val employees = result.data.orEmpty()

                if (employees.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.PersonSearch,
                            title = "Everyone is assigned",
                            message = "There are no unassigned employees available right now."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = employees,
                        key = { _, employee -> "available_${employee.uid}" }
                    ) { index, employee ->
                        Reveal(index = if (index < 6) index else 0) {
                            AvailableEmployeeCard(
                                employee = employee,
                                isAssigning = state.assigningEmployeeId == employee.uid,
                                onAssign = {
                                    departmentId?.let {
                                        viewModel.doAction(
                                            EmployeeManagementEvent.AssignEmployee(
                                                employeeId = employee.uid,
                                                departmentId = it
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            is Resources.Error -> {
                item {
                    ErrorState(
                        message = result.message ?: "Failed to load available employees.",
                        onRetry = {
                            departmentId?.let {
                                viewModel.doAction(
                                    EmployeeManagementEvent.LoadAvailableEmployees(it)
                                )
                            }
                        }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }
}

// =================================
// Employee Card
// =================================

@Composable
private fun EmployeeCard(employee: UserEntity) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = employee.name, tone = Tone.Tertiary, size = 48.dp)

            Spacer(Modifier.width(Dimens.Gap))

            Column(Modifier.weight(1f)) {
                Text(
                    text = employee.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = employee.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(text = "Employee", tone = Tone.Tertiary)
        }
    }
}

// =================================
// Available Employee Card
// =================================

@Composable
private fun AvailableEmployeeCard(
    employee: UserEntity,
    isAssigning: Boolean,
    onAssign: () -> Unit
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = employee.name, tone = Tone.Secondary, size = 48.dp)

            Spacer(Modifier.width(Dimens.Gap))

            Column(Modifier.weight(1f)) {
                Text(
                    text = employee.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = employee.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(8.dp))

            AppButton(
                text = "Assign",
                onClick = onAssign,
                icon = Icons.Default.PersonAdd,
                compact = true,
                enabled = !isAssigning,
                loading = isAssigning
            )
        }
    }
}

// =================================
// Loading placeholder
// =================================

/** Shimmering stand-in for an employee card while data loads. */
@Composable
private fun EmployeeSkeletonCard() {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBlock(Modifier.size(48.dp), shape = CircleShape)

            Spacer(Modifier.width(Dimens.Gap))

            Column {
                SkeletonBlock(
                    Modifier
                        .width(140.dp)
                        .height(16.dp)
                )
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    Modifier
                        .width(200.dp)
                        .height(12.dp)
                )
            }
        }
    }
}