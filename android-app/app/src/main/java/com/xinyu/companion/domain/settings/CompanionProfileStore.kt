package com.xinyu.companion.domain.settings

import com.xinyu.companion.domain.CompanionProfile
import kotlinx.coroutines.flow.StateFlow

interface CompanionProfileStore {
    val profile: StateFlow<CompanionProfile>

    suspend fun load(): CompanionProfile

    suspend fun save(profile: CompanionProfile): CompanionProfile
}
