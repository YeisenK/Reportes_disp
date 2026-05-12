package com.pryfinadisp.reportes.data.reports

import kotlinx.serialization.Serializable

@Serializable
data class ReportDto(
    val id: Int,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val photo_url: String,
    val created_at: String,
    val user_id: Int,
)
