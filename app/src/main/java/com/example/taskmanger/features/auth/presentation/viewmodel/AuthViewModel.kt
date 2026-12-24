package com.example.taskmanger.features.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.usecase.GoogleLoginUseCase
import com.example.taskmanger.features.auth.domain.usecase.LoginUseCase
import com.example.taskmanger.features.auth.domain.usecase.LogoutUseCase
import com.example.taskmanger.features.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.taskmanger.features.auth.domain.usecase.RegisterUseCase
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthEffect {
    data object LaunchGoogleSignIn : AuthEffect
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
    private val googleLoginUseCase: GoogleLoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeAuthStateUseCase: ObserveAuthStateUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    private val _effects = MutableSharedFlow<AuthEffect>(
        extraBufferCapacity = 1
    )
    val effects = _effects.asSharedFlow()

    init {
        observeAuthState()
    }

    fun doAction(event: AuthEvent) {
        when (event) {
            is AuthEvent.UpdateLoginEmail ->
                updateLoginEmail(event.value)

            is AuthEvent.UpdateLoginPassword ->
                updateLoginPassword(event.value)

            is AuthEvent.UpdateRegisterName ->
                updateRegisterName(event.value)

            is AuthEvent.UpdateRegisterEmail ->
                updateRegisterEmail(event.value)

            is AuthEvent.UpdateRegisterPassword ->
                updateRegisterPassword(event.value)

            AuthEvent.Login -> login()

            AuthEvent.GoogleLogin -> requestGoogleSignIn()

            is AuthEvent.GoogleLoginWithToken ->
                googleLogin(event.idToken)

            is AuthEvent.GoogleLoginFailed ->
                googleLoginFailed(event.message)

            AuthEvent.Register -> register()

            AuthEvent.Logout -> logout()

            AuthEvent.ClearMessages -> clearMessages()
            AuthEvent.ClearCredentials -> clearCredentials()

        }
    }

    private fun clearCredentials() {
        _state.update {
            it.copy(
                emailLogin = "",
                emailRegister = "",
                nameRegister = "",
                passwordLogin = "",
                passwordRegister = ""
            )
        }
    }

    private fun updateLoginEmail(value: String) {
        _state.update { it.copy(emailLogin = value) }
    }

    private fun updateLoginPassword(value: String) {
        _state.update { it.copy(passwordLogin = value) }
    }

    private fun updateRegisterName(value: String) {
        _state.update { it.copy(nameRegister = value) }
    }

    private fun updateRegisterEmail(value: String) {
        _state.update { it.copy(emailRegister = value) }
    }

    private fun updateRegisterPassword(value: String) {
        _state.update { it.copy(passwordRegister = value) }
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            try {
                observeAuthStateUseCase().collect { result ->
                    _state.update { currentState ->
                        currentState.copy(user = result)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        user = Resources.Error(
                            exception = exception,
                            message = exception.message
                                ?: "Authentication observation failed"
                        )
                    )
                }
            }
        }
    }

    private fun login() {
        val currentState = _state.value

        viewModelScope.launch {
            _state.update {
                it.copy(user = Resources.Loading)
            }

            val result = loginUseCase(
                email = currentState.emailLogin.trim(),
                password = currentState.passwordLogin
            )

            _state.update {
                it.copy(user = result)
            }
        }
    }

    private fun requestGoogleSignIn() {
        if (_state.value.isGoogleSignInLoading) return

        _state.update {
            it.copy(
                isGoogleSignInLoading = true,
                googleSignInError = null
            )
        }

        _effects.tryEmit(AuthEffect.LaunchGoogleSignIn)
    }

    private fun googleLogin(idToken: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    user = Resources.Loading,
                    isGoogleSignInLoading = false,
                    googleSignInError = null
                )
            }

            val result = googleLoginUseCase(idToken)

            _state.update {
                it.copy(user = result)
            }
        }
    }

    private fun googleLoginFailed(message: String) {
        _state.update {
            it.copy(
                isGoogleSignInLoading = false,
                googleSignInError = message
            )
        }
    }

    private fun register() {
        val currentState = _state.value

        viewModelScope.launch {
            _state.update {
                it.copy(user = Resources.Loading)
            }

            val result = registerUseCase(
                name = currentState.nameRegister.trim(),
                email = currentState.emailRegister.trim(),
                password = currentState.passwordRegister
            )

            _state.update {
                it.copy(user = result)
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            _state.update {
                it.copy(user = Resources.Loading)
            }

            when (val result = logoutUseCase()) {

                is Resources.Success -> {
                    _state.update {
                        it.copy(
                            user = Resources.Success(null),
                            emailLogin = "",
                            passwordLogin = "",
                            emailRegister = "",
                            passwordRegister = "",
                            nameRegister = "",
                            googleSignInError = null,
                            isGoogleSignInLoading = false
                        )
                    }
                }

                is Resources.Error -> {
                    _state.update {
                        it.copy(user = result)
                    }
                }

                Resources.Loading -> {
                    _state.update {
                        it.copy(user = Resources.Loading)
                    }
                }

                Resources.Idle -> {
                    _state.update {
                        it.copy(user = Resources.Idle)
                    }
                }
            }
        }
    }

    private fun clearMessages() {
        _state.update { currentState ->
            currentState.copy(
                user = when (currentState.user) {
                    is Resources.Error -> Resources.Idle
                    else -> currentState.user
                },
                googleSignInError = null
            )
        }
    }
}