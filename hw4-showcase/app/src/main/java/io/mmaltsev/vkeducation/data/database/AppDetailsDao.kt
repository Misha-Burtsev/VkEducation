package io.mmaltsev.vkeducation.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AppDetailsDao {
    @Query("SELECT * FROM app_details WHERE id = :id")
    abstract fun observeAppDetails(id: String): Flow<AppDetailsEntity?>

    @Query("UPDATE app_details SET isInWishlist = NOT isInWishlist WHERE id = :id")
    abstract suspend fun toggleWishlist(id: String)

    @Query("SELECT isInWishlist FROM app_details WHERE id = :id")
    protected abstract suspend fun getWishlistStatus(id: String): Boolean?

    @Upsert
    protected abstract suspend fun upsert(details: AppDetailsEntity)

    @Transaction
    open suspend fun saveAppDetails(details: AppDetailsEntity) {
        val wishlistStatus = getWishlistStatus(details.id) ?: details.isInWishlist
        upsert(details.copy(isInWishlist = wishlistStatus))
    }
}
