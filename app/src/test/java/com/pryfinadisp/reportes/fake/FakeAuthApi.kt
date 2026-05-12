package com.pryfinadisp.reportes.fake

import com.pryfinadisp.reportes.data.auth.AccessTokenDto
import com.pryfinadisp.reportes.data.auth.AuthApi
import com.pryfinadisp.reportes.data.auth.AuthResponseDto
import com.pryfinadisp.reportes.data.auth.LoginRequestDto
import com.pryfinadisp.reportes.data.auth.RefreshRequestDto
import com.pryfinadisp.reportes.data.auth.RegisterRequestDto
import com.pryfinadisp.reportes.data.auth.UserDto

class FakeAuthApi : AuthApi {

    var registerResult: Result<AuthResponseDto> = Result.success(defaultAuthResponse)
    var loginResult: Result<AuthResponseDto> = Result.success(defaultAuthResponse)
    var refreshResult: Result<AccessTokenDto> = Result.success(AccessTokenDto("refreshed"))
    var meResult: Result<UserDto> = Result.success(defaultUser)

    var registerCalls = 0
    var loginCalls = 0
    var refreshCalls = 0
    var meCalls = 0

    override suspend fun register(body: RegisterRequestDto): AuthResponseDto {
        registerCalls++
        return registerResult.getOrThrow()
    }

    override suspend fun login(body: LoginRequestDto): AuthResponseDto {
        loginCalls++
        return loginResult.getOrThrow()
    }

    override suspend fun refresh(body: RefreshRequestDto): AccessTokenDto {
        refreshCalls++
        return refreshResult.getOrThrow()
    }

    override suspend fun me(bearer: String): UserDto {
        meCalls++
        return meResult.getOrThrow()
    }

    companion object {
        val defaultUser = UserDto(
            id = 1,
            name = "Test User",
            email = "test@example.com",
            created_at = "2026-01-01T00:00:00",
        )

        val defaultAuthResponse = AuthResponseDto(
            user = defaultUser,
            access_token = "access-token",
            refresh_token = "refresh-token",
        )
    }
}
