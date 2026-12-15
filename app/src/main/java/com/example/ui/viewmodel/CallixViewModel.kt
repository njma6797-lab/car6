package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActiveCallPhase
import com.example.data.model.ActiveCallSession
import com.example.data.model.CallDirection
import com.example.data.model.CallKind
import com.example.data.model.CallRecord
import com.example.data.model.ChatFilterTab
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.ChatType
import com.example.data.model.DisappearTimer
import com.example.data.model.ExtendedSettingsState
import com.example.data.model.LinkedDevice
import com.example.data.model.MessageType
import com.example.data.model.StatusItem
import com.example.data.model.StatusMediaType
import com.example.data.model.StatusPrivacyMode
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.CallixRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CallixViewModel(
    private val repository: CallixRepository,
    val currentUserId: String,
    initialDisplayName: String?,
    initialEmail: String?
) : ViewModel() {

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    private val _chatFilter = MutableStateFlow(ChatFilterTab.ALL)
    val chatFilter: StateFlow<ChatFilterTab> = _chatFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _inChatSearchQuery = MutableStateFlow("")
    val inChatSearchQuery: StateFlow<String> = _inChatSearchQuery.asStateFlow()

    private val _replyingTo = MutableStateFlow<ChatMessage?>(null)
    val replyingTo: StateFlow<ChatMessage?> = _replyingTo.asStateFlow()

    private val _editingMessage = MutableStateFlow<ChatMessage?>(null)
    val editingMessage: StateFlow<ChatMessage?> = _editingMessage.asStateFlow()

    private val _activeCall = MutableStateFlow(ActiveCallSession())
    val activeCall: StateFlow<ActiveCallSession> = _activeCall.asStateFlow()

    private val _extendedSettings = MutableStateFlow(ExtendedSettingsState())
    val extendedSettings: StateFlow<ExtendedSettingsState> = _extendedSettings.asStateFlow()

    private val _unlockedChatIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedChatIds: StateFlow<Set<String>> = _unlockedChatIds.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var callTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureCloudSeeded(currentUserId, initialDisplayName, initialEmail)
        }
    }

    val profile: StateFlow<UserProfile> = repository.observeProfile(currentUserId)
        .catch { error -> unwrapOrRethrow(error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserProfile(userId = currentUserId)
        )

    val chatsState: StateFlow<UiState<List<ChatThread>>> = repository.observeChats(currentUserId)
        .map<List<ChatThread>, UiState<List<ChatThread>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing chats", root)
            emit(UiState.Error(root.message ?: "تعذر تحميل المحادثات"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val activeMessages: StateFlow<List<ChatMessage>> = _selectedChatId
        .flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeMessages(currentUserId, chatId)
        }
        .catch { error -> unwrapOrRethrow(error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val statuses: StateFlow<List<StatusItem>> = repository.observeStatuses(currentUserId)
        .catch { error -> unwrapOrRethrow(error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val calls: StateFlow<List<CallRecord>> = repository.observeCalls(currentUserId)
        .catch { error -> unwrapOrRethrow(error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val linkedDevices: StateFlow<List<LinkedDevice>> = repository.observeLinkedDevices(currentUserId)
        .catch { error -> unwrapOrRethrow(error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    private fun unwrapOrRethrow(error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error: ${(firestoreError ?: error).message}")
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showNotice(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setFilterTab(tab: ChatFilterTab) {
        _chatFilter.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setInChatSearchQuery(query: String) {
        _inChatSearchQuery.value = query
    }

    fun openChat(chatId: String?) {
        _selectedChatId.value = chatId
        _inChatSearchQuery.value = ""
        _replyingTo.value = null
        _editingMessage.value = null
        if (chatId != null) {
            viewModelScope.launch {
                repository.updateChatFlags(
                    userId = currentUserId,
                    chatId = chatId,
                    updates = mapOf("unreadCount" to 0L),
                    localTransform = { it.copy(unreadCount = 0L) }
                )
            }
        }
    }

    fun unlockChat(chatId: String) {
        _unlockedChatIds.update { it + chatId }
    }

    fun setReplyingTo(message: ChatMessage?) {
        _replyingTo.value = message
        _editingMessage.value = null
    }

    fun setEditingMessage(message: ChatMessage?) {
        _editingMessage.value = message
        _replyingTo.value = null
    }

    fun sendTextOrEditedMessage(chatId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val editing = _editingMessage.value
        if (editing != null) {
            _editingMessage.value = null
            viewModelScope.launch {
                val result = repository.updateMessageFields(
                    userId = currentUserId,
                    chatId = chatId,
                    messageId = editing.id,
                    updates = mapOf("body" to clean, "edited" to true),
                    localTransform = { it.copy(body = clean, edited = true) }
                )
                if (result.isFailure) showNotice("تعذر تعديل الرسالة")
            }
            return
        }

        val reply = _replyingTo.value
        _replyingTo.value = null
        viewModelScope.launch {
            val result = repository.sendMessage(
                userId = currentUserId,
                chatId = chatId,
                senderName = profile.value.displayName,
                msgType = MessageType.TEXT,
                body = clean,
                replyToId = reply?.id,
                replyPreview = reply?.body?.take(80)
            )
            if (result.isFailure) showNotice("تعذر إرسال الرسالة")
        }
    }

    fun sendRichAttachment(
        chatId: String,
        msgType: MessageType,
        body: String,
        viewOnce: Boolean = false,
        voiceDurationSec: Long? = null,
        voiceTranscript: String? = null,
        pollQuestion: String? = null,
        pollOptions: List<String>? = null,
        eventTitle: String? = null,
        eventTime: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.sendMessage(
                userId = currentUserId,
                chatId = chatId,
                senderName = profile.value.displayName,
                msgType = msgType,
                body = body,
                viewOnce = viewOnce,
                voiceDurationSec = voiceDurationSec,
                voiceTranscript = voiceTranscript,
                pollQuestion = pollQuestion,
                pollOptions = pollOptions,
                eventTitle = eventTitle,
                eventTime = eventTime
            )
            if (result.isFailure) showNotice("تعذر إرسال المرفق")
        }
    }

    fun toggleMessageReaction(chatId: String, message: ChatMessage, emoji: String) {
        val nextEmoji = if (message.reactionEmoji == emoji) "" else emoji
        viewModelScope.launch {
            repository.updateMessageFields(
                userId = currentUserId,
                chatId = chatId,
                messageId = message.id,
                updates = mapOf("reactionEmoji" to nextEmoji),
                localTransform = { it.copy(reactionEmoji = nextEmoji.ifEmpty { null }) }
            )
        }
    }

    fun toggleStarMessage(chatId: String, message: ChatMessage) {
        val next = !message.starred
        viewModelScope.launch {
            repository.updateMessageFields(
                userId = currentUserId,
                chatId = chatId,
                messageId = message.id,
                updates = mapOf("starred" to next),
                localTransform = { it.copy(starred = next) }
            )
        }
    }

    fun togglePinMessage(chatId: String, message: ChatMessage) {
        val next = !message.pinned
        viewModelScope.launch {
            repository.updateMessageFields(
                userId = currentUserId,
                chatId = chatId,
                messageId = message.id,
                updates = mapOf("pinned" to next),
                localTransform = { it.copy(pinned = next) }
            )
        }
    }

    fun openViewOnce(chatId: String, message: ChatMessage) {
        if (!message.viewOnce || message.viewOnceOpened) return
        viewModelScope.launch {
            repository.updateMessageFields(
                userId = currentUserId,
                chatId = chatId,
                messageId = message.id,
                updates = mapOf("viewOnceOpened" to true),
                localTransform = { it.copy(viewOnceOpened = true) }
            )
        }
    }

    fun votePoll(chatId: String, message: ChatMessage, optionIndex: Int) {
        val currentVotes = message.pollVotes ?: message.pollOptions?.map { 0L } ?: return
        if (optionIndex !in currentVotes.indices) return
        val nextVotes = currentVotes.mapIndexed { idx, count -> if (idx == optionIndex) count + 1 else count }
        viewModelScope.launch {
            repository.updateMessageFields(
                userId = currentUserId,
                chatId = chatId,
                messageId = message.id,
                updates = mapOf("pollVotes" to nextVotes),
                localTransform = { it.copy(pollVotes = nextVotes) }
            )
        }
    }

    fun forwardMessage(targetChatId: String, message: ChatMessage) {
        viewModelScope.launch {
            repository.sendMessage(
                userId = currentUserId,
                chatId = targetChatId,
                senderName = profile.value.displayName,
                msgType = message.parsedType,
                body = "↪ محوّلة: ${message.body}"
            )
            showNotice("تم تحويل الرسالة بنجاح")
        }
    }

    fun deleteMessage(chatId: String, message: ChatMessage, forEveryone: Boolean) {
        viewModelScope.launch {
            if (forEveryone) {
                repository.updateMessageFields(
                    userId = currentUserId,
                    chatId = chatId,
                    messageId = message.id,
                    updates = mapOf("deletedForEveryone" to true, "body" to "تم حذف هذه الرسالة لدى الجميع"),
                    localTransform = {
                        it.copy(deletedForEveryone = true, body = "تم حذف هذه الرسالة لدى الجميع")
                    }
                )
            } else {
                repository.deleteMessageForMe(currentUserId, chatId, message.id)
            }
        }
    }

    fun togglePinChat(chat: ChatThread) {
        val allChats = (chatsState.value as? UiState.Success)?.data.orEmpty()
        val pinnedCount = allChats.count { it.pinned }
        if (!chat.pinned && pinnedCount >= 3) {
            showNotice("يمكن تثبيت حتى 3 محادثات فقط في الأعلى")
            return
        }
        val next = !chat.pinned
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("pinned" to next),
                localTransform = { it.copy(pinned = next) }
            )
        }
    }

    fun toggleArchiveChat(chat: ChatThread) {
        val next = !chat.archived
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("archived" to next),
                localTransform = { it.copy(archived = next) }
            )
        }
    }

    fun toggleMuteChat(chat: ChatThread) {
        val next = !chat.muted
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("muted" to next),
                localTransform = { it.copy(muted = next) }
            )
        }
    }

    fun toggleLockChat(chat: ChatThread) {
        val next = !chat.locked
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("locked" to next),
                localTransform = { it.copy(locked = next) }
            )
        }
    }

    fun toggleFavoriteChat(chat: ChatThread) {
        val next = !chat.favorite
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("favorite" to next),
                localTransform = { it.copy(favorite = next) }
            )
        }
    }

    fun setDisappearingTimer(chat: ChatThread, timer: DisappearTimer) {
        viewModelScope.launch {
            repository.updateChatFlags(
                userId = currentUserId,
                chatId = chat.id,
                updates = mapOf("disappearingTimer" to timer.name),
                localTransform = { it.copy(disappearingTimer = timer.name) }
            )
            showNotice("مؤقت الرسائل المختفية: ${timer.labelAr}")
        }
    }

    fun createNewConversation(title: String, type: ChatType, memberCount: Long = 2L) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val res = repository.createNewChat(currentUserId, clean, type, memberCount)
            res.onSuccess { newId ->
                openChat(newId)
                showNotice("تم الإنشاء: $clean")
            }
        }
    }

    fun publishStatus(text: String, mediaType: StatusMediaType, privacyMode: StatusPrivacyMode) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.publishStatus(
                userId = currentUserId,
                authorName = profile.value.displayName,
                mediaType = mediaType,
                textContent = clean,
                privacyMode = privacyMode
            )
            showNotice("تم نشر الحالة لمدة 24 ساعة")
        }
    }

    fun reactToStatus(statusId: String, emoji: String) {
        viewModelScope.launch {
            repository.reactOrMuteStatus(currentUserId, statusId, reaction = emoji)
        }
    }

    fun toggleMuteStatus(status: StatusItem) {
        viewModelScope.launch {
            repository.reactOrMuteStatus(currentUserId, status.id, muted = !status.muted)
        }
    }

    // --- Calls & WebRTC Session Controller ---
    fun startCall(peerName: String, isVideo: Boolean, isGroup: Boolean = false, participants: Int = 2) {
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallSession(
            peerName = peerName,
            isVideo = isVideo,
            isGroup = isGroup,
            participantCount = participants.coerceIn(2, 32),
            phase = ActiveCallPhase.CONNECTING,
            elapsedSeconds = 0,
            cameraEnabled = isVideo,
            speakerOn = isVideo,
            dataSaver = profile.value.dataSaverCalls,
            ipProtected = profile.value.protectCallIp,
            minimizedPip = false,
            qualityLabel = if (profile.value.protectCallIp) "E2EE + Relay • HD" else "WebRTC Direct • HD"
        )
        callTimerJob = viewModelScope.launch {
            delay(1100)
            _activeCall.update { it.copy(phase = ActiveCallPhase.CONNECTED) }
            while (true) {
                delay(1000)
                _activeCall.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    fun simulateIncomingCall(peerName: String, isVideo: Boolean) {
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallSession(
            peerName = peerName,
            isVideo = isVideo,
            phase = ActiveCallPhase.INCOMING_RINGING,
            cameraEnabled = isVideo,
            ipProtected = profile.value.protectCallIp
        )
    }

    fun acceptIncomingCall() {
        val current = _activeCall.value
        if (current.phase != ActiveCallPhase.INCOMING_RINGING) return
        callTimerJob?.cancel()
        _activeCall.update { it.copy(phase = ActiveCallPhase.CONNECTED, elapsedSeconds = 0) }
        callTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _activeCall.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    fun declineIncomingCall(quickReplyMessage: String? = null) {
        val current = _activeCall.value
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallSession()
        viewModelScope.launch {
            repository.logCall(
                userId = currentUserId,
                peerName = current.peerName.ifBlank { "مكالمة واردة" },
                callKind = if (current.isVideo) CallKind.VIDEO else CallKind.VOICE,
                direction = CallDirection.MISSED,
                durationSec = 0L,
                participantCount = 2L,
                ipProtected = current.ipProtected,
                dataSaver = current.dataSaver
            )
            if (!quickReplyMessage.isNullOrBlank()) {
                showNotice("تم رفض المكالمة وإرسال: \"$quickReplyMessage\"")
            }
        }
    }

    fun toggleCallMute() = _activeCall.update { it.copy(muted = !it.muted) }
    fun toggleCallCamera() = _activeCall.update { it.copy(cameraEnabled = !it.cameraEnabled) }
    fun toggleCallSpeaker() = _activeCall.update { it.copy(speakerOn = !it.speakerOn) }
    fun flipCallCamera() = _activeCall.update { it.copy(frontCamera = !it.frontCamera) }
    fun toggleScreenShare() = _activeCall.update { it.copy(screenSharing = !it.screenSharing) }
    fun toggleCallPip(minimized: Boolean) = _activeCall.update { it.copy(minimizedPip = minimized) }
    fun addCallParticipant() = _activeCall.update {
        val next = (it.participantCount + 1).coerceAtMost(32)
        it.copy(isGroup = true, participantCount = next)
    }

    fun endActiveCall() {
        val session = _activeCall.value
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallSession()
        if (session.phase == ActiveCallPhase.NONE) return
        viewModelScope.launch {
            val kind = when {
                session.isGroup && session.isVideo -> CallKind.GROUP_VIDEO
                session.isGroup -> CallKind.GROUP_VOICE
                session.isVideo -> CallKind.VIDEO
                else -> CallKind.VOICE
            }
            repository.logCall(
                userId = currentUserId,
                peerName = session.peerName,
                callKind = kind,
                direction = CallDirection.OUTGOING,
                durationSec = session.elapsedSeconds.toLong(),
                participantCount = session.participantCount.toLong(),
                ipProtected = session.ipProtected,
                dataSaver = session.dataSaver
            )
        }
    }

    fun createCallLink(): String {
        val token = UUID.randomUUID().toString().take(8)
        val url = "https://callix.app/call/$token"
        viewModelScope.launch {
            repository.logCall(
                userId = currentUserId,
                peerName = "رابط مكالمة جماعية",
                callKind = CallKind.CALL_LINK,
                direction = CallDirection.OUTGOING,
                durationSec = 0L,
                participantCount = 1L,
                ipProtected = profile.value.protectCallIp,
                dataSaver = profile.value.dataSaverCalls,
                callLinkUrl = url
            )
            showNotice("تم إنشاء رابط المكالمة: $url")
        }
        return url
    }

    fun pairWebDevice(deviceName: String, browser: String, code: String) {
        val currentCount = linkedDevices.value.size
        if (currentCount >= 4) {
            showNotice("الحد الأقصى 4 أجهزة مرتبطة بنفس الحساب")
            return
        }
        viewModelScope.launch {
            repository.linkNewDevice(
                userId = currentUserId,
                deviceName = deviceName.ifBlank { "Callix Web Companion" },
                browserOrOs = browser.ifBlank { "GitHub Pages Browser" },
                pairingCode = code.ifBlank { "CLX-${(1000..9999).random()}" }
            )
            showNotice("تم ربط الجهاز ومزامنة المحادثات لحظياً")
        }
    }

    fun unlinkDevice(deviceId: String) {
        viewModelScope.launch {
            repository.unlinkDevice(currentUserId, deviceId)
            showNotice("تم تسجيل الخروج من الجهاز عن بُعد")
        }
    }

    fun updateProfile(
        displayName: String? = null,
        username: String? = null,
        about: String? = null,
        phoneNumber: String? = null,
        recoveryEmail: String? = null,
        locale: String? = null,
        themeMode: String? = null,
        twoFactorEnabled: Boolean? = null,
        passkeysEnabled: Boolean? = null,
        readReceipts: Boolean? = null,
        silenceUnknownCallers: Boolean? = null,
        protectCallIp: Boolean? = null,
        appLockEnabled: Boolean? = null,
        dataSaverCalls: Boolean? = null
    ) {
        val current = profile.value
        val next = current.copy(
            displayName = displayName ?: current.displayName,
            username = username ?: current.username,
            about = about ?: current.about,
            phoneNumber = phoneNumber ?: current.phoneNumber,
            recoveryEmail = recoveryEmail ?: current.recoveryEmail,
            locale = locale ?: current.locale,
            themeMode = themeMode ?: current.themeMode,
            twoFactorEnabled = twoFactorEnabled ?: current.twoFactorEnabled,
            passkeysEnabled = passkeysEnabled ?: current.passkeysEnabled,
            readReceipts = readReceipts ?: current.readReceipts,
            silenceUnknownCallers = silenceUnknownCallers ?: current.silenceUnknownCallers,
            protectCallIp = protectCallIp ?: current.protectCallIp,
            appLockEnabled = appLockEnabled ?: current.appLockEnabled,
            dataSaverCalls = dataSaverCalls ?: current.dataSaverCalls
        )
        val updates = buildMap<String, Any> {
            displayName?.let { put("displayName", it.take(80)) }
            username?.let { put("username", it.take(40)) }
            about?.let { put("about", it.take(200)) }
            phoneNumber?.let { put("phoneNumber", it.take(30)) }
            recoveryEmail?.let { put("recoveryEmail", it.take(120)) }
            locale?.let { put("locale", it) }
            themeMode?.let { put("themeMode", it) }
            twoFactorEnabled?.let { put("twoFactorEnabled", it) }
            passkeysEnabled?.let { put("passkeysEnabled", it) }
            readReceipts?.let { put("readReceipts", it) }
            silenceUnknownCallers?.let { put("silenceUnknownCallers", it) }
            protectCallIp?.let { put("protectCallIp", it) }
            appLockEnabled?.let { put("appLockEnabled", it) }
            dataSaverCalls?.let { put("dataSaverCalls", it) }
        }
        if (updates.isEmpty()) return
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, updates) { next }
        }
    }

    fun updateExtendedSettings(transform: (ExtendedSettingsState) -> ExtendedSettingsState) {
        _extendedSettings.update(transform)
    }

    fun archiveAllChats() {
        viewModelScope.launch {
            repository.clearOrArchiveAllChats(currentUserId, archiveAll = true)
            showNotice("تمت أرشفة جميع المحادثات")
        }
    }

    fun clearAllChats() {
        viewModelScope.launch {
            repository.clearOrArchiveAllChats(currentUserId, archiveAll = false)
            showNotice("تم مسح سجل الرسائل")
        }
    }

    private companion object {
        const val TAG = "CallixVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
