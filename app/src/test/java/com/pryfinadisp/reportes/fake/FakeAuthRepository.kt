package com.pryfinadisp.reportes.fake

import com.pryfinadisp.reportes.core.network.ApiError
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.auth.AuthRepository
import com.pryfinadisp.reportes.data.auth.AuthState
import com.pryfinadisp.reportes.data.auth.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository(
    initialState: AuthState = AuthState.Unknown,
) : AuthRepository {

    private val _authState = MutableStateFlow(initialState)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    var loginResult: ApiResult<UserDto> = ApiResult.Success(FakeAuthApi.defaultUser)
    var registerResult: ApiResult<UserDto> = ApiResult.Success(FakeAuthApi.defaultUser)
    var bootstrapStateAfter: AuthState = AuthState.Unauthenticated

    var loginCalls = 0
    var registerCalls = 0
    var logoutCalls = 0
    var bootstrapCalls = 0

    override suspend fun bootstrap() {
        bootstrapCalls++
        _authState.value = bootstrapStateAfter
    }

    override suspend fun login(email: String, password: String): ApiResult<UserDto> {
        loginCalls++
        if (loginResult is ApiResult.Success) {
            _authState.value = AuthState.Authenticated((loginResult as ApiResult.Success).data)
        }
        return loginResult
    }

    override suspend fun register(name: String, email: String, password: String): ApiResult<UserDto> {
        registerCalls++
        if (registerResult is ApiResult.Success) {
            _authState.value = AuthState.Authenticated((registerResult as ApiResult.Success).data)
        }
        return registerResult
    }

    override suspend fun logout() {
        logoutCalls++
        _authState.value = AuthState.Unauthenticated
    }

    fun emitState(state: AuthState) {
        _authState.value = state
    }

    companion object {
        fun failure(message: String = "boom"): ApiResult<UserDto> =
            ApiResult.Failure(ApiError.Unknown(message))
    }
}
