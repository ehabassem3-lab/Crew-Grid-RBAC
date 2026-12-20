package com.example.taskmanger.features.chat.domain.repository

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    suspend fun createPrivateChat(
        currentUserId: String,
        otherUserId: String
    ): Resources<ChatEntity>

    suspend fun createGroupChat(
        chat: ChatEntity
    ): Resources<ChatEntity>

    fun observeChats(
        userId: String
    ): Flow<Resources<List<ChatEntity>>>

    fun observeMessages(
        chatId: String
    ): Flow<Resources<List<MessageEntity>>>

    suspend fun sendMessage(
        message: MessageEntity
    ): Resources<MessageEntity>

    suspend fun markMessagesAsDelivered(
        chatId: String,
        userId: String
    ): Resources<Unit>

    suspend fun markMessagesAsRead(
        chatId: String,
        userId: String
    ): Resources<Unit>

    suspend fun updateTypingStatus(
        chatId: String,
        userId: String,
        isTyping: Boolean
    ): Resources<Unit>

    fun observeTypingUsers(
        chatId: String
    ): Flow<Resources<List<TypingEntity>>>

    fun observeUsers(): Flow<Resources<List<PublicProfileEntity>>>
}
