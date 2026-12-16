package com.example.taskmanger.features.departments.presentation.viewmodel

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.utilities.Resources

data class ManagerDashboardState(
    val department: Resources<DepartmentEntity> = Resources.Idle,
    val errorMessage: String? = null
)
