package com.example.taskmanger.features.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.domain.usecase.CreateTaskUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ObserveMyTasksUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ObserveDepartmentTasksUseCase
import com.example.taskmanger.features.tasks.domain.usecase.UpdateTaskStatusUseCase
import com.example.taskmanger.features.tasks.presentation.events.TaskEvent
import com.example.taskmanger.features.tasks.presentation.states.TaskState
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val observeMyTasksUseCase: ObserveMyTasksUseCase,
    private val observeDepartmentTasksUseCase: ObserveDepartmentTasksUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TaskState())
    val state: StateFlow<TaskState> = _state.asStateFlow()

    private var currentUser: UserEntity? = null

    private var myTasksJob: Job? = null
    private var departmentTasksJob: Job? = null

    fun doAction(event: TaskEvent) {
        when (event) {
            is TaskEvent.Initialize -> initialize(event.user)

            is TaskEvent.CreateTask -> createTask(
                title = event.title,
                description = event.description,
                assignedTo = event.assignedTo,
                dueDate = event.dueDate
            )

            is TaskEvent.UpdateTaskStatus -> updateTaskStatus(
                taskId = event.taskId,
                status = event.status
            )

            TaskEvent.ClearMessages -> clearMessages()
        }
    }

    private fun initialize(user: UserEntity) {
        if (currentUser?.uid == user.uid &&
            currentUser?.role == user.role &&
            currentUser?.departmentId == user.departmentId
        ) return

        currentUser = user

        myTasksJob?.cancel()
        departmentTasksJob?.cancel()

        _state.update {
            it.copy(
                myTasks = Resources.Loading,
                departmentTasks = Resources.Idle,
                isInitialized = true,
                errorMessage = null
            )
        }

        observeMyTasks(user.uid)

        if (user.role == UserRole.MANAGER) {
            val departmentId = user.departmentId

            if (departmentId.isNullOrBlank()) {
                _state.update {
                    it.copy(
                        departmentTasks = Resources.Error(
                            exception = IllegalStateException(
                                "Manager has no assigned department"
                            ),
                            message = "Your account has no assigned department."
                        )
                    )
                }
            } else {
                observeDepartmentTasks(departmentId)
            }
        }
    }

    private fun observeMyTasks(userId: String) {
        myTasksJob = viewModelScope.launch {
            observeMyTasksUseCase(userId)
                .catch { exception ->
                    if (exception is CancellationException) throw exception

                    _state.update {
                        it.copy(
                            myTasks = Resources.Error(
                                exception = exception,
                                message = exception.message ?: "Failed to load tasks"
                            )
                        )
                    }
                }
                .collect { result ->
                    _state.update {
                        it.copy(myTasks = result)
                    }
                }
        }
    }

    private fun observeDepartmentTasks(departmentId: String) {
        departmentTasksJob = viewModelScope.launch {
            observeDepartmentTasksUseCase(departmentId)
                .catch { exception ->
                    if (exception is CancellationException) throw exception

                    _state.update {
                        it.copy(
                            departmentTasks = Resources.Error(
                                exception = exception,
                                message = exception.message
                                    ?: "Failed to load department tasks"
                            )
                        )
                    }
                }
                .collect { result ->
                    _state.update {
                        it.copy(departmentTasks = result)
                    }
                }
        }
    }

    private fun createTask(
        title: String,
        description: String,
        assignedTo: String,
        dueDate: Long?
    ) {
        val manager = currentUser

        if (manager == null ||
            manager.role != UserRole.MANAGER ||
            manager.departmentId.isNullOrBlank()
        ) {
            _state.update {
                it.copy(errorMessage = "Only an assigned manager can create tasks.")
            }
            return
        }

        if (title.isBlank() || assignedTo.isBlank()) {
            _state.update {
                it.copy(errorMessage = "Task title and assignee are required.")
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    createTaskResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            val task = TaskEntity(
                title = title.trim(),
                description = description.trim(),
                assignedTo = assignedTo,
                assignedBy = manager.uid,
                departmentId = manager.departmentId,
                status = TaskStatus.PENDING,
                dueDate = dueDate
            )

            when (val result = createTaskUseCase(task)) {
                is Resources.Success -> {
                    _state.update {
                        it.copy(
                            createTaskResult = result,
                            successMessage = "Task created successfully!"
                        )
                    }
                }

                is Resources.Error -> {
                    _state.update {
                        it.copy(
                            createTaskResult = result,
                            errorMessage = result.message ?: "Failed to create task"
                        )
                    }
                }

                Resources.Loading -> {
                    _state.update {
                        it.copy(createTaskResult = Resources.Loading)
                    }
                }

                Resources.Idle -> {
                    _state.update {
                        it.copy(createTaskResult = Resources.Idle)
                    }
                }
            }
        }
    }

    private fun updateTaskStatus(
        taskId: String,
        status: TaskStatus
    ) {
        if (currentUser == null) {
            _state.update {
                it.copy(errorMessage = "User is not initialized.")
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    updateTaskResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            when (val result = updateTaskStatusUseCase(taskId, status)) {
                is Resources.Success -> {
                    _state.update {
                        it.copy(
                            updateTaskResult = result,
                            successMessage = "Task status updated successfully!"
                        )
                    }
                }

                is Resources.Error -> {
                    _state.update {
                        it.copy(
                            updateTaskResult = result,
                            errorMessage = result.message ?: "Failed to update task"
                        )
                    }
                }

                Resources.Loading -> {
                    _state.update {
                        it.copy(updateTaskResult = Resources.Loading)
                    }
                }

                Resources.Idle -> {
                    _state.update {
                        it.copy(updateTaskResult = Resources.Idle)
                    }
                }
            }
        }
    }

    private fun clearMessages() {
        _state.update {
            it.copy(
                successMessage = null,
                errorMessage = null
            )
        }
    }

    override fun onCleared() {
        myTasksJob?.cancel()
        departmentTasksJob?.cancel()
        super.onCleared()
    }
}
