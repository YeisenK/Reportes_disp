package com.pryfinadisp.reportes.data.reports

import android.content.Context
import android.net.Uri
import com.pryfinadisp.reportes.core.network.ApiResult
import com.pryfinadisp.reportes.core.network.apiCall
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

interface ReportsRepository {
    suspend fun list(): ApiResult<List<ReportDto>>
    suspend fun get(id: Int): ApiResult<ReportDto>
    suspend fun create(
        title: String,
        description: String,
        latitude: Double,
        longitude: Double,
        photoUri: Uri,
    ): ApiResult<ReportDto>
}

class DefaultReportsRepository(
    private val api: ReportsApi,
    private val context: Context,
) : ReportsRepository {

    override suspend fun list(): ApiResult<List<ReportDto>> = apiCall { api.list() }

    override suspend fun get(id: Int): ApiResult<ReportDto> = apiCall { api.get(id) }

    override suspend fun create(
        title: String,
        description: String,
        latitude: Double,
        longitude: Double,
        photoUri: Uri,
    ): ApiResult<ReportDto> = apiCall {
        api.create(
            title = title.toPlainPart(),
            description = description.toPlainPart(),
            latitude = latitude.toString().toPlainPart(),
            longitude = longitude.toString().toPlainPart(),
            photo = photoPart(photoUri),
        )
    }

    private fun photoPart(uri: Uri): MultipartBody.Part {
        val mediaType = "image/jpeg".toMediaTypeOrNull()
        val body: RequestBody = when (uri.scheme) {
            "file" -> File(requireNotNull(uri.path)).asRequestBody(mediaType)
            else -> {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("No se pudo leer la foto")
                bytes.toRequestBody(mediaType, 0, bytes.size)
            }
        }
        val filename = uri.lastPathSegment?.substringAfterLast('/') ?: "photo.jpg"
        return MultipartBody.Part.createFormData("photo", filename, body)
    }

    private fun String.toPlainPart(): RequestBody = toRequestBody("text/plain".toMediaTypeOrNull())
}
