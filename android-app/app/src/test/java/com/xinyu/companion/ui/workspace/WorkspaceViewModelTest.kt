package com.xinyu.companion.ui.workspace

import com.google.common.truth.Truth.assertThat
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationOverview
import com.xinyu.companion.domain.WorkspaceSelection
import com.xinyu.companion.domain.workspace.CompanionDirectory
import com.xinyu.companion.domain.workspace.ConversationDirectory
import com.xinyu.companion.domain.workspace.WorkspaceSelectionStore
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkspaceViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initializes default companion and conversation`() = runTest(dispatcher) {
        val companions = FakeCompanionDirectory()
        val conversations = FakeConversationDirectory()
        val selection = FakeSelectionStore()
        val viewModel = WorkspaceViewModel(companions, conversations, selection)
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertThat(viewModel.uiState.value.ready).isTrue()
        assertThat(viewModel.uiState.value.currentCompanion.id)
            .isEqualTo(CompanionProfile.MAIN_COMPANION_ID)
        assertThat(viewModel.uiState.value.currentConversation).isNotNull()
        assertThat(selection.selection.value.companionId)
            .isEqualTo(CompanionProfile.MAIN_COMPANION_ID)
        collector.cancel()
    }

    @Test
    fun `selecting a companion opens its most recent conversation`() = runTest(dispatcher) {
        val companions = FakeCompanionDirectory()
        val other = companions.create("清屿")
        val conversations = FakeConversationDirectory()
        val otherConversation = conversations.createConversation(other.id, "和清屿的日常")
        val selection = FakeSelectionStore()
        val viewModel = WorkspaceViewModel(companions, conversations, selection)
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.selectCompanion(other.id)
        advanceUntilIdle()

        assertThat(selection.selection.value.companionId).isEqualTo(other.id)
        assertThat(selection.selection.value.conversationId)
            .isEqualTo(otherConversation.id)
        assertThat(viewModel.uiState.value.currentCompanion.displayName)
            .isEqualTo("清屿")
        collector.cancel()
    }
}

private class FakeCompanionDirectory : CompanionDirectory {
    private val rows = MutableStateFlow<List<CompanionProfile>>(emptyList())
    override val companions: Flow<List<CompanionProfile>> = rows

    override suspend fun ensureDefault(): CompanionProfile {
        val existing = rows.value.firstOrNull {
            it.id == CompanionProfile.MAIN_COMPANION_ID
        }
        if (existing != null) return existing
        val created = CompanionProfile()
        rows.value += created
        return created
    }

    override suspend fun load(companionId: String): CompanionProfile? =
        rows.value.firstOrNull { it.id == companionId }

    override suspend fun save(profile: CompanionProfile): CompanionProfile {
        rows.value = rows.value.filterNot { it.id == profile.id } + profile
        return profile
    }

    override suspend fun create(name: String): CompanionProfile {
        val profile = CompanionProfile(
            id = "companion-${UUID.randomUUID()}",
            name = name,
        )
        rows.value += profile
        return profile
    }

    override suspend fun delete(companionId: String) {
        rows.value = rows.value.filterNot { it.id == companionId }
    }
}

private class FakeConversationDirectory : ConversationDirectory {
    private val rows = MutableStateFlow<List<ConversationOverview>>(emptyList())

    override fun observeConversations(
        companionId: String,
    ): Flow<List<ConversationOverview>> =
        rows.map { all -> all.filter { it.companionId == companionId } }

    override suspend fun loadConversation(conversationId: String): ConversationOverview? =
        rows.value.firstOrNull { it.id == conversationId }

    override suspend fun createConversation(
        companionId: String,
        title: String,
    ): ConversationOverview {
        val conversation = ConversationOverview(
            id = "conversation-${UUID.randomUUID()}",
            companionId = companionId,
            title = title,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        rows.value = rows.value + conversation
        return conversation
    }

    override suspend fun deleteConversation(conversationId: String) {
        rows.value = rows.value.filterNot { it.id == conversationId }
    }
}

private class FakeSelectionStore : WorkspaceSelectionStore {
    private val mutable = MutableStateFlow(WorkspaceSelection())
    override val selection: StateFlow<WorkspaceSelection> = mutable

    override fun select(selection: WorkspaceSelection) {
        mutable.value = selection
    }
}
