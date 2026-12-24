package io.mmaltsev.vkeducation.presentation.appdetails

import io.mmaltsev.vkeducation.domain.model.CatalogApp
import kotlinx.serialization.Serializable

@Serializable
data class AppDetailsRoute(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val iconUrl: String,
) {
    constructor(app: CatalogApp) : this(app.id, app.name, app.description, app.category, app.iconUrl)

    fun toCatalogApp() = CatalogApp(id, name, description, category, iconUrl)
}
