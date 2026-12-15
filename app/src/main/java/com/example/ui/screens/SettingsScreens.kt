package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ExtendedSettingsState
import com.example.data.model.LinkedDevice
import com.example.data.model.UserProfile
import com.example.ui.components.CallixAvatar
import com.example.ui.components.CallixQrMatrix
import com.example.ui.components.GlassChip
import com.example.ui.theme.CallixBluePrimary
import com.example.ui.theme.CallixCoralAlert
import com.example.ui.theme.CallixEmeraldShield
import com.example.ui.theme.CallixTheme

enum class SettingsSection {
    HOME, PROFILE, ACCOUNT, PRIVACY, CHATS, NOTIFICATIONS, STORAGE, LANGUAGE, LINKED_DEVICES, ABOUT
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    ext: ExtendedSettingsState,
    linkedDevices: List<LinkedDevice>,
    initialSection: SettingsSection = SettingsSection.HOME,
    onUpdateProfile: (
        displayName: String?, username: String?, about: String?, phone: String?, email: String?,
        locale: String?, themeMode: String?, twoFa: Boolean?, passkeys: Boolean?,
        readReceipts: Boolean?, silenceUnknown: Boolean?, protectIp: Boolean?,
        appLock: Boolean?, dataSaver: Boolean?
    ) -> Unit,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit,
    onPairDevice: (String, String, String) -> Unit,
    onUnlinkDevice: (String) -> Unit,
    onArchiveAll: () -> Unit,
    onClearAll: () -> Unit,
    onShowNotice: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    val isArabic = profile.locale == "ar"

    if (section != SettingsSection.HOME) {
        BackHandler { section = SettingsSection.HOME }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (section != SettingsSection.HOME) {
            Surface(color = CallixTheme.colors.glassSurface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { section = SettingsSection.HOME }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = sectionTitle(section, isArabic),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        when (section) {
            SettingsSection.HOME -> SettingsHomeList(
                profile = profile,
                linkedCount = linkedDevices.size,
                isArabic = isArabic,
                onSelectSection = { section = it },
                onShowNotice = onShowNotice,
                onSignOut = onSignOut
            )

            SettingsSection.PROFILE -> ProfileSettingsDetail(profile, isArabic, onUpdateProfile, onShowNotice)
            SettingsSection.ACCOUNT -> AccountSettingsDetail(profile, isArabic, onUpdateProfile, onShowNotice)
            SettingsSection.PRIVACY -> PrivacySettingsDetail(profile, ext, isArabic, onUpdateProfile, onUpdateExt, onShowNotice)
            SettingsSection.CHATS -> ChatsSettingsDetail(profile, ext, isArabic, onUpdateProfile, onUpdateExt, onArchiveAll, onClearAll, onShowNotice)
            SettingsSection.NOTIFICATIONS -> NotificationsSettingsDetail(ext, isArabic, onUpdateExt)
            SettingsSection.STORAGE -> StorageSettingsDetail(profile, ext, isArabic, onUpdateProfile, onUpdateExt, onShowNotice)
            SettingsSection.LANGUAGE -> LanguageSettingsDetail(profile, ext, isArabic, onUpdateProfile, onUpdateExt)
            SettingsSection.LINKED_DEVICES -> LinkedDevicesDetail(linkedDevices, isArabic, onPairDevice, onUnlinkDevice)
            SettingsSection.ABOUT -> AboutCallixDetail(isArabic)
        }
    }
}

@Composable
private fun SettingsHomeList(
    profile: UserProfile,
    linkedCount: Int,
    isArabic: Boolean,
    onSelectSection: (SettingsSection) -> Unit,
    onShowNotice: (String) -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "الإعدادات" else "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onSelectSection(SettingsSection.PROFILE) }
                    .testTag("settings_profile_card"),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallixAvatar(title = profile.displayName, colorHex = 0xFF0A84FFL, size = 58.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("@${profile.username} • ${profile.phoneNumber}", style = MaterialTheme.typography.labelMedium, color = CallixTheme.colors.mutedText)
                        Text(profile.about, style = MaterialTheme.typography.bodyMedium, color = CallixTheme.colors.mutedText)
                    }
                    Icon(Icons.Filled.QrCode2, contentDescription = "Profile QR", tint = CallixBluePrimary)
                }
            }
        }

        val rows = listOf(
            Triple(SettingsSection.ACCOUNT, Icons.Filled.Key, if (isArabic) "الحساب (تغيير الرقم، PIN، مفاتيح المرور)" else "Account (Number, 2FA PIN, Passkeys)"),
            Triple(SettingsSection.PRIVACY, Icons.Filled.Lock, if (isArabic) "الخصوصية وفحص الأمان وحماية الـ IP" else "Privacy, Checkup & IP Protection"),
            Triple(SettingsSection.CHATS, Icons.Filled.Chat, if (isArabic) "المحادثات (الثيم، الخلفية، الخط، النسخ الاحتياطي)" else "Chats (Theme, Wallpaper, Font, Backup)"),
            Triple(SettingsSection.NOTIFICATIONS, Icons.Filled.Notifications, if (isArabic) "الإشعارات والنغمات وكتم الإزعاج" else "Notifications, Tones & DND"),
            Triple(SettingsSection.STORAGE, Icons.Filled.Storage, if (isArabic) "التخزين والبيانات والبروكسي" else "Storage, Network & Proxy"),
            Triple(SettingsSection.LANGUAGE, Icons.Filled.Language, if (isArabic) "اللغة (العربية RTL / English) وإمكانية الوصول" else "Language (Arabic RTL / English) & Accessibility"),
            Triple(SettingsSection.LINKED_DEVICES, Icons.Filled.Devices, if (isArabic) "الأجهزة المرتبطة ($linkedCount / 4) • ربط الويب QR" else "Linked Devices ($linkedCount / 4) • Web QR"),
            Triple(SettingsSection.ABOUT, Icons.Filled.Info, if (isArabic) "عن تطبيق Callix والدعم" else "About Callix & Support")
        )

        items(rows) { (target, icon, title) ->
            SettingsMenuCard(
                icon = icon,
                title = title,
                onClick = { onSelectSection(target) },
                modifier = Modifier.testTag("settings_${target.name.lowercase()}")
            )
        }

        item {
            SettingsMenuCard(
                icon = Icons.Filled.Face,
                title = if (isArabic) "الأفاتار (شخصية Callix الرمزية)" else "Avatar Studio",
                onClick = { onShowNotice(if (isArabic) "تم فتح استوديو الأفاتار وتوليد حزمة ملصقات مخصصة ✨" else "Avatar studio sticker pack ready ✨") }
            )
        }

        item {
            SettingsMenuCard(
                icon = Icons.Filled.Share,
                title = if (isArabic) "دعوة صديق إلى Callix" else "Invite a friend to Callix",
                onClick = { onShowNotice("https://callix.app/invite • تم نسخ رابط الدعوة") }
            )
        }

        item {
            SettingsMenuCard(
                icon = Icons.AutoMirrored.Filled.Help,
                title = if (isArabic) "المساعدة والتواصل مع الدعم" else "Help & Contact Support",
                onClick = { onShowNotice(if (isArabic) "فريق دعم Callix متاح على مدار الساعة 24/7" else "Callix 24/7 Support Connected") }
            )
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CallixCoralAlert)
                Spacer(Modifier.width(8.dp))
                Text(if (isArabic) "تسجيل الخروج" else "Sign Out", color = CallixCoralAlert)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ProfileSettingsDetail(
    profile: UserProfile,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onShowNotice: (String) -> Unit
) {
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var username by remember(profile.username) { mutableStateOf(profile.username) }
    var about by remember(profile.about) { mutableStateOf(profile.about) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CallixQrMatrix(seedData = "https://callix.app/u/${profile.username}")
                Spacer(Modifier.height(8.dp))
                Text("https://callix.app/u/${profile.username}", style = MaterialTheme.typography.labelMedium, color = CallixBluePrimary)
            }
        }
        item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(if (isArabic) "الاسم" else "Display Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(if (isArabic) "اسم المستخدم (@username)" else "Username") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text(if (isArabic) "النبذة" else "About") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Button(
                onClick = {
                    onUpdateProfile(name, username, about, null, null, null, null, null, null, null, null, null, null, null)
                    onShowNotice(if (isArabic) "تم حفظ الملف الشخصي" else "Profile updated")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (isArabic) "حفظ التعديلات" else "Save Profile") }
        }
    }
}

@Composable
private fun AccountSettingsDetail(
    profile: UserProfile,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onShowNotice: (String) -> Unit
) {
    var phone by remember(profile.phoneNumber) { mutableStateOf(profile.phoneNumber) }
    var email by remember(profile.recoveryEmail) { mutableStateOf(profile.recoveryEmail.orEmpty()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(if (isArabic) "تغيير رقم الهاتف" else "Change Phone Number") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(if (isArabic) "بريد الاسترداد الإلكتروني" else "Recovery Email") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Button(onClick = {
                onUpdateProfile(null, null, null, phone, email, null, null, null, null, null, null, null, null, null)
                onShowNotice(if (isArabic) "تم تحديث الرقم وبريد الاسترداد" else "Phone & recovery email saved")
            }, modifier = Modifier.fillMaxWidth()) {
                Text(if (isArabic) "تحديث بيانات الحساب" else "Update Account")
            }
        }
        item {
            ToggleCard(if (isArabic) "التحقق بخطوتين برقم PIN" else "Two-Step Verification PIN", profile.twoFactorEnabled) {
                onUpdateProfile(null, null, null, null, null, null, null, it, null, null, null, null, null, null)
            }
        }
        item {
            ToggleCard(if (isArabic) "مفاتيح المرور (Passkeys)" else "Passkeys", profile.passkeysEnabled) {
                onUpdateProfile(null, null, null, null, null, null, null, null, it, null, null, null, null, null)
            }
        }
        item {
            SettingsMenuCard(Icons.Filled.AccountCircle, if (isArabic) "طلب معلومات الحساب (تقرير PDF)" else "Request Account Info") {
                onShowNotice(if (isArabic) "تم تجهيز تقرير معلومات حساب Callix الخاص بك" else "Account info report ready")
            }
        }
        item {
            OutlinedButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (isArabic) "حذف الحساب" else "Delete Account", color = CallixCoralAlert)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isArabic) "تأكيد حذف الحساب" else "Delete Account?") },
            text = { Text(if (isArabic) "سيؤدي هذا لمسح بيانات حسابك ورسائلك نهائياً." else "This permanently erases your account data.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onShowNotice("تم إلغاء الطلب لحماية بياناتك") }) {
                    Text(if (isArabic) "تراجع" else "Keep Account")
                }
            }
        )
    }
}

@Composable
private fun PrivacySettingsDetail(
    profile: UserProfile,
    ext: ExtendedSettingsState,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit,
    onShowNotice: (String) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = CallixEmeraldShield.copy(alpha = 0.14f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        onShowNotice(if (isArabic) "فحص الخصوصية: كل الإعدادات محمية بمستوى ممتاز ✓" else "Privacy Checkup: All protections active ✓")
                    }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CallixEmeraldShield)
                    Column {
                        Text(if (isArabic) "فحص الخصوصية (Privacy Checkup)" else "Privacy Checkup", fontWeight = FontWeight.Bold)
                        Text(if (isArabic) "راجع من يتواصل معك ويصل إلى بياناتك" else "Review who can reach you", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item { CycleOptionCard(if (isArabic) "آخر ظهور ومتصل" else "Last Seen & Online", ext.lastSeenPrivacy) { onUpdateExt { s -> s.copy(lastSeenPrivacy = nextVisibility(s.lastSeenPrivacy)) } } }
        item { CycleOptionCard(if (isArabic) "صورة الملف الشخصي" else "Profile Photo", ext.profilePhotoPrivacy) { onUpdateExt { s -> s.copy(profilePhotoPrivacy = nextVisibility(s.profilePhotoPrivacy)) } } }
        item { CycleOptionCard(if (isArabic) "النبذة (About)" else "About", ext.aboutPrivacy) { onUpdateExt { s -> s.copy(aboutPrivacy = nextVisibility(s.aboutPrivacy)) } } }
        item { CycleOptionCard(if (isArabic) "من يضيفني للمجموعات" else "Groups", ext.groupsAddPrivacy) { onUpdateExt { s -> s.copy(groupsAddPrivacy = nextVisibility(s.groupsAddPrivacy)) } } }
        item { ToggleCard(if (isArabic) "تأكيد القراءة (✓✓ زرقاء)" else "Read Receipts", profile.readReceipts) { onUpdateProfile(null, null, null, null, null, null, null, null, null, it, null, null, null, null) } }
        item { ToggleCard(if (isArabic) "كتم المكالمات من أرقام مجهولة" else "Silence Unknown Callers", profile.silenceUnknownCallers) { onUpdateProfile(null, null, null, null, null, null, null, null, null, null, it, null, null, null) } }
        item { ToggleCard(if (isArabic) "حماية عنوان IP في المكالمات (Relay)" else "Protect IP Address in Calls", profile.protectCallIp) { onUpdateProfile(null, null, null, null, null, null, null, null, null, null, null, it, null, null) } }
        item { ToggleCard(if (isArabic) "قفل التطبيق بالبصمة / PIN" else "App Lock (Biometric / PIN)", profile.appLockEnabled) { onUpdateProfile(null, null, null, null, null, null, null, null, null, null, null, null, it, null) } }
        item { ToggleCard(if (isArabic) "مشاركة الموقع المباشر (Live Location)" else "Live Location Sharing", ext.liveLocationActive) { onUpdateExt { s -> s.copy(liveLocationActive = it) } } }
        item { SettingsMenuCard(Icons.Filled.Lock, if (isArabic) "قائمة المحظورين (${ext.blockedContactsCount} جهات)" else "Blocked Contacts (${ext.blockedContactsCount})") { onShowNotice("جهات محظورة: ${ext.blockedContactsCount}") } }
    }
}

@Composable
private fun ChatsSettingsDetail(
    profile: UserProfile,
    ext: ExtendedSettingsState,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit,
    onArchiveAll: () -> Unit,
    onClearAll: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(if (isArabic) "المظهر (Theme)" else "Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("LIGHT" to "فاتح", "DARK" to "داكن", "AUTO" to "تلقائي").forEach { (mode, arLabel) ->
                    GlassChip(
                        label = if (isArabic) arLabel else mode,
                        selected = profile.themeMode == mode,
                        onClick = { onUpdateProfile(null, null, null, null, null, null, mode, null, null, null, null, null, null, null) },
                        modifier = Modifier.testTag("theme_${mode.lowercase()}")
                    )
                }
            }
        }
        item {
            Text(if (isArabic) "حجم الخط" else "Font Size", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SMALL" to "صغير", "MEDIUM" to "متوسط", "LARGE" to "كبير").forEach { (sz, ar) ->
                    GlassChip(label = if (isArabic) ar else sz, selected = ext.fontSize == sz, onClick = { onUpdateExt { s -> s.copy(fontSize = sz) } })
                }
            }
        }
        item { ToggleCard(if (isArabic) "مفتاح Enter للإرسال" else "Enter is Send", ext.enterToSend) { onUpdateExt { s -> s.copy(enterToSend = it) } } }
        item { ToggleCard(if (isArabic) "إظهار الوسائط في المعرض" else "Media Visibility", ext.mediaVisibility) { onUpdateExt { s -> s.copy(mediaVisibility = it) } } }
        item { ToggleCard(if (isArabic) "نسخ احتياطي مشفر (${ext.backupFrequency})" else "Encrypted Backup (${ext.backupFrequency})", ext.encryptedBackup) { onUpdateExt { s -> s.copy(encryptedBackup = it) } } }
        item { SettingsMenuCard(Icons.Filled.Chat, if (isArabic) "نقل المحادثات لجهاز آخر" else "Transfer Chats") { onShowNotice("جاهز لنقل المحادثات عبر Wi-Fi Direct / QR") } }
        item { SettingsMenuCard(Icons.Filled.Share, if (isArabic) "تصدير سجل المحادثات" else "Export Chat History") { onShowNotice("تم تصدير نسخة مشفرة من المحادثات") } }
        item { OutlinedButton(onClick = onArchiveAll, modifier = Modifier.fillMaxWidth()) { Text(if (isArabic) "أرشفة كل المحادثات" else "Archive All Chats") } }
        item { OutlinedButton(onClick = onClearAll, modifier = Modifier.fillMaxWidth()) { Text(if (isArabic) "مسح كل المحادثات" else "Clear All Chats", color = CallixCoralAlert) } }
    }
}

@Composable
private fun NotificationsSettingsDetail(
    ext: ExtendedSettingsState,
    isArabic: Boolean,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { CycleOptionCard(if (isArabic) "نغمة الرسائل" else "Message Tone", ext.messageTone) { onUpdateExt { s -> s.copy(messageTone = if (s.messageTone == "Pulse Chime") "Crystal Drop" else "Pulse Chime") } } }
        item { CycleOptionCard(if (isArabic) "نغمة المجموعات" else "Group Tone", ext.groupTone) { onUpdateExt { s -> s.copy(groupTone = if (s.groupTone == "Aurora Ping") "Soft Echo" else "Aurora Ping") } } }
        item { CycleOptionCard(if (isArabic) "نغمة المكالمات" else "Call Ringtone", ext.callRingtone) { onUpdateExt { s -> s.copy(callRingtone = if (s.callRingtone == "Callix Horizon") "Cyber Glow" else "Callix Horizon") } } }
        item { ToggleCard(if (isArabic) "الاهتزاز" else "Vibrate", ext.vibrateEnabled) { onUpdateExt { s -> s.copy(vibrateEnabled = it) } } }
        item { ToggleCard(if (isArabic) "معاينة الإشعارات على الشاشة" else "Show Previews", ext.showPreview) { onUpdateExt { s -> s.copy(showPreview = it) } } }
        item { ToggleCard(if (isArabic) "إشعارات التفاعلات (Reactions)" else "Reaction Notifications", ext.reactionNotifications) { onUpdateExt { s -> s.copy(reactionNotifications = it) } } }
        item { CycleOptionCard(if (isArabic) "كتم الإشعارات المؤقت" else "Mute / DND Duration", ext.dndMuteDuration) {
            val order = listOf("OFF", "1H", "8H", "1W", "ALWAYS")
            val next = order[(order.indexOf(ext.dndMuteDuration) + 1) % order.size]
            onUpdateExt { s -> s.copy(dndMuteDuration = next) }
        } }
    }
}

@Composable
private fun StorageSettingsDetail(
    profile: UserProfile,
    ext: ExtendedSettingsState,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit,
    onShowNotice: (String) -> Unit
) {
    var proxyInput by remember(ext.proxyHost) { mutableStateOf(ext.proxyHost) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isArabic) "إدارة التخزين (1.24 GB مستخدمة)" else "Storage Manager (1.24 GB used)", fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { 0.42f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)))
                    Text(if (isArabic) "الأكثر استهلاكاً: فريق تطوير Callix Core (480 MB)" else "Top chat: Callix Core Team (480 MB)", style = MaterialTheme.typography.labelMedium, color = CallixTheme.colors.mutedText)
                    Text(if (isArabic) "استخدام الشبكة: 14,820 رسالة • 2.4 GB مستلمة" else "Network Usage: 14,820 msgs • 2.4 GB received", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        item { ToggleCard(if (isArabic) "تقليل استهلاك البيانات في المكالمات" else "Use Less Data for Calls", profile.dataSaverCalls) { onUpdateProfile(null, null, null, null, null, null, null, null, null, null, null, null, null, it) } }
        item { CycleOptionCard(if (isArabic) "التنزيل التلقائي (Wi-Fi)" else "Auto-Download (Wi-Fi)", ext.autoDownloadWifi) { onUpdateExt { s -> s.copy(autoDownloadWifi = if (s.autoDownloadWifi == "ALL") "PHOTOS" else "ALL") } } }
        item { CycleOptionCard(if (isArabic) "جودة رفع الصور والفيديو" else "Media Upload Quality", ext.uploadQuality) { onUpdateExt { s -> s.copy(uploadQuality = if (s.uploadQuality == "AUTO") "HD" else "AUTO") } } }
        item {
            ToggleCard(if (isArabic) "تفعيل البروكسي (Proxy)" else "Enable Proxy", ext.proxyEnabled) { onUpdateExt { s -> s.copy(proxyEnabled = it) } }
            OutlinedTextField(
                value = proxyInput,
                onValueChange = { proxyInput = it; onUpdateExt { s -> s.copy(proxyHost = it) } },
                label = { Text(if (isArabic) "عنوان البروكسي (مثال: proxy.callix.app:443)" else "Proxy Host") },
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
        item {
            Button(onClick = { onShowNotice(if (isArabic) "تم تنظيف الملفات المؤقتة (320 MB)" else "Cleared 320 MB cache") }, modifier = Modifier.fillMaxWidth()) {
                Text(if (isArabic) "مسح الملفات الكبيرة المؤقتة" else "Clear Large Cached Files")
            }
        }
    }
}

@Composable
private fun LanguageSettingsDetail(
    profile: UserProfile,
    ext: ExtendedSettingsState,
    isArabic: Boolean,
    onUpdateProfile: (String?, String?, String?, String?, String?, String?, String?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onUpdateExt: ((ExtendedSettingsState) -> ExtendedSettingsState) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(if (isArabic) "لغة التطبيق واتجاه العرض" else "App Language & Layout Direction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassChip(
                    label = "العربية (RTL)",
                    selected = profile.locale == "ar",
                    onClick = { onUpdateProfile(null, null, null, null, null, "ar", null, null, null, null, null, null, null, null) },
                    modifier = Modifier.testTag("lang_ar_chip")
                )
                GlassChip(
                    label = "English (LTR)",
                    selected = profile.locale == "en",
                    onClick = { onUpdateProfile(null, null, null, null, null, "en", null, null, null, null, null, null, null, null) },
                    modifier = Modifier.testTag("lang_en_chip")
                )
            }
        }
        item {
            ToggleCard(if (isArabic) "تباين عالٍ لإمكانية الوصول" else "High Contrast Accessibility", ext.highContrastAccessibility) {
                onUpdateExt { s -> s.copy(highContrastAccessibility = it) }
            }
        }
    }
}

@Composable
private fun LinkedDevicesDetail(
    linkedDevices: List<LinkedDevice>,
    isArabic: Boolean,
    onPairDevice: (String, String, String) -> Unit,
    onUnlinkDevice: (String) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CallixQrMatrix(seedData = "callix://link-web/github-pages-session")
                    Text(
                        text = if (isArabic) "ربط حتى 4 أجهزة بنفس الحساب (Android + GitHub Pages Web)" else "Link up to 4 companion devices",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text(if (isArabic) "أو أدخل كود الربط من نسخة الويب" else "Or enter pairing code from Web") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onPairDevice("Callix Web (GitHub Pages)", "Browser Session", codeInput.ifBlank { "CLX-${(1000..9999).random()}" })
                            codeInput = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("pair_device_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (isArabic) "ربط جهاز جديد" else "Link New Device")
                    }
                }
            }
        }
        items(linkedDevices, key = { it.id }) { dev ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dev.deviceName, fontWeight = FontWeight.Bold)
                        Text("${dev.browserOrOs} • ${dev.lastActiveLabel}", style = MaterialTheme.typography.labelMedium, color = CallixTheme.colors.mutedText)
                    }
                    TextButton(onClick = { onUnlinkDevice(dev.id) }) {
                        Text(if (isArabic) "تسجيل خروج" else "Log out", color = CallixCoralAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutCallixDetail(isArabic: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.callix_emblem),
            contentDescription = "Callix",
            modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
        )
        Text("Callix", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text("Call. Video. Protect.", style = MaterialTheme.typography.titleMedium, color = CallixBluePrimary)
        Text("Version 2.4.0 (Android + GitHub Pages Web)", style = MaterialTheme.typography.bodyMedium, color = CallixTheme.colors.mutedText)
        Text(
            text = if (isArabic) "مراسلة ومكالمات مشفرة من طرف لطرف مع مزامنة فورية للويب ومجتمعات حتى 1024 عضو ومكالمات WebRTC حتى 32 مشارك." else "End-to-end encrypted messaging & WebRTC calling synced with Web.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SettingsMenuCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ToggleCard(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun CycleOptionCard(title: String, currentValue: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(currentValue, style = MaterialTheme.typography.labelLarge, color = CallixBluePrimary, fontWeight = FontWeight.Bold)
        }
    }
}

private fun nextVisibility(curr: String): String = when (curr) {
    "EVERYONE" -> "CONTACTS"
    "CONTACTS" -> "EXCEPT"
    "EXCEPT" -> "NOBODY"
    else -> "EVERYONE"
}

private fun sectionTitle(s: SettingsSection, isArabic: Boolean): String = when (s) {
    SettingsSection.HOME -> if (isArabic) "الإعدادات" else "Settings"
    SettingsSection.PROFILE -> if (isArabic) "الملف الشخصي" else "Profile"
    SettingsSection.ACCOUNT -> if (isArabic) "الحساب" else "Account"
    SettingsSection.PRIVACY -> if (isArabic) "الخصوصية" else "Privacy"
    SettingsSection.CHATS -> if (isArabic) "المحادثات" else "Chats"
    SettingsSection.NOTIFICATIONS -> if (isArabic) "الإشعارات" else "Notifications"
    SettingsSection.STORAGE -> if (isArabic) "التخزين والبيانات" else "Storage & Data"
    SettingsSection.LANGUAGE -> if (isArabic) "اللغة وإمكانية الوصول" else "Language & Accessibility"
    SettingsSection.LINKED_DEVICES -> if (isArabic) "الأجهزة المرتبطة" else "Linked Devices"
    SettingsSection.ABOUT -> if (isArabic) "عن التطبيق" else "About Callix"
}
