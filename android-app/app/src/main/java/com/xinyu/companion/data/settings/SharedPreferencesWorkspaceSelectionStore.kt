package com.xinyu.companion.data.settings

import android.content.Context
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationIds
import com.xinyu.companion.domain.WorkspaceSelection
import com.xinyu.companion.domain.workspace.WorkspaceSelectionStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SharedPreferencesWorkspaceSelectionStore @Inject constructor(
    @ApplicationContext context: Context,
) : WorkspaceSelectionStore {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val mutableSelection = MutableStateFlow(readSelection())

    override val selection: StateFlow<WorkspaceSelection> = mutableSelection.asStateFlow()

    @Synchronized
    override fun select(selection: WorkspaceSelection) {
        val normalized = WorkspaceSelection(
            companionId = selection.companionId.trim()
                .ifBlank { CompanionProfile.MAIN_COMPANION_ID },
            conversationId = selection.conversationId.trim()
                .ifBlank { ConversationIds.DEFAULT },
        )
        preferences.edit()
            .putString(KEY_COMPANION_ID, normalized.companionId)
            .putString(KEY_CONVERSATION_ID, normalized.conversationId)
            .apply()
        mutableSelection.value = normalized
    }

    private fun readSelection(): WorkspaceSelection = WorkspaceSelection(
        companionId = preferences.getString(KEY_COMPANION_ID, null)
            ?: CompanionProfile.MAIN_COMPANION_ID,
        conversationId = preferences.getString(KEY_CONVERSATION_ID, null)
            ?: ConversationIds.DEFAULT,
    )

    private companion object {
        const val PREFERENCES_NAME = "workspace_selection"
        const val KEY_COMPANION_ID = "active_companion_id"
        const val KEY_CONVERSATION_ID = "active_conversation_id"
    }
}
