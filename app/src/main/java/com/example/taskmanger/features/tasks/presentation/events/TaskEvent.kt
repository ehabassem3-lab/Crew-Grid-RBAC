package com.example.taskmanger.features.tasks.presentation.events

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus

sealed interface TaskEvent {

    data class Initialize(
        val user: UserEntity
    ) : TaskEvent

    data class CreateTask(
        val title: String,
        val description: String,
        val assignedTo: String,
        val dueDate: Long? = null
    ) : TaskEvent

    data class UpdateTaskStatus(
        val taskId: String,
        val status: TaskStatus
    ) : TaskEvent

    data object ClearMessages : TaskEvent
}
