package com.example.taskmanger.features.tasks.domain.usecase

import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class ReviewDirectorTaskCompletionUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(
        taskId: String,
        approved: Boolean,
        directorId: String,
        comment: String?
    ): Resources<Unit> {
        return repository.reviewDirectorTaskCompletion(
            taskId = taskId,
            approved = approved,
            directorId = directorId,
            comment = comment
        )
    }
}