package com.example.taskmanger.features.tasks.presentation.states

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.utilities.Resources

data class TaskState(
    val myTasks: Resources<List<TaskEntity>> = Resources.Idle,
    val departmentTasks: Resources<List<TaskEntity>> = Resources.Idle,
    val departmentEmployees: Resources<List<UserEntity>> = Resources.Idle,

    val createTaskResult: Resources<TaskEntity> = Resources.Idle,
    val updateTaskResult: Resources<Unit> = Resources.Idle,
    val requestCompletionResult: Resources<Unit> = Resources.Idle,
    val reviewCompletionResult: Resources<Unit> = Resources.Idle,

    // Manager → Director approval results
    val submitDirectorReviewResult: Resources<Unit> = Resources.Idle,
    val reviewDirectorCompletionResult: Resources<Unit> = Resources.Idle,

    val isInitialized: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)