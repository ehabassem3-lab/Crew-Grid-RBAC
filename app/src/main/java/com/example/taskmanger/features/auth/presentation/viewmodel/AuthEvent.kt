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
    data object GoogleLogin : AuthEvent
    data class GoogleLoginWithToken(val idToken: String) : AuthEvent
    data class GoogleLoginFailed(val message: String) : AuthEvent

    data object Register : AuthEvent
    data object Logout : AuthEvent
    data object ClearMessages : AuthEvent
    data object ClearCredentials : AuthEvent
}