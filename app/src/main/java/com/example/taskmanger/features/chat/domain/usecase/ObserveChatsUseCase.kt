package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveChatsUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    operator fun invoke(
        userId: String
    ): Flow<Resources<List<ChatEntity>>> {
        return repository.observeChats(userId)
    }
}