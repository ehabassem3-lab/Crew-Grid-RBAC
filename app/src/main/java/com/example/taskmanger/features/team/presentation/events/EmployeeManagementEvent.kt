package com.example.taskmanger.features.team.presentation.events

sealed class EmployeeManagementEvent {

    data object Initialize : EmployeeManagementEvent()

    data class LoadAvailableEmployees(
        val departmentId: String
    ) : EmployeeManagementEvent()

    data class LoadDepartmentEmployees(
        val departmentId: String
    ) : EmployeeManagementEvent()

    data class AssignEmployee(
        val employeeId: String,
        val departmentId: String
    ) : EmployeeManagementEvent()

    data class LoadTeam(
        val departmentId: String
    ) : EmployeeManagementEvent()
}
