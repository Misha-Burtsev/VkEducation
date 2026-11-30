package io.mmaltsev.vkeducation.data.repository

import io.mmaltsev.vkeducation.data.database.AppDetailsDao
import io.mmaltsev.vkeducation.data.mapper.AppDetailsEntityMapper
import io.mmaltsev.vkeducation.domain.model.AppDetails
import io.mmaltsev.vkeducation.domain.model.CatalogApp
import io.mmaltsev.vkeducation.domain.model.Category
import io.mmaltsev.vkeducation.domain.repository.AppDetailsRepository
import io.mmaltsev.vkeducation.domain.repository.AppsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl(
    private val dao: AppDetailsDao,
    private val mapper: AppDetailsEntityMapper,
    private val localApps: AppsRepository,
) : AppDetailsRepository {
    override suspend fun refreshAppDetails(app: CatalogApp) {
        val demo = localApps.getAppDetails().takeIf { it.name == app.name }
        val localApp = localApps.getApps().firstOrNull { it.name == app.name }
        val details = AppDetails(
            name = app.name,
            developer = demo?.developer ?: localApp?.developer.orEmpty(),
            category = demo?.category ?: localApp?.category ?: when {
                app.category.equals("games", ignoreCase = true) -> Category.GAME
                app.category.equals("game", ignoreCase = true) -> Category.GAME
                app.category.equals("игры", ignoreCase = true) -> Category.GAME
                else -> Category.APP
            },
            ageRating = demo?.ageRating,
            size = demo?.size,
            iconUrl = app.iconUrl.ifBlank { demo?.iconUrl ?: localApp?.iconUrl.orEmpty() },
            screenshotUrlList = demo?.screenshotUrlList.orEmpty(),
            description = app.description.ifBlank { demo?.description.orEmpty() },
        )
        dao.saveAppDetails(mapper.toEntity(app.id, details))
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> =
        dao.observeAppDetails(id).filterNotNull().distinctUntilChanged().map(mapper::toDomain)

    override suspend fun toggleWishlist(id: String) {
        dao.toggleWishlist(id)
    }
}
