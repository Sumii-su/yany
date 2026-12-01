package com.xinyu.companion.ui.chat

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun headerShowsCenteredCompanionAndStatus() {
        composeRule.setContent {
            MaterialTheme {
                ChatScreen(
                    state = ChatUiState(hasApiKey = true),
                    companionName = "林",
                    onInputChange = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onOpenDrawer = {},
                )
            }
        }

        composeRule.onNodeWithText("林").assertIsDisplayed()
        composeRule.onNodeWithText("在线").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("打开抽屉").assertIsDisplayed()
    }

    @Test
    fun emptyChatKeepsOnePrimaryAction() {
        composeRule.setContent {
            MaterialTheme {
                ChatScreen(
                    state = ChatUiState(
                        hasApiKey = true,
                        isConversationReady = true,
                    ),
                    companionName = "林",
                    onInputChange = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onOpenDrawer = {},
                )
            }
        }

        composeRule.onNodeWithText("只属于你的日常").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("发送").assertIsDisplayed()
        composeRule.onNodeWithText("回到最新").assertDoesNotExist()
    }

    @Test
    fun streamingShowsStopAndKeepsSendAvailableForQueueing() {
        composeRule.setContent {
            MaterialTheme {
                ChatScreen(
                    state = ChatUiState(
                        hasApiKey = true,
                        isConversationReady = true,
                        isStreaming = true,
                    ),
                    companionName = "林",
                    onInputChange = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onOpenDrawer = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("停止生成").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("发送").assertIsDisplayed()
    }

    @Test
    fun searchConfirmationShowsExactQueryBeforeSending() {
        var confirmed = false
        composeRule.setContent {
            MaterialTheme {
                ChatScreen(
                    state = ChatUiState(
                        hasApiKey = true,
                        isConversationReady = true,
                        searchConfirmation = SearchConfirmationUiState(
                            originalMessage = "查一下张伟的失信记录",
                            query = "失信被执行人 公开信息",
                        ),
                    ),
                    companionName = "林",
                    onInputChange = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onOpenDrawer = {},
                    onConfirmSearch = { confirmed = true },
                )
            }
        }

        composeRule.onNodeWithText("确认这次要搜什么").assertIsDisplayed()
        composeRule.onNodeWithText("失信被执行人 公开信息").assertIsDisplayed()
        composeRule.onNodeWithText("搜索并发送").performClick()
        composeRule.runOnIdle { assert(confirmed) }
    }

    @Test
    fun reminderProposalShowsWhatWillBeCreatedBeforeConfirmation() {
        composeRule.setContent {
            MaterialTheme {
                ChatScreen(
                    state = ChatUiState(
                        hasApiKey = true,
                        isConversationReady = true,
                        pendingReminder = ReminderProposalUiState(
                            id = "proposal-1",
                            message = "去驿站取快递",
                            triggerAtMillis = System.currentTimeMillis() + 3_600_000,
                        ),
                    ),
                    companionName = "林",
                    onInputChange = {},
                    onSend = {},
                    onStop = {},
                    onRetry = {},
                    onOpenDrawer = {},
                )
            }
        }

        composeRule.onNodeWithText("林想提醒你").assertIsDisplayed()
        composeRule.onNodeWithText("去驿站取快递").assertIsDisplayed()
        composeRule.onNodeWithText("确认并提醒").assertIsDisplayed()
        composeRule.onNodeWithText("不用了").assertIsDisplayed()
    }
}
