package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class AssignManagerToDepartmentUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        managerId: String,
        departmentId: String
    ): Resources<Unit> {

        if (managerId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Manager ID cannot be empty")
            )
        }

        if (departmentId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Department ID cannot be empty")
            )
        }

        return authRepository.assignManagerToDepartment(
            managerId = managerId,
            departmentId = departmentId
        )
    }
}