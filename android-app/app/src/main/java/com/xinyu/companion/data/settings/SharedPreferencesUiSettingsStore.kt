package com.xinyu.companion.data.settings

import android.content.Context
import com.xinyu.companion.domain.settings.AppearanceMode
import com.xinyu.companion.domain.settings.AppearancePalette
import com.xinyu.companion.domain.settings.BubbleStyle
import com.xinyu.companion.domain.settings.ChatTextSize
import com.xinyu.companion.domain.settings.UiPreferences
import com.xinyu.companion.domain.settings.UiSettingsStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SharedPreferencesUiSettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) : UiSettingsStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val mutableSettings = MutableStateFlow(read())

    override val settings: StateFlow<UiPreferences> = mutableSettings.asStateFlow()

    override fun save(settings: UiPreferences) {
        preferences.edit()
            .putString(KEY_APPEARANCE_MODE, settings.appearanceMode.name)
            .putString(KEY_PALETTE, settings.palette.name)
            .putString(KEY_TEXT_SIZE, settings.textSize.name)
            .putString(KEY_BUBBLE_STYLE, settings.bubbleStyle.name)
            .putBoolean(KEY_SHOW_AVATARS, settings.showCompanionAvatars)
            .putBoolean(KEY_SHOW_HEADER_SUBTITLE, settings.showHeaderSubtitle)
            .apply()
        mutableSettings.value = settings
    }

    private fun read(): UiPreferences = UiPreferences(
        appearanceMode = enumPreference(
            key = KEY_APPEARANCE_MODE,
            defaultValue = AppearanceMode.FOLLOW_SYSTEM,
        ),
        palette = enumPreference(
            key = KEY_PALETTE,
            defaultValue = AppearancePalette.WARM_PAPER,
        ),
        textSize = enumPreference(
            key = KEY_TEXT_SIZE,
            defaultValue = ChatTextSize.COMFORTABLE,
        ),
        bubbleStyle = enumPreference(
            key = KEY_BUBBLE_STYLE,
            defaultValue = BubbleStyle.COMPANION,
        ),
        showCompanionAvatars = preferences.getBoolean(KEY_SHOW_AVATARS, true),
        showHeaderSubtitle = preferences.getBoolean(KEY_SHOW_HEADER_SUBTITLE, true),
    )

    private inline fun <reified T : Enum<T>> enumPreference(
        key: String,
        defaultValue: T,
    ): T {
        val stored = preferences.getString(key, null) ?: return defaultValue
        return runCatching { enumValueOf<T>(stored) }.getOrDefault(defaultValue)
    }

    private companion object {
        const val FILE_NAME = "yanyu-ui-preferences"
        const val KEY_APPEARANCE_MODE = "appearance_mode"
        const val KEY_PALETTE = "palette"
        const val KEY_TEXT_SIZE = "text_size"
        const val KEY_BUBBLE_STYLE = "bubble_style"
        const val KEY_SHOW_AVATARS = "show_avatars"
        const val KEY_SHOW_HEADER_SUBTITLE = "show_header_subtitle"
    }
}
