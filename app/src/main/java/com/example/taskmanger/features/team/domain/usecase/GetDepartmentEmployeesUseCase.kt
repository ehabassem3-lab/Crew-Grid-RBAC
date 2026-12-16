package com.example.taskmanger.features.team.domain.usecase

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class GetDepartmentEmployeesUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        departmentId: String
    ): Resources<List<UserEntity>> {

        if (departmentId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Department ID cannot be empty")
            )
        }

        return authRepository.getDepartmentEmployees(departmentId)
    }
}
