package com.scrolltrack.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollTrackAppTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun startsOnDashboard() {
        composeRule.setContent { ScrollTrackApp() }
        composeRule.onNodeWithTag("screen_dashboard").assertIsDisplayed()
    }

    @Test
    fun navigatesToEveryTopLevelDestination() {
        composeRule.setContent { ScrollTrackApp() }
        Destination.topLevel.forEach { destination ->
            composeRule.onNodeWithTag("nav_${destination.route}").performClick()
            composeRule.onNodeWithTag("screen_${destination.route}").assertIsDisplayed()
        }
    }
}
