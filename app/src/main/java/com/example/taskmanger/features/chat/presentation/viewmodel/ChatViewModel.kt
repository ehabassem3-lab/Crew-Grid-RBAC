package com.example.taskmanger.features.chat.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.chat.domain.entities.ChatEntity
import com.example.taskmanger.features.chat.domain.entities.ChatType
import com.example.taskmanger.features.chat.domain.entities.MessageEntity
import com.example.taskmanger.features.chat.domain.usecase.CreateGroupChatUseCase
import com.example.taskmanger.features.chat.domain.usecase.CreatePrivateChatUseCase
import com.example.taskmanger.features.chat.domain.usecase.MarkMessagesAsDeliveredUseCase
import com.example.taskmanger.features.chat.domain.usecase.MarkMessagesAsReadUseCase
import com.example.taskmanger.features.chat.domain.usecase.ObserveChatsUseCase
import com.example.taskmanger.features.chat.domain.usecase.ObserveMessagesUseCase
import com.example.taskmanger.features.chat.domain.usecase.ObserveTypingUsersUseCase
import com.example.taskmanger.features.chat.domain.usecase.ObserveUsersUseCase
import com.example.taskmanger.features.chat.domain.usecase.SendMessageUseCase
import com.example.taskmanger.features.chat.domain.usecase.UpdateTypingStatusUseCase
import com.example.taskmanger.features.chat.presentation.events.ChatEvent
import com.example.taskmanger.features.chat.presentation.states.ChatState
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val createPrivateChatUseCase: CreatePrivateChatUseCase,
    private val createGroupChatUseCase: CreateGroupChatUseCase,
    private val observeChatsUseCase: ObserveChatsUseCase,
    private val observeMessagesUseCase: ObserveMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val markMessagesAsDeliveredUseCase: MarkMessagesAsDeliveredUseCase,
    private val markMessagesAsReadUseCase: MarkMessagesAsReadUseCase,
    private val updateTypingStatusUseCase: UpdateTypingStatusUseCase,
    private val observeTypingUsersUseCase: ObserveTypingUsersUseCase,
    private val observeUsersUseCase: ObserveUsersUseCase
) : ViewModel() {
    private val debugInstanceId = System.identityHashCode(this)
    private val _state = kotlinx.coroutines.flow.MutableStateFlow(ChatState())
    val state: kotlinx.coroutines.flow.StateFlow<ChatState> = _state

    private var usersJob: Job? = null
    private var chatsJob: Job? = null
    private var messagesJob: Job? = null
    private var typingJob: Job? = null

    // =========================================
    // PUBLIC EVENT HANDLER
    // =========================================

    fun doAction(event: ChatEvent) {
        Log.d(
            "ChatDebug",
            "VM INSTANCE: $debugInstanceId | EVENT: $event"
        )

        when (event) {
            is ChatEvent.Initialize ->
                initialize(event.userId, event.role)


            is ChatEvent.ObserveUsers ->
                observeUsers()

            is ChatEvent.ObserveChats ->
                observeChats()

            is ChatEvent.CreatePrivateChat -> {
                Log.e("ChatDebug", "PRIVATE CHAT BRANCH ENTERED")
                createPrivateChat(event.otherUserId)
            }


            is ChatEvent.CreateGroupChat ->
                createGroupChat(
                    event.groupName,
                    event.participantIds
                )

            is ChatEvent.SelectChat ->
                selectChat(event.chat)

            is ChatEvent.ObserveMessages ->
                observeMessages(event.chatId)

            is ChatEvent.UpdateMessageText ->
                updateMessageText(event.text)

            is ChatEvent.SendMessage ->
                sendMessage()

            is ChatEvent.MarkMessagesAsDelivered ->
                markMessagesAsDelivered(event.chatId)

            is ChatEvent.MarkMessagesAsRead ->
                markMessagesAsRead(event.chatId)

            is ChatEvent.UpdateTypingStatus ->
                updateTypingStatus(event.isTyping)

            is ChatEvent.ObserveTypingUsers ->
                observeTypingUsers(event.chatId)

            is ChatEvent.UpdateGroupName ->
                updateGroupName(event.name)

            is ChatEvent.ToggleGroupParticipant ->
                toggleGroupParticipant(event.userId)

            is ChatEvent.ClearMessages ->
                clearMessages()

            is ChatEvent.ClearError -> {
                Log.e("ChatDebug", "CLEAR ERROR BRANCH ENTERED")
                _state.value = _state.value.copy(errorMessage = null)
            }

            is ChatEvent.ClearSuccess ->
                _state.value = _state.value.copy(successMessage = null)
        }
    }

    // =========================================
    // INITIALIZATION
    // =========================================

    private fun initialize(
        userId: String,
        role: String?
    ) {
        if (userId.isBlank()) {
            showError("User ID cannot be empty.")
            return
        }

        _state.value = _state.value.copy(
            currentUserId = userId,
            currentUserRole = role ?: _state.value.currentUserRole
        )

        observeUsers()
        observeChats()
    }
    // =========================================
    // USERS
    // =========================================

    private fun observeUsers() {
        usersJob?.cancel()

        usersJob = viewModelScope.launch {
            observeUsersUseCase().collect { result ->

                _state.value = _state.value.copy(
                    users = result
                )

                if (result is Resources.Error) {
                    showError(result.message ?: "Something went wrong.")
                }
            }
        }
    }

    // =========================================
    // CONVERSATIONS
    // =========================================

    private fun observeChats() {
        val userId = _state.value.currentUserId

        if (userId.isBlank()) return

        chatsJob?.cancel()

        chatsJob = viewModelScope.launch {
            observeChatsUseCase(userId).collect { result ->

                _state.value = _state.value.copy(
                    chats = result
                )

                if (result is Resources.Error) {
                    showError(result.message ?: "Something went wrong.")
                }
            }
        }
    }


    private fun createPrivateChat(otherUserId: String) {
        Log.e("ChatDebug", "1. HANDLER STARTED")

        val currentUserId = _state.value.currentUserId

        Log.e("ChatDebug", "2. CURRENT USER: $currentUserId")
        Log.e("ChatDebug", "3. OTHER USER: $otherUserId")

        if (currentUserId.isBlank() || otherUserId.isBlank()) {
            Log.e("ChatDebug", "ERROR: EMPTY USER ID")
            showError("Invalid user information.")
            return
        }

        if (currentUserId == otherUserId) {
            Log.e("ChatDebug", "ERROR: SAME USER")
            showError("You cannot start a conversation with yourself.")
            return
        }

        _state.value = _state.value.copy(
            isCreatingChat = true,
            selectedChat = null,
            errorMessage = null,
            successMessage = null
        )

        Log.e("ChatDebug", "4. STARTING COROUTINE")

        viewModelScope.launch {
            Log.e("ChatDebug", "5. CALLING USE CASE")

            try {
                val result = createPrivateChatUseCase(
                    currentUserId = currentUserId,
                    otherUserId = otherUserId
                )

                Log.e("ChatDebug", "6. USE CASE RESULT: $result")

                when (result) {
                    is Resources.Success -> {
                        Log.e("ChatDebug", "7. SUCCESS")

                        val chat = result.data

                        if (chat != null) {
                            _state.value = _state.value.copy(
                                isCreatingChat = false,
                                selectedChat = chat,
                                successMessage = "Conversation opened."
                            )

                            selectChat(chat)
                        } else {
                            _state.value = _state.value.copy(
                                isCreatingChat = false,
                                errorMessage = "Unable to open conversation."
                            )
                        }
                    }

                    is Resources.Error -> {
                        Log.e("ChatDebug", "7. FIREBASE ERROR: ${result.message}")

                        _state.value = _state.value.copy(
                            isCreatingChat = false,
                            errorMessage = result.message
                        )
                    }

                    else -> {
                        Log.e("ChatDebug", "7. UNEXPECTED RESULT")

                        _state.value = _state.value.copy(
                            isCreatingChat = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("ChatDebug", "EXCEPTION: ${e.message}", e)

                _state.value = _state.value.copy(
                    isCreatingChat = false,
                    errorMessage = e.message ?: "Unknown error."
                )
            }
        }
    }


    private fun createGroupChat(
        groupName: String,
        participantIds: List<String>
    ) {
        val currentUserRole = _state.value.currentUserRole

        if (currentUserRole != "DIRECTOR" &&
            currentUserRole != "MANAGER"
        ) {
            showError("Only Managers and Directors can create groups.")
            return
        }
        val currentUserId = _state.value.currentUserId
        val cleanGroupName = groupName.trim()

        if (cleanGroupName.isBlank()) {
            showError("Group name cannot be empty.")
            return
        }

        val participants = (participantIds + currentUserId).distinct()

        if (participants.size < 2) {
            showError("Select at least one other participant.")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isCreatingGroup = true,
                errorMessage = null
            )

            val chat = ChatEntity(
                type = ChatType.GROUP,
                participants = participants,
                admins = listOf(currentUserId),
                createdBy = currentUserId,
                groupName = cleanGroupName,
                createdAt = System.currentTimeMillis()
            )

            when (val result = createGroupChatUseCase(chat)) {

                is Resources.Success -> {
                    val createdChat = result.data

                    _state.value = _state.value.copy(
                        isCreatingGroup = false,
                        groupName = "",
                        selectedUserIds = emptyList(),
                        selectedChat = createdChat,
                        successMessage = "Group created successfully."
                    )

                    if (createdChat != null) {
                        selectChat(createdChat)
                    }
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        isCreatingGroup = false,
                        errorMessage = result.message
                    )
                }

                else -> {
                    _state.value = _state.value.copy(
                        isCreatingGroup = false
                    )
                }
            }
        }
    }

    // =========================================
    // SELECT CONVERSATION
    // =========================================

    private fun selectChat(chat: ChatEntity) {
        _state.value = _state.value.copy(
            selectedChat = chat,
            messages = Resources.Loading,
            typingUsers = Resources.Loading,
            messageText = ""
        )

        observeMessages(chat.chatId)
        observeTypingUsers(chat.chatId)

        // Opening a conversation marks incoming messages as read.
        markMessagesAsRead(chat.chatId)
    }

    // =========================================
    // MESSAGES
    // =========================================

    private fun observeMessages(chatId: String) {
        if (chatId.isBlank()) return

        messagesJob?.cancel()

        messagesJob = viewModelScope.launch {
            observeMessagesUseCase(chatId).collect { result ->

                _state.value = _state.value.copy(
                    messages = result
                )

                if (result is Resources.Error) {
                    showError(result.message ?: "Something went wrong.")
                }

                // New incoming messages are marked as read
                // while this conversation is being observed.
                if (result is Resources.Success) {
                    markMessagesAsRead(chatId)
                }
            }
        }
    }

    private fun updateMessageText(text: String) {
        _state.value = _state.value.copy(
            messageText = text
        )
    }

    private fun sendMessage() {
        val currentState = _state.value
        val chat = currentState.selectedChat
        val text = currentState.messageText.trim()
        val senderId = currentState.currentUserId

        if (chat == null) {
            showError("Select a conversation first.")
            return
        }

        if (text.isBlank() || senderId.isBlank()) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSendingMessage = true,
                errorMessage = null
            )

            val message = MessageEntity(
                chatId = chat.chatId,
                senderId = senderId,
                text = text,
                sentAt = System.currentTimeMillis()
            )

            when (val result = sendMessageUseCase(message)) {

                is Resources.Success -> {
                    _state.value = _state.value.copy(
                        isSendingMessage = false,
                        messageText = "",
                        successMessage = null
                    )

                    updateTypingStatus(false)
                }

                is Resources.Error -> {
                    _state.value = _state.value.copy(
                        isSendingMessage = false,
                        errorMessage = result.message
                    )
                }

                else -> {
                    _state.value = _state.value.copy(
                        isSendingMessage = false
                    )
                }
            }
        }
    }

    private fun clearMessages() {
        messagesJob?.cancel()
        typingJob?.cancel()

        _state.value = _state.value.copy(
            selectedChat = null,
            messages = Resources.Idle,
            typingUsers = Resources.Idle,
            messageText = ""
        )
    }

    // =========================================
    // DELIVERY AND SEEN
    // =========================================

    private fun markMessagesAsDelivered(chatId: String) {
        val userId = _state.value.currentUserId

        if (chatId.isBlank() || userId.isBlank()) return

        viewModelScope.launch {
            when (
                val result = markMessagesAsDeliveredUseCase(
                    chatId = chatId,
                    userId = userId
                )
            ) {
                is Resources.Error -> showError(result.message ?: "Something went wrong.")
                else -> Unit
            }
        }
    }

    private fun markMessagesAsRead(chatId: String) {
        val userId = _state.value.currentUserId

        if (chatId.isBlank() || userId.isBlank()) return

        viewModelScope.launch {
            when (
                val result = markMessagesAsReadUseCase(
                    chatId = chatId,
                    userId = userId
                )
            ) {
                is Resources.Error -> showError(result.message ?: "Something went wrong.")
                else -> Unit
            }
        }
    }

    // =========================================
    // TYPING INDICATORS
    // =========================================

    private fun updateTypingStatus(isTyping: Boolean) {
        val chatId = _state.value.selectedChat?.chatId ?: return
        val userId = _state.value.currentUserId

        if (userId.isBlank()) return

        viewModelScope.launch {
            when (
                val result = updateTypingStatusUseCase(
                    chatId = chatId,
                    userId = userId,
                    isTyping = isTyping
                )
            ) {
                is Resources.Error -> showError(result.message ?: "Something went wrong.")
                else -> Unit
            }
        }
    }

    private fun observeTypingUsers(chatId: String) {
        if (chatId.isBlank()) return

        typingJob?.cancel()

        typingJob = viewModelScope.launch {
            observeTypingUsersUseCase(chatId).collect { result ->

                _state.value = _state.value.copy(
                    typingUsers = result
                )

                if (result is Resources.Error) {
                    showError(result.message ?: "Something went wrong.")
                }
            }
        }
    }

    // =========================================
    // GROUP FORM
    // =========================================

    private fun updateGroupName(name: String) {
        _state.value = _state.value.copy(
            groupName = name
        )
    }

    private fun toggleGroupParticipant(userId: String) {
        val selectedIds = _state.value.selectedUserIds

        val updatedIds = if (userId in selectedIds) {
            selectedIds - userId
        } else {
            selectedIds + userId
        }

        _state.value = _state.value.copy(
            selectedUserIds = updatedIds
        )
    }

    // =========================================
    // HELPERS
    // =========================================

    private fun showError(message: String) {
        _state.value = _state.value.copy(
            errorMessage = message
        )
    }
}
