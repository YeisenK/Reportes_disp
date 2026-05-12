package com.pryfinadisp.reportes.fake

import com.pryfinadisp.reportes.data.auth.TokenStore

class FakeTokenStore(
    initialAccess: String? = null,
    initialRefresh: String? = null,
) : TokenStore {

    private var access: String? = initialAccess
    private var refresh: String? = initialRefresh

    var savedCount: Int = 0
        private set
    var clearedCount: Int = 0
        private set

    override suspend fun save(access: String, refresh: String) {
        this.access = access
        this.refresh = refresh
        savedCount++
    }

    override suspend fun updateAccessToken(access: String) {
        this.access = access
    }

    override suspend fun accessToken(): String? = access

    override suspend fun refreshToken(): String? = refresh

    override suspend fun hasSession(): Boolean = !access.isNullOrBlank() && !refresh.isNullOrBlank()

    override suspend fun clear() {
        access = null
        refresh = null
        clearedCount++
    }
}
