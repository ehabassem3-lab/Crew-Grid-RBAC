package com.example.taskmanger.features.auth.data.repository

import com.example.taskmanger.features.auth.data.datasource.AuthRemoteDataSource
import com.example.taskmanger.features.auth.data.datasource.UserRemoteDataSource
import com.example.taskmanger.features.auth.data.models.UserModel
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.entities.UserRole
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val userRemoteDataSource: UserRemoteDataSource
) : AuthRepository {

    // REGISTER
    override suspend fun register(
        name: String,
        email: String,
        password: String
    ): Resources<UserEntity> {

        return when (
            val authResult = authRemoteDataSource.register(
                email = email,
                password = password
            )
        ) {
            is Resources.Success -> {
                val uid = authResult.data
                    ?: return Resources.Error(
                        Exception("User UID is missing")
                    )

                val userModel = UserModel(
                    uid = uid,
                    name = name,
                    email = email,
                    role = UserRole.EMPLOYEE.name,
                    departmentId = null
                )

                when (
                    val profileResult =
                        userRemoteDataSource.createUser(userModel)
                ) {
                    is Resources.Success -> {
                        val user = profileResult.data
                            ?: return Resources.Error(
                                Exception("User profile creation failed")
                            )

                        Resources.Success(user.toEntity())
                    }

                    is Resources.Error -> profileResult
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }

            is Resources.Error -> authResult
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    // EMAIL LOGIN
    override suspend fun login(
        email: String,
        password: String
    ): Resources<UserEntity> {

        return when (
            val authResult = authRemoteDataSource.login(
                email = email,
                password = password
            )
        ) {
            is Resources.Success -> {
                val uid = authResult.data
                    ?: return Resources.Error(
                        Exception("User ID not found")
                    )

                getUserEntity(uid)
            }

            is Resources.Error -> authResult
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    // GOOGLE LOGIN
    override suspend fun googleLogin(
        idToken: String
    ): Resources<UserEntity> {

        return when (
            val authResult = authRemoteDataSource.googleLogin(idToken)
        ) {
            is Resources.Success -> {
                val googleUser = authResult.data
                    ?: return Resources.Error(
                        Exception("Google user information is missing")
                    )

                val userModel = UserModel(
                    uid = googleUser.uid,
                    name = googleUser.name,
                    email = googleUser.email,
                    role = UserRole.EMPLOYEE.name,
                    departmentId = null
                )

                when (
                    val profileResult =
                        userRemoteDataSource.getOrCreateGoogleUser(userModel)
                ) {
                    is Resources.Success -> {
                        val user = profileResult.data
                            ?: return Resources.Error(
                                Exception("Google user profile is empty")
                            )

                        Resources.Success(user.toEntity())
                    }

                    is Resources.Error -> profileResult
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }

            is Resources.Error -> authResult
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    // LOGOUT
    override suspend fun logout(): Resources<Unit> {
        return authRemoteDataSource.logout()
    }

    // OBSERVE AUTHENTICATION STATE
    override fun observeAuthState(): Flow<Resources<UserEntity?>> {

        return authRemoteDataSource.observeAuthState()
            .mapLatest { authResult ->

                when (authResult) {
                    is Resources.Success -> {
                        val uid = authResult.data

                        if (uid == null) {
                            Resources.Success(null)
                        } else {
                            getUserEntity(uid)
                        }
                    }

                    is Resources.Error -> authResult
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }
    }

    private suspend fun getUserEntity(
        uid: String
    ): Resources<UserEntity> {

        return when (
            val profileResult = userRemoteDataSource.getUser(uid)
        ) {
            is Resources.Success -> {
                val userModel = profileResult.data
                    ?: return Resources.Error(
                        Exception("User profile is empty")
                    )

                Resources.Success(userModel.toEntity())
            }

            is Resources.Error -> profileResult
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override suspend fun getAvailableManagerCandidates():
            Resources<List<UserEntity>> {

        return when (
            val result = userRemoteDataSource.getAvailableManagerCandidates()
        ) {
            is Resources.Success -> Resources.Success(
                result.data?.map { it.toEntity() } ?: emptyList()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override suspend fun assignManagerToDepartment(
        managerId: String,
        departmentId: String
    ): Resources<Unit> {
        return userRemoteDataSource.assignManagerToDepartment(
            managerId = managerId,
            departmentId = departmentId
        )
    }

    // EMPLOYEE MANAGEMENT
    override suspend fun getAvailableEmployees():
            Resources<List<UserEntity>> {

        return when (
            val result = userRemoteDataSource.getAvailableEmployees()
        ) {
            is Resources.Success -> Resources.Success(
                result.data?.map { it.toEntity() } ?: emptyList()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override suspend fun getDepartmentEmployees(
        departmentId: String
    ): Resources<List<UserEntity>> {

        return when (
            val result = userRemoteDataSource.getDepartmentEmployees(
                departmentId
            )
        ) {
            is Resources.Success -> Resources.Success(
                result.data?.map { it.toEntity() } ?: emptyList()
            )

            is Resources.Error -> result
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    override suspend fun assignEmployeeToDepartment(
        employeeId: String,
        departmentId: String
    ): Resources<Unit> {

        return userRemoteDataSource.assignEmployeeToDepartment(
            employeeId = employeeId,
            departmentId = departmentId
        )
    }


    override suspend fun getManagers(): Resources<List<UserEntity>> {
        return when (val result = userRemoteDataSource.getManagers()) {
            is Resources.Success -> {
                Resources.Success(
                    result.data?.map { it.toEntity() } ?: emptyList()
                )
            }

            is Resources.Error -> result

            Resources.Loading -> Resources.Loading

            Resources.Idle -> Resources.Idle
        }
    }

}