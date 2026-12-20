package com.example.taskmanger.features.chat.data.models

import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.google.firebase.Timestamp

data class MessageModel(
    val messageId: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val sentAt: Long = 0L,
    val deliveredTo: List<String> = emptyList(),
    val readBy: List<String> = emptyList()
) {
    fun toEntity(): MessageEntity {
        return MessageEntity(
            messageId = messageId,
            chatId = chatId,
            senderId = senderId,
            text = text,
            sentAt = sentAt,
            deliveredTo = deliveredTo,
            readBy = readBy
        )
    }

    fun toMap(): Map<String, Any> {
        return mapOf(
            "chatId" to chatId,
            "senderId" to senderId,
            "text" to text,
            "sentAt" to Timestamp(sentAt / 1000, 0),
            "deliveredTo" to deliveredTo,
            "readBy" to readBy
        )
    }

    companion object {
        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): MessageModel {
            val sentAtValue = map["sentAt"]

            val sentAt = when (sentAtValue) {
                is Timestamp -> sentAtValue.toDate().time
                is Number -> sentAtValue.toLong()
                else -> 0L
            }

            return MessageModel(
                messageId = documentId,
                chatId = map["chatId"] as? String ?: "",
                senderId = map["senderId"] as? String ?: "",
                text = map["text"] as? String ?: "",
                sentAt = sentAt,
                deliveredTo = (map["deliveredTo"] as? List<*>)
                    ?.filterIsInstance<String>() ?: emptyList(),
                readBy = (map["readBy"] as? List<*>)
                    ?.filterIsInstance<String>() ?: emptyList()
            )
        }
    }
}
