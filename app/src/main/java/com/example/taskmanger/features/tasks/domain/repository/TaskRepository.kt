package com.example.taskmanger.features.tasks.domain.repository

import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    suspend fun createTask(
        task: TaskEntity
    ): Resources<TaskEntity>

    fun observeMyTasks(
        userId: String
    ): Flow<Resources<List<TaskEntity>>>

    fun observeDepartmentTasks(
        departmentId: String
    ): Flow<Resources<List<TaskEntity>>>

    suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ): Resources<Unit>

    suspend fun requestTaskCompletion(
        taskId: String
    ): Resources<Unit>

    suspend fun reviewTaskCompletion(
        taskId: String,
        approved: Boolean,
        managerId: String,
        comment: String?
    ): Resources<Unit>
}