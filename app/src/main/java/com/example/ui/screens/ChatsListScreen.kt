package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChatFilterTab
import com.example.data.model.ChatThread
import com.example.data.model.ChatType
import com.example.data.model.UiState
import com.example.ui.components.CallixAvatar
import com.example.ui.components.GlassChip
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatsListScreen(
    chatsState: UiState<List<ChatThread>>,
    filterTab: ChatFilterTab,
    searchQuery: String,
    unlockedChatIds: Set<String>,
    expectedPin: String,
    isArabic: Boolean,
    isCloudSynced: Boolean,
    onFilterChange: (ChatFilterTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenChat: (ChatThread) -> Unit,
    onUnlockChat: (String) -> Unit,
    onTogglePin: (ChatThread) -> Unit,
    onToggleArchive: (ChatThread) -> Unit,
    onToggleMute: (ChatThread) -> Unit,
    onToggleLock: (ChatThread) -> Unit,
    onToggleFavorite: (ChatThread) -> Unit,
    onCreateChat: (String, ChatType, Long) -> Unit,
    onOpenLinkedDevices: () -> Unit
) {
    var showSearch by remember { mutableStateOf(false) }
    var actionTargetChat by remember { mutableStateOf<ChatThread?>(null) }
    var lockedPromptChat by remember { mutableStateOf<ChatThread?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = CallixBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("new_chat_fab")
            ) {
                Icon(Icons.Filled.AddComment, contentDescription = if (isArabic) "محادثة جديدة" else "New Chat")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Glassmorphic Header
            Surface(
                color = CallixTheme.colors.glassSurface,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.callix_emblem),
                                contentDescription = "Callix",
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column {
                                Text(
                                    text = "Callix",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isCloudSynced) {
                                        if (isArabic) "متزامن سحابياً • E2EE" else "Cloud Synced • E2EE"
                                    } else {
                                        if (isArabic) "وضع محلي • E2EE" else "Local Mode • E2EE"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CallixTheme.colors.shieldEmerald
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = onOpenLinkedDevices,
                                modifier = Modifier.testTag("qr_link_shortcut")
                            ) {
                                Icon(
                                    Icons.Filled.QrCodeScanner,
                                    contentDescription = if (isArabic) "ربط الويب" else "Link Web"
                                )
                            }
                            IconButton(
                                onClick = {
                                    showSearch = !showSearch
                                    if (!showSearch) onSearchChange("")
                                },
                                modifier = Modifier.testTag("search_chats_button")
                            ) {
                                Icon(
                                    imageVector = if (showSearch) Icons.Filled.Close else Icons.Filled.Search,
                                    contentDescription = if (isArabic) "بحث" else "Search"
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .testTag("search_chats_input"),
                            placeholder = {
                                Text(if (isArabic) "ابحث في المحادثات والمجموعات..." else "Search chats & groups...")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Chat Lists Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            ChatFilterTab.ALL to (if (isArabic) "الكل" else "All"),
                            ChatFilterTab.UNREAD to (if (isArabic) "غير المقروءة" else "Unread"),
                            ChatFilterTab.FAVORITES to (if (isArabic) "المفضلة" else "Favorites"),
                            ChatFilterTab.GROUPS to (if (isArabic) "المجموعات" else "Groups"),
                            ChatFilterTab.ARCHIVED to (if (isArabic) "المؤرشفة" else "Archived")
                        )
                        tabs.forEach { (tab, label) ->
                            GlassChip(
                                label = label,
                                selected = filterTab == tab,
                                onClick = { onFilterChange(tab) },
                                modifier = Modifier.testTag("filter_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            when (chatsState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(chatsState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(chatsState.data, filterTab, searchQuery) {
                        chatsState.data.filter { chat ->
                            val matchesTab = when (filterTab) {
                                ChatFilterTab.ALL -> !chat.archived
                                ChatFilterTab.UNREAD -> !chat.archived && chat.unreadCount > 0
                                ChatFilterTab.FAVORITES -> !chat.archived && chat.favorite
                                ChatFilterTab.GROUPS -> !chat.archived && (chat.parsedType == ChatType.GROUP || chat.parsedType == ChatType.COMMUNITY)
                                ChatFilterTab.ARCHIVED -> chat.archived
                            }
                            val q = searchQuery.trim()
                            val matchesSearch = q.isEmpty() ||
                                chat.title.contains(q, ignoreCase = true) ||
                                chat.lastMessagePreview.contains(q, ignoreCase = true)
                            matchesTab && matchesSearch
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isArabic) "لا توجد محادثات مطابقة" else "No matching chats",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isArabic) "اضغط على زر المحادثة الجديدة للبدء فوراً" else "Tap the new chat button to get started",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filtered, key = { it.id }) { chat ->
                                ChatThreadRow(
                                    chat = chat,
                                    isLockedAndHidden = chat.locked && chat.id !in unlockedChatIds,
                                    isArabic = isArabic,
                                    onClick = {
                                        if (chat.locked && chat.id !in unlockedChatIds) {
                                            pinInput = ""
                                            pinError = false
                                            lockedPromptChat = chat
                                        } else {
                                            onOpenChat(chat)
                                        }
                                    },
                                    onLongClick = { actionTargetChat = chat }
                                )
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }

    // Lock PIN Prompt Dialog
    lockedPromptChat?.let { chat ->
        AlertDialog(
            onDismissRequest = { lockedPromptChat = null },
            title = { Text(if (isArabic) "محادثة مقفلة" else "Locked Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isArabic) "أدخل رمز القفل لفتح محادثة ${chat.title} (الافتراضي: $expectedPin)"
                        else "Enter PIN to unlock ${chat.title} (default: $expectedPin)"
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = false },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError,
                        label = { Text("PIN") }
                    )
                    if (pinError) {
                        Text(
                            if (isArabic) "رمز غير صحيح" else "Incorrect PIN",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pinInput == expectedPin) {
                        onUnlockChat(chat.id)
                        lockedPromptChat = null
                        onOpenChat(chat)
                    } else {
                        pinError = true
                    }
                }) {
                    Text(if (isArabic) "فتح" else "Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = { lockedPromptChat = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    // Long-press Chat Actions Bottom Sheet
    actionTargetChat?.let { chat ->
        ModalBottomSheet(onDismissRequest = { actionTargetChat = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = chat.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                SheetActionRow(
                    icon = Icons.Filled.PushPin,
                    label = if (chat.pinned) (if (isArabic) "إلغاء التثبيت" else "Unpin") else (if (isArabic) "تثبيت في الأعلى (حتى 3)" else "Pin to top (max 3)")
                ) { onTogglePin(chat); actionTargetChat = null }
                SheetActionRow(
                    icon = Icons.Filled.Favorite,
                    label = if (chat.favorite) (if (isArabic) "إزالة من المفضلة" else "Remove favorite") else (if (isArabic) "إضافة للمفضلة" else "Add to favorites")
                ) { onToggleFavorite(chat); actionTargetChat = null }
                SheetActionRow(
                    icon = Icons.Filled.NotificationsOff,
                    label = if (chat.muted) (if (isArabic) "إلغاء الكتم" else "Unmute") else (if (isArabic) "كتم الإشعارات" else "Mute notifications")
                ) { onToggleMute(chat); actionTargetChat = null }
                SheetActionRow(
                    icon = Icons.Filled.Lock,
                    label = if (chat.locked) (if (isArabic) "إلغاء قفل المحادثة" else "Unlock chat") else (if (isArabic) "قفل المحادثة بباسورد" else "Lock chat with PIN")
                ) { onToggleLock(chat); actionTargetChat = null }
                SheetActionRow(
                    icon = if (chat.archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                    label = if (chat.archived) (if (isArabic) "إلغاء الأرشفة" else "Unarchive") else (if (isArabic) "أرشفة المحادثة" else "Archive chat")
                ) { onToggleArchive(chat); actionTargetChat = null }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Create New Chat / Group / Community / Channel / Broadcast Dialog
    if (showCreateDialog) {
        var newTitle by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf(ChatType.DIRECT) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (isArabic) "إنشاء محادثة / مجموعة / قناة" else "New Chat / Group / Channel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text(if (isArabic) "الاسم" else "Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            ChatType.DIRECT to (if (isArabic) "محادثة" else "Chat"),
                            ChatType.GROUP to (if (isArabic) "مجموعة" else "Group"),
                            ChatType.COMMUNITY to (if (isArabic) "مجتمع" else "Community"),
                            ChatType.CHANNEL to (if (isArabic) "قناة" else "Channel"),
                            ChatType.BROADCAST to (if (isArabic) "بث" else "Broadcast")
                        ).forEach { (type, lbl) ->
                            GlassChip(
                                label = lbl,
                                selected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val count = when (selectedType) {
                        ChatType.GROUP -> 24L
                        ChatType.COMMUNITY -> 250L
                        ChatType.CHANNEL -> 1024L
                        ChatType.BROADCAST -> 12L
                        ChatType.DIRECT -> 2L
                    }
                    onCreateChat(newTitle, selectedType, count)
                    showCreateDialog = false
                }) {
                    Text(if (isArabic) "إنشاء" else "Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatThreadRow(
    chat: ChatThread,
    isLockedAndHidden: Boolean,
    isArabic: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("chat_item_${chat.id}"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (chat.pinned) 2.dp else 0.dp,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CallixAvatar(
                title = chat.title,
                colorHex = chat.avatarColorHex,
                chatType = chat.parsedType,
                online = chat.online
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (chat.locked) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = CallixCyanSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = chat.lastMessageTimeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary else CallixTheme.colors.mutedText
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val previewText = when {
                        isLockedAndHidden -> if (isArabic) "🔒 محادثة مقفلة — اضغط للفتح" else "🔒 Locked chat — tap to unlock"
                        !chat.typingState.isNullOrBlank() -> chat.typingState
                        else -> chat.lastMessagePreview
                    }
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (!chat.typingState.isNullOrBlank() && !isLockedAndHidden) {
                            CallixTheme.colors.shieldEmerald
                        } else {
                            CallixTheme.colors.mutedText
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (chat.disappearingTimer != "OFF") {
                            Icon(
                                Icons.Filled.Timer,
                                contentDescription = "Disappearing",
                                tint = CallixTheme.colors.mutedText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (chat.muted) {
                            Icon(
                                Icons.Filled.NotificationsOff,
                                contentDescription = "Muted",
                                tint = CallixTheme.colors.mutedText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (chat.pinned) {
                            Icon(
                                Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(CallixBluePrimary)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
