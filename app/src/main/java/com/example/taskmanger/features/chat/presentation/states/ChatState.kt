package com.example.taskmanger.features.chat.presentation.states

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.example.taskmanger.features.utilities.Resources

data class ChatState(
    val currentUserRole: String = "",

    // Current user
    val currentUserId: String = "",

    // Users directory
    val users: Resources<List<PublicProfileEntity>> = Resources.Idle,

    // Conversations
    val chats: Resources<List<ChatEntity>> = Resources.Idle,

    // Selected conversation
    val selectedChat: ChatEntity? = null,

    // Messages
    val messages: Resources<List<MessageEntity>> = Resources.Idle,

    // Typing indicators
    val typingUsers: Resources<List<TypingEntity>> = Resources.Idle,

    // Message input
    val messageText: String = "",

    // Group creation
    val groupName: String = "",
    val selectedUserIds: List<String> = emptyList(),

    // Loading states
    val isCreatingChat: Boolean = false,
    val isCreatingGroup: Boolean = false,
    val isSendingMessage: Boolean = false,

    // Error and success messages
    val errorMessage: String? = null,
    val successMessage: String? = null
)