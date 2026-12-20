package com.example.taskmanger.features.chat.data.repository

import com.example.taskmanger.features.chat.data.datasource.ChatRemoteDataSource
import com.example.taskmanger.features.chat.data.models.ChatModel
import com.example.taskmanger.features.chat.data.models.MessageModel
import com.example.taskmanger.features.chat.data.models.PublicProfileModel
import com.example.taskmanger.features.chat.data.models.TypingModel
import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.example.taskmanger.features.chat.domain.repository.ChatRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val remoteDataSource: ChatRemoteDataSource
) : ChatRepository {

    // =========================================
    // CREATE PRIVATE CHAT
    // =========================================

    override suspend fun createPrivateChat(
        currentUserId: String,
        otherUserId: String
    ): Resources<ChatEntity> {
        return remoteDataSource
            .createPrivateChat(currentUserId, otherUserId)
            .mapChat()
    }

    // =========================================
    // CREATE GROUP CHAT
    // =========================================

    override suspend fun createGroupChat(
        chat: ChatEntity
    ): Resources<ChatEntity> {
        return remoteDataSource
            .createGroupChat(
                ChatModel(
                    chatId = chat.chatId,
                    type = chat.type.name,
                    participants = chat.participants,
                    admins = chat.admins,
                    createdBy = chat.createdBy,
                    groupName = chat.groupName,
                    groupImageUrl = chat.groupImageUrl,
                    createdAt = chat.createdAt,
                    lastMessage = chat.lastMessage,
                    lastMessageSenderId = chat.lastMessageSenderId,
                    lastMessageAt = chat.lastMessageAt
                )
            )
            .mapChat()
    }

    // =========================================
    // OBSERVE CHATS
    // =========================================

    override fun observeChats(
        userId: String
    ): Flow<Resources<List<ChatEntity>>> {
        return remoteDataSource
            .observeChats(userId)
            .map { result ->
                when (result) {
                    is Resources.Success -> Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )

                    is Resources.Error -> result
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }
    }

    // =========================================
    // OBSERVE MESSAGES
    // =========================================

    override fun observeMessages(
        chatId: String
    ): Flow<Resources<List<MessageEntity>>> {
        return remoteDataSource
            .observeMessages(chatId)
            .map { result ->
                when (result) {
                    is Resources.Success -> Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )

                    is Resources.Error -> result
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }
    }

    // =========================================
    // SEND MESSAGE
    // =========================================

    override suspend fun sendMessage(
        message: MessageEntity
    ): Resources<MessageEntity> {
        return remoteDataSource
            .sendMessage(
                MessageModel(
                    messageId = message.messageId,
                    chatId = message.chatId,
                    senderId = message.senderId,
                    text = message.text,
                    sentAt = message.sentAt,
                    deliveredTo = message.deliveredTo,
                    readBy = message.readBy
                )
            )
            .mapMessage()
    }

    // =========================================
    // MARK AS DELIVERED
    // =========================================

    override suspend fun markMessagesAsDelivered(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return remoteDataSource.markMessagesAsDelivered(
            chatId = chatId,
            userId = userId
        )
    }

    // =========================================
    // MARK AS READ
    // =========================================

    override suspend fun markMessagesAsRead(
        chatId: String,
        userId: String
    ): Resources<Unit> {
        return remoteDataSource.markMessagesAsRead(
            chatId = chatId,
            userId = userId
        )
    }

    // =========================================
    // UPDATE TYPING STATUS
    // =========================================

    override suspend fun updateTypingStatus(
        chatId: String,
        userId: String,
        isTyping: Boolean
    ): Resources<Unit> {
        return remoteDataSource.updateTypingStatus(
            chatId = chatId,
            userId = userId,
            isTyping = isTyping
        )
    }

    // =========================================
    // OBSERVE TYPING USERS
    // =========================================

    override fun observeTypingUsers(
        chatId: String
    ): Flow<Resources<List<TypingEntity>>> {
        return remoteDataSource
            .observeTypingUsers(chatId)
            .map { result ->
                when (result) {
                    is Resources.Success -> Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )

                    is Resources.Error -> result
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }
    }

    // =========================================
    // OBSERVE USERS
    // =========================================

    override fun observeUsers():
            Flow<Resources<List<PublicProfileEntity>>> {
        return remoteDataSource
            .observeUsers()
            .map { result ->
                when (result) {
                    is Resources.Success -> Resources.Success(
                        result.data?.map { it.toEntity() } ?: emptyList()
                    )

                    is Resources.Error -> result
                    Resources.Loading -> Resources.Loading
                    Resources.Idle -> Resources.Idle
                }
            }
    }

    // =========================================
    // RESULT MAPPING
    // =========================================

    private fun Resources<ChatModel>.mapChat(): Resources<ChatEntity> {
        return when (this) {
            is Resources.Success -> Resources.Success(
                data?.toEntity()
            )

            is Resources.Error -> this
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }

    private fun Resources<MessageModel>.mapMessage():
            Resources<MessageEntity> {
        return when (this) {
            is Resources.Success -> Resources.Success(
                data?.toEntity()
            )

            is Resources.Error -> this
            Resources.Loading -> Resources.Loading
            Resources.Idle -> Resources.Idle
        }
    }
}