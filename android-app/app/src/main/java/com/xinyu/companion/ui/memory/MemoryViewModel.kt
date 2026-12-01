package com.xinyu.companion.ui.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.coroutines.IoDispatcher
import com.xinyu.companion.domain.memory.ConversationSummary
import com.xinyu.companion.domain.memory.LongTermMemory
import com.xinyu.companion.domain.memory.ManualMemoryInput
import com.xinyu.companion.domain.memory.MemoryJob
import com.xinyu.companion.domain.memory.MemoryKind
import com.xinyu.companion.domain.memory.MemoryPolicy
import com.xinyu.companion.domain.memory.MemorySettingsStore
import com.xinyu.companion.domain.memory.MemoryStore
import com.xinyu.companion.domain.memory.MemoryWorkCoordinator
import com.xinyu.companion.domain.workspace.WorkspaceSelectionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MemoryUiState(
    val autoMemoryEnabled: Boolean = true,
    val isProcessing: Boolean = false,
    val memories: List<LongTermMemory> = emptyList(),
    val latestSummary: ConversationSummary? = null,
    val latestJob: MemoryJob? = null,
    val message: String? = null,
    val error: String? = null,
)

private data class MemoryFeedback(
    val message: String? = null,
    val error: String? = null,
)

private data class MemoryContent(
    val autoMemoryEnabled: Boolean,
    val isProcessing: Boolean,
    val memories: List<LongTermMemory>,
    val latestSummary: ConversationSummary?,
    val latestJob: MemoryJob?,
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class MemoryViewModel @Inject constructor(
    private val store: MemoryStore,
    private val settings: MemorySettingsStore,
    private val coordinator: MemoryWorkCoordinator,
    private val companionProfileStore: com.xinyu.companion.domain.settings.CompanionProfileStore,
    private val selectionStore: WorkspaceSelectionStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val companion: CompanionProfile
        get() = companionProfileStore.profile.value
    private val feedback = MutableStateFlow(MemoryFeedback())

    private val activeScope = combine(
        companionProfileStore.profile,
        selectionStore.selection,
    ) { profile, selection -> profile to selection }

    private val memories = activeScope.flatMapLatest { (profile, _) ->
        store.observeMemories(profile.id)
    }

    private val conversationMemory = activeScope.flatMapLatest { (_, selection) ->
        combine(
            store.observeLatestSummary(selection.conversationId),
            store.observeLatestJob(selection.conversationId),
        ) { summary, job -> summary to job }
    }

    private val content = combine(
        memories,
        conversationMemory,
        settings.autoMemoryEnabled,
        coordinator.isProcessing,
    ) { currentMemories, summaryAndJob, autoEnabled, processing ->
        MemoryContent(
            autoMemoryEnabled = autoEnabled,
            isProcessing = processing,
            memories = currentMemories,
            latestSummary = summaryAndJob.first,
            latestJob = summaryAndJob.second,
        )
    }

    val uiState: StateFlow<MemoryUiState> = combine(content, feedback) {
            currentContent, currentFeedback ->
        MemoryUiState(
            autoMemoryEnabled = currentContent.autoMemoryEnabled,
            isProcessing = currentContent.isProcessing,
            memories = currentContent.memories,
            latestSummary = currentContent.latestSummary?.let { summary ->
                val sanitized = MemoryPolicy.sanitizeSummary(summary.content)
                if (sanitized.isBlank()) null else summary.copy(content = sanitized)
            },
            latestJob = currentContent.latestJob,
            message = currentFeedback.message,
            error = currentFeedback.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MemoryUiState(),
    )

    init {
        viewModelScope.launch {
            companionProfileStore.load()
        }
        viewModelScope.launch {
            selectionStore.selection.collectLatest { selection ->
                coordinator.start(selection.conversationId, companion)
            }
        }
    }

    fun setAutoMemoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) {
                    settings.setAutoMemoryEnabled(enabled)
                }
            }.onSuccess {
                feedback.update {
                    it.copy(
                        message = if (enabled) "自动记忆已开启" else "自动记忆已关闭",
                        error = null,
                    )
                }
            }.onFailure { error ->
                feedback.update {
                    it.copy(error = error.message ?: "无法保存记忆设置")
                }
            }
        }
    }

    fun consolidateNow() {
        coordinator.consolidateNow(selectionStore.selection.value.conversationId, companion)
        feedback.update {
            it.copy(message = "已开始整理最近的对话", error = null)
        }
    }

    fun addManualMemory(kind: MemoryKind, statement: String) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) {
                    store.addManualMemory(
                        ManualMemoryInput(
                            companionId = companion.id,
                            kind = kind,
                            statement = statement,
                            importance = 4,
                        ),
                    )
                }
            }.onSuccess {
                feedback.update {
                    it.copy(message = "记忆已保存", error = null)
                }
            }.onFailure { error ->
                feedback.update {
                    it.copy(error = error.message ?: "无法保存记忆")
                }
            }
        }
    }

    fun updateMemory(id: String, statement: String) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) { store.updateMemoryStatement(id, statement) }
            }.onSuccess {
                feedback.update { it.copy(message = "记忆已修改", error = null) }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法修改记忆") }
            }
        }
    }

    fun confirmMemory(id: String) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) { store.confirmMemory(id) }
            }.onSuccess {
                feedback.update { it.copy(message = "已确认这条记忆", error = null) }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法确认记忆") }
            }
        }
    }

    fun rejectMemory(id: String) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) { store.rejectMemory(id) }
            }.onSuccess {
                feedback.update { it.copy(message = "已拒绝这条记忆", error = null) }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法拒绝记忆") }
            }
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) { store.deleteMemory(id) }
            }.onSuccess {
                feedback.update { it.copy(message = "记忆已删除", error = null) }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法删除记忆") }
            }
        }
    }

    fun forgetRecentThreeDays() {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) {
                    store.forgetObservedSince(
                        companionId = companion.id,
                        since = System.currentTimeMillis() - THREE_DAYS_MS,
                    )
                }
            }.onSuccess {
                feedback.update { it.copy(message = "最近三天的记忆已删除", error = null) }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法删除近期记忆") }
            }
        }
    }

    fun clearAllMemories() {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) {
                    store.clearAllMemories(
                        companionId = companion.id,
                        conversationId = selectionStore.selection.value.conversationId,
                    )
                    settings.setAutoMemoryEnabled(false)
                }
            }.onSuccess {
                feedback.update {
                    it.copy(
                        message = "当前角色的私有记忆已清空；跨角色共享的交流规则会保留",
                        error = null,
                    )
                }
            }.onFailure { error ->
                feedback.update { it.copy(error = error.message ?: "无法清空记忆") }
            }
        }
    }

    fun discardPendingCandidates() {
        viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) {
                    store.discardPendingCandidates(companion.id)
                }
            }.onSuccess {
                feedback.update {
                    it.copy(message = "待确认的记忆已清理", error = null)
                }
            }.onFailure { error ->
                feedback.update {
                    it.copy(error = error.message ?: "无法清理待确认记忆")
                }
            }
        }
    }

    private companion object {
        const val THREE_DAYS_MS = 3L * 24L * 60L * 60L * 1_000L
    }
}

