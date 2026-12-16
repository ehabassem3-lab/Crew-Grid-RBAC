package com.example.taskmanger.features.team.presentation.states

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.utilities.Resources

data class EmployeeManagementState(

    val departmentId: String? = null,

    val availableEmployees: Resources<List<UserEntity>> =
        Resources.Idle,

    val departmentEmployees: Resources<List<UserEntity>> =
        Resources.Idle,

    val assignEmployee: Resources<Unit> =
        Resources.Idle,

    val assigningEmployeeId: String? = null
)