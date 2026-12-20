package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMessagesUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    operator fun invoke(
        chatId: String
    ): Flow<Resources<List<MessageEntity>>> {
        return repository.observeMessages(chatId)
    }
}