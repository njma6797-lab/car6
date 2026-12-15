package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveCallPhase
import com.example.data.model.ActiveCallSession
import com.example.data.model.CallDirection
import com.example.data.model.CallKind
import com.example.data.model.CallRecord
import com.example.ui.components.E2eeShieldPill
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCoralAlert
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixEmeraldShield
import com.example.ui.theme.CallixTheme

@Composable
fun CallsScreen(
    calls: List<CallRecord>,
    isArabic: Boolean,
    onCreateCallLink: () -> Unit,
    onStartCall: (String, Boolean, Boolean, Int) -> Unit,
    onSimulateIncomingCall: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "المكالمات" else "Calls",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Call Links & Group Call Quick Cards
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onCreateCallLink)
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CallixBluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "إنشاء رابط مكالمة (Call Link)" else "Create Call Link",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "شارك رابط WebRTC للانضمام حتى 32 شخص" else "Share WebRTC link for up to 32 participants",
                                style = MaterialTheme.typography.labelMedium,
                                color = CallixTheme.colors.mutedText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartCall("مكالمة جماعية (فريق Callix)", true, true, 6) },
                            modifier = Modifier.weight(1f).testTag("start_group_call_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "مكالمة جماعية" else "Group Call")
                        }
                        OutlinedButton(
                            onClick = onSimulateIncomingCall,
                            modifier = Modifier.weight(1f).testTag("simulate_incoming_call_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "تجربة مكالمة واردة" else "Test Incoming")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "سجل المكالمات" else "Recent Calls",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(calls, key = { it.id }) { call ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isVideo = call.parsedKind == CallKind.VIDEO || call.parsedKind == CallKind.GROUP_VIDEO
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isVideo) Icons.Filled.Videocam else Icons.Filled.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = call.peerName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (call.parsedDirection == CallDirection.MISSED) CallixCoralAlert else MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when (call.parsedDirection) {
                                    CallDirection.INCOMING -> Icons.AutoMirrored.Filled.CallReceived
                                    CallDirection.OUTGOING -> Icons.AutoMirrored.Filled.CallMade
                                    CallDirection.MISSED -> Icons.AutoMirrored.Filled.CallMissed
                                },
                                contentDescription = null,
                                tint = if (call.parsedDirection == CallDirection.MISSED) CallixCoralAlert else CallixEmeraldShield,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = buildString {
                                    append(call.timeLabel ?: "اليوم")
                                    if (call.durationSec > 0) append(" • ${call.durationSec / 60}:${"%02d".format(call.durationSec % 60)}")
                                    if (call.participantCount > 2) append(" • ${call.participantCount} مشاركين")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = CallixTheme.colors.mutedText
                            )
                            if (call.ipProtected) {
                                Icon(Icons.Filled.Shield, contentDescription = "IP Protected", tint = CallixTheme.colors.shieldEmerald, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                    IconButton(onClick = {
                        onStartCall(
                            call.peerName,
                            isVideo,
                            call.participantCount > 2,
                            call.participantCount.toInt()
                        )
                    }) {
                        Icon(
                            imageVector = if (isVideo) Icons.Filled.Videocam else Icons.Filled.Call,
                            contentDescription = "Redial",
                            tint = CallixBluePrimary
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun ActiveOrIncomingCallOverlay(
    session: ActiveCallSession,
    isArabic: Boolean,
    onAccept: () -> Unit,
    onDecline: (String?) -> Unit,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onAddParticipant: () -> Unit,
    onMinimizePip: () -> Unit,
    onEndCall: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF060B18), Color(0xFF0E1D3A), Color(0xFF060911))
                )
            )
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                E2eeShieldPill(
                    text = if (session.ipProtected) "E2EE + حماية IP عبر خادم Callix" else "مشفرة طرف لطرف"
                )
                if (session.phase != ActiveCallPhase.INCOMING_RINGING) {
                    IconButton(onClick = onMinimizePip, modifier = Modifier.testTag("pip_minimize_btn")) {
                        Icon(Icons.Filled.PictureInPictureAlt, contentDescription = "Minimize PiP", tint = Color.White)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CallixBluePrimary, CallixCyanSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.peerName.take(1).ifEmpty { "C" },
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = session.peerName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                val statusLabel = when (session.phase) {
                    ActiveCallPhase.INCOMING_RINGING -> if (isArabic) "مكالمة ${if (session.isVideo) "فيديو" else "صوتية"} واردة..." else "Incoming Call..."
                    ActiveCallPhase.CONNECTING -> if (isArabic) "جاري الاتصال عبر WebRTC..." else "Connecting via WebRTC..."
                    ActiveCallPhase.RECONNECTING -> if (isArabic) "إعادة الاتصال..." else "Reconnecting..."
                    ActiveCallPhase.CONNECTED -> "%02d:%02d • ${session.qualityLabel}".format(session.elapsedSeconds / 60, session.elapsedSeconds % 60)
                    ActiveCallPhase.NONE -> ""
                }
                Text(statusLabel, style = MaterialTheme.typography.titleMedium, color = CallixCyanSecondary)

                if (session.isGroup) {
                    Text(
                        text = "${session.participantCount} / 32 مشارك في المكالمة",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                if (session.screenSharing) {
                    Surface(shape = RoundedCornerShape(50), color = CallixBluePrimary.copy(alpha = 0.25f)) {
                        Text(
                            text = if (isArabic) "🖥 مشاركة الشاشة نشطة" else "🖥 Screen Sharing Active",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                if (session.dataSaver) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.DataSaverOn, contentDescription = null, tint = CallixEmeraldShield, modifier = Modifier.size(15.dp))
                        Text(if (isArabic) "وضع توفير البيانات مفعّل" else "Data Saver Active", color = CallixEmeraldShield, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (session.phase == ActiveCallPhase.INCOMING_RINGING) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("أنا في اجتماع", "سأتصل لاحقاً").forEach { quickMsg ->
                            OutlinedButton(
                                onClick = { onDecline(quickMsg) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text(quickMsg, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallRoundAction(Icons.Filled.CallEnd, CallixCoralAlert, if (isArabic) "رفض" else "Decline") { onDecline(null) }
                        CallRoundAction(Icons.Filled.Call, CallixEmeraldShield, if (isArabic) "رد" else "Accept", onAccept)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallControlPill(
                            icon = if (session.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            active = session.muted,
                            label = if (isArabic) "كتم" else "Mute",
                            onClick = onToggleMute
                        )
                        CallControlPill(
                            icon = if (session.cameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                            active = session.cameraEnabled,
                            label = if (isArabic) "كاميرا" else "Video",
                            onClick = onToggleCamera
                        )
                        CallControlPill(
                            icon = Icons.Filled.Cameraswitch,
                            active = !session.frontCamera,
                            label = if (isArabic) "تبديل" else "Flip",
                            onClick = onFlipCamera
                        )
                        CallControlPill(
                            icon = Icons.Filled.VolumeUp,
                            active = session.speakerOn,
                            label = if (isArabic) "سماعة" else "Speaker",
                            onClick = onToggleSpeaker
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallControlPill(
                            icon = Icons.Filled.PresentToAll,
                            active = session.screenSharing,
                            label = if (isArabic) "مشاركة" else "Share",
                            onClick = onToggleScreenShare
                        )
                        CallControlPill(
                            icon = Icons.Filled.PersonAdd,
                            active = false,
                            label = if (isArabic) "إضافة (+32)" else "Add",
                            onClick = onAddParticipant
                        )
                        CallRoundAction(Icons.Filled.CallEnd, CallixCoralAlert, if (isArabic) "إنهاء" else "End", onEndCall)
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingCallPipBar(
    session: ActiveCallSession,
    onExpand: () -> Unit,
    onEnd: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onExpand),
        color = CallixBluePrimary,
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Call, contentDescription = null, tint = Color.White)
                Column {
                    Text(session.peerName, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "%02d:%02d • اضغط للعودة".format(session.elapsedSeconds / 60, session.elapsedSeconds % 60),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            IconButton(onClick = onEnd) {
                Icon(Icons.Filled.CallEnd, contentDescription = "End Call", tint = Color.White)
            }
        }
    }
}

@Composable
private fun CallControlPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.14f))
        ) {
            Icon(icon, contentDescription = label, tint = if (active) Color(0xFF0B1120) else Color.White)
        }
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CallRoundAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}
