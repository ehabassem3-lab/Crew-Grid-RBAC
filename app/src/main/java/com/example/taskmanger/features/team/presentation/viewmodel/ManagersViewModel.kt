package com.example.taskmanger.features.team.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.usecase.AssignManagerToDepartmentUseCase
import com.example.taskmanger.features.auth.domain.usecase.GetAvailableManagerCandidatesUseCase
import com.example.taskmanger.features.auth.domain.usecase.GetManagerTeamUseCase
import com.example.taskmanger.features.auth.domain.usecase.ManagerTeamData
import com.example.taskmanger.features.departments.domain.usecases.GetDepartmentsUseCase
import com.example.taskmanger.features.team.domain.usecase.ManagersEvent
import com.example.taskmanger.features.team.presentation.states.ManagerTeam
import com.example.taskmanger.features.team.presentation.states.ManagersState
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagersViewModel @Inject constructor(
    private val getManagerTeamUseCase: GetManagerTeamUseCase,
    private val getAvailableManagerCandidatesUseCase: GetAvailableManagerCandidatesUseCase,
    private val getDepartmentsUseCase: GetDepartmentsUseCase,
    private val assignManagerToDepartmentUseCase: AssignManagerToDepartmentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ManagersState())
    val state: StateFlow<ManagersState> = _state.asStateFlow()

    init {
        doAction(ManagersEvent.LoadManagers)
    }

    fun doAction(event: ManagersEvent) {
        when (event) {
            ManagersEvent.LoadManagers,
            ManagersEvent.Refresh -> loadManagers()

            ManagersEvent.OpenAssignDialog -> openAssignDialog()

            ManagersEvent.CloseAssignDialog -> closeAssignDialog()

            is ManagersEvent.SelectEmployee -> {
                _state.value = _state.value.copy(
                    selectedEmployeeId = event.employeeId
                )
            }

            is ManagersEvent.SelectDepartment -> {
                _state.value = _state.value.copy(
                    selectedDepartmentId = event.departmentId
                )
            }

            is ManagersEvent.AssignManager -> {
                assignManager(
                    managerId = event.managerId,
                    departmentId = event.departmentId
                )
            }
        }
    }

    private fun loadManagers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                managers = Resources.Loading
            )

            try {
                _state.value = _state.value.copy(
                    managers = getManagerTeamUseCase().mapTeams()
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    managers = Resources.Error(exception)
                )
            }
        }
    }

    private fun openAssignDialog() {
        _state.value = _state.value.copy(
            showAssignDialog = true,
            selectedEmployeeId = null,
            selectedDepartmentId = null,
            assignment = Resources.Idle,
            availableEmployees = Resources.Loading,
            departments = Resources.Loading
        )

        viewModelScope.launch {
            try {
                val employeesResult =
                    getAvailableManagerCandidatesUseCase()

                val departmentsResult =
                    getDepartmentsUseCase()

                _state.value = _state.value.copy(
                    availableEmployees = employeesResult,
                    departments = departmentsResult
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    availableEmployees = Resources.Error(exception),
                    departments = Resources.Error(exception)
                )
            }
        }
    }

    private fun closeAssignDialog() {
        _state.value = _state.value.copy(
            showAssignDialog = false,
            selectedEmployeeId = null,
            selectedDepartmentId = null,
            assignment = Resources.Idle
        )
    }

    private fun assignManager(
        managerId: String,
        departmentId: String
    ) {
        if (managerId.isBlank() || departmentId.isBlank()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                assignment = Resources.Loading
            )

            try {
                when (
                    val result = assignManagerToDepartmentUseCase(
                        managerId = managerId,
                        departmentId = departmentId
                    )
                ) {
                    is Resources.Success -> {
                        _state.value = _state.value.copy(
                            assignment = Resources.Success(Unit),
                            showAssignDialog = false,
                            selectedEmployeeId = null,
                            selectedDepartmentId = null
                        )

                        loadManagers()
                    }

                    is Resources.Error -> {
                        _state.value = _state.value.copy(
                            assignment = result
                        )
                    }

                    Resources.Loading -> Unit

                    Resources.Idle -> Unit
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    assignment = Resources.Error(exception)
                )
            }
        }
    }

    private fun Resources<List<ManagerTeamData>>.mapTeams(): Resources<List<ManagerTeam>> {

        return when (this) {
            is Resources.Success -> Resources.Success(
                data.orEmpty().map { item ->
                    ManagerTeam(
                        manager = item.manager,
                        department = item.department,
                        employees = item.employees
                    )
                }
            )

            is Resources.Error -> this
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }
}
