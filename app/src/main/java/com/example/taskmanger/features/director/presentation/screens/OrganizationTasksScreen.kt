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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.AlertDialog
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
import com.example.taskmanger.features.ui.theme.ScreenHeader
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
import kotlinx.coroutines.delay

@Composable
fun OrganizationTasksScreen(
    director: UserEntity,
    onBack: () -> Unit,
    viewModel: OrganizationTaskViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The draft lives here, so closing the dialog doesn't lose it.
    var selectedManagerId by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedDueDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAssignDialog by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var approvalFilter by rememberSaveable { mutableStateOf<DirectorApprovalStatus?>(null) }
    var handledCreated by rememberSaveable { mutableStateOf(state.createdTask?.hashCode()) }

    // Kept so the banner keeps its text while animating out.
    var successText by remember { mutableStateOf("") }

    val managerList = (state.managers as? Resources.Success)?.data.orEmpty()
    val allTasks = (state.directorTasks as? Resources.Success)?.data
    val pendingCount = allTasks.orEmpty()
        .count { it.directorApprovalStatus == DirectorApprovalStatus.PENDING }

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
            showAssignDialog = false
        }
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            successText = message
            delay(3_000)
            viewModel.doAction(OrganizationTaskEvent.ClearMessages)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            end = Dimens.ScreenPadding,
            top = Dimens.ScreenPadding,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
    ) {
        item {
            Column {
                ScreenHeader(
                    title = "Organization Tasks",
                    subtitle = "Assign tasks and review manager submissions.",
                    action = {
                        AppButton(
                            text = "Assign",
                            onClick = {
                                viewModel.doAction(OrganizationTaskEvent.ClearMessages)
                                showAssignDialog = true
                            },
                            icon = Icons.Default.Add,
                            compact = true
                        )
                    }
                )

                if (allTasks != null) {
                    Reveal(index = 2) {
                        Row(
                            modifier = Modifier.padding(top = Dimens.Gap),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusChip(
                                text = if (allTasks.size == 1) "1 task" else "${allTasks.size} tasks",
                                tone = Tone.Primary
                            )
                            if (pendingCount > 0) {
                                StatusChip(text = "$pendingCount to review", tone = Tone.Tertiary)
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.successMessage != null,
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

                AnimatedVisibility(
                    visible = state.errorMessage != null && !showAssignDialog,
                    enter = fadeIn(Motion.spec(Motion.Fast)) + expandVertically(Motion.spec(Motion.Medium)),
                    exit = fadeOut(Motion.spec(Motion.Fast)) + shrinkVertically(Motion.spec(Motion.Medium))
                ) {
                    Column {
                        Spacer(Modifier.height(Dimens.Gap))
                        StatusBanner(
                            message = state.errorMessage.orEmpty(),
                            tone = Tone.Error,
                            icon = Icons.Default.Error
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "All" to null,
                    "Waiting for review" to DirectorApprovalStatus.PENDING,
                    "Approved" to DirectorApprovalStatus.APPROVED,
                    "Rejected" to DirectorApprovalStatus.REJECTED
                ).forEach { (label, status) ->
                    val selected = approvalFilter == status
                    val count = allTasks?.count {
                        status == null || it.directorApprovalStatus == status
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { approvalFilter = status },
                        shape = AppShapes.Small,
                        leadingIcon = if (selected) {
                            { Icon(Icons.Default.Done, null, Modifier.size(18.dp)) }
                        } else null,
                        label = { Text(if (count != null) "$label · $count" else label) }
                    )
                }
            }
        }

        when (val tasks = state.directorTasks) {
            Resources.Idle,
            Resources.Loading -> {
                items(3) { TaskSkeletonCard() }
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

                if (visibleTasks.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.Task,
                            title = if (taskList.isEmpty()) "No organization tasks yet" else "Nothing here",
                            message = if (taskList.isEmpty()) "Tap Assign to give a manager a task."
                            else "No tasks match this filter."
                        )
                    }
                } else {
                    itemsIndexed(
                        items = visibleTasks,
                        key = { _, task -> task.taskId }
                    ) { index, task ->
                        Reveal(index = if (index < 6) index + 2 else 0) {
                            DirectorTaskCard(
                                task = task,
                                managerName = managerList
                                    .firstOrNull { it.uid == task.assignedTo }
                                    ?.name ?: "Unknown manager",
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
        }
    }

    if (showAssignDialog) {
        val selectedManager = managerList.firstOrNull { it.uid == selectedManagerId }
        val isCreating = state.isCreating

        AlertDialog(
            onDismissRequest = { if (!isCreating) showAssignDialog = false },
            shape = AppShapes.Large,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Assign task", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 450.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepLabel(step = 1, text = "Select a manager")

                        when (val managers = state.managers) {
                            Resources.Idle,
                            Resources.Loading -> repeat(2) {
                                SkeletonBlock(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = AppShapes.Medium
                                )
                            }

                            is Resources.Error -> ErrorState(
                                message = managers.message ?: "Failed to load managers.",
                                onRetry = { viewModel.doAction(OrganizationTaskEvent.LoadManagers) }
                            )

                            is Resources.Success -> {
                                if (managerList.isEmpty()) {
                                    Text(
                                        text = "No managers available. Assign one to a department first.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    managerList.forEach { manager ->
                                        ManagerSelectionCard(
                                            manager = manager,
                                            isSelected = selectedManagerId == manager.uid,
                                            onSelect = {
                                                if (!isCreating) {
                                                    selectedManagerId = manager.uid
                                                    viewModel.doAction(OrganizationTaskEvent.ClearMessages)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        StepLabel(step = 2, text = "Task details")

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.Medium,
                            label = { Text("Task title") },
                            singleLine = true,
                            enabled = !isCreating
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.Medium,
                            label = { Text("Task description") },
                            minLines = 3,
                            enabled = !isCreating
                        )
                        DueDateField(
                            date = selectedDueDate,
                            onClick = { if (!isCreating) showDatePicker = true },
                            onClear = { if (!isCreating) selectedDueDate = null }
                        )

                        if (selectedManager != null) {
                            StatusBanner(
                                message = "Assigning to ${selectedManager.name} · Due " +
                                        (selectedDueDate?.let(::formatDueDate) ?: "not specified"),
                                tone = Tone.Primary,
                                icon = Icons.Default.Person
                            )
                        }
                    }

                    // Outside the scrolling area so it is always in view.
                    state.errorMessage?.let { message ->
                        StatusBanner(
                            message = message,
                            tone = Tone.Error,
                            icon = Icons.Default.Error
                        )
                    }
                }
            },
            confirmButton = {
                AppButton(
                    text = "Assign task",
                    onClick = {
                        selectedManager?.let { manager ->
                            viewModel.doAction(
                                OrganizationTaskEvent.CreateTask(
                                    director = director,
                                    manager = manager,
                                    title = title,
                                    description = description,
                                    dueDate = selectedDueDate
                                )
                            )
                        }
                    },
                    enabled = selectedManager != null && title.isNotBlank() && !isCreating,
                    loading = isCreating,
                    compact = true
                )
            },
            dismissButton = {
                TextButton(onClick = { showAssignDialog = false }, enabled = !isCreating) {
                    Text("Cancel")
                }
            }
        )
    }

    // Declared after the assign dialog so it opens on top of it.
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
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** Field-style button that opens the date picker, with a clear icon once a date is set. */
@Composable
private fun DueDateField(date: Long?, onClick: () -> Unit, onClear: () -> Unit) {
    val scheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Medium)
            .pressable(onClick = onClick)
            .border(1.dp, if (date != null) scheme.primary else scheme.outline, AppShapes.Medium)
            .heightIn(min = 56.dp)
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = null,
            tint = if (date != null) scheme.primary else scheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = date?.let(::formatDueDate) ?: "Due date (optional)",
            modifier = Modifier.weight(1f),
            color = if (date != null) scheme.onSurface else scheme.onSurfaceVariant
        )
        if (date != null) {
            IconButton(onClick = onClear) {
                Icon(Icons.Default.Close, "Clear due date", tint = scheme.onSurfaceVariant)
            }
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

            if (task.directorApprovalStatus == DirectorApprovalStatus.PENDING) {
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

private fun formatDueDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(timestamp))

@Composable
private fun ManagerSelectionCard(
    manager: UserEntity,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    SelectableCard(selected = isSelected, onClick = onSelect) {
        Avatar(name = manager.name, tone = Tone.Primary, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(text = manager.name, fontWeight = FontWeight.Medium)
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
                    .height(22.dp),
                shape = CircleShape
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
    }
}