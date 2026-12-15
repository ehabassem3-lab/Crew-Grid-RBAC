package com.example.taskmanger.features.auth.presentation.viewmodel


sealed interface AuthEvent {

    // Login
    data class UpdateLoginEmail(val value: String) : AuthEvent
    data class UpdateLoginPassword(val value: String) : AuthEvent

    // Register
    data class UpdateRegisterName(val value: String) : AuthEvent
    data class UpdateRegisterEmail(val value: String) : AuthEvent
    data class UpdateRegisterPassword(val value: String) : AuthEvent

    // Authentication actions
    data object Login : AuthEvent
    data object Register : AuthEvent
    data object Logout : AuthEvent

    data object ClearMessages : AuthEvent
}