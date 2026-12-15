package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources

import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String
    ): Resources<UserEntity> {
        return repository.register(name, email, password)
    }
}