package com.example.taskmanger.features.auth.domain.repository

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Resources<UserEntity>

    suspend fun login(
        email: String,
        password: String
    ): Resources<UserEntity>

    suspend fun googleLogin(
        idToken: String
    ): Resources<UserEntity>

    suspend fun logout(): Resources<Unit>

    fun observeAuthState(): Flow<Resources<UserEntity?>>

    suspend fun getAvailableManagerCandidates(): Resources<List<UserEntity>>

    suspend fun assignManagerToDepartment(
        managerId: String,
        departmentId: String
    ): Resources<Unit>

    suspend fun getAvailableEmployees(): Resources<List<UserEntity>>

    suspend fun getDepartmentEmployees(
        departmentId: String
    ): Resources<List<UserEntity>>

    suspend fun assignEmployeeToDepartment(
        employeeId: String,
        departmentId: String
    ): Resources<Unit>


    suspend fun getManagers(): Resources<List<UserEntity>>

}