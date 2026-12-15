package com.example.taskmanger.features.tasks.domain.usecase

import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(
        task: TaskEntity
    ): Resources<TaskEntity> {
        return repository.createTask(task)
    }
}