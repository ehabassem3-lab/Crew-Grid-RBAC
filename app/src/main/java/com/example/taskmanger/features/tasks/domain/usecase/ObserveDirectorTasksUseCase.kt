package com.example.taskmanger.features.tasks.domain.usecase

import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.repository.TaskRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDirectorTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {

    operator fun invoke(
        directorId: String
    ): Flow<Resources<List<TaskEntity>>> {
        return repository.observeTasksAssignedByDirector(directorId)
    }
}
