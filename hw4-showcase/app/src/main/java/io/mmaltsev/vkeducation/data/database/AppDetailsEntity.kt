package io.mmaltsev.vkeducation.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import io.mmaltsev.vkeducation.domain.model.Category

@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey val id: String,
    val name: String,
    val developer: String,
    val category: Category,
    val ageRating: Int?,
    val size: Float?,
    val iconUrl: String,
    val screenshotUrlList: List<String>,
    val description: String,
    @ColumnInfo(defaultValue = "0") val isInWishlist: Boolean = false,
)
