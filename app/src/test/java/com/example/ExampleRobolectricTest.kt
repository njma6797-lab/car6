package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.FirebaseSafeBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read app name and dynamic database id`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Callix", appName)
        assertTrue(FirebaseSafeBridge.resolveDatabaseId(context).isNotBlank())
    }

    @Test
    fun `cuj navigate tabs open chat and send message`() {
        composeRule.setContent {
            CallixRootApp(skipSplashForTest = true)
        }
        composeRule.waitForIdle()

        // If AuthScreen is shown (when Firebase is present in local workspace), enter offline demo mode
        val demoNodes = composeRule.onAllNodes(
            androidx.compose.ui.test.hasTestTag("offline_demo_button")
        ).fetchSemanticsNodes()
        if (demoNodes.isNotEmpty()) {
            composeRule.onNodeWithTag("offline_demo_button").performClick()
            composeRule.waitForIdle()
        }

        // Open Sara's chat and send a formatted message
        composeRule.onNodeWithTag("chat_item_chat_sara").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("message_input").performTextInput("مرحباً *Callix*")
        composeRule.onNodeWithTag("send_message_button").performClick()
        composeRule.waitForIdle()

        // Go back and switch tabs
        composeRule.onNodeWithTag("chat_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_updates").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_status_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_calls").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_group_call_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_profile_card").assertIsDisplayed()
    }
}
