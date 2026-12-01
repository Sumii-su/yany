package com.xinyu.companion.ui.settings

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xinyu.companion.BuildConfig
import com.xinyu.companion.domain.ReplyLength
import com.xinyu.companion.ui.components.ActionRow
import com.xinyu.companion.ui.components.ActionSheet
import com.xinyu.companion.ui.components.InfoLine
import com.xinyu.companion.ui.components.IntroHeroCard
import com.xinyu.companion.ui.components.NoticeBanner
import com.xinyu.companion.ui.components.NoticeTone
import com.xinyu.companion.ui.components.SectionContainer

enum class SettingsSection(val title: String) {
    MODEL("模型连接"),
    COMPANION("角色资料"),
    STYLE("对话手感"),
    PRIVACY("隐私与数据"),
    ABOUT("关于言语"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSectionScreen(
    section: SettingsSection,
    state: SettingsUiState,
    onBack: () -> Unit,
    onKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onTestAndSave: () -> Unit,
    onStyleChange: (Float, Float, ReplyLength) -> Unit,
    onClearApiKey: () -> Unit,
    onClearChatMessages: () -> Unit,
    onCompanionNameChange: (String) -> Unit,
    onSaveCompanionName: () -> Unit,
    onPickCompanionAvatar: (Uri) -> Unit,
    onResetCompanionAvatar: () -> Unit,
    onPickCompanionBackground: (Uri) -> Unit,
    onResetCompanionBackground: () -> Unit,
) {
    var showClearKeyConfirm by remember { mutableStateOf(false) }
    var showClearChatConfirm by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickCompanionAvatar(uri) }
    val backgroundPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickCompanionBackground(uri) }

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(section.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回设置",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            state.message?.let {
                NoticeBanner(text = it, tone = NoticeTone.SUCCESS)
            }

            when (section) {
                SettingsSection.MODEL -> {
                    if (!state.hasApiKey) {
                        IntroHeroCard(
                            title = "连接你的模型",
                            body = "Key 只在请求时从本机读取，并使用 Android Keystore 加密保存。",
                        )
                    }
                    ProviderConnectionSection(
                        state = state,
                        onKeyChange = onKeyChange,
                        onModelChange = onModelChange,
                        onTestAndSave = onTestAndSave,
                    )
                }

                SettingsSection.COMPANION -> CompanionProfileSection(
                    profile = state.companionProfile,
                    nameDraft = state.companionNameDraft,
                    isUpdatingAvatar = state.isUpdatingAvatar,
                    isUpdatingBackground = state.isUpdatingBackground,
                    onNameChange = onCompanionNameChange,
                    onSaveName = onSaveCompanionName,
                    onPickAvatar = {
                        photoPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                    onResetAvatar = onResetCompanionAvatar,
                    onPickBackground = {
                        backgroundPicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                    onResetBackground = onResetCompanionBackground,
                )

                SettingsSection.STYLE -> ConversationStyleSection(
                    style = state.conversationStyle,
                    onStyleChange = onStyleChange,
                )

                SettingsSection.PRIVACY -> SectionContainer(
                    title = "隐私与数据",
                    subtitle = "API Key 和聊天记录分开管理",
                ) {
                    ActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        title = "删除 API Key",
                        subtitle = "保留聊天记录，但暂停模型调用",
                        destructive = true,
                        onClick = { showClearKeyConfirm = true },
                    )
                    ActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        title = "清空聊天记录",
                        subtitle = "删除本机全部消息，保留 Key 和设置",
                        destructive = true,
                        onClick = { showClearChatConfirm = true },
                    )
                }

                SettingsSection.ABOUT -> SectionContainer(
                    title = "关于言语",
                    subtitle = "本地优先个人 Agent",
                ) {
                    InfoLine("版本", BuildConfig.VERSION_NAME)
                    InfoLine("模型调用", "HTTPS 直连 DeepSeek")
                    InfoLine("本地存储", "Room + SQLCipher")
                    Text(
                        "${state.companionProfile.displayName}是 AI，不是真实人类。" +
                            "公开运营前仍需完成账户、额度、合规和未成年人保护。",
                        modifier = Modifier.padding(top = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showClearKeyConfirm) {
        ActionSheet(
            title = "删除 API Key？",
            body = "删除后无法继续聊天，需要重新填写 Key。聊天记录和聊天设置会保留。",
            confirmLabel = "删除 Key",
            destructive = true,
            onConfirm = {
                showClearKeyConfirm = false
                onClearApiKey()
            },
            onDismiss = { showClearKeyConfirm = false },
        )
    }
    if (showClearChatConfirm) {
        ActionSheet(
            title = "清空聊天记录？",
            body = "本机全部聊天消息会被删除且无法恢复。API Key 和设置会保留。",
            confirmLabel = "清空聊天",
            destructive = true,
            onConfirm = {
                showClearChatConfirm = false
                onClearChatMessages()
            },
            onDismiss = { showClearChatConfirm = false },
        )
    }
}
