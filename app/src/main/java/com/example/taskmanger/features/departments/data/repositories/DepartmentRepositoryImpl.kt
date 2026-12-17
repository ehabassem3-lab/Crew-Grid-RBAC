package com.example.taskmanger.features.departments.data.repositories

import com.example.taskmanger.features.departments.data.datasource.DepartmentRemoteDataSource
import com.example.taskmanger.features.departments.domain.entities.DepartmentEntity
import com.example.taskmanger.features.departments.domain.repositories.DepartmentRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DepartmentRepositoryImpl @Inject constructor(
    private val remoteDataSource: DepartmentRemoteDataSource
) : DepartmentRepository {

    override suspend fun createDepartment(
        name: String,
        description: String
    ): Resources<String> {
        return remoteDataSource.createDepartment(name, description)
    }

    override suspend fun getDepartments(): Resources<List<DepartmentEntity>> {
        return when (val result = remoteDataSource.getDepartments()) {

            is Resources.Success -> Resources.Success(
                result.data?.map { it.toEntity() } ?: emptyList()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override fun observeDepartments(): Flow<Resources<List<DepartmentEntity>>> {
        return remoteDataSource.observeDepartments().map { result ->

            when (result) {

                is Resources.Success -> Resources.Success(
                    result.data?.map { it.toEntity() } ?: emptyList()
                )

                is Resources.Error -> result
                Resources.Loading -> Resources.Loading
                Resources.Idle -> Resources.Idle
            }
        }
    }

    override suspend fun getManagerDepartment(
        managerId: String
    ): Resources<DepartmentEntity> {

        return when (
            val result = remoteDataSource.getManagerDepartment(managerId)
        ) {

            is Resources.Success -> Resources.Success(
                result.data?.toEntity()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override suspend fun getDepartmentById(
        departmentId: String
    ): Resources<DepartmentEntity> {

        return when (
            val result = remoteDataSource.getDepartmentById(departmentId)
        ) {
            is Resources.Success -> Resources.Success(
                result.data?.toEntity()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }
}
