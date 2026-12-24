package io.mmaltsev.vkeducation.presentation.appdetails

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.mmaltsev.vkeducation.R
import io.mmaltsev.vkeducation.domain.model.App

@Composable
fun AppDetailsScreen(
    uiState: AppDetailsUiState,
    onRetry: () -> Unit,
    onWishlistClick: () -> Unit,
    onWishlistErrorDismissed: () -> Unit,
    onInstallClick: () -> Unit,
    onReadMoreClick: () -> Unit,
    onBackClick: () -> Unit,
    onShowcaseAppClick: (App) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val underDevelopmentText = stringResource(R.string.under_developement)

    val wishlistError = stringResource(R.string.wishlist_update_error)
    val content = uiState as? AppDetailsUiState.Content
    LaunchedEffect(content?.wishlistUpdateFailed) {
        if (content?.wishlistUpdateFailed == true) {
            Toast.makeText(context, wishlistError, Toast.LENGTH_SHORT).show()
            onWishlistErrorDismissed()
        }
    }

    Column(modifier.verticalScroll(rememberScrollState())) {
        Toolbar(
            isInWishlist = content?.isInWishlist,
            onWishlistClick = onWishlistClick,
            onBackClick = onBackClick,
            onShareClick = {
                Toast.makeText(context, underDevelopmentText, Toast.LENGTH_SHORT).show()
            },
        )
        if (content == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                when (uiState) {
                    AppDetailsUiState.Loading -> CircularProgressIndicator()
                    AppDetailsUiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.app_details_load_error))
                        Button(onClick = onRetry) { Text(stringResource(R.string.app_details_retry)) }
                    }
                    is AppDetailsUiState.Content -> Unit
                }
            }
            return@Column
        }

        val appDetails = content.appDetails
        Spacer(Modifier.height(8.dp))
        AppDetailsHeader(
            appDetails = appDetails,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(16.dp))
        InstallButton(
            installState = content.installState,
            onClick = onInstallClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))
        val screenshots = appDetails.screenshotUrlList
        if (screenshots.isNotEmpty()) {
            var selectedIndex by rememberSaveable(screenshots) { mutableStateOf<Int?>(null) }
            ScreenshotsList(
                screenshotUrlList = screenshots,
                onScreenshotClick = { selectedIndex = it },
                contentPadding = PaddingValues(horizontal = 16.dp),
            )
            selectedIndex?.takeIf { it in screenshots.indices }?.let { index ->
                ScreenshotViewer(
                    screenshotUrl = screenshots[index],
                    index = index,
                    count = screenshots.size,
                    onIndexChange = { selectedIndex = it },
                    onClose = { selectedIndex = null },
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        AppDescription(
            description = appDetails.description,
            expanded = content.descriptionExpanded,
            onReadMoreClick = onReadMoreClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Spacer(Modifier.height(12.dp))
        if (appDetails.developer.isNotBlank()) {
            Developer(
                name = appDetails.developer,
                onClick = {
                    Toast.makeText(context, underDevelopmentText, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        Showcase(
            apps = content.showcaseApps,
            onAppClick = onShowcaseAppClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
