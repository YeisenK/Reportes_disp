package com.pryfinadisp.reportes.ui.reports.create

import android.net.Uri
import com.pryfinadisp.reportes.core.location.LatLng
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.fake.FakeLocationProvider
import com.pryfinadisp.reportes.fake.FakeReportsRepository
import com.pryfinadisp.reportes.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

private const val TITLE_MSG = "falta título"
private const val DESCRIPTION_MSG = "falta descripción"
private const val PHOTO_MSG = "falta foto"
private const val LOCATION_MSG = "falta ubicación"

@OptIn(ExperimentalCoroutinesApi::class)
class CreateReportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun stubUri(): Uri = Mockito.mock(Uri::class.java)

    @Test
    fun `submit without title surfaces title error`() = runTest {
        val viewModel = CreateReportViewModel(FakeReportsRepository(), FakeLocationProvider())

        viewModel.onPhotoTaken(stubUri())
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)

        assertEquals(TITLE_MSG, viewModel.state.value.error)
    }

    @Test
    fun `submit without description surfaces description error`() = runTest {
        val viewModel = CreateReportViewModel(FakeReportsRepository(), FakeLocationProvider())

        viewModel.onTitleChange("Bache")
        viewModel.onPhotoTaken(stubUri())
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)

        assertEquals(DESCRIPTION_MSG, viewModel.state.value.error)
    }

    @Test
    fun `submit without photo surfaces photo error`() = runTest {
        val viewModel = CreateReportViewModel(FakeReportsRepository(), FakeLocationProvider())

        viewModel.onTitleChange("Bache")
        viewModel.onDescriptionChange("Hueco en la calle")
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)

        assertEquals(PHOTO_MSG, viewModel.state.value.error)
    }

    @Test
    fun `submit without location surfaces location error`() = runTest {
        val location = FakeLocationProvider(location = null)
        val viewModel = CreateReportViewModel(FakeReportsRepository(), location)

        viewModel.onTitleChange("Bache")
        viewModel.onDescriptionChange("Hueco en la calle")
        viewModel.onPhotoTaken(stubUri())
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)

        assertEquals(LOCATION_MSG, viewModel.state.value.error)
    }

    @Test
    fun `submit calls repository when all inputs are valid`() = runTest {
        val repository = FakeReportsRepository().apply {
            createResult = ApiResult.Success(FakeReportsRepository.sampleReport(id = 99))
        }
        val viewModel = CreateReportViewModel(repository, FakeLocationProvider(location = LatLng(1.0, 2.0)))

        viewModel.onTitleChange("Bache")
        viewModel.onDescriptionChange("Hueco en la calle")
        viewModel.onPhotoTaken(stubUri())
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(1, repository.createCalls)
        assertTrue(state.success)
        assertFalse(state.submitting)
        assertNull(state.error)
    }

    @Test
    fun `submit surfaces repository failure`() = runTest {
        val repository = FakeReportsRepository().apply {
            createResult = FakeReportsRepository.failureReport("server error")
        }
        val viewModel = CreateReportViewModel(repository, FakeLocationProvider())

        viewModel.onTitleChange("Bache")
        viewModel.onDescriptionChange("Hueco en la calle")
        viewModel.onPhotoTaken(stubUri())
        viewModel.refreshLocation()
        advanceUntilIdle()

        viewModel.submit(TITLE_MSG, DESCRIPTION_MSG, PHOTO_MSG, LOCATION_MSG)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.success)
        assertEquals("server error", state.error)
    }

    @Test
    fun `refreshLocation updates state with provider value`() = runTest {
        val location = FakeLocationProvider(location = LatLng(10.0, 20.0))
        val viewModel = CreateReportViewModel(FakeReportsRepository(), location)

        viewModel.refreshLocation()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.locationLoading)
        assertNotNull(state.location)
        assertEquals(10.0, state.location?.latitude!!, 0.0001)
    }
}
