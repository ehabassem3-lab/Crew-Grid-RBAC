package com.example.taskmanger.features.departments.presentation.viewmodel

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.utilities.Resources

data class DepartmentState(
    val departments: Resources<List<DepartmentEntity>> = Resources.Idle,
    val createDepartment: Resources<String> = Resources.Idle,
    val successMessage: String? = null,
    val errorMessage: String? = null
)