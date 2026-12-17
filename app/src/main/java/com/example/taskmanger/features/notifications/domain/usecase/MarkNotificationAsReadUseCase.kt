package com.example.taskmanger.features.notifications.domain.usecase

import com.example.taskmanger.features.notifications.domain.repository.NotificationRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class MarkNotificationAsReadUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(
        notificationId: String
    ): Resources<Unit> {
        return repository.markAsRead(notificationId)
    }
}