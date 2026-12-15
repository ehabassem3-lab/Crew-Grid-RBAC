package com.example.taskmanger.features.tasks.presentation.states

import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.utilities.Resources

data class TaskState(
    val myTasks: Resources<List<TaskEntity>> = Resources.Idle,
    val departmentTasks: Resources<List<TaskEntity>> = Resources.Idle,
    val createTaskResult: Resources<TaskEntity> = Resources.Idle,
    val updateTaskResult: Resources<Unit> = Resources.Idle,
    val isInitialized: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
