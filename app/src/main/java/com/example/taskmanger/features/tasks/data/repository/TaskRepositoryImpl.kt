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
            dueDate = task.dueDate,
            completionRequestStatus = task.completionRequestStatus.name,
            completionRequestedAt = task.completionRequestedAt,
            reviewedAt = task.reviewedAt,
            reviewedBy = task.reviewedBy,
            managerComment = task.managerComment,
            directorApprovalStatus = task.directorApprovalStatus.name,
            directorApprovalRequestedAt = task.directorApprovalRequestedAt,
            directorReviewedAt = task.directorReviewedAt,
            directorReviewedBy = task.directorReviewedBy,
            directorComment = task.directorComment
        )

        return when (val result = remoteDataSource.createTask(model)) {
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

    override suspend fun requestTaskCompletion(
        taskId: String
    ): Resources<Unit> {
        return remoteDataSource.requestTaskCompletion(taskId)
    }

    override suspend fun reviewTaskCompletion(
        taskId: String,
        approved: Boolean,
        managerId: String,
        comment: String?
    ): Resources<Unit> {
        return remoteDataSource.reviewTaskCompletion(
            taskId = taskId,
            approved = approved,
            managerId = managerId,
            comment = comment
        )
    }

    override suspend fun submitTaskForDirectorReview(
        taskId: String,
        managerId: String
    ): Resources<Unit> {
        return remoteDataSource.submitTaskForDirectorReview(
            taskId = taskId,
            managerId = managerId
        )
    }

    override suspend fun reviewDirectorTaskCompletion(
        taskId: String,
        approved: Boolean,
        directorId: String,
        comment: String?
    ): Resources<Unit> {
        return remoteDataSource.reviewDirectorTaskCompletion(
            taskId = taskId,
            approved = approved,
            directorId = directorId,
            comment = comment
        )
    }

    override fun observeTasksAssignedByDirector(
        directorId: String
    ): Flow<Resources<List<TaskEntity>>> {

        return remoteDataSource
            .observeTasksAssignedByDirector(directorId)
            .map { result ->

                when (result) {

                    is Resources.Success -> {
                        Resources.Success(
                            result.data?.map { it.toEntity() }
                                ?: emptyList()
                        )
                    }

                    is Resources.Error -> result

                    Resources.Loading -> Resources.Loading

                    Resources.Idle -> Resources.Idle
                }
            }
    }

}