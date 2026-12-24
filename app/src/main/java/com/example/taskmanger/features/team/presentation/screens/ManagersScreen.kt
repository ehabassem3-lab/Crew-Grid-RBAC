package com.example.taskmanger.features.team.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.team.domain.usecase.ManagersEvent
import com.example.taskmanger.features.team.presentation.states.ManagerTeam
import com.example.taskmanger.features.team.presentation.states.ManagersState
import com.example.taskmanger.features.team.presentation.viewmodel.ManagersViewModel
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.ErrorState
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SelectableCard
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.pressable
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.delay

@Composable
fun ManagersScreen(
    viewModel: ManagersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The success banner confirms the assignment, then tucks itself away after a few seconds.
    val assignment = state.assignment
    var successDismissed by remember(assignment) { mutableStateOf(false) }
    LaunchedEffect(assignment) {
        if (assignment is Resources.Success) {
            delay(3_000)
            successDismissed = true
        }
    }

    val managerCount = (state.managers as? Resources.Success)?.data?.size
    val openDepartments = (state.departments as? Resources.Success)
        ?.data
        .orEmpty()
        .count { it.managerId.isNullOrBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            end = Dimens.ScreenPadding,
            top = Dimens.ScreenPadding,
            // Keeps the chat button off the last card.
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        item {
            Column {
                ScreenHeader(
                    title = "Managers",
                    subtitle = "Managers and their department teams.",
                    action = {
                        AppButton(
                            text = "Assign",
                            onClick = { viewModel.doAction(ManagersEvent.OpenAssignDialog) },
                            icon = Icons.Default.PersonAdd,
                            compact = true
                        )
                    }
                )

                // A quick summary, shown once the lists have loaded.
                if (managerCount != null) {
                    Reveal(index = 2) {
                        Row(
                            modifier = Modifier.padding(top = Dimens.Gap),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusChip(
                                text = if (managerCount == 1) "1 manager" else "$managerCount managers",
                                tone = Tone.Primary
                            )
                            if (openDepartments > 0) {
                                StatusChip(
                                    text = "$openDepartments unassigned",
                                    tone = Tone.Secondary
                                )
                            }
                        }
                    }
                }

                // Feedback sits inside the header so it adds no extra gap when hidden.
                AnimatedVisibility(
                    visible = assignment is Resources.Success && !successDismissed,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = "Manager assigned successfully!",
                            tone = Tone.Primary,
                            icon = Icons.Default.CheckCircle
                        )
                    }
                }

                AnimatedVisibility(
                    visible = assignment is Resources.Error && !state.showAssignDialog,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = (assignment as? Resources.Error)?.message
                                ?: "Failed to assign manager.",
                            tone = Tone.Error,
                            icon = Icons.Default.Error
                        )
                    }
                }
            }
        }

        when (val result = state.managers) {
            Resources.Idle,
            Resources.Loading -> {
                items(3) { SkeletonTeamCard() }
            }

            is Resources.Success -> {
                val teams = result.data.orEmpty()

                if (teams.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Groups,
                            title = "No managers yet",
                            message = "Managers will show up here once they're assigned to a department."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = teams,
                        key = { _, team -> team.manager.uid }
                    ) { index, team ->
                        // Only the first few cards stagger.
                        Reveal(index = if (index < 6) index + 2 else 0) {
                            ManagerTeamCard(team = team)
                        }
                    }
                }
            }

            is Resources.Error -> {
                item {
                    ErrorState(
                        message = result.message ?: "Failed to load managers.",
                        onRetry = { viewModel.doAction(ManagersEvent.Refresh) }
                    )
                }
            }
        }
    }

    if (state.showAssignDialog) {
        AssignManagerDialog(
            state = state,
            onSelectEmployee = { employeeId ->
                viewModel.doAction(ManagersEvent.SelectEmployee(employeeId))
            },
            onSelectDepartment = { departmentId ->
                viewModel.doAction(ManagersEvent.SelectDepartment(departmentId))
            },
            onAssign = {
                val employeeId = state.selectedEmployeeId
                val departmentId = state.selectedDepartmentId

                if (employeeId != null && departmentId != null) {
                    viewModel.doAction(
                        ManagersEvent.AssignManager(
                            managerId = employeeId,
                            departmentId = departmentId
                        )
                    )
                }
            },
            onDismiss = { viewModel.doAction(ManagersEvent.CloseAssignDialog) }
        )
    }
}

@Composable
private fun AssignManagerDialog(
    state: ManagersState,
    onSelectEmployee: (String) -> Unit,
    onSelectDepartment: (String) -> Unit,
    onAssign: () -> Unit,
    onDismiss: () -> Unit
) {
    val availableDepartments =
        (state.departments as? Resources.Success)
            ?.data
            .orEmpty()
            .filter { it.managerId.isNullOrBlank() }

    val assignment = state.assignment
    val isLoading = assignment is Resources.Loading

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        shape = AppShapes.Large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Assign Manager",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepLabel(step = 1, text = "Select an available employee")

                when (val result = state.availableEmployees) {
                    Resources.Idle,
                    Resources.Loading -> OptionSkeletons()

                    is Resources.Success -> {
                        val employees = result.data.orEmpty()

                        if (employees.isEmpty()) {
                            Text(
                                text = "No available employees found.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            employees.forEachIndexed { index, employee ->
                                Reveal(index = index.coerceAtMost(6)) {
                                    SelectableCard(
                                        selected = state.selectedEmployeeId == employee.uid,
                                        onClick = { onSelectEmployee(employee.uid) }
                                    ) {
                                        Avatar(
                                            name = employee.name,
                                            tone = Tone.Tertiary,
                                            size = 36.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = employee.name,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = employee.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is Resources.Error -> {
                        Text(
                            text = result.message ?: "Failed to load employees.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                StepLabel(step = 2, text = "Select an unassigned department")

                when (val result = state.departments) {
                    Resources.Idle,
                    Resources.Loading -> OptionSkeletons()

                    is Resources.Success -> {
                        if (availableDepartments.isEmpty()) {
                            Text(
                                text = "All departments already have managers.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            availableDepartments.forEachIndexed { index, department ->
                                Reveal(index = index.coerceAtMost(6)) {
                                    SelectableCard(
                                        selected = state.selectedDepartmentId == department.id,
                                        onClick = { onSelectDepartment(department.id) }
                                    ) {
                                        IconBadge(
                                            Icons.Default.Business,
                                            Tone.Secondary,
                                            size = 36.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = department.name,
                                                fontWeight = FontWeight.Medium
                                            )
                                            if (department.description.isNotBlank()) {
                                                Text(
                                                    text = department.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is Resources.Error -> {
                        Text(
                            text = result.message ?: "Failed to load departments.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                AnimatedVisibility(
                    visible = assignment is Resources.Error,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
                ) {
                    StatusBanner(
                        message = (assignment as? Resources.Error)?.message ?: "Assignment failed.",
                        tone = Tone.Error,
                        icon = Icons.Default.Error
                    )
                }
            }
        },
        confirmButton = {
            AppButton(
                text = "Confirm",
                onClick = onAssign,
                enabled = state.selectedEmployeeId != null &&
                        state.selectedDepartmentId != null &&
                        !isLoading,
                loading = isLoading,
                compact = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancel")
            }
        }
    )
}

/** Numbered heading for each step of the dialog. */
@Composable
private fun StepLabel(step: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(name = step.toString(), tone = Tone.Primary, size = 24.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Placeholder rows shown while the dialog's options load. */
@Composable
private fun OptionSkeletons() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) {
            SkeletonBlock(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = AppShapes.Medium
            )
        }
    }
}

@Composable
private fun ManagerTeamCard(team: ManagerTeam) {
    // Tap the header to collapse or expand the team.
    var expanded by rememberSaveable(team.manager.uid) { mutableStateOf(true) }

    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = Motion.spec(Motion.Medium),
        label = "chevron"
    )

    // Shown next to the department, so the size of a team is visible even when collapsed.
    val employeeCount = (team.employees as? Resources.Success)?.data?.size

    AppCard(modifier = Modifier.animateContentSize(Motion.spec(Motion.Medium))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(name = team.manager.name, tone = Tone.Primary, size = 48.dp)

            Spacer(Modifier.width(Dimens.Gap))

            Column(Modifier.weight(1f)) {
                Text(
                    text = team.manager.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = team.manager.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse team" else "Expand team",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(chevronAngle)
            )
        }

        Spacer(Modifier.height(Dimens.Gap))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(Dimens.Gap))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Default.Business, Tone.Secondary, size = 40.dp)

            Spacer(Modifier.width(Dimens.Gap))

            Column(Modifier.weight(1f)) {
                Text(
                    text = "Department",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = team.department?.name ?: "No department assigned",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (employeeCount != null) {
                Spacer(Modifier.width(8.dp))
                StatusChip(
                    text = if (employeeCount == 1) "1 employee" else "$employeeCount employees",
                    tone = Tone.Tertiary
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(Motion.spec(Motion.Medium)) + expandVertically(Motion.spec(Motion.Medium)),
            exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
        ) {
            Column {
                Spacer(Modifier.height(Dimens.Gap))
                EmployeesSection(team)
            }
        }
    }
}

@Composable
private fun EmployeesSection(team: ManagerTeam) {
    when (val employees = team.employees) {
        Resources.Idle,
        Resources.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }

        is Resources.Success -> {
            val employeeList = employees.data.orEmpty()

            if (employeeList.isEmpty()) {
                Text(
                    text = "No employees in this department yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // The team sits on a soft panel so it reads as one group.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppShapes.Medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Employees (${employeeList.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(4.dp))

                    employeeList.forEachIndexed { index, employee ->
                        Reveal(index = index.coerceAtMost(6)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Avatar(name = employee.name, tone = Tone.Tertiary, size = 36.dp)

                                Spacer(Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = employee.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = employee.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        is Resources.Error -> {
            Text(
                text = employees.message ?: "Failed to load department employees.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Grey shimmering placeholder shaped like a manager card. */
@Composable
private fun SkeletonTeamCard() {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBlock(Modifier.size(48.dp), shape = CircleShape)

            Spacer(Modifier.width(Dimens.Gap))

            Column {
                SkeletonBlock(
                    Modifier
                        .width(150.dp)
                        .height(18.dp)
                )
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    Modifier
                        .width(210.dp)
                        .height(12.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
        )
        Spacer(Modifier.height(8.dp))
        SkeletonBlock(
            Modifier
                .fillMaxWidth(0.7f)
                .height(14.dp)
        )
    }
}