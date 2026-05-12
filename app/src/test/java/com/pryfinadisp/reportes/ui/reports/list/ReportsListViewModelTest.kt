package com.pryfinadisp.reportes.ui.reports.list

import com.pryfinadisp.reportes.fake.FakeAuthRepository
import com.pryfinadisp.reportes.fake.FakeReportsRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `refresh populates reports on success`() = runTest {
        val reports = FakeReportsRepository().apply {
            listResult = com.pryfinadisp.reportes.core.network.ApiResult.Success(
                listOf(
                    FakeReportsRepository.sampleReport(id = 1, title = "uno"),
                    FakeReportsRepository.sampleReport(id = 2, title = "dos"),
                )
            )
        }
        val viewModel = ReportsListViewModel(reports, FakeAuthRepository())

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.loading)
        assertEquals(2, state.reports.size)
        assertNull(state.error)
        assertEquals(1, reports.listCalls)
    }

    @Test
    fun `refresh surfaces error on failure`() = runTest {
        val reports = FakeReportsRepository().apply {
            listResult = FakeReportsRepository.failureList("sin red")
        }
        val viewModel = ReportsListViewModel(reports, FakeAuthRepository())

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.loading)
        assertTrue(state.reports.isEmpty())
        assertEquals("sin red", state.error)
    }

    @Test
    fun `logout delegates to auth repository`() = runTest {
        val authRepository = FakeAuthRepository()
        val viewModel = ReportsListViewModel(FakeReportsRepository(), authRepository)

        viewModel.logout()
        advanceUntilIdle()

        assertEquals(1, authRepository.logoutCalls)
    }
}
