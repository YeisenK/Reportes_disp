package com.pryfinadisp.reportes.di

import android.content.Context
import com.pryfinadisp.reportes.BuildConfig
import com.pryfinadisp.reportes.core.location.FusedLocationProvider
import com.pryfinadisp.reportes.core.location.LocationProvider
import com.pryfinadisp.reportes.core.network.ApiClient
import com.pryfinadisp.reportes.data.auth.AuthRepository
import com.pryfinadisp.reportes.data.auth.DataStoreTokenStore
import com.pryfinadisp.reportes.data.auth.DefaultAuthRepository
import com.pryfinadisp.reportes.data.auth.TokenStore
import com.pryfinadisp.reportes.data.reports.DefaultReportsRepository
import com.pryfinadisp.reportes.data.reports.ReportsRepository

object ServiceLocator {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val tokenStore: TokenStore by lazy { DataStoreTokenStore(appContext) }

    val apiClient: ApiClient by lazy {
        ApiClient(
            baseUrl = BuildConfig.BASE_URL,
            tokenStore = tokenStore,
            debug = BuildConfig.DEBUG,
        )
    }

    val authRepository: AuthRepository by lazy {
        DefaultAuthRepository(api = apiClient.authApi, tokenStore = tokenStore)
    }

    val reportsRepository: ReportsRepository by lazy {
        DefaultReportsRepository(api = apiClient.reportsApi, context = appContext)
    }

    val locationProvider: LocationProvider by lazy { FusedLocationProvider(appContext) }
}
