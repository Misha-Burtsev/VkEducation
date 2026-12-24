package io.mmaltsev.vkeducation.domain.repository

import io.mmaltsev.vkeducation.domain.model.AppDetails
import io.mmaltsev.vkeducation.domain.model.CatalogApp
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    suspend fun refreshAppDetails(app: CatalogApp)
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
}
