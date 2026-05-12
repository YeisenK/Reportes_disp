package com.pryfinadisp.reportes.fake

import android.net.Uri
import com.pryfinadisp.reportes.core.network.ApiError
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.data.reports.ReportDto
import com.pryfinadisp.reportes.data.reports.ReportsRepository

class FakeReportsRepository : ReportsRepository {

    var listResult: ApiResult<List<ReportDto>> = ApiResult.Success(emptyList())
    var getResult: ApiResult<ReportDto> = ApiResult.Success(sampleReport(id = 1))
    var createResult: ApiResult<ReportDto> = ApiResult.Success(sampleReport(id = 1))

    var listCalls = 0
    var getCalls = 0
    var createCalls = 0

    override suspend fun list(): ApiResult<List<ReportDto>> {
        listCalls++
        return listResult
    }

    override suspend fun get(id: Int): ApiResult<ReportDto> {
        getCalls++
        return getResult
    }

    override suspend fun create(
        title: String,
        description: String,
        latitude: Double,
        longitude: Double,
        photoUri: Uri,
    ): ApiResult<ReportDto> {
        createCalls++
        return createResult
    }

    companion object {
        fun sampleReport(
            id: Int = 1,
            title: String = "Bache",
            description: String = "Hueco",
            latitude: Double = 19.4326,
            longitude: Double = -99.1332,
        ) = ReportDto(
            id = id,
            title = title,
            description = description,
            latitude = latitude,
            longitude = longitude,
            photo_url = "http://example.com/uploads/$id.jpg",
            created_at = "2026-01-01T00:00:00",
            user_id = 1,
        )

        fun failureReport(message: String = "fail"): ApiResult<ReportDto> =
            ApiResult.Failure(ApiError.Unknown(message))

        fun failureList(message: String = "fail"): ApiResult<List<ReportDto>> =
            ApiResult.Failure(ApiError.Unknown(message))
    }
}
