package com.example.taskmanger.features.tasks.presentation.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.tasks.domain.entities.CompletionRequestStatus
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.presentation.events.TaskEvent
import com.example.taskmanger.features.tasks.presentation.viewmodel.TaskViewModel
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

    var highlightedTaskId by remember {
        mutableStateOf<String?>(null)
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedEmployeeId by remember { mutableStateOf("") }
    var employeeMenuExpanded by remember { mutableStateOf(false) }

    var selectedStatus by remember {
        mutableStateOf("PENDING")
    }

    val employees = (state.departmentEmployees as? Resources.Success)
        ?.data.orEmpty()

    val selectedEmployee = employees.find {
        it.uid == selectedEmployeeId
    }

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
    LaunchedEffect(targetTaskId, tasksResource, selectedStatus) {

        val taskId = targetTaskId ?: return@LaunchedEffect

        val result = tasksResource as? Resources.Success
            ?: return@LaunchedEffect

        // Reset the employee filter so the requested task is visible.
        if (
            user.role == UserRole.EMPLOYEE &&
            selectedStatus != "ALL"
        ) {
            selectedStatus = "ALL"
            return@LaunchedEffect
        }

        val tasks = result.data.orEmpty()

        val taskIndex = tasks.indexOfFirst {
            it.taskId == taskId
        }

        if (taskIndex == -1) {
            onTargetTaskHandled()
            return@LaunchedEffect
        }

        // Number of LazyColumn items before the first task.
        val firstTaskIndex = when (user.role) {
            UserRole.MANAGER -> 4
            UserRole.EMPLOYEE -> 3
            UserRole.DIRECTOR -> 2
        }

        highlightedTaskId = taskId

        listState.animateScrollToItem(
            index = firstTaskIndex + taskIndex
        )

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

    Scaffold { paddingValues ->

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Main heading
            item {
                Text(
                    text = if (user.role == UserRole.MANAGER) {
                        "Department Tasks"
                    } else {
                        "My Tasks"
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Manager Create Task Form
            if (user.role == UserRole.MANAGER) {

                item {
                    CreateTaskSection(
                        title = title,
                        description = description,
                        selectedEmployee = selectedEmployee?.name,
                        employees = employees,
                        employeeLoading = state.departmentEmployees is Resources.Loading,
                        menuExpanded = employeeMenuExpanded,
                        onTitleChange = { title = it },
                        onDescriptionChange = { description = it },
                        onMenuExpandedChange = {
                            employeeMenuExpanded = it
                        },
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

                item {
                    HorizontalDivider()
                }
            }

            // Task list heading
            item {
                Text(
                    text = if (user.role == UserRole.MANAGER) {
                        "Department Task List"
                    } else {
                        "Assigned To Me"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // Employee status filters
            if (user.role == UserRole.EMPLOYEE) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Filter Tasks",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "ALL",
                                "PENDING",
                                "IN_PROGRESS",
                                "UNDER_REVIEW",
                                "COMPLETED"
                            ).forEach { status ->

                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = {
                                        selectedStatus = status
                                    },
                                    label = {
                                        Text(status.replace("_", " "))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Tasks loading and filtering
            when (tasksResource) {

                Resources.Loading -> {
                    item {
                        LoadingTasks()
                    }
                }

                Resources.Idle -> {
                    item {
                        Text("Waiting for tasks...")
                    }
                }

                is Resources.Error -> {
                    item {
                        Text(
                            text = tasksResource.message
                                ?: "Failed to load tasks.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                is Resources.Success -> {

                    val allTasks = tasksResource.data.orEmpty()

                    val filteredTasks = if (user.role != UserRole.EMPLOYEE) {
                        allTasks
                    } else {
                        when (selectedStatus) {

                            "PENDING" -> allTasks.filter {
                                it.status == TaskStatus.PENDING &&
                                        it.completionRequestStatus !=
                                        CompletionRequestStatus.PENDING
                            }

                            "IN_PROGRESS" -> allTasks.filter {
                                it.status == TaskStatus.IN_PROGRESS &&
                                        it.completionRequestStatus !=
                                        CompletionRequestStatus.PENDING
                            }

                            "UNDER_REVIEW" -> allTasks.filter {
                                it.completionRequestStatus ==
                                        CompletionRequestStatus.PENDING
                            }

                            "COMPLETED" -> allTasks.filter {
                                it.status == TaskStatus.COMPLETED
                            }

                            else -> allTasks
                        }
                    }

                    if (filteredTasks.isEmpty()) {
                        item {
                            Text(
                                text = when (selectedStatus) {
                                    "PENDING" -> "No pending tasks."
                                    "IN_PROGRESS" -> "No tasks in progress."
                                    "UNDER_REVIEW" -> "No tasks under review."
                                    "COMPLETED" -> "No completed tasks."
                                    else -> "No tasks available yet."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        items(
                            items = filteredTasks,
                            key = { it.taskId }
                        ) { task ->

                            TaskCard(
                                task = task,
                                userRole = user.role,
                                isHighlighted = task.taskId == highlightedTaskId,
                                isRequestingCompletion =
                                    state.requestCompletionResult is Resources.Loading,
                                isReviewingCompletion =
                                    state.reviewCompletionResult is Resources.Loading,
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
                                        TaskEvent.RequestTaskCompletion(
                                            taskId = task.taskId
                                        )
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
                                }
                            )
                        }
                    }
                }
            }

            // General operation messages
            if (state.errorMessage != null) {
                item {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (state.successMessage != null) {
                item {
                    Text(
                        text = state.successMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateTaskSection(
    title: String,
    description: String,
    selectedEmployee: String?,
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Create New Task",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Task Title") },
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Task Description") },
                minLines = 3
            )

            Text(
                text = "Assign To",
                style = MaterialTheme.typography.titleMedium
            )

            Column {
                Button(
                    onClick = {
                        onMenuExpandedChange(true)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !employeeLoading && employees.isNotEmpty()
                ) {
                    Text(
                        text = selectedEmployee ?: when {
                            employeeLoading -> "Loading employees..."
                            employees.isEmpty() -> "No employees available"
                            else -> "Select Employee"
                        }
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        onMenuExpandedChange(false)
                    },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    employees.forEach { employee ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(employee.name)
                                    Text(
                                        text = employee.email,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            },
                            onClick = {
                                onEmployeeSelected(employee)
                            }
                        )
                    }
                }
            }

            Button(
                onClick = onCreateTask,
                modifier = Modifier.fillMaxWidth(),
                enabled = canCreate
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Create Task")
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (successMessage != null) {
                Text(
                    text = successMessage,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    userRole: UserRole,
    isHighlighted: Boolean = false,
    isRequestingCompletion: Boolean,
    isReviewingCompletion: Boolean,
    onStartTask: () -> Unit,
    onRequestCompletion: () -> Unit,
    onReviewCompletion: (approved: Boolean, comment: String?) -> Unit
) {
    var managerComment by remember(task.taskId) {
        mutableStateOf("")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Status: ${task.status.name.replace("_", " ")}",
                style = MaterialTheme.typography.labelLarge,
                color = when (task.status) {
                    TaskStatus.PENDING ->
                        MaterialTheme.colorScheme.secondary

                    TaskStatus.IN_PROGRESS ->
                        MaterialTheme.colorScheme.tertiary

                    TaskStatus.COMPLETED ->
                        MaterialTheme.colorScheme.primary
                }
            )

            // Completion request status
            if (task.completionRequestStatus != CompletionRequestStatus.NONE) {
                Text(
                    text = when (task.completionRequestStatus) {
                        CompletionRequestStatus.NONE -> ""
                        CompletionRequestStatus.PENDING ->
                            "Completion request: Waiting for manager review"

                        CompletionRequestStatus.APPROVED ->
                            "Completion request: Approved"

                        CompletionRequestStatus.REJECTED ->
                            "Completion request: Rejected"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (task.completionRequestStatus) {
                        CompletionRequestStatus.PENDING ->
                            MaterialTheme.colorScheme.tertiary

                        CompletionRequestStatus.APPROVED ->
                            MaterialTheme.colorScheme.primary

                        CompletionRequestStatus.REJECTED ->
                            MaterialTheme.colorScheme.error

                        CompletionRequestStatus.NONE ->
                            MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            // Employee can see the manager's feedback.
            if (
                userRole == UserRole.EMPLOYEE &&
                !task.managerComment.isNullOrBlank()
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Manager Feedback",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = task.managerComment.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            HorizontalDivider()

            // Role-specific actions
            when (userRole) {

                UserRole.EMPLOYEE -> {
                    when {
                        task.status == TaskStatus.PENDING -> {
                            Button(
                                onClick = onStartTask,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Start Task")
                            }
                        }

                        task.status == TaskStatus.IN_PROGRESS &&
                                task.completionRequestStatus in listOf(
                            CompletionRequestStatus.NONE,
                            CompletionRequestStatus.REJECTED
                        ) -> {
                            Button(
                                onClick = onRequestCompletion,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isRequestingCompletion
                            ) {
                                if (isRequestingCompletion) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Request Completion")
                                }
                            }
                        }

                        task.completionRequestStatus ==
                                CompletionRequestStatus.PENDING -> {
                            Text(
                                text = "Your task is waiting for manager approval.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        task.status == TaskStatus.COMPLETED -> {
                            Text(
                                text = "This task has been completed and approved.",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                UserRole.MANAGER -> {
                    when {
                        task.completionRequestStatus ==
                                CompletionRequestStatus.PENDING -> {

                            Text(
                                text = "Employee requested task completion.",
                                style = MaterialTheme.typography.titleSmall
                            )

                            OutlinedTextField(
                                value = managerComment,
                                onValueChange = { managerComment = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Manager Comment")
                                },
                                placeholder = {
                                    Text("Required when rejecting")
                                },
                                minLines = 2
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onReviewCompletion(
                                            true,
                                            managerComment
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isReviewingCompletion
                                ) {
                                    Text("Approve")
                                }

                                Button(
                                    onClick = {
                                        onReviewCompletion(
                                            false,
                                            managerComment
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isReviewingCompletion &&
                                            managerComment.isNotBlank()
                                ) {
                                    Text("Reject")
                                }
                            }

                            if (isReviewingCompletion) {
                                CircularProgressIndicator(
                                    modifier = Modifier.height(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        task.status == TaskStatus.PENDING -> {
                            Button(
                                onClick = onStartTask,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Start Task")
                            }
                        }

                        task.status == TaskStatus.COMPLETED -> {
                            Text(
                                text = "Task completed.",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                UserRole.DIRECTOR -> {
                    Text(
                        text = "View only",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingTasks() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text("Loading tasks...")
    }
}
