package com.example.taskmanger.features.notifications.domain.usecase

import com.example.taskmanger.features.notifications.domain.repository.NotificationRepository
import com.example.taskmanger.features.utilities.Resources
import javax.inject.Inject

class MarkAllNotificationsAsReadUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(
        recipientId: String
    ): Resources<Unit> {
        return repository.markAllAsRead(recipientId)
    }
}