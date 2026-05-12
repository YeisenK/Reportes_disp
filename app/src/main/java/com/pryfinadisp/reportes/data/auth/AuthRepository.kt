package com.pryfinadisp.reportes.data.auth

import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.core.network.apiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthState {
    data object Unknown : AuthState
    data class Authenticated(val user: UserDto) : AuthState
    data object Unauthenticated : AuthState
}

interface AuthRepository {
    val authState: StateFlow<AuthState>
    suspend fun bootstrap()
    suspend fun login(email: String, password: String): ApiResult<UserDto>
    suspend fun register(name: String, email: String, password: String): ApiResult<UserDto>
    suspend fun logout()
}

class DefaultAuthRepository(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
) : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun bootstrap() {
        val access = tokenStore.accessToken()
        if (access.isNullOrBlank()) {
            _authState.value = AuthState.Unauthenticated
            return
        }
        when (val result = apiCall { api.me("Bearer $access") }) {
            is ApiResult.Success -> _authState.value = AuthState.Authenticated(result.data)
            is ApiResult.Failure -> {
                tokenStore.clear()
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    override suspend fun login(email: String, password: String): ApiResult<UserDto> {
        val result = apiCall { api.login(LoginRequestDto(email = email, password = password)) }
        return result.persistOnSuccess()
    }

    override suspend fun register(name: String, email: String, password: String): ApiResult<UserDto> {
        val result = apiCall {
            api.register(RegisterRequestDto(name = name, email = email, password = password))
        }
        return result.persistOnSuccess()
    }

    override suspend fun logout() {
        tokenStore.clear()
        _authState.value = AuthState.Unauthenticated
    }

    private suspend fun ApiResult<AuthResponseDto>.persistOnSuccess(): ApiResult<UserDto> = when (this) {
        is ApiResult.Success -> {
            tokenStore.save(data.access_token, data.refresh_token)
            _authState.value = AuthState.Authenticated(data.user)
            ApiResult.Success(data.user)
        }
        is ApiResult.Failure -> this
    }
}
