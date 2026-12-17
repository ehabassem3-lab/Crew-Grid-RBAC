package com.example.taskmanger.features.departments.domain.usecases

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class GetDepartmentByIdUseCase @Inject constructor(
    private val repository: DepartmentRepository
) {
    suspend operator fun invoke(
        departmentId: String
    ): Resources<DepartmentEntity> {
        return repository.getDepartmentById(departmentId)
    }
}