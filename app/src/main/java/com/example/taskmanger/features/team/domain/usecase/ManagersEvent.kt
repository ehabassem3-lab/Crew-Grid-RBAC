package com.example.taskmanger.features.team.domain.usecase

sealed class ManagersEvent {

    data object LoadManagers : ManagersEvent()

    data object Refresh : ManagersEvent()

    data object OpenAssignDialog : ManagersEvent()

    data object CloseAssignDialog : ManagersEvent()

    data class SelectEmployee(
        val employeeId: String
    ) : ManagersEvent()

    data class SelectDepartment(
        val departmentId: String
    ) : ManagersEvent()

    data class AssignManager(
        val managerId: String,
        val departmentId: String
    ) : ManagersEvent()
}
