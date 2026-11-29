package com.xinyu.companion.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xinyu.companion.BuildConfig
import com.xinyu.companion.ui.components.IntroHeroCard
import com.xinyu.companion.ui.components.NoticeBanner
import com.xinyu.companion.ui.components.NoticeTone
import com.xinyu.companion.ui.components.SurfaceCard
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHomeScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenModel: () -> Unit,
    onOpenCompanion: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStyle: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenPerception: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val canLeave = state.hasApiKey
    BackHandler(enabled = canLeave, onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    if (canLeave) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "返回聊天",
                            )
                        }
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
            if (!state.hasApiKey) {
                IntroHeroCard(
                    title = "先完成模型连接",
                    body = "进入“模型连接”填写 DeepSeek Key。Key 使用 Android Keystore 加密保存在本机。",
                )
            }
            state.message?.let {
                NoticeBanner(text = it, tone = NoticeTone.SUCCESS)
            }

            SettingsGroup(
                title = "角色与连接",
                rows = listOf(
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Key,
                        title = "模型连接",
                        detail = if (state.hasApiKey) {
                            "DeepSeek · Key 已保存"
                        } else {
                            "尚未连接"
                        },
                        onClick = onOpenModel,
                    ),
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Face,
                        title = "伴侣资料",
                        detail = state.companionProfile.displayName,
                        onClick = onOpenCompanion,
                    ),
                ),
            )

            SettingsGroup(
                title = "应用",
                rows = listOf(
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Palette,
                        title = "外观与阅读",
                        detail = state.uiPreferences.summaryLabel(),
                        onClick = onOpenAppearance,
                    ),
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Tune,
                        title = "对话手感",
                        detail = "随机性 ${
                            String.format(
                                Locale.US,
                                "%.2f",
                                state.conversationStyle.temperature,
                            )
                        }" +
                            " · 亲近 ${state.conversationStyle.closeness}",
                        onClick = onOpenStyle,
                    ),
                ),
            )

            SettingsGroup(
                title = "记忆与感知",
                rows = listOf(
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Psychology,
                        title = "记忆",
                        detail = "${state.memoryCount} 条 · " +
                            if (state.autoMemoryEnabled) "自动整理" else "手动整理",
                        onClick = onOpenMemory,
                    ),
                    SettingsMenuEntry(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "提醒",
                        detail = "本机定时通知",
                        onClick = onOpenReminders,
                    ),
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Visibility,
                        title = "环境感知",
                        detail = "通知、位置、天气与联网搜索",
                        onClick = onOpenPerception,
                    ),
                ),
            )

            SettingsGroup(
                title = "数据",
                rows = listOf(
                    SettingsMenuEntry(
                        icon = Icons.Outlined.PrivacyTip,
                        title = "隐私与数据",
                        detail = "API Key、聊天记录和本地清除",
                        onClick = onOpenPrivacy,
                    ),
                ),
            )

            SettingsGroup(
                title = "关于",
                rows = listOf(
                    SettingsMenuEntry(
                        icon = Icons.Outlined.Info,
                        title = "关于言语",
                        detail = "版本 ${BuildConfig.VERSION_NAME}",
                        onClick = onOpenAbout,
                    ),
                ),
            )
        }
    }
}

private data class SettingsMenuEntry(
    val icon: ImageVector,
    val title: String,
    val detail: String,
    val onClick: () -> Unit,
)

@Composable
private fun SettingsGroup(
    title: String,
    rows: List<SettingsMenuEntry>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            modifier = Modifier.padding(start = 14.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SurfaceCard(contentPadding = PaddingValues(vertical = 4.dp)) {
            rows.forEachIndexed { index, row ->
                SettingsMenuRow(row)
                if (index != rows.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 58.dp, end = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsMenuRow(entry: SettingsMenuEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = entry.onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    entry.icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                entry.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                entry.detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
