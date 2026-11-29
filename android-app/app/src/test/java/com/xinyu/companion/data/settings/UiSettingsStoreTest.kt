package com.xinyu.companion.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.xinyu.companion.domain.settings.AppearanceMode
import com.xinyu.companion.domain.settings.AppearancePalette
import com.xinyu.companion.domain.settings.BubbleStyle
import com.xinyu.companion.domain.settings.ChatTextSize
import com.xinyu.companion.domain.settings.UiPreferences
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UiSettingsStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `saved appearance preferences round trip`() {
        val store = SharedPreferencesUiSettingsStore(context)
        val preferences = UiPreferences(
            appearanceMode = AppearanceMode.DARK,
            palette = AppearancePalette.MOSS,
            textSize = ChatTextSize.LARGE,
            bubbleStyle = BubbleStyle.COMPACT,
            showCompanionAvatars = false,
            showHeaderSubtitle = false,
        )

        store.save(preferences)

        val reloaded = SharedPreferencesUiSettingsStore(context)
        assertThat(reloaded.settings.value).isEqualTo(preferences)
    }
}
