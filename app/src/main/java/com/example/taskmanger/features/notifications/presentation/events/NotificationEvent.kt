package com.example.taskmanger.features.notifications.presentation.events

sealed interface NotificationEvent {

    data object MarkAllAsRead : NotificationEvent

    data class MarkAsRead(
        val notificationId: String
    ) : NotificationEvent
}