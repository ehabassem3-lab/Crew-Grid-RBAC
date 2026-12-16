package com.example.taskmanger.features.auth.domain.usecase

import com.example.taskmanger.features.auth.domain.repository.AuthRepository
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class GetAvailableManagerCandidatesUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Resources<List<UserEntity>> {
        return authRepository.getAvailableManagerCandidates()
    }
}