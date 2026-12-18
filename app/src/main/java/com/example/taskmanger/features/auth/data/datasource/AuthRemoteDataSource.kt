package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.GoogleAuthUserModel
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface AuthRemoteDataSource {

    suspend fun register(
        email: String,
        password: String
    ): Resources<String>

    suspend fun login(
        email: String,
        password: String
    ): Resources<String>

    suspend fun googleLogin(
        idToken: String
    ): Resources<GoogleAuthUserModel>

    suspend fun logout(): Resources<Unit>

    fun observeAuthState(): Flow<Resources<String?>>

    suspend fun isDirector(): Resources<Boolean>
}