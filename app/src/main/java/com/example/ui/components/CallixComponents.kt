package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatType
import com.example.data.model.MainDestination
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixTheme
import kotlin.math.abs

@Composable
fun CallixAvatar(
    title: String,
    colorHex: Long,
    chatType: ChatType = ChatType.DIRECT,
    online: Boolean = false,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val baseColor = Color(colorHex)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(baseColor, baseColor.copy(alpha = 0.72f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            when (chatType) {
                ChatType.COMMUNITY, ChatType.GROUP -> Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
                ChatType.CHANNEL, ChatType.BROADCAST -> Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
                ChatType.DIRECT -> {
                    val initials = title.trim().split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().toString() }
                        .ifEmpty { "C" }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
        if (online) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(CallixTheme.colors.onlineDot)
            )
        }
    }
}

@Composable
fun CallixQrMatrix(
    seedData: String,
    modifier: Modifier = Modifier,
    darkModuleColor: Color = Color(0xFF0B1120)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        tonalElevation = 2.dp
    ) {
        Canvas(
            modifier = Modifier
                .padding(14.dp)
                .size(170.dp)
        ) {
            val grid = 21
            val cell = size.width / grid
            val hashBase = seedData.hashCode()

            fun drawFinder(startX: Int, startY: Int) {
                drawRect(
                    color = darkModuleColor,
                    topLeft = Offset(startX * cell, startY * cell),
                    size = Size(cell * 7, cell * 7)
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset((startX + 1) * cell, (startY + 1) * cell),
                    size = Size(cell * 5, cell * 5)
                )
                drawRect(
                    color = CallixBluePrimary,
                    topLeft = Offset((startX + 2) * cell, (startY + 2) * cell),
                    size = Size(cell * 3, cell * 3)
                )
            }

            drawFinder(0, 0)
            drawFinder(grid - 7, 0)
            drawFinder(0, grid - 7)

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 8 && c < 8
                    val inTopRight = r < 8 && c >= grid - 8
                    val inBottomLeft = r >= grid - 8 && c < 8
                    if (inTopLeft || inTopRight || inBottomLeft) continue
                    val bit = abs((r * 31 + c * 17 + hashBase + (seedData.getOrNull((r + c) % seedData.length)?.code ?: 7))) % 5
                    if (bit < 2) {
                        drawRoundRect(
                            color = darkModuleColor,
                            topLeft = Offset(c * cell + 0.5f, r * cell + 0.5f),
                            size = Size(cell - 1f, cell - 1f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CallixWaveformBars(
    progress: Float,
    isPlaying: Boolean,
    tint: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val heights = listOf(0.35f, 0.7f, 0.45f, 0.9f, 0.6f, 0.85f, 0.4f, 0.95f, 0.55f, 0.75f, 0.5f, 0.88f, 0.42f, 0.68f, 0.82f, 0.38f)
    Canvas(
        modifier = modifier
            .height(26.dp)
            .fillMaxWidth()
    ) {
        val barWidth = (size.width / (heights.size * 1.8f)).coerceAtLeast(3f)
        val gap = (size.width - barWidth * heights.size) / (heights.size - 1).coerceAtLeast(1)
        heights.forEachIndexed { index, ratio ->
            val x = index * (barWidth + gap)
            val animatedRatio = if (isPlaying) ((ratio + ((index % 3) * 0.1f)).coerceAtMost(1f)) else ratio
            val barH = size.height * animatedRatio
            val topY = (size.height - barH) / 2f
            val active = (index.toFloat() / heights.size) <= progress
            drawRoundRect(
                color = if (active) tint else trackColor,
                topLeft = Offset(x, topY),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

fun parseFormattedCallixText(raw: String, codeBg: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < raw.length) {
            when {
                raw.startsWith("```", i) -> {
                    val end = raw.indexOf("```", i + 3)
                    if (end != -1) {
                        val content = raw.substring(i + 3, end)
                        pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg))
                        append(content)
                        pop()
                        i = end + 3
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                raw[i] == '*' -> {
                    val end = raw.indexOf('*', i + 1)
                    if (end > i + 1) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        append(raw.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                raw[i] == '_' -> {
                    val end = raw.indexOf('_', i + 1)
                    if (end > i + 1) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        append(raw.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                raw[i] == '~' -> {
                    val end = raw.indexOf('~', i + 1)
                    if (end > i + 1) {
                        pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                        append(raw.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                raw[i] == '@' -> {
                    val end = raw.indexOfAny(charArrayOf(' ', '\n', ':', '،'), i + 1).let {
                        if (it == -1) raw.length else it
                    }
                    if (end > i + 1) {
                        pushStyle(SpanStyle(color = CallixCyanSecondary, fontWeight = FontWeight.SemiBold))
                        append(raw.substring(i, end))
                        pop()
                        i = end
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                else -> {
                    append(raw[i])
                    i++
                }
            }
        }
    }
}

@Composable
fun CallixBottomNavBar(
    current: MainDestination,
    unreadChatsCount: Int,
    isArabic: Boolean,
    onSelect: (MainDestination) -> Unit
) {
    NavigationBar(
        containerColor = CallixTheme.colors.glassSurface,
        tonalElevation = 4.dp
    ) {
        MainDestination.entries.forEach { dest ->
            val selected = dest == current
            val label = when (dest) {
                MainDestination.CHATS -> if (isArabic) "المحادثات" else "Chats"
                MainDestination.UPDATES -> if (isArabic) "المستجدات" else "Updates"
                MainDestination.CALLS -> if (isArabic) "المكالمات" else "Calls"
                MainDestination.SETTINGS -> if (isArabic) "الإعدادات" else "Settings"
            }
            val icon = when (dest) {
                MainDestination.CHATS -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                MainDestination.UPDATES -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
                MainDestination.CALLS -> if (selected) Icons.Filled.Call else Icons.Outlined.Call
                MainDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(dest) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                icon = {
                    Box {
                        Icon(imageVector = icon, contentDescription = label)
                        if (dest == MainDestination.CHATS && unreadChatsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(CallixBluePrimary)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = unreadChatsCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                },
                label = {
                    Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            )
        }
    }
}

@Composable
fun CallixNavRail(
    current: MainDestination,
    isArabic: Boolean,
    onSelect: (MainDestination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        MainDestination.entries.forEach { dest ->
            val selected = dest == current
            val label = when (dest) {
                MainDestination.CHATS -> if (isArabic) "المحادثات" else "Chats"
                MainDestination.UPDATES -> if (isArabic) "المستجدات" else "Updates"
                MainDestination.CALLS -> if (isArabic) "المكالمات" else "Calls"
                MainDestination.SETTINGS -> if (isArabic) "الإعدادات" else "Settings"
            }
            val icon = when (dest) {
                MainDestination.CHATS -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                MainDestination.UPDATES -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
                MainDestination.CALLS -> if (selected) Icons.Filled.Call else Icons.Outlined.Call
                MainDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
fun E2eeShieldPill(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CallixTheme.colors.shieldEmerald.copy(alpha = 0.14f))
            .border(1.dp, CallixTheme.colors.shieldEmerald.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = CallixTheme.colors.shieldEmerald,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = CallixTheme.colors.shieldEmerald
        )
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        label = "chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "chip_fg"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
