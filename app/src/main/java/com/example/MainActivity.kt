package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FirebaseSafeBridge
import com.example.data.firebase.safeAuthStateFlow
import com.example.data.firebase.safeSignOut
import com.example.data.local.CallixSeedData
import com.example.data.model.ActiveCallPhase
import com.example.data.model.MainDestination
import com.example.data.model.UiState
import com.example.data.repository.CallixRepository
import com.example.ui.components.CallixBottomNavBar
import com.example.ui.components.CallixNavRail
import com.example.ui.screens.ActiveOrIncomingCallOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.FloatingCallPipBar
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SettingsSection
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.CallixCyanSecondary
import com.example.ui.theme.CallixTheme
import com.example.ui.viewmodel.CallixViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CallixRootApp()
        }
    }
}

@Composable
fun CallixRootApp(skipSplashForTest: Boolean = false) {
    val context = LocalContext.current
    val firebaseAvailable = remember(context) { FirebaseSafeBridge.isFirebaseAvailable(context) }
    val auth = remember(context) { FirebaseSafeBridge.getAuthOrNull(context) }
    val currentUser by auth.safeAuthStateFlow().collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    var offlineDemoActive by rememberSaveable { mutableStateOf(!firebaseAvailable) }
    var showSplash by remember { mutableStateOf(!skipSplashForTest) }

    LaunchedEffect(Unit) {
        if (!skipSplashForTest) {
            delay(550)
            showSplash = false
        }
    }

    if (showSplash) {
        CallixTheme(themeMode = "DARK", isArabic = true) {
            CallixSplashOverlay()
        }
        return
    }

    val activeUid = currentUser?.uid ?: if (offlineDemoActive) CallixSeedData.LOCAL_DEMO_UID else null

    if (activeUid == null) {
        CallixTheme(themeMode = "DARK", isArabic = true) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AuthScreen(
                    onAuthSuccess = { offlineDemoActive = false },
                    onContinueOfflineDemo = { offlineDemoActive = true }
                )
            }
        }
    } else {
        key(activeUid) {
            val scope = rememberCoroutineScope()
            val credentialManager = remember(context) { CredentialManager.create(context) }
            val viewModel: CallixViewModel = viewModel(
                key = activeUid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseSafeBridge.getFirestoreOrNull(app)
                        val repo = CallixRepository(
                            context = app,
                            firestore = db,
                            isCloudMode = firebaseAvailable && activeUid != CallixSeedData.LOCAL_DEMO_UID
                        )
                        CallixViewModel(
                            repository = repo,
                            currentUserId = activeUid,
                            initialDisplayName = currentUser?.displayName,
                            initialEmail = currentUser?.email
                        )
                    }
                }
            )
            CallixAuthenticatedShell(
                viewModel = viewModel,
                isCloudSynced = firebaseAvailable && activeUid != CallixSeedData.LOCAL_DEMO_UID,
                onSignOut = {
                    if (activeUid == CallixSeedData.LOCAL_DEMO_UID) {
                        offlineDemoActive = false
                    } else {
                        safeSignOut(context, credentialManager, scope) {
                            offlineDemoActive = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun CallixAuthenticatedShell(
    viewModel: CallixViewModel,
    isCloudSynced: Boolean,
    onSignOut: () -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val chatsState by viewModel.chatsState.collectAsStateWithLifecycle()
    val selectedChatId by viewModel.selectedChatId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val filterTab by viewModel.chatFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val inChatSearch by viewModel.inChatSearchQuery.collectAsStateWithLifecycle()
    val replyingTo by viewModel.replyingTo.collectAsStateWithLifecycle()
    val editingMessage by viewModel.editingMessage.collectAsStateWithLifecycle()
    val statuses by viewModel.statuses.collectAsStateWithLifecycle()
    val calls by viewModel.calls.collectAsStateWithLifecycle()
    val linkedDevices by viewModel.linkedDevices.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val extSettings by viewModel.extendedSettings.collectAsStateWithLifecycle()
    val unlockedChats by viewModel.unlockedChatIds.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentDest by rememberSaveable { mutableStateOf(MainDestination.CHATS) }
    var settingsSection by rememberSaveable { mutableStateOf(SettingsSection.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Request POST_NOTIFICATIONS cleanly on Android 13+
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearSnackbar()
        }
    }

    val isArabic = profile.locale == "ar"
    val fontScale = when (extSettings.fontSize) {
        "SMALL" -> 0.9f
        "LARGE" -> 1.15f
        else -> 1f
    }

    val allChats = (chatsState as? UiState.Success)?.data.orEmpty()
    val selectedChat = allChats.firstOrNull { it.id == selectedChatId }
    val unreadTotal = allChats.count { !it.archived && it.unreadCount > 0 }

    CallixTheme(
        themeMode = profile.themeMode,
        isArabic = isArabic,
        fontScaleMultiplier = fontScale
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 840.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!isWideScreen && selectedChat == null) {
                            CallixBottomNavBar(
                                current = currentDest,
                                unreadChatsCount = unreadTotal,
                                isArabic = isArabic,
                                onSelect = {
                                    settingsSection = SettingsSection.HOME
                                    currentDest = it
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (activeCall.phase != ActiveCallPhase.NONE && activeCall.minimizedPip) {
                            FloatingCallPipBar(
                                session = activeCall,
                                onExpand = { viewModel.toggleCallPip(false) },
                                onEnd = { viewModel.endActiveCall() }
                            )
                        }

                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (isWideScreen) {
                                CallixNavRail(
                                    current = currentDest,
                                    isArabic = isArabic,
                                    onSelect = {
                                        settingsSection = SettingsSection.HOME
                                        currentDest = it
                                        if (it != MainDestination.CHATS) viewModel.openChat(null)
                                    }
                                )
                            }

                            if (isWideScreen && currentDest == MainDestination.CHATS) {
                                // List-Detail Canonical Layout on Tablets/Foldables
                                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                                    ChatsListScreen(
                                        chatsState = chatsState,
                                        filterTab = filterTab,
                                        searchQuery = searchQuery,
                                        unlockedChatIds = unlockedChats,
                                        expectedPin = extSettings.appLockPin,
                                        isArabic = isArabic,
                                        isCloudSynced = isCloudSynced,
                                        onFilterChange = viewModel::setFilterTab,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onOpenChat = { viewModel.openChat(it.id) },
                                        onUnlockChat = viewModel::unlockChat,
                                        onTogglePin = viewModel::togglePinChat,
                                        onToggleArchive = viewModel::toggleArchiveChat,
                                        onToggleMute = viewModel::toggleMuteChat,
                                        onToggleLock = viewModel::toggleLockChat,
                                        onToggleFavorite = viewModel::toggleFavoriteChat,
                                        onCreateChat = viewModel::createNewConversation,
                                        onOpenLinkedDevices = {
                                            settingsSection = SettingsSection.LINKED_DEVICES
                                            currentDest = MainDestination.SETTINGS
                                        }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    if (selectedChat != null) {
                                        ChatDetailScreen(
                                            chat = selectedChat,
                                            allChats = allChats,
                                            messages = activeMessages,
                                            inChatSearchQuery = inChatSearch,
                                            replyingTo = replyingTo,
                                            editingMessage = editingMessage,
                                            isArabic = isArabic,
                                            onBack = { viewModel.openChat(null) },
                                            onSearchQueryChange = viewModel::setInChatSearchQuery,
                                            onStartVoiceCall = { viewModel.startCall(selectedChat.title, isVideo = false) },
                                            onStartVideoCall = { viewModel.startCall(selectedChat.title, isVideo = true) },
                                            onSendText = { viewModel.sendTextOrEditedMessage(selectedChat.id, it) },
                                            onSendAttachment = { t, b, vo, vd, vt, pq, po, et, etm ->
                                                viewModel.sendRichAttachment(selectedChat.id, t, b, vo, vd, vt, pq, po, et, etm)
                                            },
                                            onSetReply = viewModel::setReplyingTo,
                                            onSetEdit = viewModel::setEditingMessage,
                                            onReact = { m, e -> viewModel.toggleMessageReaction(selectedChat.id, m, e) },
                                            onStar = { m -> viewModel.toggleStarMessage(selectedChat.id, m) },
                                            onPinMessage = { m -> viewModel.togglePinMessage(selectedChat.id, m) },
                                            onOpenViewOnce = { m -> viewModel.openViewOnce(selectedChat.id, m) },
                                            onVotePoll = { m, i -> viewModel.votePoll(selectedChat.id, m, i) },
                                            onForward = viewModel::forwardMessage,
                                            onDelete = { m, all -> viewModel.deleteMessage(selectedChat.id, m, all) },
                                            onSetDisappearingTimer = { t -> viewModel.setDisappearingTimer(selectedChat, t) }
                                        )
                                    } else {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (isArabic) "اختر محادثة للبدء" else "Select a chat to start",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else if (selectedChat != null && currentDest == MainDestination.CHATS) {
                                ChatDetailScreen(
                                    chat = selectedChat,
                                    allChats = allChats,
                                    messages = activeMessages,
                                    inChatSearchQuery = inChatSearch,
                                    replyingTo = replyingTo,
                                    editingMessage = editingMessage,
                                    isArabic = isArabic,
                                    onBack = { viewModel.openChat(null) },
                                    onSearchQueryChange = viewModel::setInChatSearchQuery,
                                    onStartVoiceCall = { viewModel.startCall(selectedChat.title, isVideo = false) },
                                    onStartVideoCall = { viewModel.startCall(selectedChat.title, isVideo = true) },
                                    onSendText = { viewModel.sendTextOrEditedMessage(selectedChat.id, it) },
                                    onSendAttachment = { t, b, vo, vd, vt, pq, po, et, etm ->
                                        viewModel.sendRichAttachment(selectedChat.id, t, b, vo, vd, vt, pq, po, et, etm)
                                    },
                                    onSetReply = viewModel::setReplyingTo,
                                    onSetEdit = viewModel::setEditingMessage,
                                    onReact = { m, e -> viewModel.toggleMessageReaction(selectedChat.id, m, e) },
                                    onStar = { m -> viewModel.toggleStarMessage(selectedChat.id, m) },
                                    onPinMessage = { m -> viewModel.togglePinMessage(selectedChat.id, m) },
                                    onOpenViewOnce = { m -> viewModel.openViewOnce(selectedChat.id, m) },
                                    onVotePoll = { m, i -> viewModel.votePoll(selectedChat.id, m, i) },
                                    onForward = viewModel::forwardMessage,
                                    onDelete = { m, all -> viewModel.deleteMessage(selectedChat.id, m, all) },
                                    onSetDisappearingTimer = { t -> viewModel.setDisappearingTimer(selectedChat, t) }
                                )
                            } else {
                                when (currentDest) {
                                    MainDestination.CHATS -> ChatsListScreen(
                                        chatsState = chatsState,
                                        filterTab = filterTab,
                                        searchQuery = searchQuery,
                                        unlockedChatIds = unlockedChats,
                                        expectedPin = extSettings.appLockPin,
                                        isArabic = isArabic,
                                        isCloudSynced = isCloudSynced,
                                        onFilterChange = viewModel::setFilterTab,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onOpenChat = { viewModel.openChat(it.id) },
                                        onUnlockChat = viewModel::unlockChat,
                                        onTogglePin = viewModel::togglePinChat,
                                        onToggleArchive = viewModel::toggleArchiveChat,
                                        onToggleMute = viewModel::toggleMuteChat,
                                        onToggleLock = viewModel::toggleLockChat,
                                        onToggleFavorite = viewModel::toggleFavoriteChat,
                                        onCreateChat = viewModel::createNewConversation,
                                        onOpenLinkedDevices = {
                                            settingsSection = SettingsSection.LINKED_DEVICES
                                            currentDest = MainDestination.SETTINGS
                                        }
                                    )

                                    MainDestination.UPDATES -> UpdatesScreen(
                                        statuses = statuses,
                                        chats = allChats,
                                        isArabic = isArabic,
                                        onPublishStatus = viewModel::publishStatus,
                                        onReactStatus = viewModel::reactToStatus,
                                        onToggleMuteStatus = viewModel::toggleMuteStatus,
                                        onOpenChat = {
                                            viewModel.openChat(it.id)
                                            currentDest = MainDestination.CHATS
                                        }
                                    )

                                    MainDestination.CALLS -> CallsScreen(
                                        calls = calls,
                                        isArabic = isArabic,
                                        onCreateCallLink = { viewModel.createCallLink() },
                                        onStartCall = viewModel::startCall,
                                        onSimulateIncomingCall = {
                                            viewModel.simulateIncomingCall("سارة المنصور", isVideo = true)
                                        }
                                    )

                                    MainDestination.SETTINGS -> SettingsScreen(
                                        profile = profile,
                                        ext = extSettings,
                                        linkedDevices = linkedDevices,
                                        initialSection = settingsSection,
                                        onUpdateProfile = viewModel::updateProfile,
                                        onUpdateExt = viewModel::updateExtendedSettings,
                                        onPairDevice = viewModel::pairWebDevice,
                                        onUnlinkDevice = viewModel::unlinkDevice,
                                        onArchiveAll = viewModel::archiveAllChats,
                                        onClearAll = viewModel::clearAllChats,
                                        onShowNotice = viewModel::showNotice,
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = activeCall.phase != ActiveCallPhase.NONE && !activeCall.minimizedPip,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    ActiveOrIncomingCallOverlay(
                        session = activeCall,
                        isArabic = isArabic,
                        onAccept = viewModel::acceptIncomingCall,
                        onDecline = viewModel::declineIncomingCall,
                        onToggleMute = viewModel::toggleCallMute,
                        onToggleCamera = viewModel::toggleCallCamera,
                        onFlipCamera = viewModel::flipCallCamera,
                        onToggleSpeaker = viewModel::toggleCallSpeaker,
                        onToggleScreenShare = viewModel::toggleScreenShare,
                        onAddParticipant = viewModel::addCallParticipant,
                        onMinimizePip = { viewModel.toggleCallPip(true) },
                        onEndCall = viewModel::endActiveCall
                    )
                }
            }
        }
    }
}

@Composable
private fun CallixSplashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                painter = painterResource(id = R.drawable.callix_emblem),
                contentDescription = "Callix",
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(26.dp))
            )
            Text("Callix", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("Call. Video. Protect.", style = MaterialTheme.typography.labelLarge, color = CallixCyanSecondary)
        }
    }
}
