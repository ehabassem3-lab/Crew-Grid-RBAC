package com.example.taskmanger.features.tasks.domain.usecase

import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class ReviewTaskCompletionUseCase @Inject constructor(
    private val repository: TaskRepository
) {

    suspend operator fun invoke(
        taskId: String,
        approved: Boolean,
        managerId: String,
        comment: String?
    ): Resources<Unit> {

        return repository.reviewTaskCompletion(
            taskId = taskId,
            approved = approved,
            managerId = managerId,
            comment = comment
        )
    }
}