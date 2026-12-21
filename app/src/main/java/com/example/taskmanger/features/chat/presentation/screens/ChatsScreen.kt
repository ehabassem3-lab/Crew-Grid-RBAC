package com.example.taskmanger.features.chat.presentation.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.ChatType
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.ui.theme.AppClickableCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.HeaderIconButton
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatsScreen(
    currentUserId: String,
    onChatClick: (ChatEntity) -> Unit,
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(currentUserId) {
        viewModel.doAction(ChatEvent.Initialize(currentUserId))
    }

    val names = (state.users as? Resources.Success)?.data.orEmpty()
        .associate { it.uid to it.name }

    fun titleOf(chat: ChatEntity): String =
        if (chat.type == ChatType.GROUP) {
            chat.groupName ?: "Group"
        } else {
            val otherId = chat.participants.firstOrNull { it != currentUserId }
            names[otherId]?.ifBlank { null } ?: "Private Chat"
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(top = Dimens.ScreenPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeaderIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack
            )
            Spacer(Modifier.width(Dimens.Gap))
            ScreenHeader(title = "Messages", subtitle = "Your conversations")
        }
        Spacer(Modifier.height(Dimens.Gap))

        when (val result = state.chats) {
            is Resources.Error -> StatusBanner(
                message = result.message ?: "Unable to load conversations.",
                tone = Tone.Error,
                icon = Icons.Default.Warning
            )

            is Resources.Success -> {
                val chats = result.data.orEmpty()
                    .sortedByDescending { it.lastMessageAt ?: it.createdAt }

                if (chats.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Chat,
                        title = "No conversations yet",
                        message = "Tap the chat button to start one."
                    )
                } else {
                    SearchField(query = query, onQueryChange = { query = it })
                    Spacer(Modifier.height(Dimens.Gap))

                    val shown = chats.filter {
                        titleOf(it).contains(query.trim(), ignoreCase = true) ||
                                it.lastMessage.orEmpty().contains(query.trim(), ignoreCase = true)
                    }

                    if (shown.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.Search,
                            title = "No matches",
                            message = "Try another name or word."
                        )
                    } else {
                        Reveal(modifier = Modifier.weight(1f)) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                // Bottom space keeps the chat button off the last card.
                                contentPadding = PaddingValues(top = 2.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(shown, key = { it.chatId }) { chat ->
                                    ChatListItem(
                                        chat = chat,
                                        title = titleOf(chat),
                                        currentUserId = currentUserId,
                                        onClick = { onChatClick(chat) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(5) {
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp),
                        shape = AppShapes.Large
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = AppShapes.Large,
        placeholder = { Text("Search conversations") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
            }
        } else null,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun ChatListItem(
    chat: ChatEntity,
    title: String,
    currentUserId: String,
    onClick: () -> Unit
) {
    val preview = when {
        chat.lastMessage == null -> "No messages yet"
        chat.lastMessageSenderId == currentUserId -> "You: ${chat.lastMessage}"
        else -> chat.lastMessage
    }

    AppClickableCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(
                name = title,
                tone = if (chat.type == ChatType.GROUP) Tone.Tertiary else Tone.Primary,
                size = 50.dp
            )
            Spacer(Modifier.width(Dimens.Gap))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    chat.lastMessageAt?.let {
                        Text(
                            text = shortTime(it),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun shortTime(timestamp: Long): String {
    if (DateUtils.isToday(timestamp + DateUtils.DAY_IN_MILLIS)) return "Yesterday"
    val pattern = if (DateUtils.isToday(timestamp)) "hh:mm a" else "d MMM"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
}