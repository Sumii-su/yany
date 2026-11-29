package com.xinyu.companion.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Subject
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xinyu.companion.domain.settings.AppearanceMode
import com.xinyu.companion.domain.settings.AppearancePalette
import com.xinyu.companion.domain.settings.BubbleStyle
import com.xinyu.companion.domain.settings.ChatTextSize
import com.xinyu.companion.domain.settings.UiPreferences
import com.xinyu.companion.ui.components.SectionContainer
import com.xinyu.companion.ui.components.SpringCardPager
import com.xinyu.companion.ui.components.ToggleRow
import com.xinyu.companion.ui.components.chatBubbleShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    preferences: UiPreferences,
    onPreferencesChange: (UiPreferences) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("外观与阅读") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回设置")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            AppearancePreview(preferences)

            SectionContainer(
                title = "显示模式",
                subtitle = "左右拖动卡片；快速甩动会带着手速继续滑",
            ) {
                SpringCardPager(
                    items = AppearanceMode.entries,
                    selected = preferences.appearanceMode,
                    onSelected = {
                        onPreferencesChange(preferences.copy(appearanceMode = it))
                    },
                ) { mode, _ ->
                    ChoiceCardContent(
                        title = mode.displayName(),
                        detail = mode.description(),
                    )
                }
            }

            SectionContainer(
                title = "配色",
                subtitle = "只改变界面气质，不影响林的人格或聊天内容",
            ) {
                SpringCardPager(
                    items = AppearancePalette.entries,
                    selected = preferences.palette,
                    onSelected = {
                        onPreferencesChange(preferences.copy(palette = it))
                    },
                ) { palette, _ ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(palette.previewColor(), CircleShape),
                        )
                        ChoiceCardContent(
                            title = palette.displayName(),
                            detail = palette.description(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            SectionContainer(
                title = "阅读与气泡",
                subtitle = "修改后立即生效，并在本机保留",
            ) {
                GroupLabel("聊天字号", Icons.Outlined.Palette)
                SpringCardPager(
                    items = ChatTextSize.entries,
                    selected = preferences.textSize,
                    onSelected = {
                        onPreferencesChange(preferences.copy(textSize = it))
                    },
                ) { size, _ ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            "Aa",
                            fontSize = when (size) {
                                ChatTextSize.COMPACT -> 19.sp
                                ChatTextSize.COMFORTABLE -> 23.sp
                                ChatTextSize.LARGE -> 27.sp
                            },
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        ChoiceCardContent(
                            title = size.displayName(),
                            detail = size.description(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                GroupLabel("气泡形状", Icons.Outlined.ChatBubbleOutline)
                SpringCardPager(
                    items = BubbleStyle.entries,
                    selected = preferences.bubbleStyle,
                    onSelected = {
                        onPreferencesChange(preferences.copy(bubbleStyle = it))
                    },
                ) { style, _ ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                                    shape = chatBubbleShape(style, isUser = true),
                                )
                                .padding(vertical = 13.dp),
                        )
                        ChoiceCardContent(
                            title = style.displayName(),
                            detail = style.description(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                ToggleRow(
                    icon = Icons.Outlined.Face,
                    title = "显示消息头像",
                    subtitle = "关闭后，聊天消息旁不再显示角色头像",
                    checked = preferences.showCompanionAvatars,
                    onCheckedChange = {
                        onPreferencesChange(preferences.copy(showCompanionAvatars = it))
                    },
                )
                Spacer(Modifier.height(14.dp))
                ToggleRow(
                    icon = Icons.AutoMirrored.Outlined.Subject,
                    title = "顶栏显示状态",
                    subtitle = "关闭后，页眉只保留居中的角色名",
                    checked = preferences.showHeaderSubtitle,
                    onCheckedChange = {
                        onPreferencesChange(preferences.copy(showHeaderSubtitle = it))
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = { onPreferencesChange(UiPreferences()) },
                    ) {
                        Text("恢复默认外观")
                    }
                }
            }

            Text(
                "外观配置与聊天记录分开保存。清空聊天不会重置这里的设置。",
                modifier = Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AppearancePreview(preferences: UiPreferences) {
    SectionContainer(
        title = "即时预览",
        subtitle = "实际聊天会使用同一套字号与气泡规则",
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "林",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (preferences.showHeaderSubtitle) {
                        Text(
                            "在线",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(0.78f),
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = chatBubbleShape(preferences.bubbleStyle, isUser = false),
                    ) {
                        Text(
                            "忙完记得喝点水，我一直在这儿。",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(0.7f),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = chatBubbleShape(preferences.bubbleStyle, isUser = true),
                    ) {
                        Text(
                            "好，等我把这一页写完。",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(
    text: String,
    icon: ImageVector,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(text, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ChoiceCardContent(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun AppearanceMode.displayName(): String = when (this) {
    AppearanceMode.FOLLOW_SYSTEM -> "跟随系统"
    AppearanceMode.LIGHT -> "浅色"
    AppearanceMode.DARK -> "深色"
}

internal fun AppearancePalette.displayName(): String = when (this) {
    AppearancePalette.WARM_PAPER -> "暖笺"
    AppearancePalette.MIST_BLUE -> "雾蓝"
    AppearancePalette.MOSS -> "苔青"
    AppearancePalette.DUSK -> "晚棠"
}

private fun AppearanceMode.description(): String = when (this) {
    AppearanceMode.FOLLOW_SYSTEM -> "跟随手机当前的浅色或深色设置"
    AppearanceMode.LIGHT -> "始终使用明亮的纸张与深色文字"
    AppearanceMode.DARK -> "始终使用低亮度的深色界面"
}

internal fun ChatTextSize.displayName(): String = when (this) {
    ChatTextSize.COMPACT -> "紧凑"
    ChatTextSize.COMFORTABLE -> "舒适"
    ChatTextSize.LARGE -> "大字"
}

private fun ChatTextSize.description(): String = when (this) {
    ChatTextSize.COMPACT -> "一屏显示更多消息，适合快速翻阅"
    ChatTextSize.COMFORTABLE -> "默认阅读尺寸，长时间聊天更平衡"
    ChatTextSize.LARGE -> "文字更醒目，适合远看或偏大字号"
}

internal fun BubbleStyle.displayName(): String = when (this) {
    BubbleStyle.COMPANION -> "陪伴"
    BubbleStyle.CLEAN -> "简洁"
    BubbleStyle.COMPACT -> "紧凑"
}

private fun BubbleStyle.description(): String = when (this) {
    BubbleStyle.COMPANION -> "不对称圆角，更像两个人面对面对话"
    BubbleStyle.CLEAN -> "四周等圆角，界面更安静克制"
    BubbleStyle.COMPACT -> "更小圆角与更窄气泡，信息更紧凑"
}

internal fun UiPreferences.summaryLabel(): String =
    "${palette.displayName()} · ${textSize.displayName()} · ${bubbleStyle.displayName()}"

private fun AppearancePalette.previewColor(): Color = when (this) {
    AppearancePalette.WARM_PAPER -> Color(0xFFD96C5F)
    AppearancePalette.MIST_BLUE -> Color(0xFF52778B)
    AppearancePalette.MOSS -> Color(0xFF5E765A)
    AppearancePalette.DUSK -> Color(0xFF80637F)
}

private fun AppearancePalette.description(): String = when (this) {
    AppearancePalette.WARM_PAPER -> "珊瑚与奶油纸张，偏温暖亲密"
    AppearancePalette.MIST_BLUE -> "雾蓝与灰白，安静、清醒、有距离感"
    AppearancePalette.MOSS -> "苔青与米白，自然、松弛、不抢话"
    AppearancePalette.DUSK -> "晚棠与柔紫，夜色里更私密柔和"
}
