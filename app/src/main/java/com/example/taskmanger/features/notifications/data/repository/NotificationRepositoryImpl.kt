package com.example.taskmanger.features.notifications.data.repository

import com.example.taskmanger.features.notifications.data.datasource.NotificationRemoteDataSource
import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.notifications.domain.repository.NotificationRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val remoteDataSource: NotificationRemoteDataSource
) : NotificationRepository {

    override fun observeNotifications(
        recipientId: String
    ): Flow<Resources<List<NotificationEntity>>> {

        return remoteDataSource.observeNotifications(recipientId).map { result ->
            when (result) {
                is Resources.Success -> {
                    Resources.Success(
                        data = result.data?.map { it.toEntity() } ?: emptyList()
                    )
                }

                is Resources.Error -> result

                Resources.Loading -> Resources.Loading

                Resources.Idle -> Resources.Idle
            }
        }
    }

    override suspend fun markAsRead(
        notificationId: String
    ): Resources<Unit> {
        return remoteDataSource.markAsRead(notificationId)
    }

    override suspend fun markAllAsRead(
        recipientId: String
    ): Resources<Unit> {
        return remoteDataSource.markAllAsRead(recipientId)
    }
}