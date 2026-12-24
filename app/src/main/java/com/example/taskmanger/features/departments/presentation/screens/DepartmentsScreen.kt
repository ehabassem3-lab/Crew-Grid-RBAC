package com.example.taskmanger.features.departments.presentation.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.presentation.viewmodel.ManagerAssignmentEvent
import com.example.taskmanger.features.auth.presentation.viewmodel.ManagerAssignmentViewModel
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.presentation.viewmodel.DepartmentEvent
import com.example.taskmanger.features.departments.presentation.viewmodel.DepartmentViewModel
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SelectableCard
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.delay

@Composable
fun DepartmentsScreen(
    viewModel: DepartmentViewModel = hiltViewModel(),
    managerViewModel: ManagerAssignmentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val managerState by managerViewModel.state.collectAsStateWithLifecycle()

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var selectedDepartment by remember { mutableStateOf<DepartmentEntity?>(null) }

    var successText by remember { mutableStateOf("") }

    LaunchedEffect(managerState.successMessage) {
        managerState.successMessage?.let { message ->
            successText = message
            selectedDepartment = null
            delay(3_000)
            managerViewModel.doAction(ManagerAssignmentEvent.ClearMessages)
        }
    }

    val departments = (state.departments as? Resources.Success)?.data
    val unassignedCount = departments.orEmpty().count { it.managerId.isNullOrBlank() }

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
                    title = "Departments",
                    subtitle = "Departments and who manages them.",
                    action = {
                        AppButton(
                            text = "Create",
                            onClick = { showCreateDialog = true },
                            icon = Icons.Default.Add,
                            compact = true
                        )
                    }
                )

                if (departments != null) {
                    Reveal(index = 2) {
                        Row(
                            modifier = Modifier.padding(top = Dimens.Gap),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusChip(
                                text = if (departments.size == 1) "1 department"
                                else "${departments.size} departments",
                                tone = Tone.Primary
                            )
                            if (unassignedCount > 0) {
                                StatusChip(
                                    text = "$unassignedCount unassigned",
                                    tone = Tone.Secondary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = managerState.successMessage != null,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = successText,
                            tone = Tone.Primary,
                            icon = Icons.Default.CheckCircle
                        )
                    }
                }
            }
        }

        when (val result = state.departments) {
            Resources.Idle,
            Resources.Loading -> {
                items(3) { SkeletonDepartmentCard() }
            }

            is Resources.Success -> {
                val list = result.data.orEmpty()

                if (list.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Business,
                            title = "No departments yet",
                            message = "Tap Create to add your first department."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = list,
                        key = { _, department -> department.id }
                    ) { index, department ->
                        Reveal(index = if (index < 6) index + 2 else 0) {
                            DepartmentCard(
                                department = department,
                                onAssignManager = {
                                    selectedDepartment = department
                                    managerViewModel.doAction(ManagerAssignmentEvent.ClearMessages)
                                    managerViewModel.doAction(ManagerAssignmentEvent.LoadAvailableManagers)
                                }
                            )
                        }
                    }
                }
            }

            is Resources.Error -> {
                item {
                    StatusBanner(
                        message = result.message ?: "Failed to load departments.",
                        tone = Tone.Error,
                        icon = Icons.Default.Error
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateDepartmentDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, description ->
                viewModel.doAction(
                    DepartmentEvent.CreateDepartment(name = name, description = description)
                )
                showCreateDialog = false
            }
        )
    }

    selectedDepartment?.let { department ->
        val isAssigning = managerState.assignment is Resources.Loading

        AssignManagerDialog(
            departmentName = department.name,
            managers = managerState.availableManagers,
            isAssigning = isAssigning,
            errorMessage = managerState.errorMessage,
            onDismiss = { if (!isAssigning) selectedDepartment = null },
            onAssign = { managerId ->
                managerViewModel.doAction(
                    ManagerAssignmentEvent.AssignManager(
                        managerId = managerId,
                        departmentId = department.id
                    )
                )
            }
        )
    }
}

@Composable
private fun DepartmentCard(
    department: DepartmentEntity,
    onAssignManager: () -> Unit
) {
    val hasManager = !department.managerId.isNullOrBlank()

    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Default.Business, Tone.Secondary, size = 48.dp)

            Spacer(Modifier.width(Dimens.Gap))

            Column(Modifier.weight(1f)) {
                Text(
                    text = department.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (department.description.isNotBlank()) {
                    Text(
                        text = department.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(Dimens.Gap))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(Dimens.Gap))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusChip(
                text = if (hasManager) "Manager assigned" else "No manager",
                tone = if (hasManager) Tone.Primary else Tone.Secondary
            )

            if (!hasManager) {
                AppButton(
                    text = "Assign manager",
                    onClick = onAssignManager,
                    icon = Icons.Default.PersonAdd,
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun CreateDepartmentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppShapes.Large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Create department", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Department name") },
                    singleLine = true,
                    shape = AppShapes.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    shape = AppShapes.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            AppButton(
                text = "Create",
                onClick = { onCreate(name.trim(), description.trim()) },
                enabled = name.isNotBlank(),
                compact = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AssignManagerDialog(
    departmentName: String,
    managers: Resources<List<UserEntity>>,
    isAssigning: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onAssign: (String) -> Unit
) {
    var selectedManagerId by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppShapes.Large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Assign manager", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select a manager for $departmentName")

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (managers) {
                        Resources.Idle,
                        Resources.Loading -> repeat(2) {
                            SkeletonBlock(
                                Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = AppShapes.Medium
                            )
                        }

                        is Resources.Success -> {
                            val list = managers.data.orEmpty()

                            if (list.isEmpty()) {
                                Text(
                                    text = "No available employees to assign as managers.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                list.forEachIndexed { index, manager ->
                                    Reveal(index = index.coerceAtMost(6)) {
                                        SelectableCard(
                                            selected = selectedManagerId == manager.uid,
                                            onClick = {
                                                if (!isAssigning) selectedManagerId = manager.uid
                                            }
                                        ) {
                                            Avatar(
                                                name = manager.name,
                                                tone = Tone.Tertiary,
                                                size = 36.dp
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(manager.name, fontWeight = FontWeight.Medium)
                                                Text(
                                                    text = manager.email,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is Resources.Error -> Text(
                            text = managers.message ?: "Failed to load employees.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Outside the scrolling list so it is always in view.
                if (errorMessage != null) {
                    StatusBanner(
                        message = errorMessage,
                        tone = Tone.Error,
                        icon = Icons.Default.Error
                    )
                }
            }
        },
        confirmButton = {
            AppButton(
                text = "Assign",
                onClick = { selectedManagerId?.let(onAssign) },
                enabled = selectedManagerId != null &&
                        managers is Resources.Success &&
                        !isAssigning,
                loading = isAssigning,
                compact = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isAssigning) { Text("Cancel") }
        }
    )
}

@Composable
private fun SkeletonDepartmentCard() {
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
                .fillMaxWidth(0.5f)
                .height(14.dp)
        )
    }
}