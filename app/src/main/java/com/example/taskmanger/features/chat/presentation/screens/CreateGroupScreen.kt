package com.example.taskmanger.features.chat.presentation.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.presentation.components.AppSearchField
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.ui.theme.AnimatedErrorBanner
import com.example.taskmanger.features.ui.theme.AppButton
import com.example.taskmanger.features.ui.theme.AppClickableCard
import com.example.taskmanger.features.ui.theme.AppShapes
import com.example.taskmanger.features.ui.theme.Avatar
import com.example.taskmanger.features.ui.theme.Dimens
import com.example.taskmanger.features.ui.theme.EmptyState
import com.example.taskmanger.features.ui.theme.HeaderIconButton
import com.example.taskmanger.features.ui.theme.Reveal
import com.example.taskmanger.features.ui.theme.ScreenHeader
import com.example.taskmanger.features.ui.theme.SectionTitle
import com.example.taskmanger.features.ui.theme.SkeletonBlock
import com.example.taskmanger.features.ui.theme.StatusBanner
import com.example.taskmanger.features.ui.theme.StatusChip
import com.example.taskmanger.features.ui.theme.Tone
import com.example.taskmanger.features.ui.theme.shakeOnError
import com.example.taskmanger.features.utilities.Resources

@Composable
fun CreateGroupScreen(
    currentUserId: String,
    currentUserRole: String,
    onBack: () -> Unit,
    onGroupCreated: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val canCreateGroup = currentUserRole == "DIRECTOR" || currentUserRole == "MANAGER"

    if (!canCreateGroup) {
        ScreenFrame(onBack = onBack) {
            EmptyState(
                icon = Icons.Default.Lock,
                title = "Not available",
                message = "Only Managers and Directors can create groups."
            )
        }
        return
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var waitingForGroup by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUserId, currentUserRole) {
        viewModel.doAction(
            ChatEvent.Initialize(userId = currentUserId, role = currentUserRole)
        )
    }

    LaunchedEffect(
        waitingForGroup,
        state.isCreatingGroup,
        state.selectedChat,
        state.errorMessage
    ) {
        if (!waitingForGroup) return@LaunchedEffect

        if (state.errorMessage != null) {
            createError = state.errorMessage
            waitingForGroup = false
            viewModel.doAction(ChatEvent.ClearError)
        } else if (!state.isCreatingGroup && state.selectedChat != null) {
            waitingForGroup = false
            onGroupCreated()
        }
    }

    val error = createError ?: state.errorMessage

    ScreenFrame(onBack = onBack) {
        TextField(
            value = state.groupName,
            onValueChange = { viewModel.doAction(ChatEvent.UpdateGroupName(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .shakeOnError(error),
            singleLine = true,
            shape = AppShapes.Large,
            placeholder = { Text("Group name") },
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        Spacer(Modifier.height(Dimens.Gap))

        AppSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search users",
            modifier = Modifier.onFocusChanged { isSearchFocused = it.isFocused }
        )
        Spacer(Modifier.height(Dimens.Gap))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("Select participants")
            StatusChip(text = "${state.selectedUserIds.size} selected", tone = Tone.Primary)
        }
        Spacer(Modifier.height(Dimens.Gap))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (!isSearchFocused) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = "Add people",
                    message = "Tap the search field to find participants."
                )
            } else {
                when (val result = state.users) {
                    is Resources.Error -> StatusBanner(
                        message = result.message ?: "Failed to load users.",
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
                                    contentPadding = PaddingValues(top = 2.dp, bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(users, key = { it.uid }) { user ->
                                        GroupParticipantItem(
                                            user = user,
                                            selected = user.uid in state.selectedUserIds,
                                            onClick = {
                                                viewModel.doAction(
                                                    ChatEvent.ToggleGroupParticipant(user.uid)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) {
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

        AnimatedErrorBanner(error)
        Spacer(Modifier.height(Dimens.Gap))

        AppButton(
            text = "Create Group",
            icon = Icons.Default.Check,
            enabled = state.groupName.isNotBlank() &&
                    state.selectedUserIds.isNotEmpty() &&
                    !state.isCreatingGroup,
            loading = state.isCreatingGroup,
            onClick = {
                createError = null
                waitingForGroup = true
                viewModel.doAction(ChatEvent.ClearError)
                viewModel.doAction(
                    ChatEvent.CreateGroupChat(
                        groupName = state.groupName.trim(),
                        participantIds = state.selectedUserIds
                    )
                )
            }
        )
        Spacer(Modifier.height(Dimens.ScreenPadding))
    }
}

/** Back button and header shared by both states of this screen. */
@Composable
private fun ScreenFrame(
    onBack: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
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
            ScreenHeader(title = "New group", subtitle = "Name it and add people")
        }
        Spacer(Modifier.height(Dimens.Gap))
        content()
    }
}

@Composable
private fun GroupParticipantItem(
    user: PublicProfileEntity,
    selected: Boolean,
    onClick: () -> Unit
) {
    val name = user.name.ifBlank { "Unknown User" }

    AppClickableCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = name, tone = if (selected) Tone.Tertiary else Tone.Primary)
            Spacer(Modifier.width(Dimens.Gap))
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // The whole card handles the tap.
            Checkbox(checked = selected, onCheckedChange = null)
        }
    }
}