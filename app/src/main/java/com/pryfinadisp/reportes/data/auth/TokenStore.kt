package com.pryfinadisp.reportes.data.auth

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface TokenStore {
    suspend fun save(access: String, refresh: String)
    suspend fun updateAccessToken(access: String)
    suspend fun accessToken(): String?
    suspend fun refreshToken(): String?
    suspend fun hasSession(): Boolean
    suspend fun clear()
}

private val Context.tokensDataStore by preferencesDataStore(name = "auth_tokens")

class DataStoreTokenStore(context: Context) : TokenStore {

    private val store = context.tokensDataStore

    override suspend fun save(access: String, refresh: String) {
        store.edit { prefs ->
            prefs[KEY_ACCESS] = access
            prefs[KEY_REFRESH] = refresh
        }
    }

    override suspend fun updateAccessToken(access: String) {
        store.edit { prefs -> prefs[KEY_ACCESS] = access }
    }

    override suspend fun accessToken(): String? = store.data.map { it[KEY_ACCESS] }.first()

    override suspend fun refreshToken(): String? = store.data.map { it[KEY_REFRESH] }.first()

    override suspend fun hasSession(): Boolean =
        !accessToken().isNullOrBlank() && !refreshToken().isNullOrBlank()

    override suspend fun clear() {
        store.edit { prefs ->
            prefs.remove(KEY_ACCESS)
            prefs.remove(KEY_REFRESH)
        }
    }

    private companion object {
        val KEY_ACCESS: Preferences.Key<String> = stringPreferencesKey("access_token")
        val KEY_REFRESH: Preferences.Key<String> = stringPreferencesKey("refresh_token")
    }
}
