package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.ChatType
import com.example.data.model.DisappearTimer
import com.example.data.model.MessageType
import com.example.data.model.ReadStatus
import com.example.ui.components.CallixAvatar
import com.example.ui.components.CallixQrMatrix
import com.example.ui.components.CallixWaveformBars
import com.example.ui.components.E2eeShieldPill
import com.example.ui.components.parseFormattedCallixText
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatThread,
    allChats: List<ChatThread>,
    messages: List<ChatMessage>,
    inChatSearchQuery: String,
    replyingTo: ChatMessage?,
    editingMessage: ChatMessage?,
    isArabic: Boolean,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onStartVoiceCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onSendText: (String) -> Unit,
    onSendAttachment: (MessageType, String, Boolean, Long?, String?, String?, List<String>?, String?, String?) -> Unit,
    onSetReply: (ChatMessage?) -> Unit,
    onSetEdit: (ChatMessage?) -> Unit,
    onReact: (ChatMessage, String) -> Unit,
    onStar: (ChatMessage) -> Unit,
    onPinMessage: (ChatMessage) -> Unit,
    onOpenViewOnce: (ChatMessage) -> Unit,
    onVotePoll: (ChatMessage, Int) -> Unit,
    onForward: (String, ChatMessage) -> Unit,
    onDelete: (ChatMessage, Boolean) -> Unit,
    onSetDisappearingTimer: (DisappearTimer) -> Unit
) {
    BackHandler { onBack() }

    var inputText by remember(editingMessage?.id) { mutableStateOf(editingMessage?.body ?: "") }
    var showInChatSearch by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var selectedMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var viewOnceModalMessage by remember { mutableStateOf<ChatMessage?>(null) }

    // Voice Recording state
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingLocked by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingSeconds = 0
            while (isRecordingVoice) {
                delay(1000)
                recordingSeconds++
            }
        }
    }

    // Play-Policy Compliant Zero-Permission Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSendAttachment(
                    MessageType.IMAGE,
                    if (isArabic) "صورة من المعرض (${uri.lastPathSegment ?: "photo"})" else "Gallery photo",
                    false, null, null, null, null, null, null
                )
            }
        }
    )

    val visibleMessages = remember(messages, inChatSearchQuery) {
        val q = inChatSearchQuery.trim()
        if (q.isEmpty()) messages
        else messages.filter { it.body.contains(q, ignoreCase = true) || it.senderName.contains(q, ignoreCase = true) }
    }
    val pinnedMessage = remember(messages) { messages.lastOrNull { it.pinned } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Glassmorphic Top Bar
        Surface(
            color = CallixTheme.colors.glassSurface,
            tonalElevation = 3.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    CallixAvatar(
                        title = chat.title,
                        colorHex = chat.avatarColorHex,
                        chatType = chat.parsedType,
                        online = chat.online,
                        size = 40.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showSafetyDialog = true }
                    ) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = chat.typingState ?: chat.subtitle ?: if (chat.online) "متصل الآن" else "مشفرة طرف لطرف",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!chat.typingState.isNullOrBlank()) CallixTheme.colors.shieldEmerald else CallixTheme.colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onStartVoiceCall, modifier = Modifier.testTag("chat_voice_call_btn")) {
                        Icon(Icons.Filled.Call, contentDescription = "Voice Call")
                    }
                    IconButton(onClick = onStartVideoCall, modifier = Modifier.testTag("chat_video_call_btn")) {
                        Icon(Icons.Filled.Videocam, contentDescription = "Video Call")
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "بحث داخل المحادثة" else "Search in chat") },
                                leadingIcon = { Icon(Icons.Filled.Search, null) },
                                onClick = { showInChatSearch = !showInChatSearch; showMoreMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "الرسائل المختفية (${chat.parsedTimer.labelAr})" else "Disappearing (${chat.parsedTimer.labelEn})") },
                                leadingIcon = { Icon(Icons.Filled.Timer, null) },
                                onClick = { showTimerDialog = true; showMoreMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "رمز الأمان (E2EE 60 رقم)" else "Safety Code (60 digits)") },
                                leadingIcon = { Icon(Icons.Filled.VerifiedUser, null) },
                                onClick = { showSafetyDialog = true; showMoreMenu = false }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showInChatSearch) {
                    OutlinedTextField(
                        value = inChatSearchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        placeholder = { Text(if (isArabic) "ابحث في الرسائل..." else "Search messages...") },
                        trailingIcon = {
                            IconButton(onClick = { showInChatSearch = false; onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close search")
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                pinnedMessage?.let { pinned ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = pinned.body,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Message List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    E2eeShieldPill(
                        text = if (isArabic) "الرسائل والمكالمات مشفرة من طرف لطرف" else "Messages & calls are end-to-end encrypted"
                    )
                }
            }

            items(visibleMessages, key = { it.id }) { message ->
                MessageBubbleItem(
                    message = message,
                    isGroup = chat.parsedType == ChatType.GROUP || chat.parsedType == ChatType.COMMUNITY,
                    isArabic = isArabic,
                    onTap = {
                        if (message.viewOnce && !message.viewOnceOpened) {
                            onOpenViewOnce(message)
                            viewOnceModalMessage = message
                        } else {
                            selectedMessage = message
                        }
                    },
                    onLongPress = { selectedMessage = message },
                    onVotePoll = { idx -> onVotePoll(message, idx) }
                )
            }
        }

        // @Mention helper bar in Groups
        if ((chat.parsedType == ChatType.GROUP || chat.parsedType == ChatType.COMMUNITY) && inputText.endsWith("@")) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("سارة", "عمر", "نور", "كريم", "الجميع").forEach { member ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.clickable { inputText += "$member " }
                    ) {
                        Text(
                            text = "@$member",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Reply / Edit Banner
        AnimatedVisibility(visible = replyingTo != null || editingMessage != null) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (editingMessage != null) Icons.Filled.Edit else Icons.AutoMirrored.Filled.Reply,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = editingMessage?.body ?: replyingTo?.body.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSetReply(null); onSetEdit(null); inputText = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Cancel")
                    }
                }
            }
        }

        // Bottom Composer / Voice Recorder
        Surface(
            color = CallixTheme.colors.glassSurface,
            tonalElevation = 4.dp
        ) {
            if (chat.parsedType == ChatType.CHANNEL) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "القنوات للبث من جهة واحدة — تفاعل بالإيموجي على المنشورات" else "Channels are one-way broadcasts — react with emoji",
                        style = MaterialTheme.typography.labelMedium,
                        color = CallixTheme.colors.mutedText
                    )
                }
            } else if (isRecordingVoice) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = { isRecordingVoice = false; recordingLocked = false }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Cancel voice", tint = MaterialTheme.colorScheme.error)
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                    Text(
                        text = "%d:%02d".format(recordingSeconds / 60, recordingSeconds % 60),
                        fontWeight = FontWeight.Bold
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        CallixWaveformBars(
                            progress = (recordingSeconds % 10) / 10f,
                            isPlaying = true,
                            tint = CallixBluePrimary,
                            trackColor = MaterialTheme.colorScheme.outline
                        )
                    }
                    TextButton(onClick = { recordingLocked = !recordingLocked }) {
                        Text(if (recordingLocked) "مقفول" else "قفل")
                    }
                    IconButton(
                        onClick = {
                            val dur = recordingSeconds.coerceAtLeast(1).toLong()
                            isRecordingVoice = false
                            recordingLocked = false
                            onSendAttachment(
                                MessageType.VOICE,
                                "رسالة صوتية (0:%02d)".format(dur),
                                false,
                                dur,
                                if (isArabic) "تفريغ نصي تلقائي: رسالة صوتية مسجلة عبر Callix." else "Auto-transcript: Voice note recorded on Callix.",
                                null, null, null, null
                            )
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(CallixBluePrimary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send voice", tint = Color.White)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = { showAttachSheet = true }, modifier = Modifier.testTag("attach_button")) {
                        Icon(Icons.Filled.AttachFile, contentDescription = "Attach")
                    }
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_input"),
                        placeholder = {
                            Text(if (isArabic) "رسالة مشفرة (*عريض* _مائل_)" else "Encrypted message (*bold* _italic_)")
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(24.dp)
                    )
                    if (inputText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                val textToSend = inputText
                                inputText = ""
                                onSendText(textToSend)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CallixBluePrimary)
                                .testTag("send_message_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                        }
                    } else {
                        IconButton(
                            onClick = { isRecordingVoice = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CallixBluePrimary)
                                .testTag("record_voice_button")
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "Record Voice", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Message Action Sheet
    selectedMessage?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMessage = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Emoji Reactions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("❤️", "👍", "😂", "🔥", "👏", "⚡").forEach { emoji ->
                        Text(
                            text = emoji,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onReact(msg, emoji); selectedMessage = null }
                                .padding(8.dp)
                        )
                    }
                }
                ActionSheetLine(Icons.AutoMirrored.Filled.Reply, if (isArabic) "رد على الرسالة" else "Reply") {
                    onSetReply(msg); selectedMessage = null
                }
                ActionSheetLine(Icons.Filled.Forward, if (isArabic) "تحويل (Forward)" else "Forward") {
                    forwardingMessage = msg; selectedMessage = null
                }
                ActionSheetLine(Icons.Filled.Star, if (msg.starred) (if (isArabic) "إزالة النجمة" else "Unstar") else (if (isArabic) "تمييز بنجمة" else "Star")) {
                    onStar(msg); selectedMessage = null
                }
                ActionSheetLine(Icons.Filled.PushPin, if (msg.pinned) (if (isArabic) "إلغاء التثبيت" else "Unpin") else (if (isArabic) "تثبيت الرسالة" else "Pin message")) {
                    onPinMessage(msg); selectedMessage = null
                }
                if (msg.fromMe && msg.parsedType == MessageType.TEXT && !msg.deletedForEveryone) {
                    ActionSheetLine(Icons.Filled.Edit, if (isArabic) "تعديل الرسالة (خلال 15 د)" else "Edit message (<15m)") {
                        onSetEdit(msg); selectedMessage = null
                    }
                }
                ActionSheetLine(Icons.Filled.Delete, if (isArabic) "حذف لي فقط" else "Delete for me") {
                    onDelete(msg, false); selectedMessage = null
                }
                if (msg.fromMe && !msg.deletedForEveryone) {
                    ActionSheetLine(Icons.Filled.Delete, if (isArabic) "حذف لدى الجميع" else "Delete for everyone") {
                        onDelete(msg, true); selectedMessage = null
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Attachments Sheet
    if (showAttachSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    if (isArabic) "إرسال مرفق مشفر" else "Send Encrypted Attachment",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                ActionSheetLine(Icons.Filled.Image, if (isArabic) "اختيار صورة من المعرض (Photo Picker)" else "Pick Photo (Photo Picker)") {
                    showAttachSheet = false
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                ActionSheetLine(Icons.Filled.VisibilityOff, if (isArabic) "صورة عرض مرة واحدة (View Once)" else "View Once Media") {
                    showAttachSheet = false
                    onSendAttachment(MessageType.IMAGE, "صورة خاصة للعرض مرة واحدة", true, null, null, null, null, null, null)
                }
                ActionSheetLine(Icons.Filled.Description, if (isArabic) "مستند PDF" else "PDF Document") {
                    showAttachSheet = false
                    onSendAttachment(MessageType.DOCUMENT, "Callix_Architecture_v2.pdf (1.4 MB)", false, null, null, null, null, null, null)
                }
                ActionSheetLine(Icons.Filled.LocationOn, if (isArabic) "مشاركة الموقع الحالي" else "Share Location") {
                    showAttachSheet = false
                    onSendAttachment(MessageType.LOCATION, "موقعي الحالي • 30.0444° N, 31.2357° E", false, null, null, null, null, null, null)
                }
                ActionSheetLine(Icons.Filled.Contacts, if (isArabic) "مشاركة جهة اتصال" else "Share Contact") {
                    showAttachSheet = false
                    onSendAttachment(MessageType.CONTACT, "جهة اتصال: م. كريم طارق (+20 109 332 4411)", false, null, null, null, null, null, null)
                }
                ActionSheetLine(Icons.Filled.Poll, if (isArabic) "إنشاء استطلاع رأي (Poll)" else "Create Poll") {
                    showAttachSheet = false; showPollDialog = true
                }
                ActionSheetLine(Icons.Filled.Event, if (isArabic) "إنشاء حدث (Event)" else "Create Event") {
                    showAttachSheet = false; showEventDialog = true
                }
                ActionSheetLine(Icons.Filled.EmojiEmotions, if (isArabic) "ملصق / GIF متحرك" else "Sticker / GIF") {
                    showAttachSheet = false
                    onSendAttachment(MessageType.STICKER, "🚀 Callix Nitro Sticker!", false, null, null, null, null, null, null)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Create Poll Dialog
    if (showPollDialog) {
        var q by remember { mutableStateOf("") }
        var opt1 by remember { mutableStateOf("نعم") }
        var opt2 by remember { mutableStateOf("لا") }
        AlertDialog(
            onDismissRequest = { showPollDialog = false },
            title = { Text(if (isArabic) "استطلاع رأي جديد" else "New Poll") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text(if (isArabic) "السؤال" else "Question") })
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text(if (isArabic) "الخيار 1" else "Option 1") })
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text(if (isArabic) "الخيار 2" else "Option 2") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (q.isNotBlank()) {
                        onSendAttachment(MessageType.POLL, q, false, null, null, q, listOf(opt1, opt2), null, null)
                    }
                    showPollDialog = false
                }) { Text(if (isArabic) "إرسال" else "Send") }
            },
            dismissButton = { TextButton(onClick = { showPollDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    // Create Event Dialog
    if (showEventDialog) {
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("غداً • 8:00 مساءً") }
        AlertDialog(
            onDismissRequest = { showEventDialog = false },
            title = { Text(if (isArabic) "حدث جديد" else "New Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isArabic) "عنوان الحدث" else "Event Title") })
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text(if (isArabic) "الموعد" else "Time") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        onSendAttachment(MessageType.EVENT, "$title — $time", false, null, null, null, null, title, time)
                    }
                    showEventDialog = false
                }) { Text(if (isArabic) "إرسال" else "Send") }
            },
            dismissButton = { TextButton(onClick = { showEventDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    // Forward target chooser
    forwardingMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { forwardingMessage = null },
            title = { Text(if (isArabic) "تحويل إلى..." else "Forward to...") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    allChats.filter { it.id != chat.id }.take(5).forEach { target ->
                        TextButton(onClick = {
                            onForward(target.id, msg)
                            forwardingMessage = null
                        }) {
                            Text(target.title)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { forwardingMessage = null }) { Text(if (isArabic) "إغلاق" else "Close") } }
        )
    }

    // View Once Revealed Dialog
    viewOnceModalMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewOnceModalMessage = null },
            title = { Text(if (isArabic) "عرض مرة واحدة" else "View Once") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = CallixBluePrimary, modifier = Modifier.size(44.dp))
                    Text(msg.body, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (isArabic) "سيختفي هذا المحتوى فور إغلاق النافذة ولا يمكن حفظه." else "This media disappears once closed.",
                        style = MaterialTheme.typography.labelMedium,
                        color = CallixTheme.colors.mutedText
                    )
                }
            },
            confirmButton = { TextButton(onClick = { viewOnceModalMessage = null }) { Text(if (isArabic) "إغلاق" else "Close") } }
        )
    }

    // Disappearing Messages Timer Dialog
    if (showTimerDialog) {
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            title = { Text(if (isArabic) "مؤقت الرسائل المختفية" else "Disappearing Messages") },
            text = {
                Column {
                    DisappearTimer.entries.forEach { timer ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetDisappearingTimer(timer)
                                    showTimerDialog = false
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isArabic) timer.labelAr else timer.labelEn)
                            if (chat.parsedTimer == timer) {
                                Icon(Icons.Filled.Done, contentDescription = null, tint = CallixBluePrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTimerDialog = false }) { Text(if (isArabic) "إغلاق" else "Close") } }
        )
    }

    // E2EE 60-Digit Safety Number + QR Dialog
    if (showSafetyDialog) {
        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            title = { Text(if (isArabic) "رمز أمان التشفير التام" else "End-to-End Safety Code") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CallixQrMatrix(seedData = chat.e2eeSafetyCode ?: chat.id)
                    Text(
                        text = chat.e2eeSafetyCode ?: "48291 90312 77410 55192 33814 61902 84721 10948 56231 73840 91024 65718",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = if (isArabic) "لا يتم تخزين الرسائل على الخادم بعد تسليمها." else "Messages are never stored on servers after delivery.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CallixTheme.colors.mutedText
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showSafetyDialog = false }) { Text(if (isArabic) "تم" else "Done") } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleItem(
    message: ChatMessage,
    isGroup: Boolean,
    isArabic: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onVotePoll: (Int) -> Unit
) {
    val fromMe = message.fromMe
    val align = if (fromMe) Alignment.End else Alignment.Start
    var playingVoice by remember { mutableStateOf(false) }
    var voiceSpeed by remember { mutableFloatStateOf(1f) }
    var voiceProgress by remember { mutableFloatStateOf(0f) }
    var showTranscript by remember { mutableStateOf(false) }

    LaunchedEffect(playingVoice, voiceSpeed) {
        if (playingVoice) {
            while (playingVoice && voiceProgress < 1f) {
                delay((200 / voiceSpeed).toLong())
                voiceProgress = (voiceProgress + 0.08f).coerceAtMost(1f)
                if (voiceProgress >= 1f) {
                    playingVoice = false
                    voiceProgress = 0f
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (fromMe) 20.dp else 6.dp,
                        bottomEnd = if (fromMe) 6.dp else 20.dp
                    )
                )
                .then(
                    if (fromMe) {
                        Modifier.background(
                            Brush.linearGradient(
                                listOf(
                                    CallixTheme.colors.outgoingBubbleStart,
                                    CallixTheme.colors.outgoingBubbleEnd
                                )
                            )
                        )
                    } else {
                        Modifier
                            .background(CallixTheme.colors.incomingBubble)
                            .border(1.dp, CallixTheme.colors.subtleBorder, RoundedCornerShape(20.dp))
                    }
                )
                .combinedClickable(onClick = onTap, onLongClick = onLongPress)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val contentColor = if (fromMe) Color.White else MaterialTheme.colorScheme.onSurface
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isGroup && !fromMe) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        color = CallixCyanSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!message.replyPreview.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(contentColor.copy(alpha = 0.12f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = message.replyPreview,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                when (message.parsedType) {
                    MessageType.VOICE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { playingVoice = !playingVoice },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(contentColor.copy(alpha = 0.18f))
                            ) {
                                Icon(
                                    imageVector = if (playingVoice) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "Play voice",
                                    tint = contentColor
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                CallixWaveformBars(
                                    progress = voiceProgress,
                                    isPlaying = playingVoice,
                                    tint = contentColor,
                                    trackColor = contentColor.copy(alpha = 0.35f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = contentColor.copy(alpha = 0.2f),
                                modifier = Modifier.clickable {
                                    voiceSpeed = when (voiceSpeed) {
                                        1f -> 1.5f
                                        1.5f -> 2f
                                        else -> 1f
                                    }
                                }
                            ) {
                                Text(
                                    text = if (voiceSpeed == 1.5f) "1.5x" else "${voiceSpeed.toInt()}x",
                                    color = contentColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (!message.voiceTranscript.isNullOrBlank()) {
                            Text(
                                text = if (showTranscript) message.voiceTranscript else (if (isArabic) "عرض التفريغ النصي ▾" else "Show transcript ▾"),
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.85f),
                                modifier = Modifier.clickable { showTranscript = !showTranscript }
                            )
                        }
                    }

                    MessageType.POLL -> {
                        val options = message.pollOptions.orEmpty()
                        val votes = message.pollVotes ?: options.map { 0L }
                        val total = votes.sum().coerceAtLeast(1L)
                        Text(
                            text = "📊 ${message.pollQuestion ?: message.body}",
                            color = contentColor,
                            fontWeight = FontWeight.Bold
                        )
                        options.forEachIndexed { idx, opt ->
                            val count = votes.getOrElse(idx) { 0L }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(contentColor.copy(alpha = 0.12f))
                                    .clickable { onVotePoll(idx) }
                                    .padding(8.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(opt, color = contentColor, style = MaterialTheme.typography.bodyMedium)
                                    Text("$count", color = contentColor, style = MaterialTheme.typography.labelMedium)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { count.toFloat() / total.toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                                    color = if (fromMe) Color.White else CallixBluePrimary,
                                    trackColor = contentColor.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }

                    MessageType.EVENT -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Event, contentDescription = null, tint = contentColor)
                            Column {
                                Text(message.eventTitle ?: message.body, color = contentColor, fontWeight = FontWeight.Bold)
                                Text(message.eventTime.orEmpty(), color = contentColor.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    else -> {
                        if (message.viewOnce) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = contentColor)
                                Text(
                                    text = if (message.viewOnceOpened) (if (isArabic) "تم فتح الوسائط" else "Opened") else (if (isArabic) "صورة عرض مرة واحدة — اضغط للعرض" else "View Once Photo — Tap to open"),
                                    color = contentColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            Text(
                                text = parseFormattedCallixText(
                                    raw = message.body,
                                    codeBg = contentColor.copy(alpha = 0.16f)
                                ),
                                color = contentColor,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                // Meta footer: starred, edited, read receipts
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (message.starred) {
                        Icon(Icons.Filled.Star, contentDescription = "Starred", tint = Color(0xFFFBBF24), modifier = Modifier.size(12.dp))
                    }
                    if (message.edited) {
                        Text(
                            text = if (isArabic) "معدّلة" else "Edited",
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.75f)
                        )
                    }
                    if (fromMe) {
                        when (message.parsedReadStatus) {
                            ReadStatus.SENT -> Icon(Icons.Filled.Done, contentDescription = "Sent", tint = contentColor.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                            ReadStatus.DELIVERED -> Icon(Icons.Filled.DoneAll, contentDescription = "Delivered", tint = contentColor.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                            ReadStatus.READ -> Icon(Icons.Filled.DoneAll, contentDescription = "Read", tint = Color(0xFF7DD3FC), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        if (!message.reactionEmoji.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = message.reactionEmoji,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ActionSheetLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
