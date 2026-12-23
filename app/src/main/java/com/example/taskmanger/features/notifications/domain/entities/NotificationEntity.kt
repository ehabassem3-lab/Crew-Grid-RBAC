package com.example.taskmanger.features.notifications.domain.entities

data class NotificationEntity(
    val notificationId: String = "",
    val recipientId: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.TASK_ASSIGNED,
    val taskId: String? = null,
    val chatId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)

enum class NotificationType {
    TASK_ASSIGNED,
    COMPLETION_REQUESTED,
    TASK_APPROVED,
    TASK_REJECTED,
    CHAT_MESSAGE
}
