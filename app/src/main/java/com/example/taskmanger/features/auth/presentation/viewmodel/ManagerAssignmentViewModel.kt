package com.example.taskmanger.features.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.usecase.AssignManagerToDepartmentUseCase
import com.example.taskmanger.features.auth.domain.usecase.GetAvailableManagerCandidatesUseCase
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagerAssignmentViewModel @Inject constructor(
    private val getAvailableManagerCandidatesUseCase: GetAvailableManagerCandidatesUseCase,
    private val assignManagerToDepartmentUseCase: AssignManagerToDepartmentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ManagerAssignmentState())
    val state: StateFlow<ManagerAssignmentState> = _state.asStateFlow()

    fun doAction(event: ManagerAssignmentEvent) {
        when (event) {

            ManagerAssignmentEvent.LoadAvailableManagers -> {
                loadAvailableManagers()
            }

            is ManagerAssignmentEvent.AssignManager -> {
                assignManager(
                    managerId = event.managerId,
                    departmentId = event.departmentId
                )
            }

            ManagerAssignmentEvent.ClearMessages -> {
                clearMessages()
            }
        }
    }

    private fun loadAvailableManagers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                availableManagers = Resources.Loading,
                errorMessage = null
            )

            when (val result = getAvailableManagerCandidatesUseCase()) {

                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        availableManagers = result,
                        errorMessage = null
                    )
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        availableManagers = result,
                        errorMessage = result.message
                    )
                }

                Resources.Loading -> Unit
                Resources.Idle -> Unit
            }
        }
    }

    private fun assignManager(
        managerId: String,
        departmentId: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                assignment = Resources.Loading,
                successMessage = null,
                errorMessage = null
            )

            when (
                val result = assignManagerToDepartmentUseCase(
                    managerId = managerId,
                    departmentId = departmentId
                )
            ) {

                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        assignment = result,
                        successMessage = "Manager assigned successfully!"
                    )

                    // Refresh available candidates.
                    loadAvailableManagers()
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        assignment = result,
                        errorMessage = result.message
                    )
                }

                Resources.Loading -> Unit
                Resources.Idle -> Unit
            }
        }
    }

    private fun clearMessages() {
        _state.value = _state.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }
}
