package com.example.taskmanger.features.tasks.data.datasource

import com.example.taskmanger.features.tasks.data.models.TaskModel
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface TaskRemoteDataSource {

    suspend fun createTask(
        task: TaskModel
    ): Resources<TaskModel>

    fun observeMyTasks(
        userId: String
    ): Flow<Resources<List<TaskModel>>>

    fun observeDepartmentTasks(
        departmentId: String
    ): Flow<Resources<List<TaskModel>>>

    suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ): Resources<Unit>

    // Employee requests task completion
    suspend fun requestTaskCompletion(
        taskId: String
    ): Resources<Unit>

    // Manager approves or rejects completion
    suspend fun reviewTaskCompletion(
        taskId: String,
        approved: Boolean,
        managerId: String,
        comment: String?
    ): Resources<Unit>
}
