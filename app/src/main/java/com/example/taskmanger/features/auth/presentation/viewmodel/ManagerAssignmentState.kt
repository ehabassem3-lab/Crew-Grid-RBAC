package com.example.taskmanger.features.auth.presentation.viewmodel

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.utilities.Resources

data class ManagerAssignmentState(
    val availableManagers: Resources<List<UserEntity>> = Resources.Idle,
    val assignment: Resources<Unit> = Resources.Idle,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
