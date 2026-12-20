package com.example.taskmanger.features.chat.domain.entities

data class MessageEntity(
    val messageId: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val sentAt: Long = 0L,
    val deliveredTo: List<String> = emptyList(),
    val readBy: List<String> = emptyList()
) {

    fun copyWith(
        messageId: String = this.messageId,
        chatId: String = this.chatId,
        senderId: String = this.senderId,
        text: String = this.text,
        sentAt: Long = this.sentAt,
        deliveredTo: List<String> = this.deliveredTo,
        readBy: List<String> = this.readBy
    ) = MessageEntity(
        messageId = messageId,
        chatId = chatId,
        senderId = senderId,
        text = text,
        sentAt = sentAt,
        deliveredTo = deliveredTo,
        readBy = readBy
    )
}
