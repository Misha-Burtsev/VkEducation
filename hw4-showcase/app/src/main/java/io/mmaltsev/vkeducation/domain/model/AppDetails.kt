package io.mmaltsev.vkeducation.domain.model

data class AppDetails(
    val name: String,
    val developer: String,
    val category: Category,
    val ageRating: Int?,
    val size: Float?,
    val iconUrl: String,
    val screenshotUrlList: List<String>,
    val description: String,
    val isInWishlist: Boolean = false,
)
