package io.mmaltsev.vkeducation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.mmaltsev.vkeducation.data.dto.AppDto
import io.mmaltsev.vkeducation.data.dto.AppDetailsDto
import io.mmaltsev.vkeducation.data.mapper.AppMapper
import io.mmaltsev.vkeducation.data.repository.LocalAppsRepository
import io.mmaltsev.vkeducation.data.source.LocalAppsDataSource
import io.mmaltsev.vkeducation.domain.model.App
import io.mmaltsev.vkeducation.domain.model.AppDetails
import io.mmaltsev.vkeducation.domain.model.CatalogApp
import io.mmaltsev.vkeducation.domain.model.Category
import io.mmaltsev.vkeducation.domain.repository.AppDetailsRepository
import io.mmaltsev.vkeducation.domain.repository.AppsRepository
import io.mmaltsev.vkeducation.presentation.appdetails.AppDetailsUiState
import io.mmaltsev.vkeducation.presentation.appdetails.AppDetailsViewModel
import io.mmaltsev.vkeducation.presentation.appdetails.InstallState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Test

class ArchitectureTest {
    private val mapper = AppMapper()

    @Test
    fun appDtoIsMappedWithBothCategories() {
        for ((raw, category) in listOf("app" to Category.APP, "game" to Category.GAME)) {
            assertEquals(
                App("Name", "Developer", category, "icon"),
                mapper.toDomain(AppDto("Name", "Developer", raw, "icon")),
            )
        }
    }

    @Test
    fun detailsDtoIsMappedWithoutLosingFieldsOrSharingMutableScreenshots() {
        val screenshots = mutableListOf("first", "second")
        val actual = mapper.toDomain(
            AppDetailsDto("Game", "Studio", "game", 16, 42.5f, "icon", screenshots, "Description")
        )
        screenshots.clear()
        assertEquals(
            AppDetails("Game", "Studio", Category.GAME, 16, 42.5f, "icon", listOf("first", "second"), "Description"),
            actual,
        )
    }

    @Test(expected = IllegalStateException::class)
    fun invalidCategoryIsNotSilentlyPresentedAsAnApp() {
        mapper.toDomain(AppDto("Name", "Developer", "unknown", "icon"))
    }

    @Test
    fun repositoryReturnsTheExistingCatalogAndDetailsAsDomainModels() {
        val repository: AppsRepository = LocalAppsRepository(LocalAppsDataSource(), mapper)
        val apps = repository.getApps()
        assertEquals(9, apps.size)
        assertEquals("QuickNote", apps.first().name)
        assertEquals(3, apps.count { it.category == Category.GAME })
        val details = repository.getAppDetails()
        assertEquals("VK Play", details.developer)
        assertEquals(Category.GAME, details.category)
        assertEquals(4, details.screenshotUrlList.size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun wishlistEmissionPreservesExpandedDescriptionAndInstallation() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        val repository = LocalAppsRepository(LocalAppsDataSource(), mapper)
        val details = repository.getAppDetails()
        val app = CatalogApp("app-1", details.name, details.description, "game", details.iconUrl)
        val updates = MutableStateFlow(details)
        val detailsRepository = object : AppDetailsRepository {
            override suspend fun refreshAppDetails(app: CatalogApp) = Unit
            override fun observeAppDetails(id: String) = updates
            override suspend fun toggleWishlist(id: String) {
                assertEquals(app.id, id)
                updates.value = updates.value.copy(isInWishlist = !updates.value.isInWishlist)
            }
        }
        val store = ViewModelStore()
        try {
            val factory = viewModelFactory {
                initializer { AppDetailsViewModel(app, repository, detailsRepository) }
            }
            val viewModel = ViewModelProvider.create(store, factory)[AppDetailsViewModel::class]
            runCurrent()
            val initial = viewModel.uiState.value as AppDetailsUiState.Content
            assertEquals(details, initial.appDetails)
            assertEquals(repository.getApps(), initial.showcaseApps)
            assertFalse(initial.isInWishlist)

            viewModel.expandDescription()
            viewModel.onInstallClick()
            viewModel.toggleWishlist()
            runCurrent()

            assertEquals(
                initial.copy(
                    appDetails = details.copy(isInWishlist = true),
                    descriptionExpanded = true,
                    installState = InstallState.Installing(0),
                ),
                viewModel.uiState.value,
            )
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
