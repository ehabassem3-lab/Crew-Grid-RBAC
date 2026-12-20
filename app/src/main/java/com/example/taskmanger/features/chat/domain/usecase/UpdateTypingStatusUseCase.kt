package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class UpdateTypingStatusUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chatId: String,
        userId: String,
        isTyping: Boolean
    ): Resources<Unit> {
        return repository.updateTypingStatus(
            chatId = chatId,
            userId = userId,
            isTyping = isTyping
        )
    }
}