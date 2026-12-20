package com.example.taskmanger.features.chat.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.ChatType
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.entities.TypingEntity
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRoomScreen(
    chat: ChatEntity,
    currentUserId: String,
    currentUserRole: String,
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val isGroup = chat.type == ChatType.GROUP

    val conversationTitle = if (isGroup) {
        chat.groupName ?: "Group"
    } else {
        val otherUserId = chat.participants.firstOrNull {
            it != currentUserId
        }

        (state.users as? Resources.Success)
            ?.data
            ?.firstOrNull { it.uid == otherUserId }
            ?.name
            ?.ifBlank { "Private Chat" }
            ?: "Private Chat"
    }

    LaunchedEffect(chat.chatId, currentUserId, currentUserRole) {
        viewModel.doAction(
            ChatEvent.Initialize(
                userId = currentUserId,
                role = currentUserRole
            )
        )

        if (state.selectedChat?.chatId != chat.chatId) {
            viewModel.doAction(ChatEvent.SelectChat(chat))
        }
    }

    DisposableEffect(chat.chatId) {
        onDispose {
            viewModel.doAction(ChatEvent.UpdateTypingStatus(false))
        }
    }

    BackHandler {
        viewModel.doAction(ChatEvent.UpdateTypingStatus(false))
        viewModel.doAction(ChatEvent.ClearMessages)
        onBack()
    }

    val messages = (state.messages as? Resources.Success)
        ?.data
        .orEmpty()

    val typingUsers = (state.typingUsers as? Resources.Success)
        ?.data
        .orEmpty()
        .filter { it.userId != currentUserId }

    val users = (state.users as? Resources.Success)
        ?.data
        .orEmpty()

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = conversationTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (isGroup) {
                            Text(
                                text = "${chat.participants.size} participants",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Conversation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.doAction(ChatEvent.UpdateTypingStatus(false))
                            viewModel.doAction(ChatEvent.ClearMessages)
                            onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            MessageInput(
                text = state.messageText,
                isSending = state.isSendingMessage,
                onTextChange = { text ->
                    viewModel.doAction(ChatEvent.UpdateMessageText(text))
                    viewModel.doAction(
                        ChatEvent.UpdateTypingStatus(text.isNotBlank())
                    )
                },
                onSend = {
                    viewModel.doAction(ChatEvent.SendMessage)
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val result = state.messages) {

                    is Resources.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is Resources.Error -> {
                        Text(
                            text = result.message ?: "Unable to load messages.",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(20.dp)
                        )
                    }

                    is Resources.Success -> {
                        if (messages.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Start the conversation",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Send your first message!",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                state = listState,
                                reverseLayout = true,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = messages.reversed(),
                                    key = { it.messageId }
                                ) { message ->
                                    MessageBubble(
                                        message = message,
                                        currentUserId = currentUserId,
                                        chat = chat
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            if (typingUsers.isNotEmpty()) {
                val typingNames = typingUsers.mapNotNull { typing ->
                    users.firstOrNull { it.uid == typing.userId }?.name
                }

                Text(
                    text = when {
                        typingNames.isEmpty() -> "Someone is typing..."
                        typingNames.size == 1 ->
                            "${typingNames.first()} is typing..."

                        else ->
                            "${typingNames.joinToString(", ")} are typing..."
                    },
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MessageInput(
    text: String,
    isSending: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Write a message...")
                },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (text.isNotBlank() && !isSending) {
                            onSend()
                        }
                    }
                )
            )

            IconButton(
                onClick = onSend,
                enabled = text.isNotBlank() && !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (text.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: MessageEntity,
    currentUserId: String,
    chat: ChatEntity
) {
    val isMine = message.senderId == currentUserId

    val recipients = chat.participants.filter {
        it != message.senderId
    }

    val isSeen = recipients.isNotEmpty() &&
            recipients.all { it in message.readBy }

    val isDelivered = recipients.isNotEmpty() &&
            recipients.all { it in message.deliveredTo }

    val bubbleColor = if (isMine) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (isMine) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .background(
                    color = bubbleColor,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.size(5.dp))

            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatMessageTime(message.sentAt),
                    color = textColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall
                )

                if (isMine) {
                    val statusIcon = when {
                        isSeen -> Icons.Default.DoneAll
                        isDelivered -> Icons.Default.DoneAll
                        else -> Icons.Default.Check
                    }

                    Icon(
                        imageVector = statusIcon,
                        contentDescription = when {
                            isSeen -> "Seen"
                            isDelivered -> "Delivered"
                            else -> "Sent"
                        },
                        tint = if (isSeen) {
                            Color(0xFF2196F3)
                        } else {
                            textColor.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (isMine && chat.type == ChatType.GROUP) {
                val readCount = message.readBy.size
                val deliveredCount = message.deliveredTo.size

                Text(
                    text = when {
                        readCount > 0 -> "Seen by $readCount"
                        deliveredCount > 0 -> "Delivered to $deliveredCount"
                        else -> "Sent"
                    },
                    modifier = Modifier.align(Alignment.End),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

private fun formatMessageTime(timestamp: Long): String {
    return try {
        SimpleDateFormat("hh:mm a", Locale.getDefault())
            .format(Date(timestamp))
    } catch (_: Exception) {
        ""
    }
}
