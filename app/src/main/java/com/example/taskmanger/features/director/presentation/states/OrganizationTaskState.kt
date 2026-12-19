package com.example.taskmanger.features.director.presentation.states

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.utilities.Resources

data class OrganizationTaskState(

    val managers: Resources<List<UserEntity>> = Resources.Idle,

    val directorTasks: Resources<List<TaskEntity>> = Resources.Idle,

    val isCreating: Boolean = false,

    val createdTask: TaskEntity? = null,

    val isReviewingTaskId: String? = null,

    val successMessage: String? = null,

    val errorMessage: String? = null
)
