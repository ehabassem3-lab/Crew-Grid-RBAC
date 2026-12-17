package com.example.taskmanger.features.notifications.domain.usecase

import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.notifications.domain.repository.NotificationRepository
import com.example.taskmanger.features.utilities.Resources
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNotificationsUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    operator fun invoke(
        recipientId: String
    ): Flow<Resources<List<NotificationEntity>>> {
        return repository.observeNotifications(recipientId)
    }
}