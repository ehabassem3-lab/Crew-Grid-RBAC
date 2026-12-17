package com.example.taskmanger.features.departments.domain.repositories

import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface DepartmentRepository {

    suspend fun createDepartment(
        name: String,
        description: String
    ): Resources<String>

    suspend fun getDepartments(): Resources<List<DepartmentEntity>>

    fun observeDepartments(): Flow<Resources<List<DepartmentEntity>>>

    suspend fun getManagerDepartment(
        managerId: String
    ): Resources<DepartmentEntity>

    suspend fun getDepartmentById(
        departmentId: String
    ): Resources<DepartmentEntity>
}
