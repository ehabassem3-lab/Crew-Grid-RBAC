package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTypingUsersUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    operator fun invoke(
        chatId: String
    ): Flow<Resources<List<TypingEntity>>> {
        return repository.observeTypingUsers(chatId)
    }
}