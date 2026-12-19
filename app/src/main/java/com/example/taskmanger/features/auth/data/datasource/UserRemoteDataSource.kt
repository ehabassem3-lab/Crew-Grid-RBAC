package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.UserModel
import com.example.taskmanger.features.utilities.Resources

interface UserRemoteDataSource {

    suspend fun createUser(user: UserModel): Resources<UserModel>

    suspend fun getUser(uid: String): Resources<UserModel>

    suspend fun getOrCreateGoogleUser(user: UserModel): Resources<UserModel>

    suspend fun getAvailableManagerCandidates(): Resources<List<UserModel>>

    suspend fun getManagers(): Resources<List<UserModel>>

    suspend fun assignManagerToDepartment(
        managerId: String,
        departmentId: String
    ): Resources<Unit>

    suspend fun getAvailableEmployees(): Resources<List<UserModel>>

    suspend fun getDepartmentEmployees(
        departmentId: String
    ): Resources<List<UserModel>>

    suspend fun assignEmployeeToDepartment(
        employeeId: String,
        departmentId: String
    ): Resources<Unit>
}
