package com.example.taskmanger.features.team.domain.usecase

import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class AssignEmployeeToDepartmentUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        employeeId: String,
        departmentId: String
    ): Resources<Unit> {

        if (employeeId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Employee ID cannot be empty")
            )
        }

        if (departmentId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Department ID cannot be empty")
            )
        }

        return authRepository.assignEmployeeToDepartment(
            employeeId = employeeId,
            departmentId = departmentId
        )
    }
}
