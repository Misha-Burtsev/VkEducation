package io.mmaltsev.vkeducation.presentation.appdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.mmaltsev.vkeducation.domain.model.App
import io.mmaltsev.vkeducation.domain.model.AppDetails
import io.mmaltsev.vkeducation.domain.model.CatalogApp
import io.mmaltsev.vkeducation.domain.repository.AppDetailsRepository
import io.mmaltsev.vkeducation.domain.repository.AppsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface InstallState {
    data object NotInstalled : InstallState
    data class Installing(val progress: Int) : InstallState
    data object Installed : InstallState
}

sealed interface AppDetailsUiState {
    data object Loading : AppDetailsUiState
    data object Error : AppDetailsUiState

    data class Content(
        val appDetails: AppDetails,
        val showcaseApps: List<App>,
        val descriptionExpanded: Boolean = false,
        val installState: InstallState = InstallState.NotInstalled,
        val wishlistUpdateFailed: Boolean = false,
    ) : AppDetailsUiState {
        val isInWishlist: Boolean get() = appDetails.isInWishlist
    }
}

class AppDetailsViewModel(
    private val app: CatalogApp,
    showcaseRepository: AppsRepository,
    private val repository: AppDetailsRepository,
) : ViewModel() {
    private val showcaseApps = showcaseRepository.getApps()
    private val _uiState = MutableStateFlow<AppDetailsUiState>(AppDetailsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var detailsJob: Job? = null
    private var installJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (detailsJob?.isActive == true) return
        _uiState.value = AppDetailsUiState.Loading
        detailsJob = viewModelScope.launch {
            try {
                repository.refreshAppDetails(app)
                repository.observeAppDetails(app.id).collect { details ->
                    _uiState.update { state ->
                        when (state) {
                            is AppDetailsUiState.Content -> state.copy(appDetails = details)
                            else -> AppDetailsUiState.Content(details, showcaseApps)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                installJob?.cancel()
                _uiState.value = AppDetailsUiState.Error
            }
        }
    }

    fun toggleWishlist() {
        if (_uiState.value !is AppDetailsUiState.Content) return
        viewModelScope.launch {
            try {
                repository.toggleWishlist(app.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateContent { it.copy(wishlistUpdateFailed = true) }
            }
        }
    }

    fun dismissWishlistError() {
        updateContent { it.copy(wishlistUpdateFailed = false) }
    }

    fun onInstallClick() {
        when ((_uiState.value as? AppDetailsUiState.Content)?.installState) {
            InstallState.NotInstalled -> {
                updateContent { it.copy(installState = InstallState.Installing(0)) }
                installJob = viewModelScope.launch { emulateInstall() }
            }
            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null
                updateContent { it.copy(installState = InstallState.NotInstalled) }
            }
            InstallState.Installed, null -> Unit
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 5..100 step 5) {
            delay(150)
            updateContent { it.copy(installState = InstallState.Installing(progress)) }
        }
        updateContent { it.copy(installState = InstallState.Installed) }
        installJob = null
    }

    fun expandDescription() {
        updateContent { it.copy(descriptionExpanded = true) }
    }

    private inline fun updateContent(transform: (AppDetailsUiState.Content) -> AppDetailsUiState.Content) {
        _uiState.update { if (it is AppDetailsUiState.Content) transform(it) else it }
    }
}
