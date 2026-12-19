package com.example.taskmanger.features.director.presentation.events

import com.example.taskmanger.features.auth.domain.entities.UserEntity

sealed interface OrganizationTaskEvent {

    data object LoadManagers : OrganizationTaskEvent

    data class LoadDirectorTasks(
        val directorId: String
    ) : OrganizationTaskEvent

    data class CreateTask(
        val director: UserEntity,
        val manager: UserEntity,
        val title: String,
        val description: String,
        val dueDate: Long? = null
    ) : OrganizationTaskEvent

    data class ReviewDirectorTaskCompletion(
        val taskId: String,
        val directorId: String,
        val approved: Boolean,
        val comment: String? = null
    ) : OrganizationTaskEvent

    data object ClearMessages : OrganizationTaskEvent
}
