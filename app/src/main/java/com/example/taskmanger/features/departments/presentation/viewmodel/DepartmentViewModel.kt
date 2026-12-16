package com.example.taskmanger.features.departments.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.departments.domain.usecases.CreateDepartmentUseCase
import com.example.taskmanger.features.departments.domain.usecases.GetDepartmentsUseCase
import com.example.taskmanger.features.departments.domain.usecases.ObserveDepartmentsUseCase
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DepartmentViewModel @Inject constructor(
    private val createDepartmentUseCase: CreateDepartmentUseCase,
    private val getDepartmentsUseCase: GetDepartmentsUseCase,
    private val observeDepartmentsUseCase: ObserveDepartmentsUseCase
) : ViewModel() {

    init {

        doAction(DepartmentEvent.ObserveDepartments)
    }

    private val _state = MutableStateFlow(DepartmentState())
    val state: StateFlow<DepartmentState> = _state.asStateFlow()

    private var observeJob: Job? = null

    fun doAction(event: DepartmentEvent) {
        when (event) {
            is DepartmentEvent.CreateDepartment -> createDepartment(event)
            DepartmentEvent.LoadDepartments -> loadDepartments()
            DepartmentEvent.ObserveDepartments -> observeDepartments()
            DepartmentEvent.ClearMessages -> clearMessages()
        }
    }

    private fun createDepartment(event: DepartmentEvent.CreateDepartment) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                createDepartment = Resources.Loading,
                successMessage = null,
                errorMessage = null
            )

            when (
                val result = createDepartmentUseCase(
                    name = event.name,
                    description = event.description
                )
            ) {
                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        createDepartment = result,
                        successMessage = "Department created successfully."
                    )
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        createDepartment = result,
                        errorMessage = result.message
                            ?: "Failed to create department."
                    )
                }

                Resources.Loading -> Unit
                Resources.Idle -> Unit
            }
        }
    }

    private fun loadDepartments() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                departments = Resources.Loading,
                errorMessage = null
            )

            when (val result = getDepartmentsUseCase()) {
                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        departments = result
                    )
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        departments = result,
                        errorMessage = result.message
                            ?: "Failed to load departments."
                    )
                }

                Resources.Loading -> Unit
                Resources.Idle -> Unit
            }
        }
    }

    private fun observeDepartments() {
        if (observeJob?.isActive == true) return

        observeJob = viewModelScope.launch {
            observeDepartmentsUseCase().collect { result ->
                _state.value = _state.value.copy(
                    departments = result,
                    errorMessage = if (result is Resources.Error) {
                        result.message ?: "Failed to observe departments."
                    } else {
                        null
                    }
                )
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