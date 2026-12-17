package com.example.taskmanger.features.departments.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.departments.domain.usecases.GetDepartmentByIdUseCase
import com.example.taskmanger.features.departments.domain.usecases.GetManagerDepartmentUseCase
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagerDashboardViewModel @Inject constructor(
    private val getManagerDepartmentUseCase: GetManagerDepartmentUseCase,
    private val getDepartmentByIdUseCase: GetDepartmentByIdUseCase,

    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _state = MutableStateFlow(ManagerDashboardState())

    val state: StateFlow<ManagerDashboardState> =
        _state.asStateFlow()



    fun doAction(event: ManagerDashboardEvent) {
        when (event) {
            ManagerDashboardEvent.LoadDepartment,
            ManagerDashboardEvent.Refresh -> loadDepartment()

            is ManagerDashboardEvent.LoadDepartmentById ->
                loadDepartmentById(event.departmentId)

            ManagerDashboardEvent.ClearMessages -> clearMessages()
        }
    }

    private fun loadDepartment() {
        viewModelScope.launch {

            val managerId = firebaseAuth.currentUser?.uid

            // Temporary debugging
            Log.d("MANAGER_DEBUG", "Authenticated UID: $managerId")

            if (managerId.isNullOrBlank()) {
                _state.value = _state.value.copy(
                    department = Resources.Error(
                        IllegalStateException("Manager is not authenticated")
                    ),
                    errorMessage = "Manager is not authenticated"
                )
                return@launch
            }

            _state.value = _state.value.copy(
                department = Resources.Loading,
                errorMessage = null
            )

            when (val result = getManagerDepartmentUseCase(managerId)) {

                is Resources.Success -> {
                    Log.d("MANAGER_DEBUG", "Department loaded successfully")

                    _state.value = _state.value.copy(
                        department = result,
                        errorMessage = null
                    )
                }

                is Resources.Error -> {
                    Log.e(
                        "MANAGER_DEBUG",
                        "Department loading failed: ${result.message}",
                        result.exception
                    )

                    _state.value = _state.value.copy(
                        department = result,
                        errorMessage = result.message
                    )
                }

                Resources.Loading,
                Resources.Idle -> Unit
            }
        }
    }

    private fun clearMessages() {
        _state.value = _state.value.copy(
            errorMessage = null
        )
    }

    private fun loadDepartmentById(departmentId: String) {
        viewModelScope.launch {
            if (departmentId.isBlank()) return@launch

            _state.value = _state.value.copy(
                department = Resources.Loading,
                errorMessage = null
            )

            when (val result = getDepartmentByIdUseCase(departmentId)) {
                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        department = result,
                        errorMessage = null
                    )
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        department = result,
                        errorMessage = result.message
                    )
                }

                Resources.Loading, Resources.Idle -> Unit
            }
        }
    }
}
