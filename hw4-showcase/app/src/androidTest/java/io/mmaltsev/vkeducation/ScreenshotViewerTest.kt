package io.mmaltsev.vkeducation

import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import io.mmaltsev.vkeducation.data.mapper.AppMapper
import io.mmaltsev.vkeducation.data.repository.LocalAppsRepository
import io.mmaltsev.vkeducation.data.source.LocalAppsDataSource
import io.mmaltsev.vkeducation.presentation.appdetails.AppDetailsScreen
import io.mmaltsev.vkeducation.presentation.appdetails.AppDetailsUiState
import io.mmaltsev.vkeducation.presentation.theme.VkEducationTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotViewerTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val automation = instrumentation.uiAutomation
    private val image = "android.resource://${context.packageName}/${R.mipmap.ic_launcher}"
    private val previous = context.getString(R.string.screenshot_previous)
    private val next = context.getString(R.string.screenshot_next)
    private val close = context.getString(R.string.screenshot_close)
    private val errorMessage = context.getString(R.string.screenshot_load_error)

    @Test
    fun emptyListHidesScreenshots() = withCard(emptyList()) {
        await(context.getString(R.string.app_details_read_more))
        assertNull(find(context.getString(R.string.app_details_screenshots)))
    }

    @Test
    fun singleImageDisablesBothDirections() = withCard(listOf(image)) {
        tap(thumbnail(1, 1))
        await(position(1, 1))
        automation.waitForIdle(300, 5_000)
        assertNull(find(errorMessage))
        assertFalse(await(previous).parent.isEnabled)
        assertFalse(await(next).parent.isEnabled)
        tap(close)
        await(thumbnail(1, 1))
    }

    @Test
    fun opensSecondImageAndReturnsToSamePage() = withCard(List(4) { image }) {
        val bounds = Rect()
        await(thumbnail(1, 4)).getBoundsInScreen(bounds)
        val y = bounds.centerY()
        input("swipe ${bounds.right - 50} $y ${bounds.left + 50} $y 250")
        await(thumbnail(2, 4)) { node ->
            val current = Rect()
            node.getBoundsInScreen(current)
            current == bounds
        }
        tap(thumbnail(2, 4))
        await(position(2, 4))
        assertTrue(await(previous).parent.isEnabled)
        assertTrue(await(next).parent.isEnabled)
        input("swipe ${bounds.right - 50} $y ${bounds.left + 50} $y 250")
        automation.waitForIdle(300, 5_000)
        await(position(2, 4))
        tap(previous)
        await(position(1, 4))
        assertFalse(await(previous).parent.isEnabled)
        for (number in 2..4) {
            tap(next)
            await(position(number, 4))
        }
        assertFalse(await(next).parent.isEnabled)
        input("keyevent KEYCODE_BACK")
        automation.waitForIdle(300, 5_000)
        tap(thumbnail(2, 4))
        await(position(2, 4))
        tap(close)
        await(thumbnail(2, 4))
    }

    @Test
    fun failedImageCanBeSkippedOrClosed() = withCard(listOf("file:///missing.png", image)) {
        tap(thumbnail(1, 2))
        await(errorMessage)
        tap(next)
        await(position(2, 2))
        automation.waitForIdle(300, 5_000)
        assertNull(find(errorMessage))
        tap(previous)
        await(errorMessage)
        tap(close)
        await(thumbnail(1, 2))
    }

    private fun position(number: Int, count: Int) =
        context.getString(R.string.screenshot_position, number, count)

    private fun thumbnail(number: Int, count: Int) =
        context.getString(R.string.screenshot_description, number, count)

    private fun input(command: String) {
        val descriptor = automation.executeShellCommand("input $command")
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    private fun tap(label: String) {
        val bounds = Rect()
        await(label).getBoundsInScreen(bounds)
        input("tap ${bounds.centerX()} ${bounds.centerY()}")
    }

    private fun await(
        label: String,
        ready: (AccessibilityNodeInfo) -> Boolean = { true },
    ): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10_000
        do {
            find(label)?.takeIf(ready)?.let { return it }
            SystemClock.sleep(50)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Не найден элемент «$label»")
    }

    private fun find(label: String, node: AccessibilityNodeInfo? = automation.rootInActiveWindow): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.contentDescription?.toString() == label) return node
        if (node.text?.toString() == label) return node
        return (0 until node.childCount).firstNotNullOfOrNull { find(label, node.getChild(it)) }
    }

    private fun withCard(urls: List<String>, check: () -> Unit) {
        val details = LocalAppsRepository(LocalAppsDataSource(), AppMapper()).getAppDetails()
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    VkEducationTheme {
                        AppDetailsScreen(
                            uiState = AppDetailsUiState.Content(
                                appDetails = details.copy(screenshotUrlList = urls, iconUrl = image),
                                showcaseApps = emptyList(),
                            ),
                            onRetry = {},
                            onWishlistClick = {},
                            onWishlistErrorDismissed = {},
                            onInstallClick = {},
                            onReadMoreClick = {},
                            onBackClick = {},
                            onShowcaseAppClick = {},
                            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                        )
                    }
                }
            }
            check()
        }
    }
}
