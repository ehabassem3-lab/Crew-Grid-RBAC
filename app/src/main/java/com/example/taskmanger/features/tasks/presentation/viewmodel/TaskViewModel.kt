package com.example.taskmanger.features.tasks.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.domain.entities.CompletionRequestStatus
import com.example.taskmanger.features.tasks.domain.entities.DirectorApprovalStatus
import com.example.taskmanger.features.tasks.domain.usecase.CreateTaskUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ObserveMyTasksUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ObserveDepartmentTasksUseCase
import com.example.taskmanger.features.tasks.domain.usecase.UpdateTaskStatusUseCase
import com.example.taskmanger.features.tasks.domain.usecase.RequestTaskCompletionUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ReviewTaskCompletionUseCase
import com.example.taskmanger.features.tasks.domain.usecase.SubmitTaskForDirectorReviewUseCase
import com.example.taskmanger.features.tasks.domain.usecase.ReviewDirectorTaskCompletionUseCase
import com.example.taskmanger.features.team.domain.usecase.GetDepartmentEmployeesUseCase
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val createTaskUseCase: CreateTaskUseCase,
    private val observeMyTasksUseCase: ObserveMyTasksUseCase,
    private val observeDepartmentTasksUseCase: ObserveDepartmentTasksUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
    private val getDepartmentEmployeesUseCase: GetDepartmentEmployeesUseCase,
    private val requestTaskCompletionUseCase: RequestTaskCompletionUseCase,
    private val reviewTaskCompletionUseCase: ReviewTaskCompletionUseCase,
    private val submitTaskForDirectorReviewUseCase: SubmitTaskForDirectorReviewUseCase,
    private val reviewDirectorTaskCompletionUseCase: ReviewDirectorTaskCompletionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TaskState())
    val state: StateFlow<TaskState> = _state.asStateFlow()

    private var currentUser: UserEntity? = null

    private var myTasksJob: Job? = null
    private var departmentTasksJob: Job? = null

    init {
        loadCurrentUser()
    }

    fun doAction(event: TaskEvent) {
        when (event) {

            TaskEvent.TaskCreationHandled -> {
                _state.update {
                    it.copy(createTaskResult = Resources.Idle)
                }
            }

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

            is TaskEvent.RequestTaskCompletion -> requestTaskCompletion(
                taskId = event.taskId
            )

            is TaskEvent.ReviewTaskCompletion -> reviewTaskCompletion(
                taskId = event.taskId,
                approved = event.approved,
                comment = event.comment
            )

            is TaskEvent.SubmitTaskForDirectorReview ->
                submitTaskForDirectorReview(event.taskId)

            is TaskEvent.ReviewDirectorTaskCompletion ->
                reviewDirectorTaskCompletion(
                    taskId = event.taskId,
                    approved = event.approved,
                    comment = event.comment
                )

            TaskEvent.ClearMessages -> clearMessages()
        }
    }

    // =========================================
    // LOAD CURRENT USER
    // =========================================

    private fun loadCurrentUser() {
        viewModelScope.launch {
            try {
                authRepository.observeAuthState().collect { result ->

                    when (result) {
                        is Resources.Success -> {
                            val user = result.data

                            if (user == null) {
                                clearUserSession()
                            } else {
                                initialize(user)
                            }
                        }

                        is Resources.Error -> {
                            _state.update {
                                it.copy(
                                    isInitialized = true,
                                    errorMessage = result.message
                                        ?: "Failed to load authenticated user."
                                )
                            }
                        }

                        Resources.Loading,
                        Resources.Idle -> Unit
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isInitialized = true,
                        errorMessage = e.message
                            ?: "Failed to initialize tasks."
                    )
                }
            }
        }
    }

    private fun clearUserSession() {

        // Stop Firestore listeners.
        myTasksJob?.cancel()
        myTasksJob = null

        departmentTasksJob?.cancel()
        departmentTasksJob = null

        // Clear the previous authenticated user.
        currentUser = null

        // Reset all task-related state.
        _state.value = TaskState()
    }
    // =========================================
    // INITIALIZE
    // =========================================

    private fun initialize(user: UserEntity) {
        if (
            currentUser?.uid == user.uid &&
            currentUser?.role == user.role &&
            currentUser?.departmentId == user.departmentId
        ) return

        Log.d("TASK_LIST_DEBUG", "========== INITIALIZING TASKS ==========")
        Log.d("TASK_LIST_DEBUG", "Current user UID: ${user.uid}")
        Log.d("TASK_LIST_DEBUG", "Current user role: ${user.role}")
        Log.d("TASK_LIST_DEBUG", "Department ID: ${user.departmentId}")

        currentUser = user

        myTasksJob?.cancel()
        departmentTasksJob?.cancel()

        _state.update {
            it.copy(
                myTasks = Resources.Loading,
                departmentTasks = Resources.Idle,
                departmentEmployees = Resources.Idle,
                isInitialized = true,
                errorMessage = null
            )
        }

        observeMyTasks(user.uid)

        if (user.role == UserRole.MANAGER) {
            val departmentId = user.departmentId

            if (departmentId.isNullOrBlank()) {
                val error = Resources.Error(
                    exception = IllegalStateException(
                        "Manager has no assigned department"
                    ),
                    message = "Your account has no assigned department."
                )

                _state.update {
                    it.copy(
                        departmentTasks = error,
                        departmentEmployees = error
                    )
                }
            } else {
                observeDepartmentTasks(departmentId)
                loadDepartmentEmployees(departmentId)
            }
        }
    }

    // =========================================
    // DEPARTMENT EMPLOYEES
    // =========================================

    private fun loadDepartmentEmployees(departmentId: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(departmentEmployees = Resources.Loading)
            }

            try {
                val result = getDepartmentEmployeesUseCase(departmentId)

                _state.update {
                    it.copy(departmentEmployees = result)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        departmentEmployees = Resources.Error(
                            exception = e,
                            message = e.message
                                ?: "Failed to load department employees."
                        )
                    )
                }
            }
        }
    }

    // =========================================
    // OBSERVE MY TASKS
    // =========================================

    private fun observeMyTasks(userId: String) {
        myTasksJob = viewModelScope.launch {
            Log.d("TASK_LIST_DEBUG", "Starting task listener for UID: $userId")

            observeMyTasksUseCase(userId)
                .catch { exception ->
                    Log.e(
                        "TASK_LIST_DEBUG",
                        "Task listener exception: ${exception.message}",
                        exception
                    )

                    if (exception is CancellationException) throw exception

                    _state.update {
                        it.copy(
                            myTasks = Resources.Error(
                                exception = exception,
                                message = exception.message
                                    ?: "Failed to load tasks."
                            )
                        )
                    }
                }
                .collect { result ->

                    when (result) {
                        is Resources.Success -> {
                            Log.d(
                                "TASK_LIST_DEBUG",
                                "Tasks received: ${result.data?.size ?: 0}"
                            )

                            result.data?.forEach { task ->
                                Log.d(
                                    "TASK_LIST_DEBUG",
                                    "Task: ${task.title}, ID: ${task.taskId}, AssignedTo: ${task.assignedTo}, Status: ${task.status}"
                                )
                            }
                        }

                        is Resources.Error -> {
                            Log.e(
                                "TASK_LIST_DEBUG",
                                "Firestore task error: ${result.message}",
                                result.exception
                            )
                        }

                        Resources.Loading -> {
                            Log.d("TASK_LIST_DEBUG", "Tasks are loading...")
                        }

                        Resources.Idle -> {
                            Log.d("TASK_LIST_DEBUG", "Task state is idle")
                        }
                    }

                    _state.update {
                        it.copy(myTasks = result)
                    }
                }
        }
    }

    // =========================================
    // OBSERVE DEPARTMENT TASKS
    // =========================================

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
                                    ?: "Failed to load department tasks."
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

    // =========================================
    // CREATE TASK - MANAGER → EMPLOYEE
    // =========================================

    private fun createTask(
        title: String,
        description: String,
        assignedTo: String,
        dueDate: Long?
    ) {
        val manager = currentUser

        if (
            manager == null ||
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

            try {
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
                                errorMessage = result.message
                                    ?: "Failed to create task."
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

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        createTaskResult = Resources.Error(e),
                        errorMessage = e.message ?: "Failed to create task."
                    )
                }
            }
        }
    }

    // =========================================
    // UPDATE TASK STATUS
    // =========================================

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

            try {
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
                                errorMessage = result.message
                                    ?: "Failed to update task status."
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

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        updateTaskResult = Resources.Error(e),
                        errorMessage = e.message
                            ?: "Failed to update task status."
                    )
                }
            }
        }
    }

    // =========================================
    // EMPLOYEE → MANAGER COMPLETION REQUEST
    // =========================================

    private fun requestTaskCompletion(taskId: String) {
        val employee = currentUser

        if (employee == null || employee.role != UserRole.EMPLOYEE) {
            _state.update {
                it.copy(errorMessage = "Only employees can request task completion.")
            }
            return
        }

        val task = (_state.value.myTasks as? Resources.Success)
            ?.data
            ?.find { it.taskId == taskId }

        if (
            task == null ||
            task.status != TaskStatus.IN_PROGRESS ||
            task.completionRequestStatus !in listOf(
                CompletionRequestStatus.NONE,
                CompletionRequestStatus.REJECTED
            )
        ) {
            _state.update {
                it.copy(errorMessage = "This task cannot be submitted for review.")
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    requestCompletionResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                when (val result = requestTaskCompletionUseCase(taskId)) {
                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                requestCompletionResult = result,
                                successMessage = "Completion request submitted successfully!"
                            )
                        }
                    }

                    is Resources.Error -> {
                        _state.update {
                            it.copy(
                                requestCompletionResult = result,
                                errorMessage = result.message
                                    ?: "Failed to submit completion request."
                            )
                        }
                    }

                    Resources.Loading -> {
                        _state.update {
                            it.copy(requestCompletionResult = Resources.Loading)
                        }
                    }

                    Resources.Idle -> {
                        _state.update {
                            it.copy(requestCompletionResult = Resources.Idle)
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        requestCompletionResult = Resources.Error(e),
                        errorMessage = e.message
                            ?: "Failed to submit completion request."
                    )
                }
            }
        }
    }

    // =========================================
    // MANAGER → EMPLOYEE COMPLETION REVIEW
    // =========================================

    private fun reviewTaskCompletion(
        taskId: String,
        approved: Boolean,
        comment: String?
    ) {
        val manager = currentUser

        if (
            manager == null ||
            manager.role != UserRole.MANAGER ||
            manager.departmentId.isNullOrBlank()
        ) {
            _state.update {
                it.copy(errorMessage = "Only an assigned manager can review tasks.")
            }
            return
        }

        val task = (_state.value.departmentTasks as? Resources.Success)
            ?.data
            ?.find { it.taskId == taskId }

        if (
            task == null ||
            task.completionRequestStatus != CompletionRequestStatus.PENDING
        ) {
            _state.update {
                it.copy(errorMessage = "This task has no pending completion request.")
            }
            return
        }

        if (!approved && comment.isNullOrBlank()) {
            _state.update {
                it.copy(errorMessage = "A comment is required when rejecting a task.")
            }
            return
        }

        Log.d(
            "TASK_REVIEW_DEBUG",
            """
            Manager UID: ${manager.uid}
            Manager Role: ${manager.role}
            Manager Department: ${manager.departmentId}
            Task ID: ${task.taskId}
            Task Department: ${task.departmentId}
            Task Assigned By: ${task.assignedBy}
            Task Assigned To: ${task.assignedTo}
            Request Status: ${task.completionRequestStatus}
            Task Status: ${task.status}
            Approved: $approved
            Comment: $comment
            """.trimIndent()
        )

        viewModelScope.launch {
            _state.update {
                it.copy(
                    reviewCompletionResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                when (
                    val result = reviewTaskCompletionUseCase(
                        taskId = taskId,
                        approved = approved,
                        managerId = manager.uid,
                        comment = comment?.trim()?.takeIf { it.isNotEmpty() }
                    )
                ) {
                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                reviewCompletionResult = result,
                                successMessage = if (approved) {
                                    "Task completion approved successfully!"
                                } else {
                                    "Task completion rejected successfully!"
                                }
                            )
                        }
                    }

                    is Resources.Error -> {
                        Log.e(
                            "TASK_REVIEW_DEBUG",
                            "Firestore review failed: ${result.message}",
                            result.exception
                        )

                        _state.update {
                            it.copy(
                                reviewCompletionResult = result,
                                errorMessage = result.message
                                    ?: "Failed to review task completion."
                            )
                        }
                    }

                    Resources.Loading -> {
                        _state.update {
                            it.copy(reviewCompletionResult = Resources.Loading)
                        }
                    }

                    Resources.Idle -> {
                        _state.update {
                            it.copy(reviewCompletionResult = Resources.Idle)
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TASK_REVIEW_DEBUG", "Unexpected review error", e)

                _state.update {
                    it.copy(
                        reviewCompletionResult = Resources.Error(e),
                        errorMessage = e.message
                            ?: "Failed to review task completion."
                    )
                }
            }
        }
    }

    // =========================================
    // MANAGER → DIRECTOR SUBMISSION
    // =========================================

    private fun submitTaskForDirectorReview(taskId: String) {
        val manager = currentUser

        if (
            manager == null ||
            manager.role != UserRole.MANAGER ||
            manager.departmentId.isNullOrBlank()
        ) {
            _state.update {
                it.copy(
                    errorMessage = "Only an assigned manager can submit tasks for Director approval."
                )
            }
            return
        }

        val task = (_state.value.departmentTasks as? Resources.Success)
            ?.data
            ?.find { it.taskId == taskId }

        if (
            task == null ||
            task.assignedTo != manager.uid ||
            task.assignedBy.isBlank() ||
            task.status != TaskStatus.IN_PROGRESS ||
            task.directorApprovalStatus !in listOf(
                DirectorApprovalStatus.NONE,
                DirectorApprovalStatus.REJECTED
            )
        ) {
            _state.update {
                it.copy(
                    errorMessage = "This task cannot be submitted for Director approval."
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    submitDirectorReviewResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                when (
                    val result = submitTaskForDirectorReviewUseCase(
                        taskId = taskId,
                        managerId = manager.uid
                    )
                ) {
                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                submitDirectorReviewResult = result,
                                successMessage = "Task submitted to the Director successfully!"
                            )
                        }
                    }

                    is Resources.Error -> {
                        _state.update {
                            it.copy(
                                submitDirectorReviewResult = result,
                                errorMessage = result.message
                                    ?: "Failed to submit task for Director approval."
                            )
                        }
                    }

                    Resources.Loading -> {
                        _state.update {
                            it.copy(
                                submitDirectorReviewResult = Resources.Loading
                            )
                        }
                    }

                    Resources.Idle -> {
                        _state.update {
                            it.copy(
                                submitDirectorReviewResult = Resources.Idle
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        submitDirectorReviewResult = Resources.Error(e),
                        errorMessage = e.message
                            ?: "Failed to submit task for Director approval."
                    )
                }
            }
        }
    }

    // =========================================
    // DIRECTOR → MANAGER COMPLETION REVIEW
    // =========================================

    private fun reviewDirectorTaskCompletion(
        taskId: String,
        approved: Boolean,
        comment: String?
    ) {
        val director = currentUser

        if (director == null || director.role != UserRole.DIRECTOR) {
            _state.update {
                it.copy(
                    errorMessage = "Only the Director can review Manager task completion."
                )
            }
            return
        }

        if (!approved && comment.isNullOrBlank()) {
            _state.update {
                it.copy(
                    errorMessage = "A comment is required when rejecting a task."
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    reviewDirectorCompletionResult = Resources.Loading,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                when (
                    val result = reviewDirectorTaskCompletionUseCase(
                        taskId = taskId,
                        approved = approved,
                        directorId = director.uid,
                        comment = comment?.trim()?.takeIf { it.isNotEmpty() }
                    )
                ) {
                    is Resources.Success -> {
                        _state.update {
                            it.copy(
                                reviewDirectorCompletionResult = result,
                                successMessage = if (approved) {
                                    "Manager task approved successfully!"
                                } else {
                                    "Manager task rejected successfully. The Manager can resubmit it."
                                }
                            )
                        }
                    }

                    is Resources.Error -> {
                        _state.update {
                            it.copy(
                                reviewDirectorCompletionResult = result,
                                errorMessage = result.message
                                    ?: "Failed to review Manager task."
                            )
                        }
                    }

                    Resources.Loading -> {
                        _state.update {
                            it.copy(
                                reviewDirectorCompletionResult = Resources.Loading
                            )
                        }
                    }

                    Resources.Idle -> {
                        _state.update {
                            it.copy(
                                reviewDirectorCompletionResult = Resources.Idle
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        reviewDirectorCompletionResult = Resources.Error(e),
                        errorMessage = e.message
                            ?: "Failed to review Manager task."
                    )
                }
            }
        }
    }

    // =========================================
    // CLEAR MESSAGES
    // =========================================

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
