package com.example.taskmanger.features.chat.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.IconBadge
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.container
import com.example.taskmanger.features.ui.theme.pressable
import kotlinx.coroutines.launch

/** Quick actions opened by the chat button. [onSelect] receives the route to open. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSheet(
    onDismiss: () -> Unit,
    onSelect: (route: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    // Let the sheet slide away before moving to the next screen.
    fun choose(route: String) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) onSelect(route)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenPadding)
                .padding(bottom = Dimens.Section),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // The most common action gets the tinted background.
            ChatAction(
                index = 0,
                icon = Icons.Default.Chat,
                tone = Tone.Primary,
                title = "My conversations",
                description = "Pick up where you left off",
                highlighted = true,
                onClick = { choose("chats") }
            )
            ChatAction(
                index = 1,
                icon = Icons.Default.PersonSearch,
                tone = Tone.Secondary,
                title = "New private chat",
                description = "Find someone and send a message",
                onClick = { choose("chat_users") }
            )
            ChatAction(
                index = 2,
                icon = Icons.Default.GroupAdd,
                tone = Tone.Tertiary,
                title = "Create group",
                description = "Talk with several people at once",
                onClick = { choose("create_group") }
            )
        }
    }
}

@Composable
private fun ChatAction(
    index: Int,
    icon: ImageVector,
    tone: Tone,
    title: String,
    description: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    val background = if (highlighted) Tone.Primary.container().copy(alpha = 0.45f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val titleColor = MaterialTheme.colorScheme.onSurface
    val detailColor = MaterialTheme.colorScheme.onSurfaceVariant

    Reveal(index = index, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.Medium)
                .pressable(onClick = onClick)
                .background(background)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Gap)
        ) {
            IconBadge(icon, tone)
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = detailColor
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = detailColor
            )
        }
    }
}