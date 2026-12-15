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

                // Create the user profile model.
                val userModel = UserModel(
                    uid = uid,
                    name = name,
                    email = email,
                    role = UserRole.EMPLOYEE.name,
                    departmentId = null
                )

                // Save the profile in Firestore.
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

    // LOGIN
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

    // GET USER PROFILE AND DIRECTOR CLAIM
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

                when (
                    val directorResult =
                        authRemoteDataSource.isDirector()
                ) {

                    is Resources.Success -> {

                        Resources.Success(
                            userModel.toEntity().copy(
                                isDirector = directorResult.data ?: false
                            )
                        )
                    }

                    is Resources.Error -> directorResult

                    Resources.Loading -> Resources.Loading

                    Resources.Idle -> Resources.Idle
                }
            }

            is Resources.Error -> profileResult

            Resources.Loading -> Resources.Loading

            Resources.Idle -> Resources.Idle
        }
    }
}
