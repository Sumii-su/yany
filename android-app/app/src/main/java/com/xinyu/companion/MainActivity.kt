package com.xinyu.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xinyu.companion.ui.MainApp
import com.xinyu.companion.ui.StartupErrorScreen
import com.xinyu.companion.ui.theme.XinYuTheme
import com.xinyu.companion.domain.settings.UiSettingsStore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var uiSettingsStore: UiSettingsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiPreferences by uiSettingsStore.settings.collectAsStateWithLifecycle()
            XinYuTheme(preferences = uiPreferences) {
                if ((application as XinYuApplication).sqlCipherLoadFailure == null) {
                    MainApp(uiPreferences = uiPreferences)
                } else {
                    StartupErrorScreen()
                }
            }
        }
    }
}

