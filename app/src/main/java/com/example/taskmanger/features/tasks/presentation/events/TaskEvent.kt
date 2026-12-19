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

    // Employee → Manager
    data class RequestTaskCompletion(
        val taskId: String
    ) : TaskEvent

    data class ReviewTaskCompletion(
        val taskId: String,
        val approved: Boolean,
        val comment: String? = null
    ) : TaskEvent

    // Manager → Director
    data class SubmitTaskForDirectorReview(
        val taskId: String
    ) : TaskEvent

    data class ReviewDirectorTaskCompletion(
        val taskId: String,
        val approved: Boolean,
        val comment: String? = null
    ) : TaskEvent

    data object ClearMessages : TaskEvent

    data object TaskCreationHandled : TaskEvent
}