package com.pryfinadisp.reportes.data.reports

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ReportsApi {

    @GET("reports")
    suspend fun list(): List<ReportDto>

    @GET("reports/{id}")
    suspend fun get(@Path("id") id: Int): ReportDto

    @Multipart
    @POST("reports")
    suspend fun create(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part photo: MultipartBody.Part,
    ): ReportDto
}
