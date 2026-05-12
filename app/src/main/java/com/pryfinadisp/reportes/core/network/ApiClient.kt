package com.pryfinadisp.reportes.core.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.pryfinadisp.reportes.data.auth.AuthApi
import com.pryfinadisp.reportes.data.auth.TokenStore
import com.pryfinadisp.reportes.data.reports.ReportsApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class ApiClient(baseUrl: String, tokenStore: TokenStore, debug: Boolean) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val publicRetrofit: Retrofit by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addLogging(debug)
            .build()
        buildRetrofit(baseUrl, client)
    }

    val authApi: AuthApi by lazy { publicRetrofit.create(AuthApi::class.java) }

    private val authedClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore) { authApi })
            .addLogging(debug)
            .build()
    }

    private val authedRetrofit: Retrofit by lazy { buildRetrofit(baseUrl, authedClient) }

    val reportsApi: ReportsApi by lazy { authedRetrofit.create(ReportsApi::class.java) }

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    private fun OkHttpClient.Builder.addLogging(enabled: Boolean): OkHttpClient.Builder {
        if (!enabled) return this
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return addInterceptor(logging)
    }
}
