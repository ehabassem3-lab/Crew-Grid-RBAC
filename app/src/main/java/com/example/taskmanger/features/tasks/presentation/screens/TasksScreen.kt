package com.example.taskmanger.features.tasks.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.tasks.domain.entities.CompletionRequestStatus
import com.example.taskmanger.features.tasks.domain.entities.DirectorApprovalStatus
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskFilter
import com.example.taskmanger.features.tasks.domain.entities.TaskScope
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.presentation.events.TaskEvent
import com.example.taskmanger.features.tasks.presentation.viewmodel.TaskViewModel
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.container
import com.example.taskmanger.features.ui.theme.onContainer
import com.example.taskmanger.features.ui.theme.pressable
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.delay

@Composable
fun TasksScreen(
    user: UserEntity,
    targetTaskId: String? = null,
    onTargetTaskHandled: () -> Unit = {},
    viewModel: TaskViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    var highlightedTaskId by remember { mutableStateOf<String?>(null) }

    // Form and filter state survives rotation and dark-mode changes.
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedEmployeeId by rememberSaveable { mutableStateOf("") }
    var employeeMenuExpanded by remember { mutableStateOf(false) }
    // Managers start on their team's tasks, not the ones the Director gave them.
    var selectedScope by rememberSaveable {
        mutableStateOf(if (user.role == UserRole.MANAGER) TaskScope.TEAM else TaskScope.TEAM)
    }
    var selectedFilter by rememberSaveable {
        mutableStateOf(if (user.role == UserRole.EMPLOYEE) TaskFilter.PENDING else TaskFilter.ALL)
    }

    val employees = (state.departmentEmployees as? Resources.Success)
        ?.data.orEmpty()

    val selectedEmployee = employees.find { it.uid == selectedEmployeeId }

    val tasksResource = if (user.role == UserRole.MANAGER) {
        state.departmentTasks
    } else {
        state.myTasks
    }

    // Remove the highlight after three seconds.
    LaunchedEffect(highlightedTaskId) {
        if (highlightedTaskId != null) {
            delay(3000)
            highlightedTaskId = null
        }
    }

    // Navigate to the task opened from a notification.
    LaunchedEffect(targetTaskId, tasksResource, selectedFilter, selectedScope) {

        val taskId = targetTaskId ?: return@LaunchedEffect

        val result = tasksResource as? Resources.Success
            ?: return@LaunchedEffect

        val tasks = result.data.orEmpty()

        // Nothing to open if the task isn't in the list at all.
        if (tasks.none { it.taskId == taskId }) {
            onTargetTaskHandled()
            return@LaunchedEffect
        }

        // If the active filters hide the task, widen them to All first. This effect then re-runs.
        val isVisible = { task: TaskEntity ->
            selectedFilter.matches(task) &&
                    (user.role != UserRole.MANAGER || selectedScope.matches(task, user.uid))
        }
        val taskIndex = tasks
            .filter { isVisible(it) }
            .indexOfFirst { it.taskId == taskId }

        if (taskIndex == -1) {
            selectedFilter = TaskFilter.ALL
            selectedScope = TaskScope.TEAM
            return@LaunchedEffect
        }

        // Number of LazyColumn items before the first task. Keep in sync with the items below:
        // heading, [create form, divider (manager only)], list heading, [scope row (manager only)],
        // filter row.
        val firstTaskIndex = when (user.role) {
            UserRole.MANAGER -> 6
            UserRole.EMPLOYEE -> 3
            UserRole.DIRECTOR -> 3
        }

        highlightedTaskId = taskId

        listState.animateScrollToItem(index = firstTaskIndex + taskIndex)

        onTargetTaskHandled()
    }

    // Reset the form after successful task creation.
    LaunchedEffect(state.createTaskResult) {
        if (state.createTaskResult is Resources.Success) {
            title = ""
            description = ""
            selectedEmployeeId = ""
            employeeMenuExpanded = false

            viewModel.doAction(TaskEvent.TaskCreationHandled)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {

        // Item 1: main heading with a task count
        item {
            val taskCount = ((tasksResource as? Resources.Success)?.data)?.size
            Column {
                Reveal(index = 0) {
                    ScreenHeader(
                        title = if (user.role == UserRole.MANAGER) "Department Tasks" else "My Tasks",
                        subtitle = if (user.role == UserRole.MANAGER) "Manage Your Department Tasks" else "",
                        action = {}
                    )
//                    Text(
//                        text = if (user.role == UserRole.MANAGER) "Department Tasks" else "My Tasks",
//                        style = MaterialTheme.typography.headlineMedium,
//                        fontWeight = FontWeight.Bold
//                    )
                }
                if (taskCount != null) {
                    Spacer(Modifier.height(4.dp))
                    Reveal(index = 1) {
                        Text(
                            text = if (taskCount == 1) "1 task" else "$taskCount tasks",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Items 2 and 3 (manager only): create-task form and divider
        if (user.role == UserRole.MANAGER) {

            item {
                Reveal(index = 2) {
                    CreateTaskSection(
                        title = title,
                        description = description,
                        selectedEmployee = selectedEmployee,
                        employees = employees,
                        employeeLoading = state.departmentEmployees is Resources.Loading,
                        menuExpanded = employeeMenuExpanded,
                        onTitleChange = { title = it },
                        onDescriptionChange = { description = it },
                        onMenuExpandedChange = { employeeMenuExpanded = it },
                        onEmployeeSelected = { employee ->
                            selectedEmployeeId = employee.uid
                            employeeMenuExpanded = false
                        },
                        onCreateTask = {
                            viewModel.doAction(
                                TaskEvent.CreateTask(
                                    title = title,
                                    description = description,
                                    assignedTo = selectedEmployeeId
                                )
                            )
                        },
                        isCreating = state.createTaskResult is Resources.Loading,
                        canCreate = title.isNotBlank() &&
                                selectedEmployeeId.isNotBlank() &&
                                state.createTaskResult !is Resources.Loading,
                        errorMessage = state.errorMessage,
                        successMessage = state.successMessage
                    )
                }
            }

            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // Task list heading
        item {
            SectionTitle(
                text = if (user.role == UserRole.MANAGER) "Department Task List" else "Assigned To Me"
            )
        }

        // Scope row (manager only): the team's tasks versus the ones the Director assigned to me
        if (user.role == UserRole.MANAGER) {
            item {
                val everything = (tasksResource as? Resources.Success)?.data
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskScope.values().forEach { scope ->
                        val selected = selectedScope == scope
                        val count = everything?.count { scope.matches(it, user.uid) }
                        FilterChip(
                            selected = selected,
                            onClick = { selectedScope = scope },
                            shape = AppShapes.Small,
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Done,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(if (count != null) "${scope.label} · $count" else scope.label)
                            }
                        )
                    }
                }
            }
        }

        // Status filter row (all roles), with a live count on each chip
        item {
            val counted = (tasksResource as? Resources.Success)?.data?.filter {
                user.role != UserRole.MANAGER || selectedScope.matches(it, user.uid)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.values().forEach { filter ->
                    val selected = selectedFilter == filter
                    val count = counted?.count { filter.matches(it) }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        shape = AppShapes.Small,
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Done,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(if (count != null) "${filter.label} · $count" else filter.label)
                        }
                    )
                }
            }
        }

        // Tasks loading and filtering
        when (tasksResource) {

            Resources.Loading,
            Resources.Idle -> {
                item { TaskSkeletons() }
            }

            is Resources.Error -> {
                item {
                    StatusBanner(
                        message = tasksResource.message ?: "Failed to load tasks.",
                        tone = Tone.Error,
                        icon = Icons.Default.Error
                    )
                }
            }

            is Resources.Success -> {

                val allTasks = tasksResource.data.orEmpty()

                val filteredTasks = allTasks.filter {
                    selectedFilter.matches(it) &&
                            (user.role != UserRole.MANAGER || selectedScope.matches(it, user.uid))
                }

                if (filteredTasks.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Task,
                            title = when (selectedFilter) {
                                TaskFilter.PENDING -> "No pending tasks"
                                TaskFilter.IN_PROGRESS -> "Nothing in progress"
                                TaskFilter.UNDER_REVIEW -> "Nothing under review"
                                TaskFilter.COMPLETED -> "No completed tasks"
                                TaskFilter.ALL -> "No tasks yet"
                            },
                            message = "New tasks will appear here as soon as they're assigned."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = filteredTasks,
                        key = { _, task -> task.taskId }
                    ) { index, task ->
                        Reveal(index = if (index < 6) index else 0) {
                            TaskCard(
                                task = task,
                                userRole = user.role,
                                currentUserId = user.uid,
                                isHighlighted = task.taskId == highlightedTaskId,
                                isRequestingCompletion =
                                    state.requestCompletionResult is Resources.Loading,
                                isReviewingCompletion =
                                    state.reviewCompletionResult is Resources.Loading,
                                isSubmittingDirectorReview =
                                    state.submitDirectorReviewResult is Resources.Loading,
                                onStartTask = {
                                    viewModel.doAction(
                                        TaskEvent.UpdateTaskStatus(
                                            taskId = task.taskId,
                                            status = TaskStatus.IN_PROGRESS
                                        )
                                    )
                                },
                                onRequestCompletion = {
                                    viewModel.doAction(
                                        TaskEvent.RequestTaskCompletion(taskId = task.taskId)
                                    )
                                },
                                onReviewCompletion = { approved, comment ->
                                    viewModel.doAction(
                                        TaskEvent.ReviewTaskCompletion(
                                            taskId = task.taskId,
                                            approved = approved,
                                            comment = comment
                                        )
                                    )
                                },
                                onSubmitDirectorReview = {
                                    viewModel.doAction(
                                        TaskEvent.SubmitTaskForDirectorReview(taskId = task.taskId)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // General operation messages
        if (state.errorMessage != null) {
            item {
                StatusBanner(
                    message = state.errorMessage.orEmpty(),
                    tone = Tone.Error,
                    icon = Icons.Default.Error
                )
            }
        }

        if (state.successMessage != null) {
            item {
                StatusBanner(
                    message = state.successMessage.orEmpty(),
                    tone = Tone.Primary,
                    icon = Icons.Default.CheckCircle
                )
            }
        }
    }
}

private fun String.toReadable(): String =
    lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }

@Composable
private fun CreateTaskSection(
    title: String,
    description: String,
    selectedEmployee: UserEntity?,
    employees: List<UserEntity>,
    employeeLoading: Boolean,
    menuExpanded: Boolean,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
    onEmployeeSelected: (UserEntity) -> Unit,
    onCreateTask: () -> Unit,
    isCreating: Boolean,
    canCreate: Boolean,
    errorMessage: String?,
    successMessage: String?
) {
    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            SectionTitle("Create new task")

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.Medium,
                label = { Text("Task title") },
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.Medium,
                label = { Text("Task description") },
                minLines = 3
            )

            Text(
                text = "Assign to",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EmployeePicker(
                selected = selectedEmployee,
                employees = employees,
                loading = employeeLoading,
                expanded = menuExpanded,
                onExpandedChange = onMenuExpandedChange,
                onSelected = onEmployeeSelected
            )

            AppButton(
                text = "Create task",
                onClick = onCreateTask,
                enabled = canCreate,
                loading = isCreating
            )

            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
            ) {
                StatusBanner(
                    message = errorMessage.orEmpty(),
                    tone = Tone.Error,
                    icon = Icons.Default.Error
                )
            }

            AnimatedVisibility(
                visible = successMessage != null,
                enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
            ) {
                StatusBanner(
                    message = successMessage.orEmpty(),
                    tone = Tone.Primary,
                    icon = Icons.Default.CheckCircle
                )
            }
        }
    }
}

/** Field-style selector with the chosen employee's avatar and a rotating chevron. */
@Composable
private fun EmployeePicker(
    selected: UserEntity?,
    employees: List<UserEntity>,
    loading: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (UserEntity) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val enabled = !loading && employees.isNotEmpty()

    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = Motion.spec(Motion.Medium),
        label = "picker_chevron"
    )
    val outline by animateColorAsState(
        targetValue = if (expanded) scheme.primary else scheme.outline,
        animationSpec = Motion.spec(Motion.Fast),
        label = "picker_border"
    )

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.6f)
                .clip(AppShapes.Medium)
                .pressable(enabled = enabled) { onExpandedChange(true) }
                .border(1.dp, outline, AppShapes.Medium)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected != null) {
                Avatar(name = selected.name, tone = Tone.Tertiary, size = 32.dp)
                Spacer(Modifier.width(12.dp))
            }

            Text(
                text = selected?.name ?: when {
                    loading -> "Loading employees..."
                    employees.isEmpty() -> "No employees available"
                    else -> "Select employee"
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected != null) scheme.onSurface else scheme.onSurfaceVariant
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.rotate(chevron)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            employees.forEach { employee ->
                DropdownMenuItem(
                    leadingIcon = {
                        Avatar(name = employee.name, tone = Tone.Tertiary, size = 32.dp)
                    },
                    text = {
                        Column {
                            Text(employee.name, fontWeight = FontWeight.Medium)
                            Text(
                                text = employee.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = { onSelected(employee) }
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    userRole: UserRole,
    currentUserId: String,
    isHighlighted: Boolean = false,
    isRequestingCompletion: Boolean,
    isReviewingCompletion: Boolean,
    isSubmittingDirectorReview: Boolean,
    onStartTask: () -> Unit,
    onRequestCompletion: () -> Unit,
    onReviewCompletion: (approved: Boolean, comment: String?) -> Unit,
    onSubmitDirectorReview: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    var managerComment by rememberSaveable(task.taskId) { mutableStateOf("") }

    // A task opened from a notification glows, then fades back to normal.
    val cardColor by animateColorAsState(
        targetValue = if (isHighlighted) scheme.primaryContainer else scheme.surface,
        animationSpec = tween(durationMillis = 600),
        label = "task_highlight"
    )

    val statusTone = when (task.status) {
        TaskStatus.PENDING -> Tone.Secondary
        TaskStatus.IN_PROGRESS -> Tone.Tertiary
        TaskStatus.COMPLETED -> Tone.Primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                StatusChip(text = task.status.name.toReadable(), tone = statusTone)
            }

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            // Completion request status
            when (task.completionRequestStatus) {
                CompletionRequestStatus.NONE -> Unit

                CompletionRequestStatus.PENDING -> StatusBanner(
                    message = "Completion request: waiting for manager review",
                    tone = Tone.Tertiary,
                    icon = Icons.Default.Schedule
                )

                CompletionRequestStatus.APPROVED -> StatusBanner(
                    message = "Completion request: approved",
                    tone = Tone.Primary,
                    icon = Icons.Default.CheckCircle
                )

                CompletionRequestStatus.REJECTED -> StatusBanner(
                    message = "Completion request: rejected",
                    tone = Tone.Error,
                    icon = Icons.Default.Cancel
                )
            }

            // Director approval information for tasks assigned to this Manager.
            if (
                userRole == UserRole.MANAGER &&
                task.assignedTo == currentUserId &&
                task.assignedBy != currentUserId
            ) {
                when (task.directorApprovalStatus) {

                    DirectorApprovalStatus.NONE -> Unit

                    DirectorApprovalStatus.PENDING -> StatusBanner(
                        message = "Director approval: waiting for review",
                        tone = Tone.Tertiary,
                        icon = Icons.Default.Schedule
                    )

                    DirectorApprovalStatus.APPROVED -> StatusBanner(
                        message = "Director approval: approved",
                        tone = Tone.Primary,
                        icon = Icons.Default.CheckCircle
                    )

                    DirectorApprovalStatus.REJECTED -> StatusBanner(
                        message = "Director approval: rejected",
                        tone = Tone.Error,
                        icon = Icons.Default.Cancel
                    )
                }

                if (!task.directorComment.isNullOrBlank()) {
                    FeedbackBox(label = "Director feedback", text = task.directorComment.orEmpty())
                }
            }

            // Employee can see the manager's feedback.
            if (
                userRole == UserRole.EMPLOYEE &&
                !task.managerComment.isNullOrBlank()
            ) {
                FeedbackBox(label = "Manager feedback", text = task.managerComment.orEmpty())
            }

            HorizontalDivider(color = scheme.outlineVariant)

            // Role-specific actions
            when (userRole) {

                UserRole.EMPLOYEE -> {
                    when {
                        task.status == TaskStatus.PENDING -> {
                            AppButton(text = "Start task", onClick = onStartTask)
                        }

                        task.status == TaskStatus.IN_PROGRESS &&
                                task.completionRequestStatus in listOf(
                            CompletionRequestStatus.NONE,
                            CompletionRequestStatus.REJECTED
                        ) -> {
                            AppButton(
                                text = "Request completion",
                                onClick = onRequestCompletion,
                                enabled = !isRequestingCompletion,
                                loading = isRequestingCompletion
                            )
                        }

                        task.completionRequestStatus == CompletionRequestStatus.PENDING -> {
                            Text(
                                text = "Your task is waiting for manager approval.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        task.status == TaskStatus.COMPLETED -> {
                            Text(
                                text = "This task has been completed and approved.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = scheme.primary
                            )
                        }
                    }
                }

                UserRole.MANAGER -> {
                    when {

                        // Existing Employee completion review workflow.
                        task.completionRequestStatus == CompletionRequestStatus.PENDING -> {

                            Text(
                                text = "Employee requested task completion.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = managerComment,
                                onValueChange = { managerComment = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.Medium,
                                label = { Text("Manager comment") },
                                placeholder = { Text("Required when rejecting") },
                                minLines = 2
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppButton(
                                    text = "Approve",
                                    onClick = { onReviewCompletion(true, managerComment) },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isReviewingCompletion
                                )

                                AppButton(
                                    text = "Reject",
                                    onClick = { onReviewCompletion(false, managerComment) },
                                    modifier = Modifier.weight(1f),
                                    tone = Tone.Error,
                                    filled = false,
                                    enabled = !isReviewingCompletion && managerComment.isNotBlank()
                                )
                            }

                            AnimatedVisibility(visible = isReviewingCompletion) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        // Manager can start a task assigned by the Director.
                        task.assignedTo == currentUserId &&
                                task.assignedBy != currentUserId &&
                                task.status == TaskStatus.PENDING -> {
                            AppButton(text = "Start task", onClick = onStartTask)
                        }

                        // Manager submits their Director-assigned task for review.
                        task.assignedTo == currentUserId &&
                                task.assignedBy != currentUserId &&
                                task.status == TaskStatus.IN_PROGRESS &&
                                task.directorApprovalStatus in listOf(
                            DirectorApprovalStatus.NONE,
                            DirectorApprovalStatus.REJECTED
                        ) -> {

                            val rejected =
                                task.directorApprovalStatus == DirectorApprovalStatus.REJECTED

                            Text(
                                text = if (rejected) {
                                    "The Director rejected this task. You can submit it again."
                                } else {
                                    "This task is ready for Director review."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )

                            AppButton(
                                text = if (rejected) {
                                    "Resubmit for Director review"
                                } else {
                                    "Submit for Director review"
                                },
                                onClick = onSubmitDirectorReview,
                                enabled = !isSubmittingDirectorReview,
                                loading = isSubmittingDirectorReview
                            )
                        }

                        // Task is waiting for the Director.
                        task.assignedTo == currentUserId &&
                                task.directorApprovalStatus == DirectorApprovalStatus.PENDING -> {
                            Text(
                                text = "Waiting for Director approval.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.tertiary
                            )
                        }

                        // Approved Director-assigned task.
                        task.assignedTo == currentUserId &&
                                task.directorApprovalStatus == DirectorApprovalStatus.APPROVED -> {
                            Text(
                                text = "The Director approved this task.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = scheme.primary
                            )
                        }

                        // Existing Manager-created task behavior.
                        task.status == TaskStatus.PENDING -> {
                            AppButton(text = "Start task", onClick = onStartTask)
                        }

                        task.status == TaskStatus.COMPLETED -> {
                            Text(
                                text = "Task completed.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = scheme.primary
                            )
                        }
                    }
                }

                UserRole.DIRECTOR -> {
                    Text(
                        text = "View only",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Small pill showing a task's status in its tone color. */
@Composable
private fun StatusChip(text: String, tone: Tone) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = tone.onContainer(),
        modifier = Modifier
            .clip(CircleShape)
            .background(tone.container())
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Quoted feedback from a manager or director. */
@Composable
private fun FeedbackBox(label: String, text: String) {
    Column(
        modifier = Modifier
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

/** Shimmering stand-ins for task cards while the list loads. */
@Composable
private fun TaskSkeletons() {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
        repeat(3) {
            AppCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBlock(
                        Modifier
                            .width(160.dp)
                            .height(18.dp)
                    )
                    SkeletonBlock(
                        Modifier
                            .width(72.dp)
                            .height(22.dp), shape = CircleShape
                    )
                }
                Spacer(Modifier.height(14.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(14.dp)
                )
                Spacer(Modifier.height(18.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth()
                        .height(40.dp), shape = AppShapes.Medium
                )
            }
        }
    }
}
