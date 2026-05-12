package com.pryfinadisp.reportes.data.auth

import com.pryfinadisp.reportes.core.network.AuthInterceptor
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface AuthApi {

    @Headers("${AuthInterceptor.HEADER_NO_AUTH}: true")
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @Headers("${AuthInterceptor.HEADER_NO_AUTH}: true")
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @Headers("${AuthInterceptor.HEADER_NO_AUTH}: true")
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): AccessTokenDto

    @GET("auth/me")
    suspend fun me(@Header("Authorization") bearer: String): UserDto
}
