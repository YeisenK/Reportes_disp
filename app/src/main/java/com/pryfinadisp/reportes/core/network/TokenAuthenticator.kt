package com.pryfinadisp.reportes.core.network

import com.pryfinadisp.reportes.data.auth.AuthApi
import com.pryfinadisp.reportes.data.auth.RefreshRequestDto
import com.pryfinadisp.reportes.data.auth.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authApiProvider: () -> AuthApi,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header(AuthInterceptor.HEADER_NO_AUTH) != null) return null
        if (responseCount(response) >= 2) return null

        val refresh = runBlocking { tokenStore.refreshToken() } ?: return null

        val newAccess = runBlocking {
            runCatching {
                authApiProvider().refresh(RefreshRequestDto(refresh_token = refresh)).access_token
            }.getOrNull()
        } ?: run {
            runBlocking { tokenStore.clear() }
            return null
        }

        runBlocking { tokenStore.updateAccessToken(newAccess) }
        return response.request.newBuilder()
            .header("Authorization", "Bearer $newAccess")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
