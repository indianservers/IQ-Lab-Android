package com.indianservers.iqlabs

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.indianservers.iqlabs.ui.branding.*
import com.indianservers.iqlabs.ui.theme.IQLabsTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class BrandingDeviceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun creditAndWebsiteRemainVisibleAcrossPageChanges() {
        val page = mutableStateOf("Home")
        compose.setContent { IQLabsTheme { BrandedAppFrame { Text(page.value) } } }
        listOf("Home", "Games", "Arrow Escape", "Connect Colours", "Results", "Settings").forEach { name ->
            compose.runOnIdle { page.value = name }
            compose.onNodeWithText(name).assertIsDisplayed()
            compose.onNodeWithText(INDIAN_SERVERS_CREDIT).assertIsDisplayed()
            compose.onNodeWithText(INDIAN_SERVERS_WEBSITE).assertIsDisplayed()
        }
    }

    @Test fun splashCompletesOnceAfterOneAndAHalfSeconds() {
        compose.mainClock.autoAdvance = false
        val started = compose.mainClock.currentTime
        var elapsed = 0L
        var completions = 0
        compose.setContent {
            IQLabsTheme {
                var intro by remember { mutableStateOf(true) }
                if (intro) CinematicSplash(reducedMotion = false, onFinished = {
                    elapsed = compose.mainClock.currentTime - started
                    completions++; intro = false
                }) else BrandedAppFrame { Text("Ready to play") }
            }
        }
        compose.mainClock.advanceTimeBy(1400)
        compose.runOnIdle { assertEquals(0, completions) }
        compose.mainClock.advanceTimeBy(200)
        compose.waitForIdle()
        assertEquals(1, completions)
        assertTrue("Intro finished too early: $elapsed ms", elapsed >= 1500)
        assertTrue("Intro exceeded its animation window: $elapsed ms", elapsed < 1700)
        compose.onNodeWithText("Ready to play").assertIsDisplayed()
        compose.onNodeWithText(INDIAN_SERVERS_CREDIT).assertIsDisplayed()
        compose.onNodeWithContentDescription("IQ Labs cinematic introduction").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, completions) }
    }

    @Test fun reducedMotionStillShowsTheCreditAndFinishes() {
        var completed = false
        compose.setContent { IQLabsTheme { CinematicSplash(true) { completed = true } } }
        compose.onNodeWithText(INDIAN_SERVERS_CREDIT).assertIsDisplayed()
        compose.onNodeWithText(INDIAN_SERVERS_WEBSITE).assertIsDisplayed()
        compose.waitUntil(5000) { completed }
    }
}
