package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.media.MediaPlayer
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.local.AutoReplyRuleEntity
import com.example.data.local.CapturedMessageEntity
import com.example.data.local.SavedReplyEntity
import com.example.data.local.ScheduledReminderEntity
import com.example.data.local.VaultNoteEntity
import com.example.data.local.VipSenderEntity
import com.example.data.prefs.ToolkitSettings
import com.example.ui.components.CartoonButton
import com.example.ui.components.ComicCard
import com.example.ui.components.SpeechBadge
import com.example.ui.components.comicTextFieldColors
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCartoonTheme
import com.example.ui.viewmodel.BatchSendState
import com.example.util.BridgeErrorInfo
import com.example.util.BridgeHealthStatus
import com.example.util.BridgeRecentViewOnceItem
import com.example.util.PermissionAndIntentHelper
import com.example.util.StatusMediaItem
import com.example.util.VaultMediaItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DESKTOP_CHROME_UA =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewOnceFetcherScreen(
    settings: ToolkitSettings,
    bridgeHealth: BridgeHealthStatus,
    bridgeLastError: BridgeErrorInfo?,
    pairingCode: String?,
    recentBridgeItems: List<BridgeRecentViewOnceItem>,
    vaultItems: List<VaultMediaItem>,
    vaultNotes: List<VaultNoteEntity>,
    savedReplies: List<SavedReplyEntity>,
    vipSenders: List<VipSenderEntity>,
    autoReplyRules: List<AutoReplyRuleEntity>,
    scheduledReminders: List<ScheduledReminderEntity>,
    capturedMessages: List<CapturedMessageEntity>,
    statusItems: List<StatusMediaItem>,
    batchSendState: BatchSendState,
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onOpenDirectChat: () -> Unit,
    onOpenAutomation: () -> Unit,
    onOpenSoundSticker: () -> Unit,
    onOpenHdPrep: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onLockAppNow: () -> Unit,
    onCheckBridgeHealth: (url: String) -> Unit,
    onDismissBridgeError: () -> Unit,
    onGeneratePairingCode: (url: String, token: String, phoneNumber: String, resetSession: Boolean) -> Unit,
    onResetBridgeSession: (url: String, token: String) -> Unit,
    onLoadRecentIds: (url: String, token: String) -> Unit,
    onExtractViewOnce: (url: String, token: String, messageIdOrPayload: String) -> Unit,
    onAddVaultNote: (title: String, body: String) -> Unit,
    onDeleteVaultNote: (Long) -> Unit,
    onBackupVaultJson: () -> Unit,
    onExportVaultTxt: () -> Unit,
    onExportVaultItem: suspend (VaultMediaItem) -> Boolean,
    onDeleteVaultItem: (VaultMediaItem) -> Unit,
    onTogglePrivacyBlur: (Boolean) -> Unit,
    onAddSavedReply: (title: String, body: String, category: String) -> Unit,
    onDeleteSavedReply: (Long) -> Unit,
    onStartSafeBatchSend: (recipientsRaw: String, templateText: String) -> Unit,
    onStopSafeBatchSend: () -> Unit,
    onUpdateRateLimit: (delaySec: Int, dailyCap: Int) -> Unit,
    onToggleFocusMode: (Boolean) -> Unit,
    onSaveAwayReplyText: (String) -> Unit,
    onToggleAutoReplyRule: (AutoReplyRuleEntity) -> Unit,
    onScheduleQuickFollowUp: (contact: String, phone: String, delayMin: Long, note: String) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onAddVipSender: (senderKey: String, note: String) -> Unit,
    onDeleteVipSender: (Long) -> Unit,
    onUpdateBotStudioConfig: (
        masterEnabled: Boolean,
        commandPrefix: String,
        welcomeGroupEnabled: Boolean,
        antiLinkGuardEnabled: Boolean,
        timeGreetingEnabled: Boolean,
        autoVaultHookEnabled: Boolean,
        syncToBridge: Boolean
    ) -> Unit
) {
    val s = LocalStrings.current
    val theme = LocalCartoonTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var bridgeUrl by remember(settings.bridgeUrl) { mutableStateOf(settings.bridgeUrl) }
    var bridgeToken by remember(settings.bridgeToken) { mutableStateOf(settings.bridgeToken) }
    var pairingPhone by remember { mutableStateOf("") }
    var messageIdOrPayload by remember { mutableStateOf("") }
    var previewImageItem by remember { mutableStateOf<VaultMediaItem?>(null) }
    var previewBackupText by remember { mutableStateOf<Pair<String, String>?>(null) }

    var showToolsSheet by remember { mutableStateOf(false) }
    var toolsInitialTab by remember { mutableIntStateOf(0) }
    var showQuickPairDialog by remember { mutableStateOf(false) }
    var showFloatingVideoDialog by remember { mutableStateOf(false) }
    var floatingVideoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var mediaFilter by remember { mutableStateOf("ALL") }

    val floatingVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            floatingVideoUri = uri
        }
    }

    var showAddNoteDialog by remember { mutableStateOf(false) }
    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteBody by remember { mutableStateOf("") }

    var voiceSpeed by remember { mutableFloatStateOf(1.0f) }
    var playingAudioPath by remember { mutableStateOf<String?>(null) }
    val mediaPlayer = remember { MediaPlayer() }

    fun toggleAudioPlayback(item: VaultMediaItem) {
        val isSame = playingAudioPath == item.file.absolutePath
        if (isSame) {
            try {
                mediaPlayer.stop()
                mediaPlayer.reset()
            } catch (_: Exception) {
            }
            playingAudioPath = null
        } else {
            try {
                mediaPlayer.reset()
                mediaPlayer.setDataSource(item.file.absolutePath)
                mediaPlayer.setOnPreparedListener { mp ->
                    runCatching {
                        mp.playbackParams = mp.playbackParams.setSpeed(voiceSpeed)
                    }
                    mp.start()
                    playingAudioPath = item.file.absolutePath
                }
                mediaPlayer.setOnErrorListener { _, _, _ ->
                    playingAudioPath = null
                    true
                }
                mediaPlayer.setOnCompletionListener { playingAudioPath = null }
                mediaPlayer.prepareAsync()
                playingAudioPath = item.file.absolutePath
            } catch (e: Exception) {
                playingAudioPath = null
                Toast.makeText(context, e.localizedMessage ?: "Playback failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun updateVoiceSpeed(newSpeed: Float) {
        voiceSpeed = newSpeed
        if (playingAudioPath != null) {
            runCatching {
                mediaPlayer.playbackParams = mediaPlayer.playbackParams.setSpeed(newSpeed)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    val (statusLabel, statusColor, statusBg) = when {
        bridgeHealth.isOnline && bridgeHealth.waConnected ->
            Triple("open", theme.onPrimaryAccent, theme.primaryAccent)
        bridgeHealth.isOnline && bridgeHealth.status == "reconnecting" ->
            Triple("reconnecting", theme.inkBorderColor, theme.tertiaryAccent)
        bridgeHealth.isOnline && bridgeHealth.status == "logged_out" ->
            Triple("logged_out", theme.dangerAccent, theme.dangerContainer)
        bridgeHealth.isOnline ->
            Triple(bridgeHealth.status.ifBlank { "connecting" }, theme.inkBorderColor, theme.tertiaryAccent)
        else ->
            Triple("offline", theme.dangerAccent, theme.dangerContainer)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Compact Top Session Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("view_once_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.webModeTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (settings.botMasterEnabled) "BOT ${settings.botCommandPrefix}" else "BOT OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (settings.botMasterEnabled) theme.primaryAccent else theme.textSecondary
                    )
                    if (settings.focusModeEnabled) {
                        Text(
                            text = "• ${s.focusModeActiveLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.tertiaryAccent
                        )
                    }
                    if (bridgeHealth.isOnline) {
                        Text(
                            text = "• DB:${bridgeHealth.dbStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showQuickPairDialog = true }
                        .testTag("top_quick_pair_btn"),
                    shape = RoundedCornerShape(50),
                    color = theme.tertiaryAccent,
                    border = BorderStroke(2.dp, theme.inkBorderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = s.pairQuickBtn, tint = theme.inkBorderColor, modifier = Modifier.size(14.dp))
                        Text(s.pairQuickBtn, style = MaterialTheme.typography.labelSmall, color = theme.inkBorderColor)
                    }
                }
                SpeechBadge(
                    text = statusLabel,
                    color = statusColor,
                    containerColor = statusBg
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3-Tab Switcher: WebView | Pairing | Vault
        val tabShape = RoundedCornerShape(16.dp)
        val tabIndicatorColor = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = theme.surfaceColor,
            contentColor = tabIndicatorColor,
            modifier = Modifier
                .fillMaxWidth()
                .clip(tabShape)
                .border(BorderStroke(2.5.dp, theme.inkBorderColor), tabShape)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(s.tabWebViewShort, maxLines = 1) },
                selectedContentColor = tabIndicatorColor,
                unselectedContentColor = theme.textSecondary,
                modifier = Modifier.testTag("tab_whatsapp_web")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(s.tabPairingShort, maxLines = 1) },
                selectedContentColor = tabIndicatorColor,
                unselectedContentColor = theme.textSecondary,
                modifier = Modifier.testTag("tab_pairing_code")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("${s.tabVaultShort} (${vaultItems.size})", maxLines = 1) },
                selectedContentColor = tabIndicatorColor,
                unselectedContentColor = theme.textSecondary,
                modifier = Modifier.testTag("tab_vault")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            0 -> WhatsAppWebWorkspaceTab(
                privacyShieldActive = settings.webPrivacyBlurEnabled,
                hasPinConfigured = settings.hasPinConfigured,
                bridgeLastError = bridgeLastError,
                floatingVideoUri = floatingVideoUri,
                onDismissBridgeError = onDismissBridgeError,
                onRetryBridgeHealth = { onCheckBridgeHealth(bridgeUrl) },
                onTogglePrivacyShield = { onTogglePrivacyBlur(!settings.webPrivacyBlurEnabled) },
                onLockAppNow = onLockAppNow,
                onOpenQuickPair = { showQuickPairDialog = true },
                onOpenBotStudio = {
                    toolsInitialTab = 4
                    showToolsSheet = true
                },
                onOpenVaultTab = { selectedTab = 2 },
                onOpenFloatingVideo = { showFloatingVideoDialog = true },
                onCloseFloatingVideo = { floatingVideoUri = null },
                onOpenToolsDrawer = {
                    toolsInitialTab = 0
                    showToolsSheet = true
                },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            1 -> PairingSessionTab(
                bridgeUrl = bridgeUrl,
                bridgeToken = bridgeToken,
                pairingPhone = pairingPhone,
                bridgeHealth = bridgeHealth,
                pairingCode = pairingCode,
                isBusy = isBusy,
                statusMessage = statusMessage,
                errorMessage = errorMessage,
                onBridgeUrlChange = { bridgeUrl = it },
                onBridgeTokenChange = { bridgeToken = it },
                onPairingPhoneChange = { pairingPhone = it },
                onCheckBridgeHealth = { onCheckBridgeHealth(bridgeUrl) },
                onResetBridgeSession = { onResetBridgeSession(bridgeUrl, bridgeToken) },
                onGeneratePairingCode = { onGeneratePairingCode(bridgeUrl, bridgeToken, pairingPhone, false) },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            else -> {
                val filteredVault = remember(vaultItems, mediaFilter) {
                    when (mediaFilter) {
                        "PHOTOS" -> vaultItems.filter { it.mediaType == "image" }
                        "VIDEOS" -> vaultItems.filter { it.mediaType == "video" }
                        "DOCS" -> vaultItems.filter { it.mediaType == "backup" }
                        "AUDIO" -> vaultItems.filter { it.mediaType == "audio" }
                        else -> vaultItems
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // View-Once Extractor Card
                    item {
                        ComicCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                            OutlinedTextField(
                                value = messageIdOrPayload,
                                onValueChange = { messageIdOrPayload = it },
                                label = { Text(s.messageIdOrPayloadLabel) },
                                placeholder = { Text(s.messageIdOrPayloadHint, color = theme.textSecondary) },
                                minLines = 2,
                                maxLines = 3,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            val pasted = PermissionAndIntentHelper.readFromClipboard(context)
                                            if (pasted.isNotBlank()) messageIdOrPayload = pasted
                                        }
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentPaste,
                                            contentDescription = s.pasteFromClipboard,
                                            tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = comicTextFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("view_once_id_input")
                            )

                            if (recentBridgeItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(s.recentBridgeItemsTitle, style = MaterialTheme.typography.labelMedium, color = theme.secondaryAccent)
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(recentBridgeItems, key = { it.messageId }) { recent ->
                                        AssistChip(
                                            onClick = { messageIdOrPayload = recent.messageId },
                                            label = { Text("${recent.sender} (${recent.mediaType})", maxLines = 1) },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = theme.surfaceElevatedColor,
                                                labelColor = theme.textPrimary
                                            ),
                                            border = BorderStroke(2.dp, theme.inkBorderColor)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onLoadRecentIds(bridgeUrl, bridgeToken) },
                                    enabled = !isBusy,
                                    border = BorderStroke(2.dp, theme.inkBorderColor),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(0.9f).height(48.dp).testTag("load_recent_ids_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.fetchRecentIdsBtn, color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                CartoonButton(
                                    onClick = { onExtractViewOnce(bridgeUrl, bridgeToken, messageIdOrPayload) },
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1.2f).testTag("extract_view_once_btn")
                                ) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.extractViewOnceBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (isBusy) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                                    color = theme.primaryAccent,
                                    trackColor = theme.surfaceElevatedColor
                                )
                            }
                            if (!statusMessage.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                SpeechBadge(text = statusMessage, color = theme.onPrimaryAccent, containerColor = theme.primaryAccent)
                            }
                            if (!errorMessage.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = theme.dangerAccent)
                            }
                        }
                    }

                    // Voice Note Speed Bar + Media Filter Chips
                    item {
                        ComicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Speed,
                                    contentDescription = null,
                                    tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(s.voiceSpeedTitle, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                    FilterChip(
                                        selected = voiceSpeed == spd,
                                        onClick = { updateVoiceSpeed(spd) },
                                        label = { Text("${spd}x") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = theme.primaryAccent,
                                            selectedLabelColor = theme.onPrimaryAccent,
                                            containerColor = theme.surfaceElevatedColor,
                                            labelColor = theme.textPrimary
                                        ),
                                        border = BorderStroke(2.dp, theme.inkBorderColor)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "ALL" to s.mediaFilterAll,
                                    "PHOTOS" to s.mediaFilterPhotos,
                                    "VIDEOS" to s.mediaFilterVideos,
                                    "DOCS" to s.mediaFilterDocs,
                                    "AUDIO" to s.mediaFilterAudio
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = mediaFilter == key,
                                        onClick = { mediaFilter = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = theme.primaryAccent,
                                            selectedLabelColor = theme.onPrimaryAccent,
                                            containerColor = theme.surfaceElevatedColor,
                                            labelColor = theme.textPrimary
                                        ),
                                        border = BorderStroke(2.dp, theme.inkBorderColor)
                                    )
                                }
                            }
                        }
                    }

                    // Pinned Vault Notes + Export Actions (JSON / Reader TXT)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.vaultNotesTitle} (${vaultNotes.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = theme.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(onClick = { showAddNoteDialog = true }, modifier = Modifier.testTag("add_vault_note_btn")) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.NoteAdd,
                                        contentDescription = s.addNoteBtn,
                                        tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor
                                    )
                                }
                                IconButton(onClick = onBackupVaultJson, modifier = Modifier.testTag("backup_vault_json_btn")) {
                                    Icon(Icons.Filled.Backup, contentDescription = s.backupVaultBtn, tint = theme.secondaryAccent)
                                }
                                IconButton(onClick = onExportVaultTxt, modifier = Modifier.testTag("export_vault_txt_btn")) {
                                    Icon(Icons.Filled.Description, contentDescription = s.exportTxtBtn, tint = theme.tertiaryAccent)
                                }
                            }
                        }
                    }

                    items(vaultNotes, key = { "note_${it.id}" }) { note ->
                        ComicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        note.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(note.body, style = MaterialTheme.typography.bodySmall, color = theme.textPrimary)
                                }
                                IconButton(onClick = {
                                    PermissionAndIntentHelper.copyToClipboard(context, note.title, note.body)
                                    Toast.makeText(context, s.copiedToast, Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = s.copyBtn, tint = theme.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { PermissionAndIntentHelper.shareText(context, note.body, preferWhatsApp = true) }) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.shareWhatsAppBtn, tint = theme.secondaryAccent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteVaultNote(note.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = s.delete, tint = theme.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Local wa_toolkit_vault Header
                    item {
                        Text("${s.vaultTitle} (${filteredVault.size})", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                    }

                    if (filteredVault.isEmpty()) {
                        item {
                            ComicCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(38.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(s.vaultEmptyDesc, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(filteredVault, key = { it.file.absolutePath }) { item ->
                            val isPlayingThisAudio = playingAudioPath == item.file.absolutePath
                            VaultItemCard(
                                item = item,
                                isPlayingAudio = isPlayingThisAudio,
                                saveLabel = s.saveToGalleryBtn,
                                previewLabel = s.playPreviewBtn,
                                stopLabel = s.stopAudioBtn,
                                onPreview = {
                                    when (item.mediaType) {
                                        "image" -> previewImageItem = item
                                        "backup" -> {
                                            val content = runCatching { item.file.readText(Charsets.UTF_8) }.getOrDefault("")
                                            previewBackupText = item.fileName to content
                                        }
                                        "audio" -> toggleAudioPlayback(item)
                                        else -> {
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(item.uri, item.mimeType.substringBefore(';'))
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            runCatching { context.startActivity(viewIntent) }
                                        }
                                    }
                                },
                                onSaveToGallery = {
                                    scope.launch {
                                        val ok = onExportVaultItem(item)
                                        Toast.makeText(context, if (ok) s.savedSuccess else s.saveFailed, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = item.mimeType.substringBefore(';')
                                        putExtra(Intent.EXTRA_STREAM, item.uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, s.shareChunk))
                                },
                                onDelete = {
                                    if (isPlayingThisAudio) {
                                        runCatching {
                                            mediaPlayer.stop()
                                            mediaPlayer.reset()
                                        }
                                        playingAudioPath = null
                                    }
                                    onDeleteVaultItem(item)
                                }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showToolsSheet) {
        WebModeToolsSheet(
            initialTab = toolsInitialTab,
            settings = settings,
            bridgeHealth = bridgeHealth,
            savedReplies = savedReplies,
            vipSenders = vipSenders,
            autoReplyRules = autoReplyRules,
            scheduledReminders = scheduledReminders,
            capturedMessages = capturedMessages,
            vaultNotes = vaultNotes,
            vaultItems = vaultItems,
            statusItems = statusItems,
            batchSendState = batchSendState,
            voiceSpeed = voiceSpeed,
            playingAudioPath = playingAudioPath,
            onVoiceSpeedChange = { updateVoiceSpeed(it) },
            onPlayVaultAudio = { toggleAudioPlayback(it) },
            onDismiss = { showToolsSheet = false },
            onOpenDirectChat = onOpenDirectChat,
            onOpenAutomation = onOpenAutomation,
            onJumpToVault = { selectedTab = 2 },
            onCheckBridgeHealth = { onCheckBridgeHealth(bridgeUrl) },
            onAddSavedReply = onAddSavedReply,
            onDeleteSavedReply = onDeleteSavedReply,
            onStartSafeBatchSend = onStartSafeBatchSend,
            onStopSafeBatchSend = onStopSafeBatchSend,
            onUpdateRateLimit = onUpdateRateLimit,
            onToggleFocusMode = onToggleFocusMode,
            onSaveAwayReplyText = onSaveAwayReplyText,
            onToggleAutoReplyRule = onToggleAutoReplyRule,
            onScheduleQuickFollowUp = onScheduleQuickFollowUp,
            onDeleteReminder = onDeleteReminder,
            onAddVipSender = onAddVipSender,
            onDeleteVipSender = onDeleteVipSender,
            onAddVaultNote = onAddVaultNote,
            onBackupVaultJson = onBackupVaultJson,
            onExportVaultTxt = onExportVaultTxt,
            onUpdateBotStudioConfig = onUpdateBotStudioConfig,
            onOpenSoundSticker = onOpenSoundSticker,
            onOpenHdPrep = onOpenHdPrep,
            onOpenThemeStudio = onOpenThemeStudio,
            onOpenFloatingVideoPlayer = { showFloatingVideoDialog = true }
        )
    }

    if (showQuickPairDialog) {
        AlertDialog(
            onDismissRequest = { showQuickPairDialog = false },
            containerColor = theme.surfaceColor,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            title = { Text(s.pairingSectionTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pairingPhone,
                        onValueChange = { input -> pairingPhone = input.filter { it.isDigit() || it == '+' || it == ' ' } },
                        label = { Text(s.pairingPhoneLabel) },
                        placeholder = { Text(s.pairingPhoneHint, color = theme.textSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        colors = comicTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("modal_pairing_phone_input")
                    )
                    val activeCode = pairingCode ?: bridgeHealth.lastPairingCode
                    if (!activeCode.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    PermissionAndIntentHelper.copyToClipboard(context, "Pairing Code", activeCode)
                                    Toast.makeText(context, s.copiedToast, Toast.LENGTH_SHORT).show()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = theme.surfaceElevatedColor,
                            border = BorderStroke(2.dp, theme.inkBorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    letterSpacing = 2.sp,
                                    color = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Filled.ContentCopy, contentDescription = s.copyBtn, tint = theme.textPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    bridgeLastError?.let { err ->
                        Text(
                            text = "[${err.category}] ${err.userMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.dangerAccent
                        )
                    }
                    if (!statusMessage.isNullOrBlank()) {
                        SpeechBadge(text = statusMessage, color = theme.onPrimaryAccent, containerColor = theme.primaryAccent)
                    }
                }
            },
            confirmButton = {
                CartoonButton(
                    onClick = { onGeneratePairingCode(bridgeUrl, bridgeToken, pairingPhone, false) },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("modal_generate_pairing_btn")
                ) {
                    Text(s.generatePairingCodeBtn)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showQuickPairDialog = false; selectedTab = 1 }) {
                        Text(s.tabPairingShort, color = theme.secondaryAccent)
                    }
                    TextButton(onClick = { showQuickPairDialog = false }) {
                        Text(s.cancel, color = theme.textSecondary)
                    }
                }
            }
        )
    }

    if (showFloatingVideoDialog) {
        AlertDialog(
            onDismissRequest = { showFloatingVideoDialog = false },
            containerColor = theme.surfaceColor,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            title = { Text(s.floatingCallVideoTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.floatingCallVideoLimitation, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
                    CartoonButton(
                        onClick = {
                            floatingVideoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                            showFloatingVideoDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("pick_floating_video_btn")
                    ) {
                        Icon(Icons.Filled.PictureInPictureAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.floatingCallVideoPick)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFloatingVideoDialog = false }) {
                    Text(s.cancel, color = theme.textSecondary)
                }
            }
        )
    }

    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = theme.surfaceColor,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            title = { Text(s.addNoteBtn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newNoteTitle,
                        onValueChange = { newNoteTitle = it },
                        placeholder = { Text(s.noteTitleHint, color = theme.textSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = comicTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("vault_note_title_input")
                    )
                    OutlinedTextField(
                        value = newNoteBody,
                        onValueChange = { newNoteBody = it },
                        placeholder = { Text(s.noteBodyHint, color = theme.textSecondary) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = comicTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("vault_note_body_input")
                    )
                }
            },
            confirmButton = {
                CartoonButton(
                    onClick = {
                        if (newNoteBody.isNotBlank()) {
                            onAddVaultNote(newNoteTitle.trim(), newNoteBody.trim())
                            newNoteTitle = ""
                            newNoteBody = ""
                            showAddNoteDialog = false
                            Toast.makeText(context, s.savedToVaultNoteToast, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("save_vault_note_btn")
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text(s.cancel, color = theme.textSecondary) }
            }
        )
    }

    previewImageItem?.let { item ->
        Dialog(onDismissRequest = { previewImageItem = null }) {
            ComicCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                Text(item.fileName, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.backgroundColor)
                        .border(2.dp, theme.inkBorderColor, RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(model = item.uri, contentDescription = item.fileName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { previewImageItem = null }) { Text(s.cancel, color = theme.textSecondary) }
                }
            }
        }
    }

    previewBackupText?.let { (fileName, body) ->
        Dialog(onDismissRequest = { previewBackupText = null }) {
            ComicCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                Text(fileName, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.backgroundColor)
                        .border(2.dp, theme.inkBorderColor, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(body, style = MaterialTheme.typography.bodySmall, color = theme.textPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { previewBackupText = null }) { Text(s.cancel, color = theme.textSecondary) }
                }
            }
        }
    }
}

@Composable
private fun PairingSessionTab(
    bridgeUrl: String,
    bridgeToken: String,
    pairingPhone: String,
    bridgeHealth: BridgeHealthStatus,
    pairingCode: String?,
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onBridgeUrlChange: (String) -> Unit,
    onBridgeTokenChange: (String) -> Unit,
    onPairingPhoneChange: (String) -> Unit,
    onCheckBridgeHealth: () -> Unit,
    onResetBridgeSession: () -> Unit,
    onGeneratePairingCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val theme = LocalCartoonTheme.current
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ComicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = theme.tertiaryAccent, modifier = Modifier.size(20.dp))
                    Text(s.unofficialSocketWarningTitle, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(s.unofficialSocketWarningDesc, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
            }
        }

        item {
            ComicCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val (healthLabel, healthColor, healthBg) = when {
                        bridgeHealth.isOnline && bridgeHealth.waConnected -> {
                            val phoneSuffix = bridgeHealth.linkedPhone?.let { " (+$it)" }.orEmpty()
                            Triple("${s.bridgeOnlineConnected}$phoneSuffix", theme.onPrimaryAccent, theme.primaryAccent)
                        }
                        bridgeHealth.isOnline -> Triple("${s.bridgeOnlinePairingNeeded} (${bridgeHealth.status})", theme.inkBorderColor, theme.tertiaryAccent)
                        else -> Triple(s.bridgeOffline, theme.dangerAccent, theme.dangerContainer)
                    }
                    SpeechBadge(text = healthLabel, color = healthColor, containerColor = healthBg)
                    Row {
                        TextButton(onClick = onCheckBridgeHealth, modifier = Modifier.testTag("check_bridge_health_btn")) {
                            Text(s.checkBridgeBtn, color = theme.secondaryAccent, style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(onClick = onResetBridgeSession, enabled = !isBusy, modifier = Modifier.testTag("reset_bridge_session_btn")) {
                            Icon(Icons.Filled.LinkOff, contentDescription = s.resetBridgeSessionBtn, tint = theme.dangerAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.resetBridgeSessionBtn, color = theme.dangerAccent, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (bridgeHealth.isOnline) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${s.sessionHealthTitle}: ${bridgeHealth.status} • ${s.bridgeUptimeLabel}: ${bridgeHealth.uptimeSec}s • ${s.bridgeDbStatusLabel}: ${bridgeHealth.dbStatus} • Reconnects: ${bridgeHealth.reconnectAttempts}/${bridgeHealth.maxReconnectAttempts} • Cached: ${bridgeHealth.cachedMessages}",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                    if (bridgeHealth.recentErrors.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        bridgeHealth.recentErrors.take(2).forEach { err ->
                            Text(
                                text = "• [${err.category}/${err.code} x${err.count}] ${err.userMessage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.dangerAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = bridgeUrl,
                    onValueChange = onBridgeUrlChange,
                    label = { Text(s.bridgeUrlLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = comicTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("bridge_url_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = bridgeToken,
                    onValueChange = onBridgeTokenChange,
                    label = { Text(s.bridgeTokenLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    colors = comicTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("bridge_token_input")
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Filled.Key,
                        contentDescription = null,
                        tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(s.pairingSectionTitle, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pairingPhone,
                    onValueChange = { input -> onPairingPhoneChange(input.filter { it.isDigit() || it == '+' || it == ' ' }) },
                    label = { Text(s.pairingPhoneLabel) },
                    placeholder = { Text(s.pairingPhoneHint, color = theme.textSecondary) },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = theme.secondaryAccent) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    colors = comicTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("pairing_phone_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                CartoonButton(
                    onClick = onGeneratePairingCode,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().testTag("generate_pairing_code_btn")
                ) {
                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.generatePairingCodeBtn, style = MaterialTheme.typography.labelLarge)
                }

                val activeCode = pairingCode ?: bridgeHealth.lastPairingCode
                if (!activeCode.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                PermissionAndIntentHelper.copyToClipboard(context, "Pairing Code", activeCode)
                                Toast.makeText(context, s.copiedToast, Toast.LENGTH_SHORT).show()
                            }
                            .testTag("pairing_code_display"),
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surfaceElevatedColor,
                        border = BorderStroke(2.5.dp, theme.inkBorderColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = activeCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 26.sp,
                                    letterSpacing = 3.sp,
                                    color = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor
                                )
                                Icon(
                                    Icons.Filled.ContentCopy,
                                    contentDescription = s.copyBtn,
                                    tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(s.pairingCodeReadyLabel, style = MaterialTheme.typography.labelSmall, color = theme.textPrimary, textAlign = TextAlign.Center)
                        }
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SpeechBadge(text = statusMessage, color = theme.onPrimaryAccent, containerColor = theme.primaryAccent)
                }
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = theme.dangerAccent)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WhatsAppWebWorkspaceTab(
    privacyShieldActive: Boolean,
    hasPinConfigured: Boolean,
    bridgeLastError: BridgeErrorInfo?,
    floatingVideoUri: android.net.Uri?,
    onDismissBridgeError: () -> Unit,
    onRetryBridgeHealth: () -> Unit,
    onTogglePrivacyShield: () -> Unit,
    onLockAppNow: () -> Unit,
    onOpenQuickPair: () -> Unit,
    onOpenBotStudio: () -> Unit,
    onOpenVaultTab: () -> Unit,
    onOpenFloatingVideo: () -> Unit,
    onCloseFloatingVideo: () -> Unit,
    onOpenToolsDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val theme = LocalCartoonTheme.current
    var desktopMode by remember { mutableStateOf(true) }
    var webViewReady by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var webError by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pipOffsetX by remember { mutableFloatStateOf(20f) }
    var pipOffsetY by remember { mutableFloatStateOf(40f) }
    var pipPaused by remember { mutableStateOf(false) }

    // Render UI shell first, then mount Chromium WebView to eliminate cold-start frame stalls
    LaunchedEffect(Unit) {
        delay(90L)
        webViewReady = true
    }

    // Prevent indefinite spinner if web.whatsapp.com stalls on a slow connection
    LaunchedEffect(isLoading, webViewReady) {
        if (webViewReady && isLoading) {
            delay(15_000L)
            if (isLoading) {
                isLoading = false
                if (webError == null) {
                    webError = "WhatsApp Web is taking longer than expected. Tap Refresh to retry."
                }
            }
        }
    }

    BackHandler(enabled = webViewRef?.canGoBack() == true) {
        webViewRef?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.apply {
                    stopLoading()
                    destroy()
                }
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Non-Blocking Smart Error Strip (never blocks WebView usage)
        bridgeLastError?.let { smartErr ->
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("smart_error_strip"),
                shape = RoundedCornerShape(16.dp),
                color = theme.dangerContainer,
                border = BorderStroke(2.dp, theme.inkBorderColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeechBadge(
                        text = smartErr.category,
                        color = theme.onPrimaryAccent,
                        containerColor = theme.dangerAccent,
                        dotVisible = false,
                        showTail = false
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = smartErr.userMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildList {
                            add(smartErr.code)
                            if (smartErr.count > 1) add("x${smartErr.count}")
                            smartErr.retryAfterMs?.let { add("wait ${((it + 999L) / 1000L)}s") }
                        }.joinToString(" • ")
                        Text(meta, style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                    }
                    if (smartErr.retryable) {
                        TextButton(onClick = onRetryBridgeHealth, modifier = Modifier.testTag("smart_error_retry_btn")) {
                            Text(s.retryAction, color = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor)
                        }
                    }
                    IconButton(onClick = onDismissBridgeError, modifier = Modifier.size(32.dp).testTag("smart_error_dismiss_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = s.dismissAction, tint = theme.textPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Compact Browser Controls Bar (Back / Forward / Reload / Desktop Mode)
        ComicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Web Back", tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { if (webViewRef?.canGoForward() == true) webViewRef?.goForward() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Web Forward", tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { webError = null; isLoading = true; webViewRef?.reload() }, modifier = Modifier.size(38.dp).testTag("wa_web_reload_btn")) {
                        Icon(Icons.Filled.Refresh, contentDescription = s.waWebReloadBtn, tint = theme.secondaryAccent, modifier = Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        Icons.Filled.Language,
                        contentDescription = null,
                        tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(s.waWebDesktopToggle, style = MaterialTheme.typography.labelMedium, color = theme.textPrimary)
                    Switch(
                        checked = desktopMode,
                        onCheckedChange = { enabled ->
                            desktopMode = enabled
                            webError = null
                            isLoading = true
                            webViewRef?.let { wv ->
                                wv.settings.userAgentString = if (enabled) DESKTOP_CHROME_UA else null
                                wv.loadUrl("https://web.whatsapp.com/")
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = theme.onPrimaryAccent, checkedTrackColor = theme.primaryAccent),
                        modifier = Modifier.testTag("wa_web_desktop_switch")
                    )
                }
            }
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                    color = theme.primaryAccent,
                    trackColor = theme.surfaceElevatedColor
                )
            }
        }

        // WebView Workspace + Draggable Floating Video Player + Privacy Shield + Compact Action Bar
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(theme.outlineThicknessDp.dp, theme.inkBorderColor),
                color = theme.backgroundColor
            ) {
                if (!webViewReady) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = theme.primaryAccent)
                            Text(
                                text = "Starting WhatsApp Web workspace...",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary
                            )
                        }
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            try {
                                WebView(ctx).apply {
                                    runCatching {
                                        CookieManager.getInstance().setAcceptCookie(true)
                                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        @Suppress("DEPRECATION")
                                        databaseEnabled = true
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        userAgentString = if (desktopMode) DESKTOP_CHROME_UA else userAgentString
                                    }
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            isLoading = false
                                        }
                                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                            if (request?.isForMainFrame == true) {
                                                isLoading = false
                                                webError = error?.description?.toString() ?: "Unable to load WhatsApp Web"
                                            }
                                        }
                                    }
                                    loadUrl("https://web.whatsapp.com/")
                                    webViewRef = this
                                }
                            } catch (t: Throwable) {
                                isLoading = false
                                webError = t.localizedMessage ?: "System WebView unavailable on this device"
                                android.view.View(ctx)
                            }
                        },
                        modifier = Modifier.fillMaxSize().testTag("wa_web_webview")
                    )
                }
            }

            // Draggable In-Call Floating Video Preview Window
            floatingVideoUri?.let { uri ->
                var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(pipOffsetX.roundToInt(), pipOffsetY.roundToInt()) }
                        .size(width = 168.dp, height = 220.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                pipOffsetX = (pipOffsetX + dragAmount.x).coerceIn(0f, 700f)
                                pipOffsetY = (pipOffsetY + dragAmount.y).coerceIn(0f, 800f)
                            }
                        }
                        .testTag("floating_video_overlay"),
                    shape = RoundedCornerShape(16.dp),
                    color = theme.surfaceColor,
                    border = BorderStroke(3.dp, theme.inkBorderColor),
                    tonalElevation = 10.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    videoViewRef?.let { vv ->
                                        if (vv.isPlaying) {
                                            vv.pause()
                                            pipPaused = true
                                        } else {
                                            vv.start()
                                            pipPaused = false
                                        }
                                    }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (pipPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                    contentDescription = "Play/Pause",
                                    tint = theme.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text("PiP Preview", style = MaterialTheme.typography.labelSmall, color = theme.textPrimary)
                            IconButton(onClick = onCloseFloatingVideo, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close video", tint = theme.dangerAccent, modifier = Modifier.size(16.dp))
                            }
                        }
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(uri)
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        start()
                                    }
                                    videoViewRef = this
                                }
                            },
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                        )
                    }
                }
            }

            // WebView Error Banner
            webError?.let { err ->
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceColor,
                    border = BorderStroke(2.dp, theme.inkBorderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(err, style = MaterialTheme.typography.bodySmall, color = theme.dangerAccent, modifier = Modifier.weight(1f))
                        TextButton(onClick = { webError = null; isLoading = true; webViewRef?.reload() }) {
                            Text(s.refresh, color = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor)
                        }
                    }
                }
            }

            // Tool 18: WebView Privacy Shield Overlay
            if (privacyShieldActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(theme.backgroundColor.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center
                ) {
                    ComicCard(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        elevated = true
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(
                                Icons.Filled.Shield,
                                contentDescription = null,
                                tint = if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(s.privacyShieldActiveTitle, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(s.privacyShieldActiveDesc, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CartoonButton(
                                    onClick = onTogglePrivacyShield,
                                    modifier = Modifier.testTag("reveal_privacy_shield_btn")
                                ) {
                                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.unlockRevealBtn)
                                }
                                if (hasPinConfigured) {
                                    OutlinedButton(
                                        onClick = onLockAppNow,
                                        border = BorderStroke(2.dp, theme.inkBorderColor),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = theme.textPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(s.lockNow, color = theme.textPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Comic Floating Action Bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = theme.surfaceColor,
                border = BorderStroke(2.5.dp, theme.inkBorderColor),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloatingBarAction(Icons.Filled.Key, s.tabPairingShort, onOpenQuickPair, "fab_quick_pair")
                    FloatingBarAction(Icons.Filled.SmartToy, s.drawerTabBotStudio, onOpenBotStudio, "fab_bot_studio")
                    FloatingBarAction(Icons.Filled.VisibilityOff, s.tabVaultShort, onOpenVaultTab, "fab_vault")
                    FloatingBarAction(Icons.Filled.PictureInPictureAlt, "PiP", onOpenFloatingVideo, "fab_floating_video")
                    FloatingBarAction(Icons.Filled.Shield, s.privacyShieldBtn, onTogglePrivacyShield, "fab_privacy_shield", active = privacyShieldActive)
                    FloatingBarAction(Icons.Filled.Apps, s.toolsDrawerBtn, onOpenToolsDrawer, "fab_tools_drawer", highlighted = true)
                }
            }
        }
    }
}

@Composable
private fun FloatingBarAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    active: Boolean = false,
    highlighted: Boolean = false
) {
    val theme = LocalCartoonTheme.current
    val bg = when {
        highlighted -> theme.primaryAccent
        active -> theme.tertiaryAccent
        else -> theme.surfaceElevatedColor
    }
    val fg = when {
        highlighted -> theme.onPrimaryAccent
        active -> theme.inkBorderColor
        else -> theme.textPrimary
    }
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(2.dp, theme.inkBorderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun VaultItemCard(
    item: VaultMediaItem,
    isPlayingAudio: Boolean,
    saveLabel: String,
    previewLabel: String,
    stopLabel: String,
    onPreview: () -> Unit,
    onSaveToGallery: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = LocalCartoonTheme.current
    ComicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.backgroundColor)
                    .border(2.dp, theme.inkBorderColor, RoundedCornerShape(14.dp))
                    .clickable(onClick = onPreview),
                contentAlignment = Alignment.Center
            ) {
                if (item.mediaType == "image") {
                    AsyncImage(model = item.uri, contentDescription = item.fileName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(
                        imageVector = when (item.mediaType) {
                            "video" -> Icons.Filled.VideoFile
                            "backup" -> Icons.Filled.DataObject
                            else -> Icons.Filled.AudioFile
                        },
                        contentDescription = item.mediaType,
                        tint = if (item.mediaType == "backup") theme.secondaryAccent else if (theme.isDark) theme.primaryAccent else theme.inkBorderColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.fileName, style = MaterialTheme.typography.titleSmall, color = theme.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.mediaType.uppercase()} • ${(item.sizeBytes / 1024).coerceAtLeast(1)} KB", style = MaterialTheme.typography.labelSmall, color = theme.secondaryAccent)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = theme.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = onPreview,
                border = BorderStroke(2.dp, theme.inkBorderColor),
                contentPadding = PaddingValues(horizontal = 10.dp),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Icon(
                    imageVector = if (isPlayingAudio) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = theme.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isPlayingAudio) stopLabel else previewLabel, color = theme.textPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            Button(
                onClick = onSaveToGallery,
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryAccent, contentColor = theme.onPrimaryAccent),
                border = BorderStroke(2.dp, theme.inkBorderColor),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1.2f).height(40.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(saveLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onShare, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.Share, contentDescription = "Share", tint = theme.secondaryAccent, modifier = Modifier.size(20.dp))
            }
        }
    }
}
