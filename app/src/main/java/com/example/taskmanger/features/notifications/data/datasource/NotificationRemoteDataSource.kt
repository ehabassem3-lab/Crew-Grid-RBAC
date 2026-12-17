package com.example.taskmanger.features.notifications.data.datasource

import com.example.taskmanger.features.notifications.data.models.NotificationModel
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow

interface NotificationRemoteDataSource {

    fun observeNotifications(
        recipientId: String
    ): Flow<Resources<List<NotificationModel>>>

    suspend fun markAsRead(
        notificationId: String
    ): Resources<Unit>

    suspend fun markAllAsRead(
        recipientId: String
    ): Resources<Unit>
}