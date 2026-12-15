package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.firebase.FirebaseSafeBridge
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.local.CallixSeedData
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
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CallixRepository(
    private val context: Context,
    private val firestore: FirebaseFirestore?,
    val isCloudMode: Boolean
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        firestore = FirebaseSafeBridge.getFirestoreOrNull(context.applicationContext),
        isCloudMode = FirebaseSafeBridge.isFirebaseAvailable(context.applicationContext) &&
            FirebaseSafeBridge.getAuthOrNull(context.applicationContext)?.currentUser != null
    )

    private val localProfile = MutableStateFlow(CallixSeedData.sampleProfile(CallixSeedData.LOCAL_DEMO_UID))
    private val localChats = MutableStateFlow(CallixSeedData.sampleChats(CallixSeedData.LOCAL_DEMO_UID))
    private val localMessages = MutableStateFlow(CallixSeedData.sampleMessages(CallixSeedData.LOCAL_DEMO_UID))
    private val localStatuses = MutableStateFlow(CallixSeedData.sampleStatuses(CallixSeedData.LOCAL_DEMO_UID))
    private val localCalls = MutableStateFlow(CallixSeedData.sampleCalls(CallixSeedData.LOCAL_DEMO_UID))
    private val localDevices = MutableStateFlow(CallixSeedData.sampleLinkedDevices(CallixSeedData.LOCAL_DEMO_UID))

    private fun useCloud(userId: String): Boolean =
        isCloudMode && firestore != null && userId != CallixSeedData.LOCAL_DEMO_UID && userId.isNotBlank()

    suspend fun ensureCloudSeeded(userId: String, displayName: String?, email: String?): Result<Unit> {
        if (!useCloud(userId)) return Result.success(Unit)
        val db = firestore ?: return Result.success(Unit)
        val userRef = db.collection("users").document(userId)
        return try {
            val profileSnap = userRef.get().await()
            if (!profileSnap.exists()) {
                val seedProfile = CallixSeedData.sampleProfile(userId, displayName, email)
                userRef.set(seedProfile.toCreateMap(userId)).await()
            }
            val chatsSnap = userRef.collection("chats").limit(1).get().await()
            if (chatsSnap.isEmpty) {
                val chats = CallixSeedData.sampleChats(userId)
                val msgs = CallixSeedData.sampleMessages(userId)
                for (chat in chats) {
                    userRef.collection("chats").document(chat.id).set(chat.toCreateMap(userId)).await()
                    val chatMsgs = msgs[chat.id].orEmpty()
                    for (m in chatMsgs) {
                        userRef.collection("chats").document(chat.id)
                            .collection("messages").document(m.id)
                            .set(m.toCreateMap(userId)).await()
                    }
                }
                for (st in CallixSeedData.sampleStatuses(userId)) {
                    userRef.collection("statuses").document(st.id).set(st.toCreateMap(userId)).await()
                }
                for (call in CallixSeedData.sampleCalls(userId)) {
                    userRef.collection("calls").document(call.id).set(call.toCreateMap(userId)).await()
                }
                for (dev in CallixSeedData.sampleLinkedDevices(userId)) {
                    userRef.collection("linked_devices").document(dev.id).set(dev.toCreateMap(userId)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile> {
        if (!useCloud(userId)) return localProfile
        val db = firestore ?: return localProfile
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: CallixSeedData.sampleProfile(userId)
            }
            .catch { error ->
                handleStreamError(error, OperationType.GET, path)
            }
    }

    fun observeChats(userId: String): Flow<List<ChatThread>> {
        if (!useCloud(userId)) return localChats
        val db = firestore ?: return localChats
        val path = "users/$userId/chats"
        return db.collection("users").document(userId).collection("chats")
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<ChatThread> { it.pinned }.thenBy { it.archived })
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, path)
            }
    }

    fun observeMessages(userId: String, chatId: String): Flow<List<ChatMessage>> {
        if (chatId.isBlank()) return flowOf(emptyList())
        if (!useCloud(userId)) {
            return localMessages.map { it[chatId].orEmpty() }
        }
        val db = firestore ?: return localMessages.map { it[chatId].orEmpty() }
        val path = "users/$userId/chats/$chatId/messages"
        return db.collection("users").document(userId)
            .collection("chats").document(chatId)
            .collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, path)
            }
    }

    fun observeStatuses(userId: String): Flow<List<StatusItem>> {
        if (!useCloud(userId)) return localStatuses
        val db = firestore ?: return localStatuses
        val path = "users/$userId/statuses"
        return db.collection("users").document(userId).collection("statuses")
            .snapshots()
            .map { snap ->
                snap.toObjects(StatusItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.ownStatus }
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, path)
            }
    }

    fun observeCalls(userId: String): Flow<List<CallRecord>> {
        if (!useCloud(userId)) return localCalls
        val db = firestore ?: return localCalls
        val path = "users/$userId/calls"
        return db.collection("users").document(userId).collection("calls")
            .snapshots()
            .map { snap ->
                snap.toObjects(CallRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, path)
            }
    }

    fun observeLinkedDevices(userId: String): Flow<List<LinkedDevice>> {
        if (!useCloud(userId)) return localDevices
        val db = firestore ?: return localDevices
        val path = "users/$userId/linked_devices"
        return db.collection("users").document(userId).collection("linked_devices")
            .snapshots()
            .map { snap ->
                snap.toObjects(LinkedDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                handleStreamError(error, OperationType.LIST, path)
            }
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        handleFirestoreError(firestoreError ?: error, op, path)
        throw error
    }

    suspend fun sendMessage(
        userId: String,
        chatId: String,
        senderName: String,
        msgType: MessageType,
        body: String,
        replyToId: String? = null,
        replyPreview: String? = null,
        viewOnce: Boolean = false,
        voiceDurationSec: Long? = null,
        voiceTranscript: String? = null,
        pollQuestion: String? = null,
        pollOptions: List<String>? = null,
        eventTitle: String? = null,
        eventTime: String? = null
    ): Result<Unit> {
        val cleanId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val message = ChatMessage(
            id = cleanId,
            userId = userId,
            chatId = chatId,
            senderName = senderName.ifBlank { "أنت" },
            fromMe = true,
            msgType = msgType.name,
            body = body.take(4000),
            readStatus = ReadStatus.READ.name,
            viewOnce = viewOnce,
            replyToId = replyToId,
            replyPreview = replyPreview,
            voiceDurationSec = voiceDurationSec,
            voiceTranscript = voiceTranscript,
            pollQuestion = pollQuestion,
            pollOptions = pollOptions,
            pollVotes = pollOptions?.map { 0L },
            eventTitle = eventTitle,
            eventTime = eventTime
        )
        if (!useCloud(userId)) {
            localMessages.update { map ->
                val list = map[chatId].orEmpty() + message
                map + (chatId to list)
            }
            localChats.update { chats ->
                chats.map {
                    if (it.id == chatId) {
                        it.copy(
                            lastMessagePreview = body.take(120),
                            lastMessageTimeLabel = "الآن",
                            unreadCount = 0L
                        )
                    } else it
                }
            }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val msgPath = "users/$userId/chats/$chatId/messages/$cleanId"
        return try {
            db.document(msgPath).set(message.toCreateMap(userId)).await()
            db.collection("users").document(userId).collection("chats").document(chatId)
                .update(
                    mapOf(
                        "lastMessagePreview" to body.take(300),
                        "lastMessageTimeLabel" to "الآن",
                        "unreadCount" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgPath)
            Result.failure(e)
        }
    }

    suspend fun updateMessageFields(
        userId: String,
        chatId: String,
        messageId: String,
        updates: Map<String, Any>,
        localTransform: (ChatMessage) -> ChatMessage
    ): Result<Unit> {
        if (!useCloud(userId)) {
            localMessages.update { map ->
                val updated = map[chatId].orEmpty().map { if (it.id == messageId) localTransform(it) else it }
                map + (chatId to updated)
            }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/chats/$chatId/messages/$messageId"
        return try {
            val payload = updates + ("updatedAt" to FieldValue.serverTimestamp())
            db.document(path).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessageForMe(userId: String, chatId: String, messageId: String): Result<Unit> {
        if (!useCloud(userId)) {
            localMessages.update { map ->
                map + (chatId to map[chatId].orEmpty().filterNot { it.id == messageId })
            }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/chats/$chatId/messages/$messageId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChatFlags(
        userId: String,
        chatId: String,
        updates: Map<String, Any>,
        localTransform: (ChatThread) -> ChatThread
    ): Result<Unit> {
        if (!useCloud(userId)) {
            localChats.update { list -> list.map { if (it.id == chatId) localTransform(it) else it } }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/chats/$chatId"
        return try {
            db.document(path).update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createNewChat(
        userId: String,
        title: String,
        chatType: ChatType,
        memberCount: Long = 2L
    ): Result<String> {
        val id = "chat_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val thread = ChatThread(
            id = id,
            userId = userId,
            title = title.take(100),
            subtitle = when (chatType) {
                ChatType.GROUP -> "$memberCount أعضاء • تشفير طرف لطرف"
                ChatType.COMMUNITY -> "مجتمع جديد • قناة إعلانات"
                ChatType.CHANNEL -> "قناة بث جديدة"
                ChatType.BROADCAST -> "قائمة بث خاصة"
                ChatType.DIRECT -> "متصل عبر Callix"
            },
            chatType = chatType.name,
            lastMessagePreview = "بدء المحادثة المشفرة...",
            lastMessageTimeLabel = "الآن",
            unreadCount = 0L,
            disappearingTimer = DisappearTimer.OFF.name,
            memberCount = memberCount.coerceIn(1L, 1024L),
            online = true,
            e2eeSafetyCode = "99124 44012 77831 22901 66182 34091 55812 10394 77421 89012 34512 67890"
        )
        if (!useCloud(userId)) {
            localChats.update { listOf(thread) + it }
            return Result.success(id)
        }
        val db = firestore ?: return Result.success(id)
        val path = "users/$userId/chats/$id"
        return try {
            db.document(path).set(thread.toCreateMap(userId)).await()
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishStatus(
        userId: String,
        authorName: String,
        mediaType: StatusMediaType,
        textContent: String,
        privacyMode: StatusPrivacyMode
    ): Result<Unit> {
        val id = "st_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val item = StatusItem(
            id = id,
            userId = userId,
            authorName = authorName.ifBlank { "حالتي" },
            ownStatus = true,
            mediaType = mediaType.name,
            textContent = textContent.take(500),
            privacyMode = privacyMode.name,
            viewCount = 0L,
            bgColorHex = 0xFF0A84FFL,
            viewerNames = emptyList()
        )
        if (!useCloud(userId)) {
            localStatuses.update { listOf(item) + it }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/statuses/$id"
        return try {
            db.document(path).set(item.toCreateMap(userId)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactOrMuteStatus(
        userId: String,
        statusId: String,
        reaction: String? = null,
        muted: Boolean? = null
    ): Result<Unit> {
        if (!useCloud(userId)) {
            localStatuses.update { list ->
                list.map {
                    if (it.id == statusId) {
                        it.copy(
                            myReaction = reaction ?: it.myReaction,
                            muted = muted ?: it.muted
                        )
                    } else it
                }
            }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/statuses/$statusId"
        return try {
            val map = buildMap<String, Any> {
                if (reaction != null) put("myReaction", reaction)
                if (muted != null) put("muted", muted)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.document(path).update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logCall(
        userId: String,
        peerName: String,
        callKind: CallKind,
        direction: CallDirection,
        durationSec: Long,
        participantCount: Long,
        ipProtected: Boolean,
        dataSaver: Boolean,
        callLinkUrl: String? = null
    ): Result<Unit> {
        val id = "call_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val record = CallRecord(
            id = id,
            userId = userId,
            peerName = peerName,
            callKind = callKind.name,
            direction = direction.name,
            durationSec = durationSec.coerceIn(0L, 86400L),
            participantCount = participantCount.coerceIn(1L, 32L),
            ipProtected = ipProtected,
            dataSaver = dataSaver,
            callLinkUrl = callLinkUrl,
            timeLabel = "الآن"
        )
        if (!useCloud(userId)) {
            localCalls.update { listOf(record) + it }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/calls/$id"
        return try {
            db.document(path).set(record.toCreateMap(userId)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun linkNewDevice(
        userId: String,
        deviceName: String,
        browserOrOs: String,
        pairingCode: String
    ): Result<Unit> {
        val id = "dev_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val device = LinkedDevice(
            id = id,
            userId = userId,
            deviceName = deviceName.take(100),
            platform = "WEB",
            browserOrOs = browserOrOs.take(80),
            lastActiveLabel = "نشط الآن",
            active = true,
            pairingCode = pairingCode.take(64)
        )
        if (!useCloud(userId)) {
            localDevices.update { (listOf(device) + it).take(4) }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/linked_devices/$id"
        return try {
            db.document(path).set(device.toCreateMap(userId)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlinkDevice(userId: String, deviceId: String): Result<Unit> {
        if (!useCloud(userId)) {
            localDevices.update { list -> list.filterNot { it.id == deviceId } }
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId/linked_devices/$deviceId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(
        userId: String,
        updates: Map<String, Any>,
        localTransform: (UserProfile) -> UserProfile
    ): Result<Unit> {
        if (!useCloud(userId)) {
            localProfile.update(localTransform)
            return Result.success(Unit)
        }
        val db = firestore ?: return Result.success(Unit)
        val path = "users/$userId"
        return try {
            db.document(path).update(updates + ("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("CallixRepo", "Profile update fallback: ${e.message}")
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearOrArchiveAllChats(userId: String, archiveAll: Boolean): Result<Unit> {
        if (!useCloud(userId)) {
            localChats.update { list ->
                list.map { if (archiveAll) it.copy(archived = true) else it.copy(lastMessagePreview = "") }
            }
            if (!archiveAll) localMessages.value = emptyMap()
            return Result.success(Unit)
        }
        return Result.success(Unit)
    }
}
