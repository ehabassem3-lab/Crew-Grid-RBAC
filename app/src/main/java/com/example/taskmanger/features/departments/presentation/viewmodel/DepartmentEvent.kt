package com.example.taskmanger.features.departments.presentation.viewmodel

sealed class DepartmentEvent {

    data class CreateDepartment(
        val name: String,
        val description: String
    ) : DepartmentEvent()

    data object LoadDepartments : DepartmentEvent()

    data object ObserveDepartments : DepartmentEvent()

    data object ClearMessages : DepartmentEvent()
}