package com.example.taskmanger.features.notifications.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.notifications.domain.usecase.MarkAllNotificationsAsReadUseCase
import com.example.taskmanger.features.notifications.domain.usecase.MarkNotificationAsReadUseCase
import com.example.taskmanger.features.notifications.domain.usecase.ObserveNotificationsUseCase
import com.example.taskmanger.features.notifications.presentation.events.NotificationEvent
import com.example.taskmanger.features.notifications.presentation.states.NotificationState
import com.example.taskmanger.features.utilities.Resources
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val observeNotificationsUseCase: ObserveNotificationsUseCase,
    private val markNotificationAsReadUseCase: MarkNotificationAsReadUseCase,
    private val markAllNotificationsAsReadUseCase: MarkAllNotificationsAsReadUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationState())
    val state = _state.asStateFlow()

    private val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    init {
        observeNotifications()
    }

    fun doAction(event: NotificationEvent) {
        when (event) {
            is NotificationEvent.MarkAsRead -> {
                markAsRead(event.notificationId)
            }

            NotificationEvent.MarkAllAsRead -> {
                markAllAsRead()
            }
        }
    }

    private fun observeNotifications() {
        val userId = currentUserId

        if (userId.isNullOrBlank()) {
            _state.update {
                it.copy(
                    notifications = Resources.Error(
                        exception = IllegalStateException("User is not authenticated."),
                        message = "Please sign in to view notifications."
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            observeNotificationsUseCase(userId)
                .catch { exception ->
                    _state.update {
                        it.copy(
                            notifications = Resources.Error(
                                exception = exception,
                                message = exception.message
                                    ?: "Failed to observe notifications."
                            )
                        )
                    }
                }
                .collect { result ->
                    _state.update {
                        it.copy(notifications = result)
                    }
                }
        }
    }

    private fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(actionState = Resources.Loading)
            }

            val result = markNotificationAsReadUseCase(notificationId)

            _state.update {
                it.copy(actionState = result)
            }
        }
    }

    private fun markAllAsRead() {
        val userId = currentUserId ?: return

        viewModelScope.launch {
            _state.update {
                it.copy(actionState = Resources.Loading)
            }

            val result = markAllNotificationsAsReadUseCase(userId)

            _state.update {
                it.copy(actionState = result)
            }
        }
    }
}