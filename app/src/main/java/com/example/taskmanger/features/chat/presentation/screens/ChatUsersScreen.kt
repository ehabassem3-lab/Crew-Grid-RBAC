package com.example.taskmanger.features.chat.presentation.screens

import android.util.Log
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.presentation.components.AppSearchField
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.ui.theme.AnimatedErrorBanner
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

@Composable
fun ChatUsersScreen(
    currentUserId: String,
    onBack: () -> Unit,
    onChatCreated: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var waitingForChat by remember { mutableStateOf(false) }
    var pendingUserId by remember { mutableStateOf<String?>(null) }
    var createError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUserId) {
        viewModel.doAction(ChatEvent.Initialize(currentUserId))
    }

    LaunchedEffect(
        waitingForChat,
        state.isCreatingChat,
        state.selectedChat,
        state.errorMessage
    ) {
        if (!waitingForChat) return@LaunchedEffect

        if (state.errorMessage != null) {
            createError = state.errorMessage
            waitingForChat = false
            viewModel.doAction(ChatEvent.ClearError)
        } else if (!state.isCreatingChat && state.selectedChat != null) {
            waitingForChat = false
            onChatCreated()
        }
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
            ScreenHeader(title = "New chat", subtitle = "Find a teammate")
        }
        Spacer(Modifier.height(Dimens.Gap))

        AppSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search users",
            modifier = Modifier.onFocusChanged { isSearchFocused = it.isFocused }
        )
        AnimatedErrorBanner(createError)
        Spacer(Modifier.height(Dimens.Gap))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (!isSearchFocused) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = "Find someone",
                    message = "Tap the search field to find users."
                )
            } else {
                when (val result = state.users) {
                    is Resources.Error -> StatusBanner(
                        message = result.message ?: "Unable to load users.",
                        tone = Tone.Error,
                        icon = Icons.Default.Warning
                    )

                    is Resources.Success -> {
                        val users = result.data.orEmpty()
                            .filter { it.uid != currentUserId }
                            .filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }

                        if (users.isEmpty()) {
                            EmptyState(
                                icon = Icons.Default.Person,
                                title = if (searchQuery.isBlank()) "No other users" else "No matches",
                                message = if (searchQuery.isBlank()) {
                                    "No other users found."
                                } else {
                                    "Try another name."
                                }
                            )
                        } else {
                            Reveal(modifier = Modifier.fillMaxSize()) {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(users, key = { it.uid }) { user ->
                                        UserListItem(
                                            user = user,
                                            loading = state.isCreatingChat && pendingUserId == user.uid,
                                            onClick = {
                                                if (!state.isCreatingChat) {
                                                    Log.d("ChatDebug", "USER CLICKED: ${user.uid}")
                                                    pendingUserId = user.uid
                                                    createError = null
                                                    waitingForChat = true
                                                    viewModel.doAction(ChatEvent.ClearError)
                                                    viewModel.doAction(
                                                        ChatEvent.CreatePrivateChat(
                                                            user.uid
                                                        )
                                                    )
                                                }
                                            }
                                        )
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
                                    .height(90.dp),
                                shape = AppShapes.Large
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserListItem(
    user: PublicProfileEntity,
    loading: Boolean,
    onClick: () -> Unit
) {
    val name = user.name.ifBlank { "Unknown User" }

    AppClickableCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = name, tone = Tone.Primary, size = 50.dp)
            Spacer(Modifier.width(Dimens.Gap))
            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap to start a conversation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}