package com.example.taskmanger.features.chat.data.datasource

import com.example.taskmanger.features.chat.data.models.ChatModel
import com.example.taskmanger.features.chat.data.models.MessageModel
import com.example.taskmanger.features.chat.data.models.PublicProfileModel
import com.example.taskmanger.features.chat.data.models.TypingModel
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface ChatRemoteDataSource {

    suspend fun createPrivateChat(
        currentUserId: String,
        otherUserId: String
    ): Resources<ChatModel>

    suspend fun createGroupChat(
        chat: ChatModel
    ): Resources<ChatModel>

    fun observeChats(
        userId: String
    ): Flow<Resources<List<ChatModel>>>

    fun observeMessages(
        chatId: String
    ): Flow<Resources<List<MessageModel>>>

    suspend fun sendMessage(
        message: MessageModel
    ): Resources<MessageModel>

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
    ): Flow<Resources<List<TypingModel>>>

    fun observeUsers(): Flow<Resources<List<PublicProfileModel>>>
}
