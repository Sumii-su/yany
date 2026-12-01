package com.xinyu.companion.data.settings

import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.WorkspaceSelection
import com.xinyu.companion.domain.coroutines.ApplicationScope
import com.xinyu.companion.domain.settings.CompanionProfileStore
import com.xinyu.companion.domain.workspace.CompanionDirectory
import com.xinyu.companion.domain.workspace.WorkspaceSelectionStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@Singleton
class ActiveCompanionProfileStore @Inject constructor(
    private val directory: CompanionDirectory,
    private val selectionStore: WorkspaceSelectionStore,
    @ApplicationScope scope: CoroutineScope,
) : CompanionProfileStore {
    override val profile: StateFlow<CompanionProfile> = combine(
        directory.companions,
        selectionStore.selection,
    ) { companions, selection ->
        companions.firstOrNull { it.id == selection.companionId }
            ?: companions.firstOrNull()
            ?: CompanionProfile()
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = CompanionProfile(),
    )

    override suspend fun load(): CompanionProfile {
        val default = directory.ensureDefault()
        val selected = selectionStore.selection.value
        val profile = directory.load(selected.companionId) ?: default
        if (profile.id != selected.companionId) {
            selectionStore.select(selected.copy(companionId = profile.id))
        }
        return profile
    }

    override suspend fun save(profile: CompanionProfile): CompanionProfile =
        directory.save(profile)
}
