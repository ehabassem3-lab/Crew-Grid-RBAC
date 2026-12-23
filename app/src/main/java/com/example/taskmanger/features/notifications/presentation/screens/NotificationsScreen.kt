package com.example.taskmanger.features.notifications.presentation.screens

import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanger.features.notifications.domain.entities.NotificationEntity
import com.example.taskmanger.features.notifications.domain.entities.NotificationType
import com.example.taskmanger.features.notifications.presentation.events.NotificationEvent
import com.example.taskmanger.features.notifications.presentation.viewmodel.NotificationViewModel
import com.example.taskmanger.features.ui.theme.AppCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.HeaderIconButton
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private enum class NotificationFilter {
    ALL,
    UNREAD,
    READ
}


@Composable
fun NotificationsScreen(
    onTaskClick: (String) -> Unit,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var selectedFilter by remember {
        mutableStateOf(NotificationFilter.ALL)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(top = Dimens.ScreenPadding)
    ) {
        ScreenHeader(
            title = "Notifications",
            subtitle = if (state.unreadCount > 0) {
                "${state.unreadCount} unread"
            } else {
                "All caught up"
            },
            action = {
                AnimatedVisibility(
                    visible = state.unreadCount > 0,
                    enter = scaleIn(Motion.spec(Motion.Medium)) +
                            fadeIn(Motion.spec(Motion.Medium)),
                    exit = scaleOut(Motion.spec(Motion.Fast)) +
                            fadeOut(Motion.spec(Motion.Fast))
                ) {
                    HeaderIconButton(
                        icon = Icons.Default.DoneAll,
                        contentDescription = "Mark all as read",
                        onClick = {
                            viewModel.doAction(NotificationEvent.MarkAllAsRead)
                        }
                    )
                }
            }
        )

        Spacer(Modifier.height(Dimens.Section))

        when (val result = state.notifications) {

            Resources.Idle,
            Resources.Loading -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.Gap)
                ) {
                    repeat(4) {
                        NotificationSkeletonCard()
                    }
                }
            }

            is Resources.Error -> {
                NotificationEmptyState(
                    title = "Unable to load notifications",
                    message = result.message
                        ?: "Something went wrong. Please try again.",
                    icon = Icons.Default.Error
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

                    // Filter controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == NotificationFilter.ALL,
                            onClick = {
                                selectedFilter = NotificationFilter.ALL
                            },
                            label = {
                                Text("All (${notifications.size})")
                            }
                        )

                        FilterChip(
                            selected = selectedFilter == NotificationFilter.UNREAD,
                            onClick = {
                                selectedFilter = NotificationFilter.UNREAD
                            },
                            label = {
                                Text("Unread (${state.unreadCount})")
                            }
                        )

                        FilterChip(
                            selected = selectedFilter == NotificationFilter.READ,
                            onClick = {
                                selectedFilter = NotificationFilter.READ
                            },
                            label = {
                                Text(
                                    "Read (${notifications.count { it.isRead }})"
                                )
                            }
                        )
                    }

                    Spacer(Modifier.height(Dimens.Gap))

                    val filteredNotifications = when (selectedFilter) {
                        NotificationFilter.ALL -> notifications

                        NotificationFilter.UNREAD ->
                            notifications.filter { !it.isRead }

                        NotificationFilter.READ ->
                            notifications.filter { it.isRead }
                    }

                    if (filteredNotifications.isEmpty()) {
                        NotificationEmptyState(
                            title = when (selectedFilter) {
                                NotificationFilter.UNREAD ->
                                    "No unread notifications"

                                NotificationFilter.READ ->
                                    "No read notifications"

                                NotificationFilter.ALL ->
                                    "No notifications"
                            },
                            message = when (selectedFilter) {
                                NotificationFilter.UNREAD ->
                                    "You're up to date. There are no unread notifications."

                                NotificationFilter.READ ->
                                    "Notifications you read will appear here."

                                NotificationFilter.ALL ->
                                    "New notifications will appear here."
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentPadding = PaddingValues(
                                bottom = Dimens.ScreenPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(
                                items = filteredNotifications,
                                key = { _, notification ->
                                    notification.notificationId
                                }
                            ) { index, notification ->

                                Reveal(
                                    index = if (index < 6) index + 1 else 0
                                ) {
                                    NotificationCard(
                                        notification = notification,
                                        onClick = {
                                            if (!notification.isRead) {
                                                viewModel.doAction(
                                                    NotificationEvent.MarkAsRead(
                                                        notification.notificationId
                                                    )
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
    }
}


@Composable
fun NotificationEmptyState(
    title: String,
    message: String,
    icon: ImageVector = Icons.Default.NotificationsNone
) {
    EmptyState(
        icon = icon,
        title = title,
        message = message,
        modifier = Modifier.padding(vertical = 32.dp)
    )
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
            if (minutes == 1L) "1 minute ago" else "$minutes minutes ago"
        }

        difference < 86_400_000L -> {
            val hours = difference / 3_600_000L
            if (hours == 1L) "1 hour ago" else "$hours hours ago"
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
    val scheme = MaterialTheme.colorScheme

    // Unread cards are tinted; the tint fades and the dot shrinks away once they're read.
    val containerColor by animateColorAsState(
        targetValue = if (notification.isRead) scheme.surface
        else scheme.primaryContainer.copy(alpha = 0.45f),
        animationSpec = Motion.spec(Motion.Medium),
        label = "notification_bg"
    )

    val (icon, tone) = when (notification.type) {
        NotificationType.TASK_ASSIGNED ->
            Icons.Default.Task to Tone.Secondary

        NotificationType.COMPLETION_REQUESTED ->
            Icons.Default.Schedule to Tone.Tertiary

        NotificationType.TASK_APPROVED ->
            Icons.Default.CheckCircle to Tone.Primary

        NotificationType.TASK_REJECTED ->
            Icons.Default.Cancel to Tone.Error

        NotificationType.CHAT_MESSAGE ->
            Icons.Default.ChatBubble to Tone.Primary
    }

    // Press feedback, same springy shrink as the rest of the app.
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "notification_press"
    )

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = AppShapes.Large,
        interactionSource = source,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconBadge(icon = icon, tone = tone)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold
                )

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )

                Text(
                    text = formatNotificationDate(notification.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = !notification.isRead,
                enter = scaleIn(Motion.spec(Motion.Medium)),
                exit = scaleOut(Motion.spec(Motion.Fast)) + fadeOut(Motion.spec(Motion.Fast))
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(10.dp)
                        .background(scheme.primary, CircleShape)
                )
            }
        }
    }
}

/** Shimmering stand-in for a notification while the list loads. */
@Composable
private fun NotificationSkeletonCard() {
    AppCard {
        Row(verticalAlignment = Alignment.Top) {
            SkeletonBlock(Modifier.size(44.dp), shape = AppShapes.Small)

            Spacer(Modifier.width(12.dp))

            Column {
                SkeletonBlock(
                    Modifier
                        .width(170.dp)
                        .height(16.dp)
                )
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                )
                Spacer(Modifier.height(6.dp))
                SkeletonBlock(
                    Modifier
                        .width(90.dp)
                        .height(10.dp)
                )
            }
        }
    }
}