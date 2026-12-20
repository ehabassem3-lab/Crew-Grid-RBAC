package com.example.taskmanger.features.chat.domain.entities

data class ChatEntity(
    val chatId: String = "",
    val type: ChatType = ChatType.PRIVATE,
    val participants: List<String> = emptyList(),
    val admins: List<String> = emptyList(),
    val createdBy: String = "",
    val groupName: String? = null,
    val groupImageUrl: String? = null,
    val createdAt: Long = 0L,
    val lastMessage: String? = null,
    val lastMessageSenderId: String? = null,
    val lastMessageAt: Long? = null
) {
    fun copyWith(
        chatId: String = this.chatId,
        type: ChatType = this.type,
        participants: List<String> = this.participants,
        admins: List<String> = this.admins,
        createdBy: String = this.createdBy,
        groupName: String? = this.groupName,
        groupImageUrl: String? = this.groupImageUrl,
        createdAt: Long = this.createdAt,
        lastMessage: String? = this.lastMessage,
        lastMessageSenderId: String? = this.lastMessageSenderId,
        lastMessageAt: Long? = this.lastMessageAt
    ) = ChatEntity(
        chatId = chatId,
        type = type,
        participants = participants,
        admins = admins,
        createdBy = createdBy,
        groupName = groupName,
        groupImageUrl = groupImageUrl,
        createdAt = createdAt,
        lastMessage = lastMessage,
        lastMessageSenderId = lastMessageSenderId,
        lastMessageAt = lastMessageAt
    )
}
