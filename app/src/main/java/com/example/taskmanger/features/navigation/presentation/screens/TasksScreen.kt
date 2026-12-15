package com.example.taskmanger.features.navigation.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.presentation.events.TaskEvent
import com.example.taskmanger.features.tasks.presentation.viewmodel.TaskViewModel
import com.example.taskmanger.features.utilities.Resources

@Composable
fun TasksScreen(
    user: UserEntity,
    viewModel: TaskViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(user.uid, user.role, user.departmentId) {
        viewModel.doAction(TaskEvent.Initialize(user))
    }

    val tasksResource = if (
        user.role.name == "MANAGER"
    ) {
        state.departmentTasks
    } else {
        state.myTasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (user.role.name == "MANAGER") {
                "Department Tasks"
            } else {
                "My Tasks"
            },
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        when (val result = tasksResource) {
            Resources.Idle,
            Resources.Loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Loading tasks...")
                }
            }

            is Resources.Error -> {
                Text(
                    text = result.message ?: "Unable to load tasks.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            is Resources.Success -> {
                val tasks = result.data.orEmpty()

                if (tasks.isEmpty()) {
                    Text(
                        text = "No tasks found.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = tasks,
                            key = { it.taskId }
                        ) { task ->
                            TaskCard(
                                task = task,
                                onStatusChange = { status ->
                                    viewModel.doAction(
                                        TaskEvent.UpdateTaskStatus(
                                            taskId = task.taskId,
                                            status = status
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        state.successMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onStatusChange: (TaskStatus) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (task.status == TaskStatus.PENDING) {
                    Button(
                        onClick = {
                            onStatusChange(TaskStatus.IN_PROGRESS)
                        }
                    ) {
                        Text("Start")
                    }
                }

                if (task.status == TaskStatus.IN_PROGRESS) {
                    Button(
                        onClick = {
                            onStatusChange(TaskStatus.COMPLETED)
                        }
                    ) {
                        Text("Complete")
                    }
                }

                if (task.status == TaskStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = {
                            onStatusChange(TaskStatus.IN_PROGRESS)
                        }
                    ) {
                        Text("Reopen")
                    }
                }
            }
        }
    }
}
