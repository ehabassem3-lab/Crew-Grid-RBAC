package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class GoogleLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        idToken: String
    ): Resources<UserEntity> {
        return authRepository.googleLogin(idToken)
    }
}