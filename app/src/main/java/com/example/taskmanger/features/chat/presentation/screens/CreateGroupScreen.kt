package com.example.taskmanger.features.chat.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.taskmanger.features.chat.domain.entities.PublicProfileEntity
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.viewmodel.ChatViewModel
import com.example.taskmanger.features.utilities.Resources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    currentUserId: String,
    currentUserRole: String,
    onBack: () -> Unit,
    onGroupCreated: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val canCreateGroup =
        currentUserRole == "DIRECTOR" ||
                currentUserRole == "MANAGER"

    if (!canCreateGroup) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Create Group") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            Text(
                text = "Only Managers and Directors can create groups.",
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            )
        }
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var waitingForGroup by remember { mutableStateOf(false) }

    LaunchedEffect(currentUserId, currentUserRole) {
        viewModel.doAction(
            ChatEvent.Initialize(
                userId = currentUserId,
                role = currentUserRole
            )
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
            waitingForGroup = false
            viewModel.doAction(ChatEvent.ClearError)
        } else if (!state.isCreatingGroup && state.selectedChat != null) {
            waitingForGroup = false
            onGroupCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Group") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = state.groupName,
                onValueChange = {
                    viewModel.doAction(
                        ChatEvent.UpdateGroupName(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Group name") },
                singleLine = true
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged {
                        isSearchFocused = it.isFocused
                    },
                label = { Text("Search users") },
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select participants")
                Text("${state.selectedUserIds.size} selected")
            }

            if (!isSearchFocused) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Tap the search field to find participants.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                when (val result = state.users) {

                    is Resources.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
                        )
                    }

                    is Resources.Success -> {
                        val users = result.data.orEmpty()
                            .filter { it.uid != currentUserId }
                            .filter {
                                it.name.contains(
                                    searchQuery.trim(),
                                    ignoreCase = true
                                )
                            }

                        if (users.isEmpty()) {
                            Text(
                                if (searchQuery.isBlank()) {
                                    "No other users found."
                                } else {
                                    "No users match your search."
                                }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = users,
                                    key = { it.uid }
                                ) { user ->
                                    GroupParticipantItem(
                                        user = user,
                                        selected = user.uid in state.selectedUserIds,
                                        onClick = {
                                            viewModel.doAction(
                                                ChatEvent.ToggleGroupParticipant(
                                                    user.uid
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    is Resources.Error -> {
                        Text(
                            result.message ?: "Failed to load users.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    else -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
                        )
                    }
                }
            }

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    waitingForGroup = true

                    viewModel.doAction(ChatEvent.ClearError)

                    viewModel.doAction(
                        ChatEvent.CreateGroupChat(
                            groupName = state.groupName.trim(),
                            participantIds = state.selectedUserIds
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.groupName.isNotBlank() &&
                        state.selectedUserIds.isNotEmpty() &&
                        !state.isCreatingGroup
            ) {
                if (state.isCreatingGroup) {
                    CircularProgressIndicator()
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Create Group")
                }
            }
        }
    }
}

@Composable
private fun GroupParticipantItem(
    user: PublicProfileEntity,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name.ifBlank { "Unknown User" },
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = user.uid,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Checkbox(
                checked = selected,
                onCheckedChange = { onClick() }
            )
        }
    }
}
