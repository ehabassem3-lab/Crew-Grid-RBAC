package com.example.taskmanger.features.chat.presentation.screens

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.ChatType
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.ui.theme.*
import com.example.taskmanger.features.utilities.Resources
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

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

    val names = (state.users as? Resources.Success)?.data.orEmpty()
        .associate { it.uid to it.name }

    val title = if (isGroup) {
        chat.groupName ?: "Group"
    } else {
        val otherId = chat.participants.firstOrNull { it != currentUserId }
        names[otherId]?.ifBlank { null } ?: "Private Chat"
    }

    LaunchedEffect(chat.chatId, currentUserId, currentUserRole) {
        viewModel.doAction(ChatEvent.Initialize(userId = currentUserId, role = currentUserRole))
        if (state.selectedChat?.chatId != chat.chatId) {
            viewModel.doAction(ChatEvent.SelectChat(chat))
        }
    }

    DisposableEffect(chat.chatId) {
        onDispose { viewModel.doAction(ChatEvent.UpdateTypingStatus(false)) }
    }

    fun leave() {
        viewModel.doAction(ChatEvent.UpdateTypingStatus(false))
        viewModel.doAction(ChatEvent.ClearMessages)
        onBack()
    }

    BackHandler { leave() }

    val messages = (state.messages as? Resources.Success)?.data.orEmpty()
    val typingNames = (state.typingUsers as? Resources.Success)?.data.orEmpty()
        .filter { it.userId != currentUserId }
        .map { names[it.userId] ?: "Someone" }

    val listState = rememberLazyListState()
    val newest = messages.lastOrNull()

    // Follow new messages, but don't pull someone away from older ones they're reading.
    LaunchedEffect(newest?.messageId) {
        if (newest != null &&
            (newest.senderId == currentUserId || listState.firstVisibleItemIndex <= 2)
        ) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(
                            name = title,
                            tone = if (isGroup) Tone.Tertiary else Tone.Primary,
                            size = 40.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            if (isGroup) {
                                Text(
                                    text = "${chat.participants.size} participants",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { leave() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    viewModel.doAction(ChatEvent.UpdateTypingStatus(text.isNotBlank()))
                },
                onSend = { viewModel.doAction(ChatEvent.SendMessage) }
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val result = state.messages) {
                    is Resources.Error -> StatusBanner(
                        message = result.message ?: "Unable to load messages.",
                        tone = Tone.Error,
                        icon = Icons.Default.Warning,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(20.dp)
                    )

                    is Resources.Success -> if (messages.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.Chat,
                            title = "Start the conversation",
                            message = "Send your first message.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        MessageList(messages, names, currentUserId, chat, listState)
                    }

                    else -> LoadingBubbles()
                }
            }

            AnimatedVisibility(
                visible = typingNames.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                TypingIndicator(typingNames)
            }
        }
    }
}

@Composable
private fun MessageList(
    messages: List<MessageEntity>,
    names: Map<String, String>,
    currentUserId: String,
    chat: ChatEntity,
    listState: LazyListState
) {
    val newestFirst = messages.asReversed()
    val lastMineId = messages.lastOrNull { it.senderId == currentUserId }?.messageId
    val scope = rememberCoroutineScope()
    val showJump by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            reverseLayout = true,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            itemsIndexed(newestFirst, key = { _, m -> m.messageId }) { index, message ->
                val older = newestFirst.getOrNull(index + 1)
                val newDay = older == null || dayKey(older.sentAt) != dayKey(message.sentAt)
                val startsGroup = newDay || older?.senderId != message.senderId

                Column(Modifier.fillMaxWidth()) {
                    if (newDay) DateChip(message.sentAt)
                    Spacer(Modifier.height(if (startsGroup) 10.dp else 3.dp))
                    MessageBubble(
                        message = message,
                        isMine = message.senderId == currentUserId,
                        chat = chat,
                        senderName = if (chat.type == ChatType.GROUP && startsGroup) {
                            names[message.senderId]
                        } else null,
                        showReadCount = message.messageId == lastMineId
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showJump,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            SmallFloatingActionButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Jump to latest")
            }
        }
    }
}

@Composable
private fun DateChip(timestamp: Long) {
    val label = when {
        DateUtils.isToday(timestamp) -> "Today"
        DateUtils.isToday(timestamp + DateUtils.DAY_IN_MILLIS) -> "Yesterday"
        else -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun MessageBubble(
    message: MessageEntity,
    isMine: Boolean,
    chat: ChatEntity,
    senderName: String?,
    showReadCount: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val recipients = chat.participants.filter { it != message.senderId }
    val isSeen = recipients.isNotEmpty() && recipients.all { it in message.readBy }
    val isDelivered = recipients.isNotEmpty() && recipients.all { it in message.deliveredTo }
    val textColor = if (isMine) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    val faded = textColor.copy(alpha = 0.7f)
    val side = if (isMine) Alignment.End else Alignment.Start

    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        // Caps the width while letting short messages stay small.
        Column(Modifier.fillMaxWidth(0.82f), horizontalAlignment = side) {
            Column(
                Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (isMine) 20.dp else 6.dp,
                            bottomEnd = if (isMine) 6.dp else 20.dp
                        )
                    )
                    .background(if (isMine) scheme.primaryContainer else scheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                if (senderName != null && !isMine) {
                    Text(
                        text = senderName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary
                    )
                }
                Text(
                    text = message.text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = SimpleDateFormat("hh:mm a", Locale.getDefault())
                            .format(Date(message.sentAt)),
                        color = faded,
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (isMine) {
                        val tick by animateColorAsState(
                            targetValue = if (isSeen) scheme.primary else faded,
                            label = "tick_color"
                        )
                        Icon(
                            imageVector = if (isSeen || isDelivered) Icons.Default.DoneAll
                            else Icons.Default.Check,
                            contentDescription = when {
                                isSeen -> "Seen"
                                isDelivered -> "Delivered"
                                else -> "Sent"
                            },
                            tint = tick,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Only under your latest message, and never counting yourself.
            if (showReadCount && chat.type == ChatType.GROUP) {
                val readCount = recipients.count { it in message.readBy }
                if (readCount > 0) {
                    Text(
                        text = "Seen by $readCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, end = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingBubbles() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)
    ) {
        listOf(200 to false, 140 to false, 230 to true, 120 to false, 180 to true)
            .forEach { (width, mine) ->
                SkeletonBlock(
                    modifier = Modifier
                        .align(if (mine) Alignment.End else Alignment.Start)
                        .size(width.dp, 46.dp),
                    shape = AppShapes.Medium
                )
            }
    }
}

@Composable
private fun TypingIndicator(names: List<String>) {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(3) { i ->
            val dy by transition.animateFloat(
                initialValue = 0f,
                targetValue = -5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(i * 130)
                ),
                label = "typing_dot"
            )
            Box(
                Modifier
                    .offset(y = dy.dp)
                    .size(7.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = when (names.size) {
                0 -> ""
                1 -> "${names.first()} is typing"
                else -> "${names.joinToString(", ")} are typing"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MessageInput(
    text: String,
    isSending: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val canSend = text.isNotBlank() && !isSending
    val buttonColor by animateColorAsState(
        targetValue = if (canSend || isSending) scheme.primary else scheme.surfaceVariant,
        label = "send_color"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (canSend || isSending) 1f else 0.85f,
        label = "send_scale"
    )

    Surface(tonalElevation = 3.dp, color = scheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Write a message") },
                maxLines = 4,
                shape = AppShapes.Large,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() })
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .size(52.dp)
                    .graphicsLayer { scaleX = buttonScale; scaleY = buttonScale }
                    .clip(CircleShape)
                    .pressable(enabled = canSend, onClick = onSend)
                    .background(buttonColor),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(targetState = isSending, label = "send_state") { sending ->
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = scheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) scheme.onPrimary else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun dayKey(timestamp: Long): String =
    SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestamp))