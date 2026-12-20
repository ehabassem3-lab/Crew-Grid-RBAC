package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class MarkMessagesAsDeliveredUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return repository.markMessagesAsDelivered(
            chatId = chatId,
            userId = userId
        )
    }
}