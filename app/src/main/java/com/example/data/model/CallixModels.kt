package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ChatType { DIRECT, GROUP, COMMUNITY, CHANNEL, BROADCAST }
enum class MessageType { TEXT, VOICE, IMAGE, VIDEO, DOCUMENT, LOCATION, CONTACT, POLL, EVENT, STICKER, GIF }
enum class ReadStatus { SENT, DELIVERED, READ }
enum class DisappearTimer(val labelAr: String, val labelEn: String) {
    OFF("إيقاف", "Off"),
    `24H`("24 ساعة", "24 hours"),
    `7D`("7 أيام", "7 days"),
    `90D`("90 يوم", "90 days");

    companion object {
        fun safeParse(raw: String?): DisappearTimer =
            entries.firstOrNull { it.name == raw } ?: OFF
    }
}

enum class StatusMediaType { TEXT, IMAGE, VIDEO, VOICE }
enum class StatusPrivacyMode(val labelAr: String, val labelEn: String) {
    CONTACTS("كل جهات الاتصال", "My contacts"),
    EXCEPT("جهات الاتصال ما عدا...", "My contacts except..."),
    ONLY("أشخاص محددون فقط", "Only share with...");

    companion object {
        fun safeParse(raw: String?): StatusPrivacyMode =
            entries.firstOrNull { it.name == raw } ?: CONTACTS
    }
}

enum class CallKind { VOICE, VIDEO, GROUP_VOICE, GROUP_VIDEO, CALL_LINK }
enum class CallDirection { INCOMING, OUTGOING, MISSED }

enum class ChatFilterTab { ALL, UNREAD, FAVORITES, GROUPS, ARCHIVED }
enum class MainDestination { CHATS, UPDATES, CALLS, SETTINGS }

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "مستخدم Callix",
    val username: String = "callix_user",
    val about: String = "Call. Video. Protect.",
    val phoneNumber: String = "+20 100 555 0199",
    val photoUrl: String? = null,
    val recoveryEmail: String? = null,
    val locale: String = "ar",
    val themeMode: String = "DARK",
    val twoFactorEnabled: Boolean = true,
    val passkeysEnabled: Boolean = true,
    val readReceipts: Boolean = true,
    val silenceUnknownCallers: Boolean = false,
    val protectCallIp: Boolean = true,
    val appLockEnabled: Boolean = false,
    val dataSaverCalls: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("displayName", displayName.take(80).ifBlank { "Callix User" })
        put("username", username.take(40))
        put("about", about.take(200))
        put("phoneNumber", phoneNumber.take(30))
        put("photoUrl", photoUrl?.take(500))
        put("recoveryEmail", recoveryEmail?.take(120))
        put("locale", if (locale == "en") "en" else "ar")
        put("themeMode", if (themeMode in listOf("LIGHT", "DARK", "AUTO")) themeMode else "DARK")
        put("twoFactorEnabled", twoFactorEnabled)
        put("passkeysEnabled", passkeysEnabled)
        put("readReceipts", readReceipts)
        put("silenceUnknownCallers", silenceUnknownCallers)
        put("protectCallIp", protectCallIp)
        put("appLockEnabled", appLockEnabled)
        put("dataSaverCalls", dataSaverCalls)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val chatType: String = ChatType.DIRECT.name,
    val lastMessagePreview: String = "",
    val lastMessageTimeLabel: String = "",
    val unreadCount: Long = 0L,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val muted: Boolean = false,
    val locked: Boolean = false,
    val favorite: Boolean = false,
    val disappearingTimer: String = DisappearTimer.OFF.name,
    val memberCount: Long = 2L,
    val online: Boolean = false,
    val avatarColorHex: Long = 0xFF0A84FFL,
    val e2eeSafetyCode: String? = null,
    val typingState: String? = null,
    val inviteLink: String? = null,
    val communityName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: ChatType
        get() = ChatType.entries.firstOrNull { it.name == chatType } ?: ChatType.DIRECT

    val parsedTimer: DisappearTimer
        get() = DisappearTimer.safeParse(disappearingTimer)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("title", title.take(100).ifBlank { "Chat" })
        put("subtitle", subtitle?.take(200))
        put("chatType", parsedType.name)
        put("lastMessagePreview", lastMessagePreview.take(300))
        put("lastMessageTimeLabel", lastMessageTimeLabel.take(40))
        put("unreadCount", unreadCount.coerceAtLeast(0L))
        put("pinned", pinned)
        put("archived", archived)
        put("muted", muted)
        put("locked", locked)
        put("favorite", favorite)
        put("disappearingTimer", parsedTimer.name)
        put("memberCount", memberCount.coerceIn(1L, 1024L))
        put("online", online)
        put("avatarColorHex", avatarColorHex)
        put("e2eeSafetyCode", e2eeSafetyCode?.take(120))
        put("typingState", typingState?.take(60))
        put("inviteLink", inviteLink?.take(200))
        put("communityName", communityName?.take(100))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chatId: String = "",
    val senderName: String = "",
    val fromMe: Boolean = true,
    val msgType: String = MessageType.TEXT.name,
    val body: String = "",
    val readStatus: String = ReadStatus.READ.name,
    val starred: Boolean = false,
    val pinned: Boolean = false,
    val forwarded: Boolean = false,
    val viewOnce: Boolean = false,
    val viewOnceOpened: Boolean = false,
    val edited: Boolean = false,
    val deletedForEveryone: Boolean = false,
    val replyToId: String? = null,
    val replyPreview: String? = null,
    val reactionEmoji: String? = null,
    val voiceDurationSec: Long? = null,
    val voiceTranscript: String? = null,
    val pollQuestion: String? = null,
    val pollOptions: List<String>? = null,
    val pollVotes: List<Long>? = null,
    val eventTitle: String? = null,
    val eventTime: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: MessageType
        get() = MessageType.entries.firstOrNull { it.name == msgType } ?: MessageType.TEXT

    val parsedReadStatus: ReadStatus
        get() = ReadStatus.entries.firstOrNull { it.name == readStatus } ?: ReadStatus.SENT

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("chatId", chatId)
        put("senderName", senderName.take(80).ifBlank { "Callix" })
        put("fromMe", fromMe)
        put("msgType", parsedType.name)
        put("body", body.take(4000))
        put("readStatus", parsedReadStatus.name)
        put("starred", starred)
        put("pinned", pinned)
        put("forwarded", forwarded)
        put("viewOnce", viewOnce)
        put("viewOnceOpened", viewOnceOpened)
        put("edited", edited)
        put("deletedForEveryone", deletedForEveryone)
        put("replyToId", replyToId?.take(128))
        put("replyPreview", replyPreview?.take(200))
        put("reactionEmoji", reactionEmoji?.take(20))
        put("voiceDurationSec", voiceDurationSec?.coerceIn(0L, 3600L))
        put("voiceTranscript", voiceTranscript?.take(2000))
        put("pollQuestion", pollQuestion?.take(300))
        put("pollOptions", pollOptions?.take(12))
        put("pollVotes", pollVotes?.take(12))
        put("eventTitle", eventTitle?.take(200))
        put("eventTime", eventTime?.take(100))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class StatusItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val ownStatus: Boolean = false,
    val mediaType: String = StatusMediaType.TEXT.name,
    val textContent: String = "",
    val privacyMode: String = StatusPrivacyMode.CONTACTS.name,
    val viewCount: Long = 0L,
    val muted: Boolean = false,
    val bgColorHex: Long? = null,
    val myReaction: String? = null,
    val viewerNames: List<String>? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMediaType: StatusMediaType
        get() = StatusMediaType.entries.firstOrNull { it.name == mediaType } ?: StatusMediaType.TEXT

    val parsedPrivacy: StatusPrivacyMode
        get() = StatusPrivacyMode.safeParse(privacyMode)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("authorName", authorName.take(80).ifBlank { "Callix" })
        put("ownStatus", ownStatus)
        put("mediaType", parsedMediaType.name)
        put("textContent", textContent.take(500))
        put("privacyMode", parsedPrivacy.name)
        put("viewCount", viewCount.coerceAtLeast(0L))
        put("muted", muted)
        put("bgColorHex", bgColorHex)
        put("myReaction", myReaction?.take(20))
        put("viewerNames", viewerNames?.take(50))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class CallRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val peerName: String = "",
    val callKind: String = CallKind.VOICE.name,
    val direction: String = CallDirection.OUTGOING.name,
    val durationSec: Long = 0L,
    val participantCount: Long = 2L,
    val ipProtected: Boolean = true,
    val dataSaver: Boolean = false,
    val callLinkUrl: String? = null,
    val timeLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedKind: CallKind
        get() = CallKind.entries.firstOrNull { it.name == callKind } ?: CallKind.VOICE

    val parsedDirection: CallDirection
        get() = CallDirection.entries.firstOrNull { it.name == direction } ?: CallDirection.OUTGOING

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("peerName", peerName.take(100).ifBlank { "Callix Call" })
        put("callKind", parsedKind.name)
        put("direction", parsedDirection.name)
        put("durationSec", durationSec.coerceIn(0L, 86400L))
        put("participantCount", participantCount.coerceIn(1L, 32L))
        put("ipProtected", ipProtected)
        put("dataSaver", dataSaver)
        put("callLinkUrl", callLinkUrl?.take(300))
        put("timeLabel", timeLabel?.take(40))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class LinkedDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val platform: String = "WEB",
    val browserOrOs: String = "",
    val lastActiveLabel: String = "",
    val active: Boolean = true,
    val pairingCode: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("deviceName", deviceName.take(100).ifBlank { "Web Companion" })
        put("platform", platform.take(40))
        put("browserOrOs", browserOrOs.take(80))
        put("lastActiveLabel", lastActiveLabel.take(60))
        put("active", active)
        put("pairingCode", pairingCode?.take(64))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

enum class ActiveCallPhase { NONE, INCOMING_RINGING, CONNECTING, CONNECTED, RECONNECTING }

data class ActiveCallSession(
    val peerName: String = "",
    val isVideo: Boolean = false,
    val isGroup: Boolean = false,
    val participantCount: Int = 2,
    val phase: ActiveCallPhase = ActiveCallPhase.NONE,
    val elapsedSeconds: Int = 0,
    val muted: Boolean = false,
    val cameraEnabled: Boolean = true,
    val speakerOn: Boolean = false,
    val frontCamera: Boolean = true,
    val screenSharing: Boolean = false,
    val dataSaver: Boolean = false,
    val ipProtected: Boolean = true,
    val minimizedPip: Boolean = false,
    val qualityLabel: String = "HD • 18 ms"
)

data class ExtendedSettingsState(
    val lastSeenPrivacy: String = "CONTACTS",
    val profilePhotoPrivacy: String = "EVERYONE",
    val aboutPrivacy: String = "CONTACTS",
    val statusPrivacy: String = "CONTACTS",
    val groupsAddPrivacy: String = "CONTACTS",
    val liveLocationActive: Boolean = false,
    val blockedContactsCount: Int = 2,
    val wallpaperStyle: String = "OBSIDIAN_MESH",
    val fontSize: String = "MEDIUM",
    val enterToSend: Boolean = true,
    val mediaVisibility: Boolean = true,
    val backupFrequency: String = "DAILY",
    val encryptedBackup: Boolean = true,
    val messageTone: String = "Pulse Chime",
    val groupTone: String = "Aurora Ping",
    val callRingtone: String = "Callix Horizon",
    val vibrateEnabled: Boolean = true,
    val notificationLight: String = "Cyan",
    val showPreview: Boolean = true,
    val reactionNotifications: Boolean = true,
    val dndMuteDuration: String = "OFF",
    val autoDownloadWifi: String = "ALL",
    val autoDownloadMobile: String = "PHOTOS",
    val autoDownloadRoaming: String = "NONE",
    val uploadQuality: String = "AUTO",
    val proxyEnabled: Boolean = false,
    val proxyHost: String = "",
    val highContrastAccessibility: Boolean = false,
    val appLockPin: String = "2026"
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
