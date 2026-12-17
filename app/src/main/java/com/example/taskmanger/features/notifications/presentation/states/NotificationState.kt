package com.example.taskmanger.features.notifications.presentation.states

import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.utilities.Resources

data class NotificationState(
    val notifications: Resources<List<NotificationEntity>> = Resources.Idle,
    val actionState: Resources<Unit> = Resources.Idle
) {
    val unreadCount: Int
        get() = (notifications as? Resources.Success)
            ?.data
            ?.count { !it.isRead }
            ?: 0
}