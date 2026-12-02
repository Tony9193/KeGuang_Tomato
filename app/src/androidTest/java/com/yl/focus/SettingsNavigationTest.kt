package com.yl.focus

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun settingsAreOpenedFromStatsAndReturnToStats() {
        composeRule.onNodeWithText("设置").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("打开设置").assertDoesNotExist()

        composeRule.onNodeWithText("统计").performClick()
        composeRule.onNodeWithContentDescription("打开设置").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("设置").assertIsDisplayed()
        composeRule.onNodeWithText("统计").assertIsSelected()

        composeRule.onNodeWithContentDescription("返回统计").performClick()
        composeRule.onNodeWithContentDescription("打开设置").assertIsDisplayed().performClick()
        composeRule.activityRule.scenario.onActivity {
            it.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithContentDescription("打开设置").assertIsDisplayed().performClick()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("外观与首页极简"))
        composeRule.onAllNodesWithText(
            "玻璃为半透明视觉效果；Android 12 及以下的液态玻璃使用磨砂玻璃效果。",
        ).assertCountEquals(1)
        composeRule.onNodeWithText("统计").performClick()
        composeRule.onNodeWithContentDescription("打开设置").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("专注").performClick()
        composeRule.onNodeWithContentDescription("打开设置").assertDoesNotExist()
    }
}
