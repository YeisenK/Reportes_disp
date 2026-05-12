package com.pryfinadisp.reportes.data.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RefreshRequestDto(
    val refresh_token: String,
)

@Serializable
data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val created_at: String,
)

@Serializable
data class AuthResponseDto(
    val user: UserDto,
    val access_token: String,
    val refresh_token: String,
    val token_type: String = "bearer",
)

@Serializable
data class AccessTokenDto(
    val access_token: String,
    val token_type: String = "bearer",
)
