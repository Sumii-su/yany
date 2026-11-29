package com.xinyu.companion.domain.settings

import kotlinx.coroutines.flow.StateFlow

enum class AppearanceMode {
    FOLLOW_SYSTEM,
    LIGHT,
    DARK,
}

enum class AppearancePalette {
    WARM_PAPER,
    MIST_BLUE,
    MOSS,
    DUSK,
}

enum class ChatTextSize(val scale: Float) {
    COMPACT(0.92f),
    COMFORTABLE(1f),
    LARGE(1.12f),
}

enum class BubbleStyle {
    COMPANION,
    CLEAN,
    COMPACT,
}

data class UiPreferences(
    val appearanceMode: AppearanceMode = AppearanceMode.FOLLOW_SYSTEM,
    val palette: AppearancePalette = AppearancePalette.WARM_PAPER,
    val textSize: ChatTextSize = ChatTextSize.COMFORTABLE,
    val bubbleStyle: BubbleStyle = BubbleStyle.COMPANION,
    val showCompanionAvatars: Boolean = true,
    val showHeaderSubtitle: Boolean = true,
)

interface UiSettingsStore {
    val settings: StateFlow<UiPreferences>

    fun save(settings: UiPreferences)
}
