package com.example.taskmanger.features.auth.presentation.viewmodel

import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.utilities.Resources

data class AuthState(
    val user: Resources<UserEntity?> = Resources.Idle,

    // Login form
    val emailLogin: String = "",
    val passwordLogin: String = "",

    // Register form
    val nameRegister: String = "",
    val emailRegister: String = "",
    val passwordRegister: String = "",

    // Google sign-in
    val isGoogleSignInLoading: Boolean = false,
    val googleSignInError: String? = null
)