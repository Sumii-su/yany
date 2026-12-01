package com.xinyu.companion.ui.chat

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationOverview
import com.xinyu.companion.domain.WorkspaceSelection
import com.xinyu.companion.ui.workspace.WorkspaceUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatDrawerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsRolesConversationsAndCreationActions() {
        var createdConversation = 0
        val now = 1L
        composeRule.setContent {
            MaterialTheme {
                ChatDrawer(
                    companionName = "林",
                    workspaceState = WorkspaceUiState(
                        ready = true,
                        companions = listOf(
                            CompanionProfile(name = "林"),
                            CompanionProfile(
                                id = "companion-qingyu",
                                name = "清屿",
                            ),
                        ),
                        conversations = listOf(
                            ConversationOverview(
                                id = "main-conversation",
                                companionId = CompanionProfile.MAIN_COMPANION_ID,
                                title = "和林聊过的日常",
                                createdAt = now,
                                updatedAt = now,
                            ),
                            ConversationOverview(
                                id = "conversation-2",
                                companionId = CompanionProfile.MAIN_COMPANION_ID,
                                title = "周末计划",
                                createdAt = now,
                                updatedAt = now,
                            ),
                        ),
                        selection = WorkspaceSelection(),
                    ),
                    onSelectCompanion = {},
                    onSelectConversation = {},
                    onCreateConversation = { createdConversation += 1 },
                    onCreateCompanion = {},
                    onOpenCurrentChat = {},
                    onOpenSettings = {},
                )
            }
        }

        composeRule.onNodeWithText("清屿").assertIsDisplayed()
        composeRule.onNodeWithText("周末计划").assertIsDisplayed()
        composeRule.onNodeWithText("新建对话").performClick()
        composeRule.runOnIdle { assertEquals(1, createdConversation) }
    }
}
