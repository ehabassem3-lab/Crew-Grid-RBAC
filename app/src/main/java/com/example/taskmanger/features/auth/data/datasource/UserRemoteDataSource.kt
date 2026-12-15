package com.example.taskmanger.features.auth.data.datasource

import com.example.taskmanger.features.auth.data.models.UserModel
import com.example.taskmanger.features.utilities.Resources

interface UserRemoteDataSource {

    suspend fun createUser(
        user: UserModel
    ): Resources<UserModel>

    suspend fun getUser(
        uid: String
    ): Resources<UserModel>
}
