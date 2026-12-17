package com.example.taskmanger.features.departments.data.datasource

import com.example.taskmanger.features.departments.data.models.DepartmentModel
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface DepartmentRemoteDataSource {

    suspend fun createDepartment(
        name: String,
        description: String
    ): Resources<String>

    suspend fun getDepartments(): Resources<List<DepartmentModel>>
    suspend fun getDepartmentById(
        departmentId: String
    ): Resources<DepartmentModel>

    fun observeDepartments(): Flow<Resources<List<DepartmentModel>>>

    suspend fun getManagerDepartment(
        managerId: String
    ): Resources<DepartmentModel>
}
