package io.mmaltsev.vkeducation.presentation.appdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import io.mmaltsev.vkeducation.R

@Composable
internal fun ScreenshotViewer(
    screenshotUrl: String,
    index: Int,
    count: Int,
    onIndexChange: (Int) -> Unit,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .safeDrawingPadding()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.screenshot_position, index + 1, count),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onClose) {
                    Text(stringResource(R.string.screenshot_close), color = Color.White)
                }
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                var loadFailed by remember(screenshotUrl) { mutableStateOf(false) }
                if (loadFailed) {
                    Text(
                        text = stringResource(R.string.screenshot_load_error),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    AsyncImage(
                        model = screenshotUrl,
                        contentDescription = stringResource(R.string.screenshot_description, index + 1, count),
                        contentScale = ContentScale.Fit,
                        onError = { loadFailed = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            val navigationColors = ButtonDefaults.buttonColors(
                disabledContainerColor = Color.White.copy(alpha = 0.15f),
                disabledContentColor = Color.White.copy(alpha = 0.6f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                Button(
                    onClick = { onIndexChange(index - 1) },
                    colors = navigationColors,
                    enabled = index > 0,
                ) {
                    Text(stringResource(R.string.screenshot_previous))
                }
                Button(
                    onClick = { onIndexChange(index + 1) },
                    colors = navigationColors,
                    enabled = index < count - 1,
                ) {
                    Text(stringResource(R.string.screenshot_next))
                }
            }
        }
    }
}
