package com.pryfinadisp.reportes.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.auth.AuthRepository
import com.pryfinadisp.reportes.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }
    fun onNameChange(value: String) = _state.update { it.copy(name = value, error = null) }

    fun login(invalidInputMessage: String, shortPasswordMessage: String) {
        val current = _state.value
        val email = current.email.trim()
        val password = current.password
        if (email.isEmpty() || password.isEmpty()) {
            _state.update { it.copy(error = invalidInputMessage) }
            return
        }
        if (password.length < MIN_PASSWORD) {
            _state.update { it.copy(error = shortPasswordMessage) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            handle(authRepository.login(email, password))
        }
    }

    fun register(invalidInputMessage: String, shortPasswordMessage: String) {
        val current = _state.value
        val name = current.name.trim()
        val email = current.email.trim()
        val password = current.password
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            _state.update { it.copy(error = invalidInputMessage) }
            return
        }
        if (password.length < MIN_PASSWORD) {
            _state.update { it.copy(error = shortPasswordMessage) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            handle(authRepository.register(name, email, password))
        }
    }

    fun consumeSuccess() = _state.update { it.copy(success = false) }

    private fun handle(result: ApiResult<*>) {
        _state.update {
            when (result) {
                is ApiResult.Success<*> -> it.copy(loading = false, success = true, error = null)
                is ApiResult.Failure -> it.copy(loading = false, error = result.error.message)
            }
        }
    }

    companion object {
        private const val MIN_PASSWORD = 6

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AuthViewModel(ServiceLocator.authRepository) as T
        }
    }
}
