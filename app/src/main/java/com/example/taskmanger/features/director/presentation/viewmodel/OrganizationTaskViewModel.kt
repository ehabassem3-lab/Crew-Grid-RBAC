package com.example.taskmanger.features.director.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.domain.usecase.GetManagersUseCase
import com.example.taskmanger.features.director.presentation.events.OrganizationTaskEvent
import com.example.taskmanger.features.director.presentation.states.OrganizationTaskState
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.domain.usecase.CreateTaskUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ObserveDirectorTasksUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ReviewDirectorTaskCompletionUseCase
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizationTaskViewModel @Inject constructor(
    private val getManagersUseCase: GetManagersUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val observeDirectorTasksUseCase: ObserveDirectorTasksUseCase,
    private val reviewDirectorTaskCompletionUseCase: ReviewDirectorTaskCompletionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OrganizationTaskState())
    val state = _state.asStateFlow()

    private var directorTasksJob: Job? = null

    init {
        doAction(OrganizationTaskEvent.LoadManagers)
    }

    fun doAction(event: OrganizationTaskEvent) {
        when (event) {

            OrganizationTaskEvent.LoadManagers -> loadManagers()

            is OrganizationTaskEvent.LoadDirectorTasks ->
                loadDirectorTasks(event.directorId)

            is OrganizationTaskEvent.CreateTask -> createTask(
                director = event.director,
                manager = event.manager,
                title = event.title,
                description = event.description,
                dueDate = event.dueDate
            )

            is OrganizationTaskEvent.ReviewDirectorTaskCompletion ->
                reviewDirectorTaskCompletion(
                    taskId = event.taskId,
                    directorId = event.directorId,
                    approved = event.approved,
                    comment = event.comment
                )

            OrganizationTaskEvent.ClearMessages -> clearMessages()
        }
    }

    private fun loadManagers() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    managers = Resources.Loading,
                    errorMessage = null
                )
            }

            try {
                val result = getManagersUseCase()

                _state.update {
                    it.copy(managers = result)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        managers = Resources.Error(
                            exception = exception,
                            message = exception.message
                                ?: "Failed to load managers."
                        )
                    )
                }
            }
        }
    }

    private fun loadDirectorTasks(directorId: String) {
        if (directorId.isBlank()) {
            _state.update {
                it.copy(
                    directorTasks = Resources.Error(
                        exception = IllegalArgumentException(
                            "Director ID is missing."
                        ),
                        message = "Could not identify the current Director."
                    )
                )
            }
            return
        }

        directorTasksJob?.cancel()

        directorTasksJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    directorTasks = Resources.Loading
                )
            }

            try {
                observeDirectorTasksUseCase(directorId).collect { result ->
                    _state.update {
                        it.copy(directorTasks = result)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        directorTasks = Resources.Error(
                            exception = exception,
                            message = exception.message
                                ?: "Failed to observe organization tasks."
                        )
                    )
                }
            }
        }
    }

    private fun createTask(
        director: UserEntity,
        manager: UserEntity,
        title: String,
        description: String,
        dueDate: Long?
    ) {
        viewModelScope.launch {

            if (director.role != UserRole.DIRECTOR) {
                _state.update {
                    it.copy(
                        errorMessage = "Only the Director can assign organization tasks."
                    )
                }
                return@launch
            }

            if (manager.role != UserRole.MANAGER) {
                _state.update {
                    it.copy(errorMessage = "Please select a valid manager.")
                }
                return@launch
            }

            if (manager.departmentId.isNullOrBlank()) {
                _state.update {
                    it.copy(
                        errorMessage = "This manager is not assigned to a department."
                    )
                }
                return@launch
            }

            if (title.isBlank()) {
                _state.update {
                    it.copy(errorMessage = "Task title is required.")
                }
                return@launch
            }

            _state.update {
                it.copy(
                    isCreating = true,
                    createdTask = null,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val task = TaskEntity(
                    title = title.trim(),
                    description = description.trim(),
                    assignedTo = manager.uid,
                    assignedBy = director.uid,
                    departmentId = manager.departmentId,
                    status = TaskStatus.PENDING,
                    dueDate = dueDate
                )

                when (val result = createTaskUseCase(task)) {

                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                isCreating = false,
                                createdTask = result.data,
                                successMessage =
                                    "Task assigned to ${manager.name} successfully."
                            )
                        }
                    }

                    is Resources.Error -> {
                        _state.update {
                            it.copy(
                                isCreating = false,
                                errorMessage = result.message
                                    ?: "Failed to assign task."
                            )
                        }
                    }

                    else -> {
                        _state.update {
                            it.copy(
                                isCreating = false,
                                errorMessage =
                                    "Unexpected task creation result."
                            )
                        }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isCreating = false,
                        errorMessage = exception.message
                            ?: "Failed to assign task."
                    )
                }
            }
        }
    }

    private fun reviewDirectorTaskCompletion(
        taskId: String,
        directorId: String,
        approved: Boolean,
        comment: String?
    ) {
        viewModelScope.launch {

            if (directorId.isBlank()) {
                _state.update {
                    it.copy(
                        errorMessage = "Could not identify the current Director."
                    )
                }
                return@launch
            }

            if (!approved && comment.isNullOrBlank()) {
                _state.update {
                    it.copy(
                        errorMessage =
                            "Please enter a reason for rejecting this task."
                    )
                }
                return@launch
            }

            _state.update {
                it.copy(
                    isReviewingTaskId = taskId,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                when (
                    val result = reviewDirectorTaskCompletionUseCase(
                        taskId = taskId,
                        approved = approved,
                        directorId = directorId,
                        comment = comment
                    )
                ) {

                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                isReviewingTaskId = null,
                                successMessage = if (approved) {
                                    "Task approved successfully."
                                } else {
                                    "Task rejected. Feedback sent to the Manager."
                                }
                            )
                        }
                    }

                    is Resources.Error -> {
                        _state.update {
                            it.copy(
                                isReviewingTaskId = null,
                                errorMessage = result.message
                                    ?: "Failed to review task."
                            )
                        }
                    }

                    else -> {
                        _state.update {
                            it.copy(
                                isReviewingTaskId = null,
                                errorMessage = "Unexpected review result."
                            )
                        }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isReviewingTaskId = null,
                        errorMessage = exception.message
                            ?: "Failed to review task."
                    )
                }
            }
        }
    }

    private fun clearMessages() {
        _state.update {
            it.copy(
                successMessage = null,
                errorMessage = null,
                createdTask = null
            )
        }
    }

    override fun onCleared() {
        directorTasksJob?.cancel()
        super.onCleared()
    }
}
