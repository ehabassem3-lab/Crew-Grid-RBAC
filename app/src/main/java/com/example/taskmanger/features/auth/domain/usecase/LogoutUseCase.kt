package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Resources<Unit> {
        return repository.logout()
    }
}