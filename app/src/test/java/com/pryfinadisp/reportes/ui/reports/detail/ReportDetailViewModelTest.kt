package com.pryfinadisp.reportes.ui.reports.detail

import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.fake.FakeReportsRepository
import com.pryfinadisp.reportes.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `load fetches report and updates state`() = runTest {
        val repository = FakeReportsRepository().apply {
            getResult = ApiResult.Success(FakeReportsRepository.sampleReport(id = 42, title = "el bache"))
        }
        val viewModel = ReportDetailViewModel(repository, reportId = 42)

        viewModel.load()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.loading)
        assertNotNull(state.report)
        assertEquals(42, state.report?.id)
        assertEquals("el bache", state.report?.title)
        assertNull(state.error)
    }

    @Test
    fun `load surfaces error when repository fails`() = runTest {
        val repository = FakeReportsRepository().apply {
            getResult = FakeReportsRepository.failureReport("no encontrado")
        }
        val viewModel = ReportDetailViewModel(repository, reportId = 7)

        viewModel.load()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.loading)
        assertNull(state.report)
        assertEquals("no encontrado", state.error)
    }
}
