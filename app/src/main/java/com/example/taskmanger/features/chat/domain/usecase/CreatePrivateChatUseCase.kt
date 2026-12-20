package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class CreatePrivateChatUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        currentUserId: String,
        otherUserId: String
    ): Resources<ChatEntity> {
        return repository.createPrivateChat(
            currentUserId = currentUserId,
            otherUserId = otherUserId
        )
    }
}