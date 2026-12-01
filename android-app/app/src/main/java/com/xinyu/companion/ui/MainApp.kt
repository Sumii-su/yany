package com.xinyu.companion.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xinyu.companion.ui.chat.ChatScreen
import com.xinyu.companion.ui.chat.ChatViewModel
import com.xinyu.companion.ui.memory.MemoryScreen
import com.xinyu.companion.ui.memory.MemoryViewModel
import com.xinyu.companion.ui.perception.PerceptionScreen
import com.xinyu.companion.ui.perception.PerceptionViewModel
import com.xinyu.companion.ui.reminder.ReminderScreen
import com.xinyu.companion.ui.reminder.ReminderViewModel
import com.xinyu.companion.ui.settings.AppearanceScreen
import com.xinyu.companion.ui.settings.SettingsHomeScreen
import com.xinyu.companion.ui.settings.SettingsSection
import com.xinyu.companion.ui.settings.SettingsSectionScreen
import com.xinyu.companion.ui.settings.SettingsViewModel
import com.xinyu.companion.domain.settings.UiPreferences
import com.xinyu.companion.ui.chat.ChatDrawer
import com.xinyu.companion.ui.workspace.WorkspaceUiState
import com.xinyu.companion.ui.workspace.WorkspaceViewModel
import kotlinx.coroutines.launch

private object AppRoute {
    const val CHAT = "chat"
    const val SETTINGS = "settings"
    const val SETTINGS_MODEL = "settings/model"
    const val SETTINGS_COMPANION = "settings/companion"
    const val SETTINGS_STYLE = "settings/style"
    const val SETTINGS_PRIVACY = "settings/privacy"
    const val SETTINGS_ABOUT = "settings/about"
    const val APPEARANCE = "appearance"
    const val MEMORY = "memory"
    const val PERCEPTION = "perception"
    const val REMINDERS = "reminders"
}

@Composable
fun MainApp(uiPreferences: UiPreferences = UiPreferences()) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val workspaceViewModel: WorkspaceViewModel = hiltViewModel()
    val workspaceState by workspaceViewModel.uiState.collectAsStateWithLifecycle()

    if (!settingsState.loaded) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = remember {
        if (settingsState.hasApiKey) AppRoute.CHAT else AppRoute.SETTINGS
    }

    LaunchedEffect(settingsState.hasApiKey) {
        if (!settingsState.hasApiKey &&
            navController.currentDestination?.route != AppRoute.SETTINGS
        ) {
            navController.navigate(AppRoute.SETTINGS) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(durationMillis = 250),
                initialOffsetX = { it / 5 },
            ) + fadeIn(animationSpec = tween(durationMillis = 180))
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 220),
                targetOffsetX = { -it / 12 },
            ) + fadeOut(animationSpec = tween(durationMillis = 150))
        },
        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(durationMillis = 240),
                initialOffsetX = { -it / 8 },
            ) + fadeIn(animationSpec = tween(durationMillis = 180))
        },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 220),
                targetOffsetX = { it / 5 },
            ) + fadeOut(animationSpec = tween(durationMillis = 150))
        },
    ) {
        composable(AppRoute.CHAT) {
            ChatDestination(
                uiPreferences = uiPreferences,
                workspaceState = workspaceState,
                onSelectCompanion = workspaceViewModel::selectCompanion,
                onSelectConversation = workspaceViewModel::selectConversation,
                onCreateConversation = workspaceViewModel::createConversation,
                onCreateCompanion = workspaceViewModel::createCompanion,
                onOpenSettings = {
                    navController.navigate(AppRoute.SETTINGS) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(AppRoute.SETTINGS) {
            val state by settingsViewModel.uiState.collectAsStateWithLifecycle()
            SettingsHomeScreen(
                state = state,
                onBack = {
                    if (state.hasApiKey) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.CHAT) {
                                popUpTo(AppRoute.SETTINGS) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                onOpenModel = {
                    navController.navigate(AppRoute.SETTINGS_MODEL) { launchSingleTop = true }
                },
                onOpenCompanion = {
                    navController.navigate(AppRoute.SETTINGS_COMPANION) { launchSingleTop = true }
                },
                onOpenAppearance = {
                    navController.navigate(AppRoute.APPEARANCE) { launchSingleTop = true }
                },
                onOpenStyle = {
                    navController.navigate(AppRoute.SETTINGS_STYLE) { launchSingleTop = true }
                },
                onOpenMemory = {
                    navController.navigate(AppRoute.MEMORY) { launchSingleTop = true }
                },
                onOpenPerception = {
                    navController.navigate(AppRoute.PERCEPTION) { launchSingleTop = true }
                },
                onOpenReminders = {
                    navController.navigate(AppRoute.REMINDERS) { launchSingleTop = true }
                },
                onOpenPrivacy = {
                    navController.navigate(AppRoute.SETTINGS_PRIVACY) { launchSingleTop = true }
                },
                onOpenAbout = {
                    navController.navigate(AppRoute.SETTINGS_ABOUT) { launchSingleTop = true }
                },
            )
        }

        composable(AppRoute.SETTINGS_MODEL) {
            SettingsSectionDestination(
                section = SettingsSection.MODEL,
                state = settingsState,
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.SETTINGS_COMPANION) {
            SettingsSectionDestination(
                section = SettingsSection.COMPANION,
                state = settingsState,
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.SETTINGS_STYLE) {
            SettingsSectionDestination(
                section = SettingsSection.STYLE,
                state = settingsState,
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.SETTINGS_PRIVACY) {
            SettingsSectionDestination(
                section = SettingsSection.PRIVACY,
                state = settingsState,
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.SETTINGS_ABOUT) {
            SettingsSectionDestination(
                section = SettingsSection.ABOUT,
                state = settingsState,
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.APPEARANCE) {
            AppearanceScreen(
                preferences = uiPreferences,
                onPreferencesChange = settingsViewModel::saveUiPreferences,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppRoute.MEMORY) {
            MemoryDestination(onBack = { navController.popBackStack() })
        }

        composable(AppRoute.PERCEPTION) {
            PerceptionDestination(onBack = { navController.popBackStack() })
        }

        composable(AppRoute.REMINDERS) {
            ReminderDestination(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun SettingsSectionDestination(
    section: SettingsSection,
    state: com.xinyu.companion.ui.settings.SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    SettingsSectionScreen(
        section = section,
        state = state,
        onBack = onBack,
        onKeyChange = viewModel::updateProviderKey,
        onModelChange = viewModel::updateProviderModel,
        onTestAndSave = viewModel::testAndSaveProvider,
        onStyleChange = viewModel::saveConversationStyle,
        onClearApiKey = viewModel::clearApiKey,
        onClearChatMessages = viewModel::clearChatMessages,
        onCompanionNameChange = viewModel::updateCompanionNameDraft,
        onSaveCompanionName = viewModel::saveCompanionName,
        onPickCompanionAvatar = viewModel::updateCompanionAvatar,
        onResetCompanionAvatar = viewModel::resetCompanionAvatar,
        onPickCompanionBackground = viewModel::updateCompanionBackground,
        onResetCompanionBackground = viewModel::resetCompanionBackground,
    )
}

@Composable
private fun ChatDestination(
    uiPreferences: UiPreferences,
    workspaceState: WorkspaceUiState,
    onSelectCompanion: (String) -> Unit,
    onSelectConversation: (String) -> Unit,
    onCreateConversation: () -> Unit,
    onCreateCompanion: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    val chatState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChatDrawer(
                companionName = chatState.companionName,
                workspaceState = workspaceState,
                onSelectCompanion = onSelectCompanion,
                onSelectConversation = onSelectConversation,
                onCreateConversation = onCreateConversation,
                onCreateCompanion = onCreateCompanion,
                onOpenCurrentChat = {
                    coroutineScope.launch { drawerState.close() }
                },
                onOpenSettings = {
                    coroutineScope.launch {
                        drawerState.close()
                        onOpenSettings()
                    }
                },
            )
        },
    ) {
        ChatScreen(
            state = chatState,
            companionName = chatState.companionName,
            companionAvatarPath = chatState.companionAvatarPath,
            companionBackgroundPath = chatState.companionBackgroundPath,
            onInputChange = viewModel::updateInput,
            onSend = viewModel::send,
            onStop = viewModel::stop,
            onRetry = viewModel::retry,
            onOpenDrawer = {
                coroutineScope.launch { drawerState.open() }
            },
            onSearchQueryChange = viewModel::updateSearchQuery,
            onConfirmSearch = viewModel::confirmSearchAndSend,
            onSendWithoutSearch = viewModel::sendWithoutSearch,
            onDismissSearchConfirmation = viewModel::dismissSearchConfirmation,
            onConfirmReminder = viewModel::confirmReminderProposal,
            onDismissReminder = viewModel::dismissReminderProposal,
            uiPreferences = uiPreferences,
        )
    }
}

@Composable
private fun MemoryDestination(
    onBack: () -> Unit,
    viewModel: MemoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MemoryScreen(
        state = state,
        onBack = onBack,
        onAutoMemoryChange = viewModel::setAutoMemoryEnabled,
        onConsolidateNow = viewModel::consolidateNow,
        onAdd = viewModel::addManualMemory,
        onUpdate = viewModel::updateMemory,
        onConfirm = viewModel::confirmMemory,
        onReject = viewModel::rejectMemory,
        onDelete = viewModel::deleteMemory,
        onForgetRecent = viewModel::forgetRecentThreeDays,
        onDiscardPending = viewModel::discardPendingCandidates,
        onClearAll = viewModel::clearAllMemories,
    )
}

@Composable
private fun PerceptionDestination(
    onBack: () -> Unit,
    viewModel: PerceptionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PerceptionScreen(
        state = state,
        onBack = onBack,
        onRefreshAccess = viewModel::refreshAccess,
        onNotificationSourceChange = viewModel::setNotificationPackageAllowed,
        onForegroundAppChange = viewModel::setForegroundAppEnabled,
        onCoarseLocationChange = viewModel::setCoarseLocationEnabled,
        onWebSearchChange = viewModel::setWebSearchEnabled,
        onSaveSearchConfiguration = viewModel::saveSearxng,
        onTestSearch = viewModel::testSearch,
        onDeleteEvent = viewModel::deleteEvent,
        onClearEvents = viewModel::clearEvents,
        onClearSources = viewModel::clearSources,
    )
}

@Composable
private fun ReminderDestination(
    onBack: () -> Unit,
    viewModel: ReminderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReminderScreen(
        state = state,
        onBack = onBack,
        onAdd = viewModel::add,
        onCancel = viewModel::cancel,
        onRefresh = viewModel::refresh,
    )
}
