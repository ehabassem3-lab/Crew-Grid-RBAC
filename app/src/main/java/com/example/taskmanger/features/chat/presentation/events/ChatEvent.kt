package com.example.taskmanger.features.chat.presentation.events

import com.example.taskmanger.features.chat.domain.entities.ChatEntity

sealed class ChatEvent {

    // Initialization
    data class Initialize(
        val userId: String,
        val role: String? = null
    ) : ChatEvent()

    // Users
    data object ObserveUsers : ChatEvent()

    // Conversations
    data object ObserveChats : ChatEvent()

    data class CreatePrivateChat(
        val otherUserId: String
    ) : ChatEvent()

    data class CreateGroupChat(
        val groupName: String,
        val participantIds: List<String>
    ) : ChatEvent()

    // Messages
    data class SelectChat(
        val chat: ChatEntity
    ) : ChatEvent()

    data class ObserveMessages(
        val chatId: String
    ) : ChatEvent()

    data class UpdateMessageText(
        val text: String
    ) : ChatEvent()

    data object SendMessage : ChatEvent()

    // Delivery and seen
    data class MarkMessagesAsDelivered(
        val chatId: String
    ) : ChatEvent()

    data class MarkMessagesAsRead(
        val chatId: String
    ) : ChatEvent()

    // Typing
    data class UpdateTypingStatus(
        val isTyping: Boolean
    ) : ChatEvent()

    data class ObserveTypingUsers(
        val chatId: String
    ) : ChatEvent()

    // Group form
    data class UpdateGroupName(
        val name: String
    ) : ChatEvent()

    data class ToggleGroupParticipant(
        val userId: String
    ) : ChatEvent()

    // Messages
    data object ClearMessages : ChatEvent()

    // Feedback
    data object ClearError : ChatEvent()
    data object ClearSuccess : ChatEvent()
}