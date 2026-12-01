package com.xinyu.companion.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationOverview
import com.xinyu.companion.domain.WorkspaceSelection
import com.xinyu.companion.domain.workspace.CompanionDirectory
import com.xinyu.companion.domain.workspace.ConversationDirectory
import com.xinyu.companion.domain.workspace.WorkspaceSelectionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkspaceUiState(
    val ready: Boolean = false,
    val companions: List<CompanionProfile> = emptyList(),
    val conversations: List<ConversationOverview> = emptyList(),
    val selection: WorkspaceSelection = WorkspaceSelection(),
    val error: String? = null,
) {
    val currentCompanion: CompanionProfile
        get() = companions.firstOrNull { it.id == selection.companionId }
            ?: companions.firstOrNull()
            ?: CompanionProfile()

    val currentConversation: ConversationOverview?
        get() = conversations.firstOrNull { it.id == selection.conversationId }
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class WorkspaceViewModel @Inject constructor(
    private val companionDirectory: CompanionDirectory,
    private val conversationDirectory: ConversationDirectory,
    private val selectionStore: WorkspaceSelectionStore,
) : ViewModel() {
    private val ready = MutableStateFlow(false)
    private val recoverableError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WorkspaceUiState> = combine(
        companionDirectory.companions,
        selectionStore.selection.flatMapLatest { selection ->
            conversationDirectory.observeConversations(selection.companionId)
                .let { conversations ->
                    combine(flowOf(selection), conversations) { current, rows ->
                        current to rows
                    }
                }
        },
        ready,
        recoverableError,
    ) { companions, selectionAndConversations, isReady, error ->
        val (selection, conversations) = selectionAndConversations
        WorkspaceUiState(
            ready = isReady,
            companions = companions,
            conversations = conversations,
            selection = selection,
            error = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkspaceUiState(),
    )

    init {
        viewModelScope.launch {
            runCatching {
                val default = companionDirectory.ensureDefault()
                val requested = selectionStore.selection.value
                val companion = companionDirectory.load(requested.companionId)
                    ?: default
                val conversation = conversationDirectory.loadConversation(
                    requested.conversationId,
                )?.takeIf { it.companionId == companion.id }
                    ?: firstOrCreateConversation(companion)
                selectionStore.select(
                    WorkspaceSelection(
                        companionId = companion.id,
                        conversationId = conversation.id,
                    ),
                )
            }.onSuccess {
                ready.value = true
            }.onFailure { error ->
                recoverableError.value = error.message ?: "无法读取角色与对话"
                ready.value = true
            }
        }
    }

    fun selectCompanion(companionId: String) {
        viewModelScope.launch {
            runCatching {
                val companion = companionDirectory.load(companionId)
                    ?: error("找不到这个角色")
                val conversation = firstOrCreateConversation(companion)
                selectionStore.select(
                    WorkspaceSelection(companion.id, conversation.id),
                )
            }.onFailure(::report)
        }
    }

    fun selectConversation(conversationId: String) {
        viewModelScope.launch {
            runCatching {
                val conversation = conversationDirectory.loadConversation(conversationId)
                    ?: error("找不到这个对话")
                selectionStore.select(
                    WorkspaceSelection(
                        companionId = conversation.companionId,
                        conversationId = conversation.id,
                    ),
                )
            }.onFailure(::report)
        }
    }

    fun createConversation() {
        viewModelScope.launch {
            runCatching {
                val companion = uiState.value.currentCompanion
                val conversation = conversationDirectory.createConversation(
                    companionId = companion.id,
                    title = "和${companion.displayName}的新对话",
                )
                selectionStore.select(
                    WorkspaceSelection(companion.id, conversation.id),
                )
            }.onFailure(::report)
        }
    }

    fun createCompanion(name: String = "新的角色") {
        viewModelScope.launch {
            runCatching {
                val companion = companionDirectory.create(name)
                val conversation = conversationDirectory.createConversation(
                    companionId = companion.id,
                    title = "和${companion.displayName}的第一次对话",
                )
                selectionStore.select(
                    WorkspaceSelection(companion.id, conversation.id),
                )
            }.onFailure(::report)
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            runCatching {
                if (conversationId == WorkspaceSelection().conversationId) {
                    error("默认对话不能删除，可以清空记录")
                }
                conversationDirectory.deleteConversation(conversationId)
                val current = uiState.value.currentCompanion
                val next = firstOrCreateConversation(current)
                selectionStore.select(
                    WorkspaceSelection(current.id, next.id),
                )
            }.onFailure(::report)
        }
    }

    fun deleteCompanion(companionId: String) {
        viewModelScope.launch {
            runCatching {
                companionDirectory.delete(companionId)
                val default = companionDirectory.ensureDefault()
                val next = firstOrCreateConversation(default)
                selectionStore.select(
                    WorkspaceSelection(default.id, next.id),
                )
            }.onFailure(::report)
        }
    }

    fun clearError() {
        recoverableError.value = null
    }

    private suspend fun firstOrCreateConversation(
        companion: CompanionProfile,
    ): ConversationOverview {
        return conversationDirectory.observeConversations(companion.id).first()
            .firstOrNull()
            ?: conversationDirectory.createConversation(
                companionId = companion.id,
                title = "和${companion.displayName}的日常",
            )
    }

    private fun report(error: Throwable) {
        recoverableError.value = error.message ?: "操作失败"
    }
}
