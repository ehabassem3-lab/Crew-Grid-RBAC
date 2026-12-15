package com.example.taskmanger.features.auth.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanger.features.auth.domain.entities.UserEntity
import com.example.taskmanger.features.auth.domain.usecase.LoginUseCase
import com.example.taskmanger.features.auth.domain.usecase.LogoutUseCase
import com.example.taskmanger.features.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.taskmanger.features.auth.domain.usecase.RegisterUseCase
import com.example.taskmanger.features.utilities.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeAuthStateUseCase: ObserveAuthStateUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    init {
        observeAuthState()
    }

    fun doAction(event: AuthEvent) {
        when (event) {
            is AuthEvent.UpdateLoginEmail -> updateLoginEmail(event.value)
            is AuthEvent.UpdateLoginPassword -> updateLoginPassword(event.value)

            is AuthEvent.UpdateRegisterName -> updateRegisterName(event.value)
            is AuthEvent.UpdateRegisterEmail -> updateRegisterEmail(event.value)
            is AuthEvent.UpdateRegisterPassword -> updateRegisterPassword(event.value)

            AuthEvent.Login -> login()
            AuthEvent.Register -> register()
            AuthEvent.Logout -> logout()
            AuthEvent.ClearMessages -> clearMessages()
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

    // Register
    private fun login() {
        val currentState = _state.value

        viewModelScope.launch {
            _state.update { it.copy(user = Resources.Loading) }

            val result = loginUseCase(
                email = currentState.emailLogin.trim(),
                password = currentState.passwordLogin
            )

            _state.update { it.copy(user = result) }
        }
    }

    private fun register() {
        val currentState = _state.value

        viewModelScope.launch {
            _state.update { it.copy(user = Resources.Loading) }

            val result = registerUseCase(
                name = currentState.nameRegister.trim(),
                email = currentState.emailRegister.trim(),
                password = currentState.passwordRegister
            )

            _state.update { it.copy(user = result) }
        }
    }

    // Logout
    private fun logout() {
        viewModelScope.launch {
            _state.update {
                it.copy(user = Resources.Loading)
            }

            when (val result = logoutUseCase()) {
                is Resources.Success -> {
                    _state.update {
                        it.copy(user = Resources.Success(null))
                    }
                }

                is Resources.Error -> {
                    _state.update {
                        it.copy(user = result)
                    }
                }

                is Resources.Loading -> {
                    _state.update {
                        it.copy(user = Resources.Loading)
                    }
                }

                is Resources.Idle -> {
                    _state.update {
                        it.copy(user = Resources.Idle)
                    }
                }
            }
        }
    }

    // Clear messages
    private fun clearMessages() {
        _state.update { currentState ->
            when (val result = currentState.user) {
                is Resources.Error -> currentState.copy(
                    user = Resources.Idle
                )

                else -> currentState
            }
        }
    }
}
