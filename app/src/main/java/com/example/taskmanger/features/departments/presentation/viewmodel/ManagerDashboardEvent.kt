package com.example.taskmanger.features.departments.presentation.viewmodel

sealed class ManagerDashboardEvent {

    data object LoadDepartment : ManagerDashboardEvent()

    data object Refresh : ManagerDashboardEvent()

    data object ClearMessages : ManagerDashboardEvent()
    data class LoadDepartmentById(val departmentId: String) : ManagerDashboardEvent()
}
