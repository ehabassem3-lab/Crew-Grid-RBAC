package com.example.taskmanger.features.tasks.domain.usecase

import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class SubmitTaskForDirectorReviewUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(
        taskId: String,
        managerId: String
    ): Resources<Unit> {
        return repository.submitTaskForDirectorReview(
            taskId = taskId,
            managerId = managerId
        )
    }
}