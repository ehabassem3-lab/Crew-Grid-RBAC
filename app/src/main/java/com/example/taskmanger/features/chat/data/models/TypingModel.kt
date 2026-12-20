package com.example.taskmanger.features.chat.data.models

import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.google.firebase.Timestamp

data class TypingModel(
    val userId: String = "",
    val isTyping: Boolean = false,
    val updatedAt: Long = 0L
) {
    fun toEntity(): TypingEntity {
        return TypingEntity(
            userId = userId,
            isTyping = isTyping,
            updatedAt = updatedAt
        )
    }

    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "isTyping" to isTyping,
            "updatedAt" to Timestamp(updatedAt / 1000, 0)
        )
    }

    companion object {
        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): TypingModel {
            val timestamp = map["updatedAt"]

            val updatedAt = when (timestamp) {
                is Timestamp -> timestamp.toDate().time
                is Number -> timestamp.toLong()
                else -> 0L
            }

            return TypingModel(
                userId = map["userId"] as? String ?: documentId,
                isTyping = map["isTyping"] as? Boolean ?: false,
                updatedAt = updatedAt
            )
        }
    }
}
