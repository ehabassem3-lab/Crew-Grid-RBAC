package com.example.taskmanger.features.departments.domain.usecases

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class GetManagerDepartmentUseCase @Inject constructor(
    private val departmentRepository: DepartmentRepository
) {

    suspend operator fun invoke(
        managerId: String
    ): Resources<DepartmentEntity> {

        if (managerId.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Manager ID cannot be empty")
            )
        }

        return departmentRepository.getManagerDepartment(managerId)
    }
}
