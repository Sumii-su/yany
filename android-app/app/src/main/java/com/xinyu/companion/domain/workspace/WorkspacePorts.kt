package com.xinyu.companion.domain.workspace

import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationOverview
import com.xinyu.companion.domain.WorkspaceSelection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CompanionDirectory {
    val companions: Flow<List<CompanionProfile>>

    suspend fun ensureDefault(): CompanionProfile

    suspend fun load(companionId: String): CompanionProfile?

    suspend fun save(profile: CompanionProfile): CompanionProfile

    suspend fun create(name: String = "新的角色"): CompanionProfile

    suspend fun delete(companionId: String)
}

interface ConversationDirectory {
    fun observeConversations(companionId: String): Flow<List<ConversationOverview>>

    suspend fun loadConversation(conversationId: String): ConversationOverview?

    suspend fun createConversation(
        companionId: String,
        title: String,
    ): ConversationOverview

    suspend fun deleteConversation(conversationId: String)
}

interface WorkspaceSelectionStore {
    val selection: StateFlow<WorkspaceSelection>

    fun select(selection: WorkspaceSelection)
}
