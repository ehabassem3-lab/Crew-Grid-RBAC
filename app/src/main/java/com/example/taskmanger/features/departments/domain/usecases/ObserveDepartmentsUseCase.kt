package com.example.taskmanger.features.departments.domain.usecases

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDepartmentsUseCase @Inject constructor(
    private val repository: DepartmentRepository
) {
    operator fun invoke(): Flow<Resources<List<DepartmentEntity>>> {
        return repository.observeDepartments()
    }
}