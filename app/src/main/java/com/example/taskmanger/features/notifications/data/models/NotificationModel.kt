package com.example.taskmanger.features.notifications.data.models

import com.example.taskmanger.features.notifications.domain.entities.*
import com.google.firebase.Timestamp
import java.util.Date

data class NotificationModel(
    val notificationId: String = "",
    val recipientId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.TASK_ASSIGNED.name,
    val taskId: String? = null,
    val chatId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
) {

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "notificationId" to notificationId,
            "recipientId" to recipientId,
            "title" to title,
            "message" to message,
            "type" to type,
            "taskId" to taskId,
            "chatId" to chatId,
            "isRead" to isRead,
            "createdAt" to Timestamp(Date(createdAt))
        )
    }

    fun toEntity(): NotificationEntity {
        return NotificationEntity(
            notificationId = notificationId,
            recipientId = recipientId,
            title = title,
            message = message,
            type = runCatching {
                NotificationType.valueOf(type)
            }.getOrDefault(NotificationType.TASK_ASSIGNED),
            taskId = taskId,
            chatId = chatId,
            isRead = isRead,
            createdAt = createdAt
        )
    }

    companion object {

        fun fromMap(
            map: Map<String, Any?>,
            documentId: String
        ): NotificationModel {

            val timestamp = map["createdAt"] as? Timestamp

            return NotificationModel(
                notificationId = map["notificationId"] as? String
                    ?: documentId,
                recipientId = map["recipientId"] as? String ?: "",
                title = map["title"] as? String ?: "",
                message = map["message"] as? String ?: "",
                type = map["type"] as? String
                    ?: NotificationType.TASK_ASSIGNED.name,
                taskId = map["taskId"] as? String,
                chatId = map["chatId"] as? String,
                isRead = map["isRead"] as? Boolean ?: false,
                createdAt = timestamp?.toDate()?.time ?: 0L
            )
        }
    }
}
