package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class MarkMessagesAsReadUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return repository.markMessagesAsRead(
            chatId = chatId,
            userId = userId
        )
    }
}