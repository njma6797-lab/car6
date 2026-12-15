package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatThread
import com.example.data.model.ChatType
import com.example.data.model.StatusItem
import com.example.data.model.StatusMediaType
import com.example.data.model.StatusPrivacyMode
import com.example.ui.components.CallixAvatar
import com.example.ui.components.GlassChip
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixTheme

@Composable
fun UpdatesScreen(
    statuses: List<StatusItem>,
    chats: List<ChatThread>,
    isArabic: Boolean,
    onPublishStatus: (String, StatusMediaType, StatusPrivacyMode) -> Unit,
    onReactStatus: (String, String) -> Unit,
    onToggleMuteStatus: (StatusItem) -> Unit,
    onOpenChat: (ChatThread) -> Unit
) {
    var viewingStatus by remember { mutableStateOf<StatusItem?>(null) }
    var showPublishDialog by remember { mutableStateOf(false) }

    val communitiesAndChannels = remember(chats) {
        chats.filter { it.parsedType == ChatType.COMMUNITY || it.parsedType == ChatType.CHANNEL }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "الحالة والمجتمعات" else "Status & Communities",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) "تختفي الحالات تلقائياً بعد 24 ساعة" else "Status updates disappear after 24 hours",
                        style = MaterialTheme.typography.labelMedium,
                        color = CallixTheme.colors.mutedText
                    )
                }
                Button(
                    onClick = { showPublishDialog = true },
                    modifier = Modifier.testTag("add_status_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isArabic) "إضافة حالة" else "Add Status")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(statuses, key = { it.id }) { status ->
                    val cardColor = Color(status.bgColorHex ?: 0xFF0A84FFL)
                    Surface(
                        modifier = Modifier
                            .width(148.dp)
                            .height(190.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { viewingStatus = status },
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(cardColor.copy(alpha = if (status.muted) 0.25f else 0.82f), Color(0xFF0B1120))
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, CallixCyanSecondary, CircleShape)
                                        .background(cardColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = status.authorName.take(1),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (status.muted) {
                                    Icon(Icons.Filled.NotificationsOff, contentDescription = "Muted", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }

                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(
                                    text = status.textContent,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 3
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = status.authorName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "👁 ${status.viewCount}",
                                        color = Color.White.copy(alpha = 0.8f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "المجتمعات والقنوات" else "Communities & Channels",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(communitiesAndChannels, key = { it.id }) { item ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenChat(item) },
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallixAvatar(
                        title = item.title,
                        colorHex = item.avatarColorHex,
                        chatType = item.parsedType,
                        online = item.online
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (item.parsedType == ChatType.COMMUNITY) Icons.Filled.Groups else Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = CallixCyanSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = item.subtitle ?: item.lastMessagePreview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CallixTheme.colors.mutedText
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    // Status Story Viewer Dialog
    viewingStatus?.let { st ->
        var replyText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { viewingStatus = null },
            title = {
                Column {
                    LinearProgressIndicator(progress = { 1f }, modifier = Modifier.fillMaxWidth().height(3.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(st.authorName, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onToggleMuteStatus(st); viewingStatus = null }) {
                            Icon(Icons.Filled.NotificationsOff, contentDescription = "Mute status")
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(st.bgColorHex ?: 0xFF0A84FFL))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = st.textContent,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${st.viewCount} مشاهدة • ${if (isArabic) st.parsedPrivacy.labelAr else st.parsedPrivacy.labelEn}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    if (!st.viewerNames.isNullOrEmpty()) {
                        Text(
                            text = (if (isArabic) "شاهدها: " else "Viewed by: ") + st.viewerNames.joinToString("، "),
                            style = MaterialTheme.typography.labelSmall,
                            color = CallixTheme.colors.mutedText
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("❤️", "🔥", "👏", "😍").forEach { emoji ->
                            Text(
                                text = emoji,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onReactStatus(st.id, emoji) }
                                    .padding(6.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text(if (isArabic) "رد خاص على الحالة..." else "Private reply...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingStatus = null }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }

    // Publish Status Dialog
    if (showPublishDialog) {
        var text by remember { mutableStateOf("") }
        var mediaType by remember { mutableStateOf(StatusMediaType.TEXT) }
        var privacy by remember { mutableStateOf(StatusPrivacyMode.CONTACTS) }

        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            title = { Text(if (isArabic) "نشر حالة جديدة (24 ساعة)" else "Publish 24h Status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(if (isArabic) "محتوى الحالة" else "Status content") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusMediaType.entries.forEach { t ->
                            GlassChip(label = t.name, selected = mediaType == t, onClick = { mediaType = t })
                        }
                    }
                    Text(if (isArabic) "من يشاهد الحالة؟" else "Who can view?", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPrivacyMode.entries.forEach { p ->
                            GlassChip(
                                label = if (isArabic) p.labelAr else p.labelEn,
                                selected = privacy == p,
                                onClick = { privacy = p }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onPublishStatus(text, mediaType, privacy)
                    showPublishDialog = false
                }) { Text(if (isArabic) "نشر" else "Publish") }
            },
            dismissButton = { TextButton(onClick = { showPublishDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }
}
