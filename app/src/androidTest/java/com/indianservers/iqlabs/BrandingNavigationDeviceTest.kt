package com.indianservers.iqlabs

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.indianservers.iqlabs.ui.branding.*
import org.junit.Rule
import org.junit.Test

class BrandingNavigationDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun credit() {
        compose.onNodeWithText(INDIAN_SERVERS_CREDIT).assertIsDisplayed()
        compose.onNodeWithText(INDIAN_SERVERS_WEBSITE).assertIsDisplayed()
    }
    private fun screenshot(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.takeScreenshot()?.let { bitmap ->
            instrumentation.targetContext.openFileOutput("branding-$name.png", 0).use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    @Test fun brandingSurvivesRealNavigationGameplayAndActivityRecreation() {
        compose.waitUntil(10000) {
            runCatching {
                compose.onAllNodesWithText(INDIAN_SERVERS_CREDIT).fetchSemanticsNodes().isNotEmpty() &&
                    compose.onAllNodesWithContentDescription("IQ Labs cinematic introduction").fetchSemanticsNodes().isEmpty()
            }.getOrDefault(false)
        }
        if (compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithText("Skip").performClick()
        credit(); screenshot("home")
        compose.onNodeWithText("Games").performClick()
        credit(); screenshot("catalogue")
        compose.onAllNodesWithText("Arrow Escape")[0].performTouchInput { click() }
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText("Begin your journey") or hasText("Continue · Level", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        credit()
        compose.onNode(hasText("Begin your journey") or hasText("Continue · Level", substring = true)).performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithContentDescription("Puzzle board").fetchSemanticsNodes().isNotEmpty() }
        credit(); screenshot("arrow-game")
        compose.onNodeWithText("‹ Back").performClick()
        compose.onNodeWithText("‹ Back").performClick()
        compose.onNodeWithText("Settings").performClick()
        credit(); screenshot("settings")
        compose.mainClock.autoAdvance = false
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10000) {
            runCatching {
                compose.onAllNodesWithText(INDIAN_SERVERS_CREDIT).fetchSemanticsNodes().isNotEmpty() &&
                    compose.onAllNodesWithContentDescription("IQ Labs cinematic introduction").fetchSemanticsNodes().isEmpty()
            }.getOrDefault(false)
        }
        compose.onNodeWithContentDescription("IQ Labs cinematic introduction").assertDoesNotExist()
        credit()
    }
}
