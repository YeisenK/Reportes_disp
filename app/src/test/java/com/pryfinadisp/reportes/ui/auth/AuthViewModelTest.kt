package com.pryfinadisp.reportes.ui.auth

import com.pryfinadisp.reportes.fake.FakeAuthRepository
import com.pryfinadisp.reportes.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private const val INVALID_MSG = "completa todos los campos"
private const val SHORT_MSG = "muy corta"

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login with empty fields surfaces validation error`() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = AuthViewModel(repository)

        viewModel.login(INVALID_MSG, SHORT_MSG)

        assertEquals(INVALID_MSG, viewModel.state.value.error)
        assertFalse(viewModel.state.value.success)
        assertEquals(0, repository.loginCalls)
    }

    @Test
    fun `login with short password surfaces short password error`() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = AuthViewModel(repository)

        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("123")
        viewModel.login(INVALID_MSG, SHORT_MSG)

        assertEquals(SHORT_MSG, viewModel.state.value.error)
        assertEquals(0, repository.loginCalls)
    }

    @Test
    fun `login success flips success flag and clears error`() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = AuthViewModel(repository)

        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.login(INVALID_MSG, SHORT_MSG)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.success)
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals(1, repository.loginCalls)
    }

    @Test
    fun `login failure surfaces error message`() = runTest {
        val repository = FakeAuthRepository().apply {
            loginResult = FakeAuthRepository.failure("credenciales inválidas")
        }
        val viewModel = AuthViewModel(repository)

        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.login(INVALID_MSG, SHORT_MSG)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("credenciales inválidas", state.error)
        assertFalse(state.success)
        assertFalse(state.loading)
    }

    @Test
    fun `register success flips success flag`() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = AuthViewModel(repository)

        viewModel.onNameChange("Ada")
        viewModel.onEmailChange("ada@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.register(INVALID_MSG, SHORT_MSG)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.success)
        assertEquals(1, repository.registerCalls)
    }

    @Test
    fun `consumeSuccess resets success flag`() = runTest {
        val repository = FakeAuthRepository()
        val viewModel = AuthViewModel(repository)

        viewModel.onEmailChange("a@b.com")
        viewModel.onPasswordChange("secret123")
        viewModel.login(INVALID_MSG, SHORT_MSG)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.success)

        viewModel.consumeSuccess()

        assertFalse(viewModel.state.value.success)
    }
}
