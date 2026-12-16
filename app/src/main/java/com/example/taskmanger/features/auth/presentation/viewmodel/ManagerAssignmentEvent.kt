package com.example.taskmanger.features.auth.presentation.viewmodel

sealed class ManagerAssignmentEvent {

    data object LoadAvailableManagers : ManagerAssignmentEvent()

    data class AssignManager(
        val managerId: String,
        val departmentId: String
    ) : ManagerAssignmentEvent()

    data object ClearMessages : ManagerAssignmentEvent()
}
