package io.mmaltsev.vkeducation

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import io.mmaltsev.vkeducation.presentation.appdetails.Toolbar
import io.mmaltsev.vkeducation.presentation.theme.VkEducationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 30)
class WishlistToolbarTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun heartExposesBothActionsAndStatesToAccessibility() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    var saved by remember { mutableStateOf(false) }
                    VkEducationTheme {
                        Toolbar(
                            isInWishlist = saved,
                            onWishlistClick = { saved = !saved },
                            onBackClick = {},
                            onShareClick = {},
                        )
                    }
                }
            }

            val add = awaitButton(context.getString(R.string.wishlist_add))
            assertTrue(add.isCheckable)
            assertFalse(add.isChecked)
            assertEquals(context.getString(R.string.wishlist_not_added), add.stateDescription.toString())
            assertTrue(add.performAction(AccessibilityNodeInfo.ACTION_CLICK))

            val remove = awaitButton(context.getString(R.string.wishlist_remove))
            assertTrue(remove.isChecked)
            assertEquals(context.getString(R.string.wishlist_added), remove.stateDescription.toString())
            assertTrue(remove.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            assertFalse(awaitButton(context.getString(R.string.wishlist_add)).isChecked)
        }
    }

    private fun awaitButton(label: String): AccessibilityNodeInfo {
        val automation = instrumentation.uiAutomation
        val deadline = SystemClock.uptimeMillis() + 5_000
        do {
            val button = findButton(automation.rootInActiveWindow, label)
            if (button != null) return button
            SystemClock.sleep(50)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Wishlist button with description '$label' did not appear")
    }

    private fun findButton(node: AccessibilityNodeInfo?, label: String): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.contentDescription?.toString() == label && node.isClickable) return node
        return (0 until node.childCount).firstNotNullOfOrNull { findButton(node.getChild(it), label) }
    }
}
