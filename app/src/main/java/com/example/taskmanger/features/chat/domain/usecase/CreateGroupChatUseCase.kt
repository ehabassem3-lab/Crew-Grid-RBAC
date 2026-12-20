package com.example.taskmanger.features.chat.domain.usecase

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class CreateGroupChatUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(
        chat: ChatEntity
    ): Resources<ChatEntity> {
        return repository.createGroupChat(chat)
    }
}