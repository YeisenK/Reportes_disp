package com.pryfinadisp.reportes.data.auth

import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.fake.FakeAuthApi
import com.pryfinadisp.reportes.fake.FakeTokenStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAuthRepositoryTest {

    private val api = FakeAuthApi()
    private val tokenStore = FakeTokenStore()
    private val repository = DefaultAuthRepository(api, tokenStore)

    @Test
    fun `login persists tokens and emits authenticated state`() = runTest {
        val result = repository.login("test@example.com", "secret123")

        assertTrue(result is ApiResult.Success)
        assertEquals("access-token", tokenStore.accessToken())
        assertEquals("refresh-token", tokenStore.refreshToken())
        assertEquals(1, tokenStore.savedCount)
        val state = repository.authState.value
        assertTrue(state is AuthState.Authenticated)
        assertEquals("test@example.com", (state as AuthState.Authenticated).user.email)
    }

    @Test
    fun `login failure does not persist tokens nor change state`() = runTest {
        api.loginResult = Result.failure(HttpException(Response.error<Any>(401, errorBody())))

        val result = repository.login("nobody@example.com", "wrong")

        assertTrue(result is ApiResult.Failure)
        assertNull(tokenStore.accessToken())
        assertTrue(repository.authState.value is AuthState.Unknown)
    }

    @Test
    fun `register persists tokens and emits authenticated state`() = runTest {
        val result = repository.register("Ada", "ada@example.com", "secret123")

        assertTrue(result is ApiResult.Success)
        assertEquals(1, tokenStore.savedCount)
        assertTrue(repository.authState.value is AuthState.Authenticated)
    }

    @Test
    fun `bootstrap with valid token emits authenticated state`() = runTest {
        tokenStore.save("existing-access", "existing-refresh")

        repository.bootstrap()

        assertTrue(repository.authState.value is AuthState.Authenticated)
        assertEquals(1, api.meCalls)
    }

    @Test
    fun `bootstrap without token emits unauthenticated`() = runTest {
        repository.bootstrap()

        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertEquals(0, api.meCalls)
    }

    @Test
    fun `bootstrap clears tokens when me call fails`() = runTest {
        tokenStore.save("stale-access", "stale-refresh")
        api.meResult = Result.failure(HttpException(Response.error<Any>(401, errorBody())))

        repository.bootstrap()

        assertNull(tokenStore.accessToken())
        assertNull(tokenStore.refreshToken())
        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertEquals(1, tokenStore.clearedCount)
    }

    @Test
    fun `logout clears tokens and emits unauthenticated`() = runTest {
        tokenStore.save("a", "b")
        repository.login("test@example.com", "secret123")

        repository.logout()

        assertNull(tokenStore.accessToken())
        assertEquals(AuthState.Unauthenticated, repository.authState.value)
    }

    private fun errorBody() =
        "{\"detail\":\"x\"}".toResponseBody("application/json".toMediaTypeOrNull())
}
