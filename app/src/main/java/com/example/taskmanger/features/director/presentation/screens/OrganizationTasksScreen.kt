package com.example.taskmanger.features.director.presentation.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.director.presentation.events.OrganizationTaskEvent
import com.example.taskmanger.features.director.presentation.viewmodel.OrganizationTaskViewModel
import com.example.taskmanger.features.tasks.domain.entities.DirectorApprovalStatus
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.ErrorState
import com.example.taskmanger.features.ui.theme.FeedbackBox
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SelectableCard
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.pressable
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun OrganizationTasksScreen(
    director: UserEntity,
    onBack: () -> Unit,
    viewModel: OrganizationTaskViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Form state survives rotation and dark-mode changes. The manager is stored by id.
    var selectedManagerId by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedDueDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var approvalFilter by rememberSaveable { mutableStateOf<DirectorApprovalStatus?>(null) }

    // Remembers which created task already cleared the form, so a recreated screen
    // doesn't wipe a half-written next task.
    var handledCreated by rememberSaveable { mutableStateOf(state.createdTask?.hashCode()) }

    val managerList = (state.managers as? Resources.Success)?.data.orEmpty()
    val selectedManager = managerList.firstOrNull { it.uid == selectedManagerId }

    LaunchedEffect(director.uid) {
        viewModel.doAction(OrganizationTaskEvent.LoadDirectorTasks(director.uid))
    }

    LaunchedEffect(state.createdTask) {
        val created = state.createdTask
        if (created != null && created.hashCode() != handledCreated) {
            handledCreated = created.hashCode()
            title = ""
            description = ""
            selectedManagerId = null
            selectedDueDate = null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {

        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Reveal(index = 0) {
                        Text(
                            text = "Organization Tasks",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant

                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Reveal(index = 1) {
                        Text(
                            text = "Assign tasks and review manager submissions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                AppButton(text = "Back", onClick = onBack, compact = true, filled = false)
            }
        }

        // ---- Section: assigned tasks ----
        item { SectionTitle("Assigned organization tasks") }

        item {
            val all = (state.directorTasks as? Resources.Success)?.data.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf<Pair<String, DirectorApprovalStatus?>>(
                    "All" to null,
                    "Waiting for review" to DirectorApprovalStatus.PENDING,
                    "Approved" to DirectorApprovalStatus.APPROVED,
                    "Rejected" to DirectorApprovalStatus.REJECTED
                ).forEach { (label, status) ->
                    val selected = approvalFilter == status
                    val count = if (status == null) all.size
                    else all.count { it.directorApprovalStatus == status }
                    FilterChip(
                        selected = selected,
                        onClick = { approvalFilter = status },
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
                            Text(
                                if (state.directorTasks is Resources.Success) "$label · $count"
                                else label
                            )
                        }
                    )
                }
            }
        }

        when (val tasks = state.directorTasks) {

            Resources.Idle,
            Resources.Loading -> {
                items(2) { TaskSkeletonCard() }
            }

            is Resources.Error -> {
                item {
                    ErrorState(
                        message = tasks.message ?: "Failed to load organization tasks.",
                        onRetry = {
                            viewModel.doAction(OrganizationTaskEvent.LoadDirectorTasks(director.uid))
                        }
                    )
                }
            }

            is Resources.Success -> {
                val taskList = tasks.data.orEmpty()
                val visibleTasks = taskList.filter {
                    approvalFilter == null || it.directorApprovalStatus == approvalFilter
                }

                if (taskList.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Task,
                            title = "No organization tasks yet",
                            message = "Tasks you assign to managers will appear here for review."
                        )
                    }
                } else if (visibleTasks.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Task,
                            title = "Nothing here",
                            message = "No tasks match this filter."
                        )
                    }
                } else {
                    items(
                        items = visibleTasks,
                        key = { it.taskId }
                    ) { task ->
                        val managerName = managerList
                            .firstOrNull { it.uid == task.assignedTo }
                            ?.name ?: "Unknown manager"

                        DirectorTaskCard(
                            task = task,
                            managerName = managerName,
                            isReviewing = state.isReviewingTaskId == task.taskId,
                            onApprove = {
                                viewModel.doAction(
                                    OrganizationTaskEvent.ReviewDirectorTaskCompletion(
                                        taskId = task.taskId,
                                        directorId = director.uid,
                                        approved = true
                                    )
                                )
                            },
                            onReject = { comment ->
                                viewModel.doAction(
                                    OrganizationTaskEvent.ReviewDirectorTaskCompletion(
                                        taskId = task.taskId,
                                        directorId = director.uid,
                                        approved = false,
                                        comment = comment
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        // ---- Section: assignment form ----
        item { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }

        item { SectionTitle("Assign a new task") }

        item { StepLabel(step = 1, text = "Select a manager") }

        when (val managers = state.managers) {

            Resources.Idle,
            Resources.Loading -> {
                items(2) {
                    SkeletonBlock(
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        shape = AppShapes.Medium
                    )
                }
            }

            is Resources.Error -> {
                item {
                    ErrorState(
                        message = managers.message ?: "Failed to load managers.",
                        onRetry = { viewModel.doAction(OrganizationTaskEvent.LoadManagers) }
                    )
                }
            }

            is Resources.Success -> {
                val list = managers.data.orEmpty()

                if (list.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Groups,
                            title = "No managers available",
                            message = "Assign a manager to a department first, then come back."
                        )
                    }
                } else {
                    items(
                        items = list,
                        key = { it.uid }
                    ) { manager ->
                        ManagerSelectionCard(
                            manager = manager,
                            isSelected = selectedManagerId == manager.uid,
                            onSelect = {
                                selectedManagerId = manager.uid
                                viewModel.doAction(OrganizationTaskEvent.ClearMessages)
                            }
                        )
                    }
                }
            }
        }

        item { StepLabel(step = 2, text = "Task details") }

        item {
            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.Medium,
                        label = { Text("Task title") },
                        placeholder = { Text("Enter task title") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.Medium,
                        label = { Text("Task description") },
                        placeholder = { Text("Describe the task") },
                        minLines = 3
                    )

                    Text(
                        text = "Due date (optional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    DueDateField(
                        date = selectedDueDate,
                        onClick = { showDatePicker = true },
                        onClear = { selectedDueDate = null }
                    )
                }
            }
        }

        // Live summary of what's about to be assigned
        item {
            AnimatedVisibility(
                visible = selectedManager != null,
                enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
            ) {
                StatusBanner(
                    message = "Assigning to ${selectedManager?.name.orEmpty()} · Due " +
                            (selectedDueDate?.let(::formatDueDate) ?: "not specified"),
                    tone = Tone.Primary,
                    icon = Icons.Default.Person
                )
            }
        }

        item {
            AnimatedVisibility(
                visible = state.errorMessage != null,
                enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
            ) {
                StatusBanner(
                    message = state.errorMessage.orEmpty(),
                    tone = Tone.Error,
                    icon = Icons.Default.Error
                )
            }
        }

        item {
            AnimatedVisibility(
                visible = state.successMessage != null,
                enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Fast))
            ) {
                StatusBanner(
                    message = state.successMessage.orEmpty(),
                    tone = Tone.Primary,
                    icon = Icons.Default.CheckCircle
                )
            }
        }

        item {
            AppButton(
                text = "Assign task",
                onClick = {
                    val manager = selectedManager ?: return@AppButton

                    viewModel.doAction(
                        OrganizationTaskEvent.CreateTask(
                            director = director,
                            manager = manager,
                            title = title,
                            description = description,
                            dueDate = selectedDueDate
                        )
                    )
                },
                enabled = selectedManager != null &&
                        title.isNotBlank() &&
                        !state.isCreating,
                loading = state.isCreating
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDueDate)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDueDate = datePickerState.selectedDateMillis
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** Field-style button that opens the date picker, with a clear icon once a date is set. */
@Composable
private fun DueDateField(
    date: Long?,
    onClick: () -> Unit,
    onClear: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Medium)
            .pressable(onClick = onClick)
            .border(1.dp, if (date != null) scheme.primary else scheme.outline, AppShapes.Medium)
            .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = null,
            tint = if (date != null) scheme.primary else scheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = date?.let(::formatDueDate) ?: "Select due date",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = if (date != null) scheme.onSurface else scheme.onSurfaceVariant
        )
        if (date != null) {
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear due date",
                    tint = scheme.onSurfaceVariant
                )
            }
        } else {
            Spacer(Modifier.height(48.dp))
        }
    }
}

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

@Composable
private fun DirectorTaskCard(
    task: TaskEntity,
    managerName: String,
    isReviewing: Boolean,
    onApprove: () -> Unit,
    onReject: (String) -> Unit
) {
    var showRejectField by rememberSaveable(task.taskId) { mutableStateOf(false) }
    var rejectionComment by rememberSaveable(task.taskId) { mutableStateOf("") }

    val isPendingApproval =
        task.directorApprovalStatus == DirectorApprovalStatus.PENDING

    val approvalTone = when (task.directorApprovalStatus) {
        DirectorApprovalStatus.PENDING -> Tone.Tertiary
        DirectorApprovalStatus.APPROVED -> Tone.Primary
        DirectorApprovalStatus.REJECTED -> Tone.Error
        DirectorApprovalStatus.NONE -> Tone.Secondary
    }
    val approvalLabel = when (task.directorApprovalStatus) {
        DirectorApprovalStatus.PENDING -> "Waiting for review"
        DirectorApprovalStatus.APPROVED -> "Approved"
        DirectorApprovalStatus.REJECTED -> "Rejected"
        DirectorApprovalStatus.NONE -> "Not submitted"
    }

    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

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
                StatusChip(text = approvalLabel, tone = approvalTone)
            }

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(name = managerName, tone = Tone.Primary, size = 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Assigned manager",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = managerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusChip(
                    text = task.status.name.toReadable(),
                    tone = Tone.Secondary
                )
            }

            task.dueDate?.let { dueDate ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Due ${formatDueDate(dueDate)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            task.directorComment?.let { comment ->
                if (comment.isNotBlank()) {
                    FeedbackBox(label = "Director feedback", text = comment)
                }
            }

            if (isPendingApproval) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                StatusBanner(
                    message = "This task is waiting for your review.",
                    tone = Tone.Tertiary,
                    icon = Icons.Default.Schedule
                )

                AnimatedContent(
                    targetState = showRejectField,
                    transitionSpec = {
                        fadeIn(Motion.spec(Motion.Medium)) togetherWith fadeOut(Motion.spec(Motion.Fast))
                    },
                    label = "review_actions"
                ) { rejecting ->
                    if (!rejecting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppButton(
                                text = "Approve",
                                onClick = onApprove,
                                modifier = Modifier.weight(1f),
                                enabled = !isReviewing,
                                loading = isReviewing
                            )
                            AppButton(
                                text = "Reject",
                                onClick = { showRejectField = true },
                                modifier = Modifier.weight(1f),
                                tone = Tone.Error,
                                filled = false,
                                enabled = !isReviewing
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = rejectionComment,
                                onValueChange = { rejectionComment = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.Medium,
                                label = { Text("Reason for rejection") },
                                placeholder = { Text("Explain what needs to be corrected") },
                                minLines = 2
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppButton(
                                    text = "Confirm rejection",
                                    onClick = { onReject(rejectionComment.trim()) },
                                    modifier = Modifier.weight(1f),
                                    tone = Tone.Error,
                                    enabled = rejectionComment.isNotBlank() && !isReviewing,
                                    loading = isReviewing
                                )
                                AppButton(
                                    text = "Cancel",
                                    onClick = {
                                        showRejectField = false
                                        rejectionComment = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    filled = false,
                                    enabled = !isReviewing
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String.toReadable(): String =
    lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }

private fun formatDueDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    return formatter.format(Date(timestamp))
}

@Composable
private fun ManagerSelectionCard(
    manager: UserEntity,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    SelectableCard(selected = isSelected, onClick = onSelect) {
        Avatar(name = manager.name, tone = Tone.Primary, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = manager.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = manager.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (manager.departmentId.isNullOrBlank()) {
                Text(
                    text = "No department assigned",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/** Shimmering stand-in for a task card while the list loads. */
@Composable
private fun TaskSkeletonCard() {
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
                    .width(96.dp)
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonBlock(Modifier.size(36.dp), shape = CircleShape)
            Spacer(Modifier.width(12.dp))
            SkeletonBlock(
                Modifier
                    .width(140.dp)
                    .height(16.dp)
            )
        }
    }
}
