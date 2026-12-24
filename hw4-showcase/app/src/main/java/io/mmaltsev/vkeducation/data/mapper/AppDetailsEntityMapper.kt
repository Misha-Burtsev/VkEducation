package io.mmaltsev.vkeducation.data.mapper

import io.mmaltsev.vkeducation.data.database.AppDetailsEntity
import io.mmaltsev.vkeducation.domain.model.AppDetails

class AppDetailsEntityMapper {
    fun toDomain(entity: AppDetailsEntity): AppDetails = AppDetails(
        name = entity.name,
        developer = entity.developer,
        category = entity.category,
        ageRating = entity.ageRating,
        size = entity.size,
        iconUrl = entity.iconUrl,
        screenshotUrlList = entity.screenshotUrlList.toList(),
        description = entity.description,
        isInWishlist = entity.isInWishlist,
    )

    fun toEntity(id: String, details: AppDetails): AppDetailsEntity = AppDetailsEntity(
        id = id,
        name = details.name,
        developer = details.developer,
        category = details.category,
        ageRating = details.ageRating,
        size = details.size,
        iconUrl = details.iconUrl,
        screenshotUrlList = details.screenshotUrlList.toList(),
        description = details.description,
        isInWishlist = details.isInWishlist,
    )
}
