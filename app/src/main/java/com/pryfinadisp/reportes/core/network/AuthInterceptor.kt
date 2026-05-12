package com.pryfinadisp.reportes.core.network

import com.pryfinadisp.reportes.data.auth.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (original.header(HEADER_NO_AUTH) != null) {
            return chain.proceed(original.newBuilder().removeHeader(HEADER_NO_AUTH).build())
        }
        val token = runBlocking { tokenStore.accessToken() }
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder().addHeader("Authorization", "Bearer $token").build()
        }
        return chain.proceed(request)
    }

    companion object {
        const val HEADER_NO_AUTH = "X-No-Auth"
    }
}
