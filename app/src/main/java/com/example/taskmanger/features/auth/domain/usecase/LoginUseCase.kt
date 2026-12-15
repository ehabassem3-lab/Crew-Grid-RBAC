package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class LoginUseCase @Inject constructor(

    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String
    ): Resources<UserEntity> {
        return repository.login(email, password)
    }
}