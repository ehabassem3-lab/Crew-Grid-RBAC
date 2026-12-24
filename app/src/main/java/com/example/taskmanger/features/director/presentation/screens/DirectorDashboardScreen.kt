package com.example.taskmanger.features.director.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.ui.theme.AppClickableCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.Tone
import java.util.Calendar

@Composable
fun DirectorDashboardScreen(
    name: String,
    onDepartmentsClick: () -> Unit,
    onManagersClick: () -> Unit,
    onTasksClick: () -> Unit
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.ScreenPadding)
            // Keeps the chat button off the last card.
            .padding(bottom = 72.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Section)
    ) {
        ScreenHeader(
            title = "Dashboard",
            subtitle = "$greeting, ${name.substringBefore(' ')}"
        )

        Reveal(index = 2) {
            DirectorHero(name = name)
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Gap)) {
            Reveal(index = 3) { SectionTitle("Organization management") }

            Reveal(index = 4) {
                DirectorActionCard(
                    title = "Departments",
                    description = "Create and manage organization departments.",
                    icon = Icons.Default.Business,
                    tone = Tone.Primary,
                    onClick = onDepartmentsClick
                )
            }
            Reveal(index = 5) {
                DirectorActionCard(
                    title = "Managers",
                    description = "Assign managers to departments.",
                    icon = Icons.Default.Groups,
                    tone = Tone.Secondary,
                    onClick = onManagersClick
                )
            }
            Reveal(index = 6) {
                DirectorActionCard(
                    title = "All Tasks",
                    description = "Monitor tasks across the organization.",
                    icon = Icons.Default.Task,
                    tone = Tone.Tertiary,
                    onClick = onTasksClick
                )
            }
        }
    }
}

/** Gradient card matching the chat button and the other dashboards. */
@Composable
private fun DirectorHero(name: String) {
    val scheme = MaterialTheme.colorScheme
    val soft = scheme.onPrimary.copy(alpha = 0.08f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.Large)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(soft, radius = size.height * 0.75f, center = Offset(size.width, 0f))
            drawCircle(
                soft,
                radius = size.height * 0.4f,
                center = Offset(size.width * 0.8f, size.height)
            )
        }

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.onPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Director",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onPrimary.copy(alpha = 0.85f)
                )
            }

            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Oversee departments, managers and tasks across the whole organization.",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onPrimary.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun DirectorActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    tone: Tone,
    onClick: () -> Unit
) {
    AppClickableCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tone = tone, size = 48.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimens.Gap)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}