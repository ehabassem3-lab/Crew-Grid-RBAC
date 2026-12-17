package com.example.taskmanger.features.notifications.domain.repository

import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    fun observeNotifications(
        recipientId: String
    ): Flow<Resources<List<NotificationEntity>>>

    suspend fun markAsRead(
        notificationId: String
    ): Resources<Unit>

    suspend fun markAllAsRead(
        recipientId: String
    ): Resources<Unit>
}