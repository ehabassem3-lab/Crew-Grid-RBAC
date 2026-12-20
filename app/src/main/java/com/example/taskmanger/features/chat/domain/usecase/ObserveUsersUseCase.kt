package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUsersUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    operator fun invoke(): Flow<Resources<List<PublicProfileEntity>>> {
        return repository.observeUsers()
    }
}