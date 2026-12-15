package com.example.data.local

import com.example.data.model.CallDirection
import com.example.data.model.CallKind
import com.example.data.model.CallRecord
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.ChatType
import com.example.data.model.DisappearTimer
import com.example.data.model.LinkedDevice
import com.example.data.model.MessageType
import com.example.data.model.ReadStatus
import com.example.data.model.StatusItem
import com.example.data.model.StatusMediaType
import com.example.data.model.StatusPrivacyMode
import com.example.data.model.UserProfile

object CallixSeedData {
    const val LOCAL_DEMO_UID = "local_callix_demo_user"

    fun sampleProfile(uid: String, name: String? = null, email: String? = null): UserProfile =
        UserProfile(
            id = uid,
            userId = uid,
            displayName = name?.takeIf { it.isNotBlank() } ?: "أحمد السعيد",
            username = "ahmed_callix",
            about = "Call. Video. Protect. • متاح للمحادثات المشفرة",
            phoneNumber = "+20 100 555 0199",
            recoveryEmail = email ?: "ahmed@callix.app",
            locale = "ar",
            themeMode = "DARK",
            twoFactorEnabled = true,
            passkeysEnabled = true,
            readReceipts = true,
            protectCallIp = true,
            appLockEnabled = false,
            dataSaverCalls = false
        )

    fun sampleChats(uid: String): List<ChatThread> = listOf(
        ChatThread(
            id = "chat_sara",
            userId = uid,
            title = "سارة المنصور",
            subtitle = "متصلة الآن • @sara_m",
            chatType = ChatType.DIRECT.name,
            lastMessagePreview = "ممتاز! جرب ميزة الرسالة الصوتية والتفريغ النصي",
            lastMessageTimeLabel = "10:42",
            unreadCount = 2,
            pinned = true,
            favorite = true,
            disappearingTimer = DisappearTimer.`24H`.name,
            memberCount = 2,
            online = true,
            avatarColorHex = 0xFF0A84FFL,
            e2eeSafetyCode = "48291 90312 77410 55192 33814 61902 84721 10948 56231 73840 91024 65718",
            typingState = null
        ),
        ChatThread(
            id = "chat_dev_team",
            userId = uid,
            title = "فريق تطوير Callix Core",
            subtitle = "32 عضو • صلاحيات الأدمن مفعلة",
            chatType = ChatType.GROUP.name,
            lastMessagePreview = "@أحمد: تم تفعيل WebRTC و GitHub Pages",
            lastMessageTimeLabel = "10:15",
            unreadCount = 5,
            pinned = true,
            favorite = true,
            disappearingTimer = DisappearTimer.`7D`.name,
            memberCount = 32,
            online = true,
            avatarColorHex = 0xFF7C3AEDL,
            e2eeSafetyCode = "19204 83712 44019 66120 55918 72341 90812 31456 67281 49012 88321 14092",
            typingState = "عمر يكتب الآن...",
            inviteLink = "https://callix.app/invite/core-dev-9x",
            communityName = "مجتمع مطوري Callix"
        ),
        ChatThread(
            id = "chat_community_tech",
            userId = uid,
            title = "مجتمع الهندسة والأمن السيبراني",
            subtitle = "مجتمع • 4 مجموعات فرعية + قناة الإعلانات",
            chatType = ChatType.COMMUNITY.name,
            lastMessagePreview = "إعلان: إطلاق التحديث v2.4 بتشفير طرف لطرف",
            lastMessageTimeLabel = "09:30",
            unreadCount = 1,
            pinned = true,
            disappearingTimer = DisappearTimer.OFF.name,
            memberCount = 412,
            online = true,
            avatarColorHex = 0xFF10B981L,
            inviteLink = "https://callix.app/c/cyber-security",
            communityName = "مجتمع الهندسة والأمن السيبراني"
        ),
        ChatThread(
            id = "chat_channel_news",
            userId = uid,
            title = "قناة Callix الرسمية",
            subtitle = "قناة بث • 48.2K متابع • تفاعلات إيموجي",
            chatType = ChatType.CHANNEL.name,
            lastMessagePreview = "ميزة ربط الويب عبر QR أصبحت أسرع بـ 3 مرات ⚡",
            lastMessageTimeLabel = "أمس",
            unreadCount = 0,
            favorite = true,
            disappearingTimer = DisappearTimer.OFF.name,
            memberCount = 1024,
            online = false,
            avatarColorHex = 0xFF00B4D8L,
            inviteLink = "https://callix.app/channel/official"
        ),
        ChatThread(
            id = "chat_omar",
            userId = uid,
            title = "عمر خالد (المصمم)",
            subtitle = "آخر ظهور اليوم 09:05",
            chatType = ChatType.DIRECT.name,
            lastMessagePreview = "ملف الهوية البصرية Callix.svg مرفق",
            lastMessageTimeLabel = "09:05",
            unreadCount = 0,
            locked = true,
            disappearingTimer = DisappearTimer.`90D`.name,
            memberCount = 2,
            online = false,
            avatarColorHex = 0xFFF59E0BL,
            e2eeSafetyCode = "77412 10938 64521 88901 33412 56789 20193 44512 99812 11234 55678 90123"
        ),
        ChatThread(
            id = "chat_broadcast_vip",
            userId = uid,
            title = "قائمة بث العملاء VIP",
            subtitle = "قائمة بث • 14 مستلم خاص",
            chatType = ChatType.BROADCAST.name,
            lastMessagePreview = "تم إرسال رابط الانضمام للمكالمة الجماعية",
            lastMessageTimeLabel = "الأربعاء",
            unreadCount = 0,
            disappearingTimer = DisappearTimer.OFF.name,
            memberCount = 14,
            online = false,
            avatarColorHex = 0xFFEC4899L
        ),
        ChatThread(
            id = "chat_archived_orders",
            userId = uid,
            title = "أرشيف التنبيهات الآلية",
            subtitle = "مؤرشفة • مكتومة",
            chatType = ChatType.DIRECT.name,
            lastMessagePreview = "تم نسخ المحادثات احتياطياً بتشفير كامل",
            lastMessageTimeLabel = "الإثنين",
            unreadCount = 0,
            archived = true,
            muted = true,
            disappearingTimer = DisappearTimer.OFF.name,
            memberCount = 2,
            online = false,
            avatarColorHex = 0xFF64748BL
        )
    )

    fun sampleMessages(uid: String): Map<String, List<ChatMessage>> = mapOf(
        "chat_sara" to listOf(
            ChatMessage(
                id = "msg_sara_1",
                userId = uid,
                chatId = "chat_sara",
                senderName = "سارة المنصور",
                fromMe = false,
                msgType = MessageType.TEXT.name,
                body = "أهلاً! التصميم الجديد لـ *Callix* فخم جداً، جرب تنسيق _النص_ أو ~الشطب~ أو ```E2EE-AES256```",
                readStatus = ReadStatus.READ.name,
                starred = true,
                pinned = true,
                reactionEmoji = "🔥"
            ),
            ChatMessage(
                id = "msg_sara_2",
                userId = uid,
                chatId = "chat_sara",
                senderName = "أنت",
                fromMe = true,
                msgType = MessageType.VOICE.name,
                body = "رسالة صوتية (0:14)",
                readStatus = ReadStatus.READ.name,
                voiceDurationSec = 14L,
                voiceTranscript = "تمام يا سارة، كل الرسائل والمكالمات مشفرة ومزامنة مع نسخة الويب لحظياً."
            ),
            ChatMessage(
                id = "msg_sara_3",
                userId = uid,
                chatId = "chat_sara",
                senderName = "سارة المنصور",
                fromMe = false,
                msgType = MessageType.IMAGE.name,
                body = "صورة عرض مرة واحدة — معاينة واجهة الويب",
                readStatus = ReadStatus.READ.name,
                viewOnce = true,
                viewOnceOpened = false
            ),
            ChatMessage(
                id = "msg_sara_4",
                userId = uid,
                chatId = "chat_sara",
                senderName = "سارة المنصور",
                fromMe = false,
                msgType = MessageType.POLL.name,
                body = "نخلي ميعاد مكالمة الفيديو الجماعية إمتى؟",
                readStatus = ReadStatus.DELIVERED.name,
                pollQuestion = "نخلي ميعاد مكالمة الفيديو الجماعية إمتى؟",
                pollOptions = listOf("الساعة 8 مساءً", "الساعة 10 مساءً", "غداً صباحاً"),
                pollVotes = listOf(4L, 7L, 2L)
            )
        ),
        "chat_dev_team" to listOf(
            ChatMessage(
                id = "msg_dev_1",
                userId = uid,
                chatId = "chat_dev_team",
                senderName = "عمر خالد",
                fromMe = false,
                msgType = MessageType.EVENT.name,
                body = "اجتماع إطلاق Callix Web + Android",
                readStatus = ReadStatus.READ.name,
                pinned = true,
                eventTitle = "إطلاق نسخة GitHub Pages & APK",
                eventTime = "الخميس • 9:00 مساءً بتوقيت القاهرة"
            ),
            ChatMessage(
                id = "msg_dev_2",
                userId = uid,
                chatId = "chat_dev_team",
                senderName = "أحمد السعيد",
                fromMe = true,
                msgType = MessageType.TEXT.name,
                body = "@سارة @عمر تم تفعيل *WebRTC* ومشاركة الشاشة وحماية عنوان الـ IP في المكالمات",
                readStatus = ReadStatus.READ.name,
                replyToId = "msg_dev_1",
                replyPreview = "إطلاق نسخة GitHub Pages & APK",
                reactionEmoji = "⚡"
            ),
            ChatMessage(
                id = "msg_dev_3",
                userId = uid,
                chatId = "chat_dev_team",
                senderName = "نور الهدى",
                fromMe = false,
                msgType = MessageType.LOCATION.name,
                body = "المقر الذكي — القاهرة الجديدة (30.027, 31.491)",
                readStatus = ReadStatus.DELIVERED.name
            )
        ),
        "chat_community_tech" to listOf(
            ChatMessage(
                id = "msg_comm_1",
                userId = uid,
                chatId = "chat_community_tech",
                senderName = "إدارة المجتمع",
                fromMe = false,
                msgType = MessageType.TEXT.name,
                body = "مرحباً بكم في قناة الإعلانات! يضم المجتمع 4 مجموعات: *الويب*، *الأندرويد*، *الأمن*، و *الدعم*.",
                readStatus = ReadStatus.READ.name,
                pinned = true,
                reactionEmoji = "👏"
            )
        ),
        "chat_channel_news" to listOf(
            ChatMessage(
                id = "msg_ch_1",
                userId = uid,
                chatId = "chat_channel_news",
                senderName = "Callix Official",
                fromMe = false,
                msgType = MessageType.TEXT.name,
                body = "تحديث جديد ⚡: دعم ربط حتى 4 أجهزة عبر QR Code ومزامنة فورية مع GitHub Pages.",
                readStatus = ReadStatus.READ.name,
                reactionEmoji = "🚀"
            )
        )
    )

    fun sampleStatuses(uid: String): List<StatusItem> = listOf(
        StatusItem(
            id = "st_own",
            userId = uid,
            authorName = "حالتي",
            ownStatus = true,
            mediaType = StatusMediaType.TEXT.name,
            textContent = "أجرّب Callix الجديد الآن — مكالمات مشفرة وتصميم خرافي ✨",
            privacyMode = StatusPrivacyMode.CONTACTS.name,
            viewCount = 19,
            bgColorHex = 0xFF0A84FFL,
            viewerNames = listOf("سارة المنصور", "عمر خالد", "نور الهدى", "كريم طارق")
        ),
        StatusItem(
            id = "st_sara",
            userId = uid,
            authorName = "سارة المنصور",
            ownStatus = false,
            mediaType = StatusMediaType.IMAGE.name,
            textContent = "قهوة الصباح ومراجعة واجهة Callix Web ☕",
            privacyMode = StatusPrivacyMode.CONTACTS.name,
            viewCount = 42,
            bgColorHex = 0xFF7C3AEDL
        ),
        StatusItem(
            id = "st_omar",
            userId = uid,
            authorName = "عمر خالد",
            ownStatus = false,
            mediaType = StatusMediaType.VOICE.name,
            textContent = "حالة صوتية (0:09): تجربة النغمات الجديدة في المكالمات",
            privacyMode = StatusPrivacyMode.EXCEPT.name,
            viewCount = 28,
            bgColorHex = 0xFF10B981L
        )
    )

    fun sampleCalls(uid: String): List<CallRecord> = listOf(
        CallRecord(
            id = "call_1",
            userId = uid,
            peerName = "سارة المنصور",
            callKind = CallKind.VIDEO.name,
            direction = CallDirection.OUTGOING.name,
            durationSec = 485L,
            participantCount = 2L,
            ipProtected = true,
            dataSaver = false,
            timeLabel = "اليوم • 10:12"
        ),
        CallRecord(
            id = "call_2",
            userId = uid,
            peerName = "فريق تطوير Callix Core",
            callKind = CallKind.GROUP_VIDEO.name,
            direction = CallDirection.INCOMING.name,
            durationSec = 1820L,
            participantCount = 12L,
            ipProtected = true,
            dataSaver = true,
            callLinkUrl = "https://callix.app/call/core-standup",
            timeLabel = "أمس • 08:30"
        ),
        CallRecord(
            id = "call_3",
            userId = uid,
            peerName = "رقم غير معروف (+20 112 889...)",
            callKind = CallKind.VOICE.name,
            direction = CallDirection.MISSED.name,
            durationSec = 0L,
            participantCount = 2L,
            ipProtected = true,
            dataSaver = false,
            timeLabel = "أمس • 03:15"
        )
    )

    fun sampleLinkedDevices(uid: String): List<LinkedDevice> = listOf(
        LinkedDevice(
            id = "dev_web_gh",
            userId = uid,
            deviceName = "Callix Web (GitHub Pages)",
            platform = "WEB",
            browserOrOs = "Chrome 131 • Windows 11",
            lastActiveLabel = "نشط الآن",
            active = true,
            pairingCode = "CLX-8842-WEB"
        ),
        LinkedDevice(
            id = "dev_mac_studio",
            userId = uid,
            deviceName = "MacBook Pro Desktop",
            platform = "DESKTOP",
            browserOrOs = "Safari 18 • macOS Sequoia",
            lastActiveLabel = "منذ ساعتين",
            active = false,
            pairingCode = "CLX-3910-MAC"
        )
    )
}
