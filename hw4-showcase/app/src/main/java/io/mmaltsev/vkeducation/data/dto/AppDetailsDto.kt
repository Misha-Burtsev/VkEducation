package io.mmaltsev.vkeducation.data.dto

data class AppDetailsDto(
    val name: String,
    val developer: String,
    val category: String,
    val ageRating: Int?,
    val size: Float?,
    val iconUrl: String,
    val screenshotUrlList: List<String>,
    val description: String,
)
