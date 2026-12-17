package com.example.taskmanger.features.notifications.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.notifications.domain.entities.NotificationType
import com.example.taskmanger.features.notifications.presentation.events.NotificationEvent
import com.example.taskmanger.features.notifications.presentation.viewmodel.NotificationViewModel
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    onTaskClick: (String) -> Unit,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "${state.unreadCount} unread",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = {
                    viewModel.doAction(NotificationEvent.MarkAllAsRead)
                },
                enabled = state.unreadCount > 0
            ) {
                Text("Mark all as read")
            }
        }

        when (val result = state.notifications) {
            Resources.Idle,
            Resources.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is Resources.Error -> {
                NotificationEmptyState(
                    title = "Unable to load notifications",
                    message = result.message
                        ?: "Something went wrong. Please try again."
                )
            }

            is Resources.Success -> {
                val notifications = result.data.orEmpty()

                if (notifications.isEmpty()) {
                    NotificationEmptyState(
                        title = "You're all caught up!",
                        message = "New notifications will appear here."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = notifications,
                            key = { it.notificationId }
                        ) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = {
                                    if (!notification.isRead) {
                                        viewModel.doAction(
                                            NotificationEvent.MarkAsRead(notification.notificationId)
                                        )
                                    }

                                    notification.taskId?.let { taskId ->
                                        onTaskClick(taskId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationEmptyState(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "🔔",
            style = MaterialTheme.typography.displayMedium
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatNotificationDate(timestamp: Long): String {
    if (timestamp <= 0L) return ""

    val notificationDate = Date(timestamp)
    val now = System.currentTimeMillis()

    val difference = now - timestamp

    return when {
        difference < 60_000L -> "Just now"

        difference < 3_600_000L -> {
            val minutes = difference / 60_000L
            "$minutes minutes ago"
        }

        difference < 86_400_000L -> {
            val hours = difference / 3_600_000L
            "$hours hours ago"
        }

        difference < 172_800_000L -> "Yesterday"

        else -> {
            SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
            ).format(notificationDate)
        }
    }
}

@Composable
fun NotificationCard(
    notification: NotificationEntity,
    onClick: () -> Unit
) {
    val backgroundColor = if (notification.isRead) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = when (notification.type) {
                    NotificationType.TASK_ASSIGNED -> "📋"
                    NotificationType.COMPLETION_REQUESTED -> "⏳"
                    NotificationType.TASK_APPROVED -> "✅"
                    NotificationType.TASK_REJECTED -> "❌"
                },
                style = MaterialTheme.typography.headlineSmall
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formatNotificationDate(notification.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!notification.isRead) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(5.dp)
                )
            }
        }
    }
}