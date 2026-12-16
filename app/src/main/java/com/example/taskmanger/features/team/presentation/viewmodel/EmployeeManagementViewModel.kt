package com.example.taskmanger.features.team.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.team.domain.usecase.AssignEmployeeToDepartmentUseCase
import com.example.taskmanger.features.team.domain.usecase.GetAvailableEmployeesUseCase
import com.example.taskmanger.features.team.domain.usecase.GetDepartmentEmployeesUseCase
import com.example.taskmanger.features.team.presentation.events.EmployeeManagementEvent
import com.example.taskmanger.features.team.presentation.states.EmployeeManagementState

import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeManagementViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getAvailableEmployeesUseCase: GetAvailableEmployeesUseCase,
    private val getDepartmentEmployeesUseCase: GetDepartmentEmployeesUseCase,
    private val assignEmployeeToDepartmentUseCase: AssignEmployeeToDepartmentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EmployeeManagementState())
    val state: StateFlow<EmployeeManagementState> = _state.asStateFlow()

    init {
        doAction(EmployeeManagementEvent.Initialize)
    }

    fun doAction(event: EmployeeManagementEvent) {
        when (event) {

            EmployeeManagementEvent.Initialize -> initialize()

            is EmployeeManagementEvent.LoadAvailableEmployees ->
                loadAvailableEmployees(event.departmentId)

            is EmployeeManagementEvent.LoadDepartmentEmployees ->
                loadDepartmentEmployees(event.departmentId)

            is EmployeeManagementEvent.LoadTeam ->
                loadTeam(event.departmentId)

            is EmployeeManagementEvent.AssignEmployee ->
                assignEmployee(
                    employeeId = event.employeeId,
                    departmentId = event.departmentId
                )
        }
    }

    // =========================
    // Initialize
    // =========================

    private fun initialize() {
        viewModelScope.launch {
            try {
                val authResult = authRepository.observeAuthState().first {
                    it !is Resources.Idle && it !is Resources.Loading
                }

                when (authResult) {

                    is Resources.Success -> {
                        val user = authResult.data

                        if (user == null) {
                            showInitializationError(
                                "No authenticated user found."
                            )
                            return@launch
                        }

                        if (user.role != UserRole.MANAGER) {
                            showInitializationError(
                                "Only managers can manage department employees."
                            )
                            return@launch
                        }

                        val departmentId = user.departmentId

                        if (departmentId.isNullOrBlank()) {
                            showInitializationError(
                                "Your account has no assigned department."
                            )
                            return@launch
                        }

                        _state.value = _state.value.copy(
                            departmentId = departmentId
                        )

                        loadTeamData(departmentId)
                    }

                    is Resources.Error -> {
                        showInitializationError(
                            authResult.message
                                ?: "Failed to load authenticated user."
                        )
                    }

                    Resources.Idle,
                    Resources.Loading -> Unit
                }

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showInitializationError(
                    exception.message ?: "Something went wrong."
                )
            }
        }
    }

    // =========================
    // Load Available Employees
    // =========================

    private fun loadAvailableEmployees(departmentId: String) {
        if (departmentId.isBlank()) {
            _state.value = _state.value.copy(
                availableEmployees = Resources.Error(
                    IllegalArgumentException("Department ID cannot be empty.")
                )
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                availableEmployees = Resources.Loading
            )

            try {
                _state.value = _state.value.copy(
                    availableEmployees = getAvailableEmployeesUseCase()
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    availableEmployees = Resources.Error(exception)
                )
            }
        }
    }

    // =========================
    // Load Department Employees
    // =========================

    private fun loadDepartmentEmployees(departmentId: String) {
        if (departmentId.isBlank()) {
            _state.value = _state.value.copy(
                departmentEmployees = Resources.Error(
                    IllegalArgumentException("Department ID cannot be empty.")
                )
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                departmentEmployees = Resources.Loading
            )

            try {
                _state.value = _state.value.copy(
                    departmentEmployees =
                        getDepartmentEmployeesUseCase(departmentId)
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    departmentEmployees = Resources.Error(exception)
                )
            }
        }
    }

    // =========================
    // Load Team
    // =========================

    private fun loadTeam(departmentId: String) {
        if (departmentId.isBlank()) {
            showInitializationError("Department ID cannot be empty.")
            return
        }

        viewModelScope.launch {
            loadTeamData(departmentId)
        }
    }

    private suspend fun loadTeamData(departmentId: String) {
        _state.value = _state.value.copy(
            availableEmployees = Resources.Loading,
            departmentEmployees = Resources.Loading
        )

        loadAvailableEmployeesData()
        loadDepartmentEmployeesData(departmentId)
    }

    private suspend fun loadAvailableEmployeesData() {
        try {
            _state.value = _state.value.copy(
                availableEmployees = getAvailableEmployeesUseCase()
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _state.value = _state.value.copy(
                availableEmployees = Resources.Error(exception)
            )
        }
    }

    private suspend fun loadDepartmentEmployeesData(departmentId: String) {
        try {
            _state.value = _state.value.copy(
                departmentEmployees =
                    getDepartmentEmployeesUseCase(departmentId)
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _state.value = _state.value.copy(
                departmentEmployees = Resources.Error(exception)
            )
        }
    }

    // =========================
    // Assign Employee
    // =========================

    private fun assignEmployee(
        employeeId: String,
        departmentId: String
    ) {
        viewModelScope.launch {

            _state.value = _state.value.copy(
                assignEmployee = Resources.Loading,
                assigningEmployeeId = employeeId
            )

            try {
                when (
                    val result = assignEmployeeToDepartmentUseCase(
                        employeeId = employeeId,
                        departmentId = departmentId
                    )
                ) {
                    is Resources.Success -> {
                        _state.value = _state.value.copy(
                            assignEmployee = Resources.Success(Unit)
                        )

                        loadTeamData(departmentId)

                        _state.value = _state.value.copy(
                            assigningEmployeeId = null
                        )
                    }

                    is Resources.Error -> {
                        _state.value = _state.value.copy(
                            assignEmployee = result,
                            assigningEmployeeId = null
                        )
                    }

                    Resources.Loading,
                    Resources.Idle -> {
                        _state.value = _state.value.copy(
                            assignEmployee = result,
                            assigningEmployeeId = null
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    assignEmployee = Resources.Error(exception),
                    assigningEmployeeId = null
                )
            }
        }
    }

    // =========================
    // Initialization Error
    // =========================

    private fun showInitializationError(message: String) {
        val error = Resources.Error(
            exception = Exception(message),
            message = message
        )

        _state.value = _state.value.copy(
            availableEmployees = error,
            departmentEmployees = error
        )
    }
}
