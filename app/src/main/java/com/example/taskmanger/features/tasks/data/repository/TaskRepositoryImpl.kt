package com.example.taskmanger.features.tasks.data.repository

import com.example.taskmanger.features.tasks.data.datasource.TaskRemoteDataSource
import com.example.taskmanger.features.tasks.data.models.TaskModel
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val remoteDataSource: TaskRemoteDataSource
) : TaskRepository {

    override suspend fun createTask(
        task: TaskEntity
    ): Resources<TaskEntity> {

        val model = TaskModel(
            taskId = task.taskId,
            title = task.title,
            description = task.description,
            assignedTo = task.assignedTo,
            assignedBy = task.assignedBy,
            departmentId = task.departmentId,
            status = task.status.name,
            createdAt = task.createdAt,
            dueDate = task.dueDate
        )

        return when (
            val result = remoteDataSource.createTask(model)
        ) {
            is Resources.Success -> {
                Resources.Success(result.data?.toEntity())
            }

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override fun observeMyTasks(
        userId: String
    ): Flow<Resources<List<TaskEntity>>> {

        return remoteDataSource.observeMyTasks(userId).map { result ->
            when (result) {
                is Resources.Success -> {
                    Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )
                }

                is Resources.Error -> result
                Resources.Loading -> Resources.Loading
                Resources.Idle -> Resources.Idle
            }
        }
    }

    override fun observeDepartmentTasks(
        departmentId: String
    ): Flow<Resources<List<TaskEntity>>> {

        return remoteDataSource.observeDepartmentTasks(departmentId).map { result ->
            when (result) {
                is Resources.Success -> {
                    Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )
                }

                is Resources.Error -> result
                Resources.Loading -> Resources.Loading
                Resources.Idle -> Resources.Idle
            }
        }
    }

    override suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ): Resources<Unit> {
        return remoteDataSource.updateTaskStatus(taskId, status)
    }
}
