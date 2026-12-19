package com.example.taskmanger.features.team.presentation.states

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.utilities.Resources

data class ManagerTeam(
    val manager: UserEntity,
    val department: DepartmentEntity? = null,
    val employees: Resources<List<UserEntity>> = Resources.Idle
)

data class ManagersState(
    val managers: Resources<List<ManagerTeam>> = Resources.Idle,

    val availableEmployees: Resources<List<UserEntity>> = Resources.Idle,

    val departments: Resources<List<DepartmentEntity>> = Resources.Idle,

    val assignment: Resources<Unit> = Resources.Idle,

    val showAssignDialog: Boolean = false,

    val selectedEmployeeId: String? = null,

    val selectedDepartmentId: String? = null
)
