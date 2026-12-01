package com.xinyu.companion.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xinyu.companion.domain.CompanionProfile
import com.xinyu.companion.domain.ConversationOverview
import com.xinyu.companion.ui.components.CompanionAvatar
import com.xinyu.companion.ui.workspace.WorkspaceUiState

@Composable
fun ChatDrawer(
    companionName: String,
    workspaceState: WorkspaceUiState,
    onSelectCompanion: (String) -> Unit,
    onSelectConversation: (String) -> Unit,
    onCreateConversation: () -> Unit,
    onCreateCompanion: (String) -> Unit,
    onOpenCurrentChat: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var showNewCompanionDialog by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        modifier = Modifier.width(328.dp),
        drawerContainerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 16.dp),
        ) {
            DrawerBrand(companionName)
            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                DrawerSectionTitle("角色")
                workspaceState.companions.forEach { profile ->
                    CompanionDrawerEntry(
                        profile = profile,
                        selected = profile.id == workspaceState.selection.companionId,
                        onClick = {
                            onSelectCompanion(profile.id)
                            onOpenCurrentChat()
                        },
                    )
                }
                TextButton(
                    onClick = { showNewCompanionDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("新建角色")
                }

                Spacer(Modifier.height(14.dp))
                DrawerSectionTitle("对话")
                workspaceState.conversations.forEach { conversation ->
                    ConversationDrawerEntry(
                        conversation = conversation,
                        selected = conversation.id == workspaceState.selection.conversationId,
                        onClick = {
                            onSelectConversation(conversation.id)
                            onOpenCurrentChat()
                        },
                    )
                }
                TextButton(
                    onClick = {
                        onCreateConversation()
                        onOpenCurrentChat()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("新建对话")
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            )
            Spacer(Modifier.height(10.dp))
            SimpleDrawerEntry(
                icon = Icons.Outlined.Settings,
                title = "设置",
                onClick = onOpenSettings,
            )
        }
    }

    if (showNewCompanionDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCompanionDialog = false },
            title = { Text("新建角色") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("新角色拥有独立的长期记忆和对话。")
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it.take(CompanionProfile.MAX_NAME_LENGTH)
                        },
                        label = { Text("角色名") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateCompanion(name.trim().ifBlank { "新的角色" })
                        showNewCompanionDialog = false
                        onOpenCurrentChat()
                    },
                ) {
                    Text("创建")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCompanionDialog = false }) {
                    Text("取消")
                }
            },
        )
    }
}

@Composable
private fun CompanionDrawerEntry(
    profile: CompanionProfile,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = {
            Text(
                profile.displayName,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        },
        icon = {
            CompanionAvatar(
                name = profile.displayName,
                avatarPath = profile.avatarPath,
                size = 27.dp,
                prominent = false,
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = drawerItemColors(),
    )
}

@Composable
private fun ConversationDrawerEntry(
    conversation: ConversationOverview,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = {
            Text(
                conversation.title,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        },
        icon = {
            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null)
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = drawerItemColors(),
    )
}

@Composable
private fun SimpleDrawerEntry(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text(title) },
        icon = { Icon(icon, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = drawerItemColors(),
    )
}

@Composable
private fun drawerItemColors() = NavigationDrawerItemDefaults.colors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedContainerColor = MaterialTheme.colorScheme.background,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
)

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        title,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DrawerBrand(currentCompanionName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    currentCompanionName.firstOrNull()?.toString() ?: "言",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Column {
            Text(
                "言语",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "当前角色 · $currentCompanionName",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
