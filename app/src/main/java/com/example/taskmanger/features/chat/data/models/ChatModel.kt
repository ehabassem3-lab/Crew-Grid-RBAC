package com.example.taskmanger.features.chat.data.models

import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.ChatType
import com.google.firebase.Timestamp

data class ChatModel(
    val chatId: String = "",
    val type: String = "PRIVATE",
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
    fun toEntity(): ChatEntity {
        return ChatEntity(
            chatId = chatId,
            type = runCatching { ChatType.valueOf(type) }
                .getOrDefault(ChatType.PRIVATE),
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

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "type" to type,
            "participants" to participants,
            "admins" to admins,
            "createdBy" to createdBy,
            "groupName" to groupName,
            "groupImageUrl" to groupImageUrl,
            "createdAt" to Timestamp(createdAt / 1000, 0),
            "lastMessage" to lastMessage,
            "lastMessageSenderId" to lastMessageSenderId,
            "lastMessageAt" to lastMessageAt?.let {
                Timestamp(it / 1000, 0)
            }
        )
    }

    companion object {
        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): ChatModel {
            return ChatModel(
                chatId = documentId,
                type = map["type"] as? String ?: "PRIVATE",
                participants = (map["participants"] as? List<*>)
                    ?.filterIsInstance<String>() ?: emptyList(),
                admins = (map["admins"] as? List<*>)
                    ?.filterIsInstance<String>() ?: emptyList(),
                createdBy = map["createdBy"] as? String ?: "",
                groupName = map["groupName"] as? String,
                groupImageUrl = map["groupImageUrl"] as? String,
                createdAt = map["createdAt"].toMillisOrZero(),
                lastMessage = map["lastMessage"] as? String,
                lastMessageSenderId = map["lastMessageSenderId"] as? String,
                lastMessageAt = map["lastMessageAt"].toMillisOrNull()
            )
        }
    }
}

private fun Any?.toMillisOrZero(): Long {
    return toMillisOrNull() ?: 0L
}

private fun Any?.toMillisOrNull(): Long? {
    return when (this) {
        is Timestamp -> toDate().time
        is Long -> this
        is Number -> toLong()
        else -> null
    }
}
