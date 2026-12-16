package com.example.taskmanger.features.departments.domain.usecases

import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class CreateDepartmentUseCase @Inject constructor(
    private val repository: DepartmentRepository
) {
    suspend operator fun invoke(
        name: String,
        description: String
    ): Resources<String> {
        if (name.isBlank()) {
            return Resources.Error(
                IllegalArgumentException("Department name cannot be empty"),
                "Department name cannot be empty"
            )
        }

        return repository.createDepartment(
            name = name.trim(),
            description = description.trim()
        )
    }
}