package com.example.taskmanger.features.navigation.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.tasks.domain.entities.TaskEntity
import com.example.taskmanger.features.tasks.domain.entities.TaskStatus
import com.example.taskmanger.features.tasks.presentation.states.TaskState
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppClickableCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Motion
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.container
import com.example.taskmanger.features.ui.theme.onContainer
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EmployeeHomeScreen(
    name: String,
    taskState: TaskState,
    onMyTasksClick: () -> Unit
) {
    val tasks = (taskState.myTasks as? Resources.Success)?.data.orEmpty()

    val pending = tasks.count { it.status == TaskStatus.PENDING }
    val inProgress = tasks.count { it.status == TaskStatus.IN_PROGRESS }
    val completed = tasks.count { it.status == TaskStatus.COMPLETED }

    val today = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Hello"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            end = Dimens.ScreenPadding,
            top = Dimens.ScreenPadding,
            // Keeps the chat button off the last card.
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.Section)
    ) {
        item {
            Reveal(index = 0) {
                HeroCard(
                    greeting = greeting,
                    name = name,
                    date = today,
                    total = tasks.size,
                    active = pending + inProgress,
                    progress = if (tasks.isEmpty()) 0f else completed / tasks.size.toFloat()
                )
            }
        }

        item {
            Reveal(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        "Pending",
                        pending,
                        Icons.Default.Schedule,
                        Tone.Secondary,
                        Modifier.weight(1f)
                    )
                    StatTile(
                        "In progress",
                        inProgress,
                        Icons.Default.Sync,
                        Tone.Tertiary,
                        Modifier.weight(1f)
                    )
                    StatTile(
                        "Done",
                        completed,
                        Icons.Default.CheckCircle,
                        Tone.Primary,
                        Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Reveal(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle("Recent tasks")
                    AppButton(
                        text = "View all",
                        onClick = onMyTasksClick,
                        filled = false,
                        compact = true
                    )
                }
            }
        }

        when (val result = taskState.myTasks) {
            Resources.Loading -> item { LoadingTasks() }

            Resources.Idle -> item {
                EmptyState(
                    icon = Icons.Default.List,
                    title = "Getting your tasks ready",
                    message = "Your tasks will appear here shortly."
                )
            }

            is Resources.Error -> item {
                StatusBanner(
                    message = result.message ?: "Couldn't load tasks. Please try again later.",
                    tone = Tone.Error,
                    icon = Icons.Default.Warning
                )
            }

            is Resources.Success -> {
                if (tasks.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.List,
                            title = "No tasks yet",
                            message = "When a task is assigned to you, it will appear here."
                        )
                    }
                } else {
                    val recent = tasks.sortedByDescending { it.createdAt }.take(3)
                    items(recent, key = { it.taskId }) { task ->
                        Reveal(index = recent.indexOf(task) + 4) {
                            RecentTaskCard(task = task, onClick = onMyTasksClick)
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Hero                                                               */
/* ------------------------------------------------------------------ */

/** Gradient greeting card with a progress ring, in the same colors as the chat button. */
@Composable
private fun HeroCard(
    greeting: String,
    name: String,
    date: String,
    total: Int,
    active: Int,
    progress: Float
) {
    val scheme = MaterialTheme.colorScheme
    val onHero = scheme.onPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Large)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = onHero.copy(alpha = 0.85f)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = onHero,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = date,
                style = MaterialTheme.typography.labelMedium,
                color = onHero.copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = when {
                    total == 0 -> "No tasks assigned yet"
                    active == 0 -> "You're all caught up"
                    active == 1 -> "1 task needs your attention"
                    else -> "$active tasks need your attention"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = onHero
            )
        }
        Spacer(Modifier.width(16.dp))
        ProgressRing(progress = progress)
    }
}

@Composable
private fun ProgressRing(progress: Float) {
    val onHero = MaterialTheme.colorScheme.onPrimary
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = Motion.spec(900, 300),
        label = "progress_ring"
    )

    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = onHero.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke)
            )
            drawArc(
                color = onHero,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "${(progress * 100).roundToInt()}%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = onHero
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Stats                                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun StatTile(
    title: String,
    count: Int,
    icon: ImageVector,
    tone: Tone,
    modifier: Modifier = Modifier
) {
    // Counts up from zero the first time the screen appears.
    var target by remember { mutableStateOf(0) }
    LaunchedEffect(count) { target = count }
    val shown by animateIntAsState(
        targetValue = target,
        animationSpec = tween(700, easing = Motion.Emphasized),
        label = "stat_count"
    )

    Column(
        modifier = modifier
            .clip(AppShapes.Medium)
            .background(tone.container())
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tone.onContainer(),
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = shown.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = tone.onContainer()
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = tone.onContainer(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Tasks                                                              */
/* ------------------------------------------------------------------ */

private fun TaskStatus.tone(): Tone = when (this) {
    TaskStatus.PENDING -> Tone.Secondary
    TaskStatus.IN_PROGRESS -> Tone.Tertiary
    TaskStatus.COMPLETED -> Tone.Primary
}

private fun TaskStatus.label(): String = when (this) {
    TaskStatus.PENDING -> "Pending"
    TaskStatus.IN_PROGRESS -> "In progress"
    TaskStatus.COMPLETED -> "Completed"
}

private fun TaskStatus.icon(): ImageVector = when (this) {
    TaskStatus.PENDING -> Icons.Default.Schedule
    TaskStatus.IN_PROGRESS -> Icons.Default.Sync
    TaskStatus.COMPLETED -> Icons.Default.CheckCircle
}

@Composable
private fun RecentTaskCard(task: TaskEntity, onClick: () -> Unit) {
    val dueFormat = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }
    val due = task.dueDate
    val overdue = due != null && due < System.currentTimeMillis() &&
            task.status != TaskStatus.COMPLETED

    AppClickableCard(onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
            IconBadge(task.status.icon(), task.status.tone())
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(text = task.status.label(), tone = task.status.tone())
                    if (due != null) {
                        if (overdue) {
                            StatusChip(
                                text = "Overdue · ${dueFormat.format(Date(due))}",
                                tone = Tone.Error
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = dueFormat.format(Date(due)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingTasks() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) {
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = AppShapes.Large
            )
        }
    }
}