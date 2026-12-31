package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.audio.RoomMusicController
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

private data class SeatSlot(
    val number: Int, // 1..8
    val isLocked: Boolean,
    val occupantName: String? = null,
    val occupantId: String? = null,
    val avatarRes: Int? = null,
    val isMicOn: Boolean = false,
    val isMuted: Boolean = false,
    val isAdmin: Boolean = false
)

private data class PartyChatLine(
    val id: Int,
    val sender: String,
    val text: String,
    val isSafetyNotice: Boolean = false,
    val isDailyPack: Boolean = false,
    val isGift: Boolean = false,
    val stickerEmoji: String? = null,
    val stickerResId: Int? = null,
    val stickerGifPath: String? = null,
    val isVipEmoji: Boolean = false,
    val expiresAtMillis: Long? = null
)

private val ClubAmberTop = Color(0xFF3E1F08)
private val ClubAmberMid = Color(0xFF6B2D0E)
private val ClubAmberBottom = Color(0xFF281205)
private val SeatGold = Color(0xFFE9A825)
private val SeatGreen = Color(0xFF22C55E)
private val SeatPink = Color(0xFFFF4D94)
private val BottomBarBg = Color(0xFF1F1209).copy(alpha = 0.90f)
private val NoticeCardBg = Color(0xFF2B1C12).copy(alpha = 0.62f)
private val TopPillBg = Color.Black.copy(alpha = 0.34f)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PartyRoom8SeatScreen(
    room: LiveStreamCard,
    playerName: String,
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    val voiceEngine = remember(context) { VoiceChangerAudioEngine(context) }
    DisposableEffect(voiceEngine) {
        onDispose { voiceEngine.release() }
    }

    val userProfile by UserProfileStore.observe(context).collectAsState()
    val myUserId = userProfile.userId.ifBlank { OWNER_USER_ID }
    val pendingRoomRequests by IdInviteStore.observePendingRequests().collectAsState()
    val acceptedJoins by IdInviteStore.observeAcceptedJoins().collectAsState()

    var roomTitle by remember(room.id) { mutableStateOf(room.roomTitle.ifBlank { "hiii" }) }

    // Default seats match 20-seat uniform 5x4 grid: Host on Seat 1, Seats 2..20 locked with big lock icon
    val seats = remember(room.id) {
        val hostNameClean = room.hostName.ifBlank { "P R Saini" }
        val hostIdClean = IdInviteStore.resolveUserIdByName(hostNameClean)
            ?: if (UserProfileStore.isSelfUser(hostNameClean, playerName.ifBlank { "You" }, userProfile.nickname)) {
                myUserId
            } else {
                OWNER_USER_ID
            }
        mutableStateListOf<SeatSlot>().apply {
            add(
                SeatSlot(
                    number = 1,
                    isLocked = false,
                    occupantName = hostNameClean,
                    occupantId = hostIdClean,
                    avatarRes = room.avatarRes,
                    isMicOn = false
                )
            )
            for (n in 2..20) {
                add(SeatSlot(number = n, isLocked = true))
            }
        }
    }

    val chatLines = remember(room.id) {
        mutableStateListOf(
            PartyChatLine(
                id = 1,
                sender = "Safety Notice",
                text = "We encourage users to send audios, videos and text containing positive content. Pornographic, political, gambling-related, spam and other illegal content is not permitted. Once such content is found, relevant rooms and users will be punished and banned. Minors are not allowed to livestream or be involved in the content of a livestream. Our platform explicitly prohibits users from publishing or displaying any Child Endangerment content. Once detected, users who violate Child Safety policy will be subject to severe punishment.",
                isSafetyNotice = true
            ),
            PartyChatLine(
                id = 2,
                sender = "Daily Pack",
                text = if (isHindi) {
                    "[दैनिक उपहार पैक] सुपर वैल्यू दैनिक उपहार पैक यहाँ हैं। इसे अभी खरीदने आएँ!"
                } else {
                    "[Daily Gift Pack] Super value daily gift packs are here. Come claim yours now!"
                },
                isDailyPack = true
            )
        )
    }
    var nextChatId by remember(room.id) { mutableIntStateOf(3) }
    var nextBigStickerId by remember(room.id) { mutableLongStateOf(1L) }

    var micOn by remember { mutableStateOf(false) }
    var allSeatsLocked by remember { mutableStateOf(false) }
    var safeModeEnabled by remember { mutableStateOf(true) }
    var showCommentInput by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var activeBigSticker by remember(room.id) { mutableStateOf<ActiveBigSticker?>(null) }
    LaunchedEffect(activeBigSticker?.id) {
        val current = activeBigSticker
        if (current != null) {
            delay(current.durationMs)
            activeBigSticker = null
        }
    }
    var showGiftSheet by remember { mutableStateOf(false) }
    var giftSheetInitialTab by remember { mutableIntStateOf(0) }
    var giftSheetInitialSeat by remember { mutableIntStateOf(2) }
    var activeGiftShow by remember { mutableStateOf<ActiveGiftShow?>(null) }
    var activeSeatHitShow by remember { mutableStateOf<ActiveSeatHitShow?>(null) }
    var showPkBattleModal by remember { mutableStateOf(false) }
    var isFollowingHost by remember(room.id) { mutableStateOf(false) }
    var activeProfileTarget by remember { mutableStateOf<SeatProfileTarget?>(null) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showFullProfileScreen by remember { mutableStateOf(false) }
    var showDailyPackDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQuickPlusSheet by remember { mutableStateOf(false) }
    var showLudoGame by remember { mutableStateOf(false) }
    var showTripleStarGame by remember { mutableStateOf(false) }
    var showCrazyZooGame by remember { mutableStateOf(false) }
    var showMagicLampGame by remember { mutableStateOf(false) }
    var showAnimalPopGame by remember { mutableStateOf(false) }
    var showCatOrDogGame by remember { mutableStateOf(false) }
    var showGreedyProGame by remember { mutableStateOf(false) }
    var showZooJackpotGame by remember { mutableStateOf(false) }
    var showSheepPuzzlesGame by remember { mutableStateOf(false) }
    var showPunjabHub by remember { mutableStateOf(false) }
    var showEditRoomDialog by remember { mutableStateOf(false) }
    var showInfoNotice by remember { mutableStateOf(false) }
    var showOnlineDialog by remember { mutableStateOf(false) }
    var selectedSeatIndex by remember { mutableIntStateOf(-1) }
    var draftMessage by remember { mutableStateOf("") }
    var draftTitle by remember { mutableStateOf(roomTitle) }
    var toastMsg by remember { mutableStateOf<String?>(null) }
    var queueEnabled by remember { mutableStateOf(false) }
    val musicController = remember { RoomMusicController(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { musicController.stopPlayback() } }
    var showMusicPlayerBar by remember { mutableStateOf(false) }
    var showMusicPlaylistScreen by remember { mutableStateOf(false) }
    var showAddMusicScreen by remember { mutableStateOf(false) }
    val musicEnabled = musicController.isPlaying
    val roomThemeKey = "party_${room.id}"
    var activeThemeIndex by remember(room.id) {
        mutableIntStateOf(ThemeAdminAccess.loadRoomThemeIndex(context, roomThemeKey))
    }
    var activeBgId by remember(room.id) {
        mutableStateOf(RoomBackgroundStore.loadActiveBgId(context, roomThemeKey))
    }
    var activeCustomTheme by remember(room.id) {
        mutableStateOf(
            RoomBackgroundStore.resolveUploadedById(context, activeBgId)?.let {
                RoomBackgroundStore.toCustomThemeItem(it)
            } ?: ThemeAdminAccess.loadActiveCustomTheme(context, roomThemeKey)
        )
    }
    val savedCustomThemes = remember(room.id) {
        mutableStateListOf<CustomRoomThemeItem>().apply {
            addAll(ThemeAdminAccess.loadSavedCustomThemes(context, roomThemeKey))
        }
    }
    var counterValue by remember { mutableIntStateOf(0) }
    var seatCount by remember { mutableIntStateOf(20) }
    var hasHostTopLayout by remember { mutableStateOf(false) }
    var showSeatLayoutSheet by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var inviteTargetSeatNumber by remember(room.id) { mutableStateOf<Int?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var roomAnnouncement by remember { mutableStateOf("") }
    var notificationAttemptsLeft by remember { mutableIntStateOf(3) }
    var showChannelScreen by remember { mutableStateOf(false) }
    var sentGiftsCount by remember { mutableIntStateOf(0) }
    var showHeartTaskSheet by remember { mutableStateOf(false) }
    var heartPoints by remember(room.id) { mutableIntStateOf(286) }
    var hammerCount by remember(room.id) { mutableIntStateOf(0) }
    var diamondsGiftedToday by remember(room.id) { mutableIntStateOf(0) }
    var voiceMode by remember { mutableStateOf(VoiceChangerMode.ORIGINAL) }
    var showVoiceChangerSheet by remember { mutableStateOf(false) }
    var isCrazyPkActive by remember(room.id) { mutableStateOf(false) }
    var crazyPkRunning by remember(room.id) { mutableStateOf(false) }
    var crazyPkSecondsLeft by remember(room.id) { mutableIntStateOf(300) }
    val crazyPkRedSeats = remember(room.id) {
        mutableStateListOf(*defaultCrazyPkRedSeats(adminName = room.hostName.ifBlank { "Host" }, adminAvatar = room.avatarRes).toTypedArray())
    }
    val crazyPkBlueSeats = remember(room.id) { mutableStateListOf(*defaultCrazyPkBlueSeats().toTypedArray()) }

    LaunchedEffect(crazyPkRunning) {
        while (crazyPkRunning && crazyPkSecondsLeft > 0) {
            delay(1000L)
            crazyPkSecondsLeft -= 1
        }
        if (crazyPkRunning && crazyPkSecondsLeft <= 0) {
            crazyPkRunning = false
            val rSum = crazyPkRedSeats.sumOf { it.diamondScore }
            val bSum = crazyPkBlueSeats.sumOf { it.diamondScore }
            val winner = when {
                rSum > bSum -> if (isHindi) "रेड टीम जीती!" else "Red Team Wins!"
                bSum > rSum -> if (isHindi) "ब्लू टीम जीती!" else "Blue Team Wins!"
                else -> if (isHindi) "मैच ड्रॉ रहा!" else "PK Draw!"
            }
            toastMsg = winner
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micOn = true
            voiceEngine.startLiveMic(voiceMode)
            toastMsg = if (isHindi) "माइक चालू • ${voiceMode.labelEn} वॉइस एक्टिव" else "Mic ON • ${voiceMode.labelEn} active"
        } else {
            toastMsg = if (isHindi) "लाइव माइक के लिए परमिशन दें (प्रीव्यू चालू है)" else "Allow Mic permission for live voice changing"
        }
    }

    val activeTheme = PARTY_ROOM_THEMES[activeThemeIndex.coerceIn(PARTY_ROOM_THEMES.indices)]
    val seatedCount = seats.count { it.occupantName != null }
    val myName = playerName.ifBlank { "You" }
    val verifiedOwner by RoomBackgroundStore.observeVerifiedOwner(context).collectAsState()
    LaunchedEffect(showEmojiBar, showChannelScreen) {
        RoomBackgroundStore.loadVerifiedOwnerName(context)
    }
    val canManageThemes = verifiedOwner != null || ThemeAdminAccess.canManageThemes(myName)
    val blockedUserNames = remember(room.id) { mutableStateListOf<String>() }
    val chatFocusRequester = remember { FocusRequester() }
    val hostDisplayName = room.hostName.ifBlank { "afvv4819" }
    val isRoomAdmin by remember(room.id) { mutableStateOf(true) }
    fun adminOnlyNotice() {
        toastMsg = if (isHindi) "सिर्फ एडमिन ($hostDisplayName) ही इसे खोल सकता है!" else "Only Admin ($hostDisplayName) can open this!"
    }

    fun applySeatLayout(newCount: Int, hasHost: Boolean) {
        val currentMap = seats.associateBy { it.number }
        seats.clear()
        for (n in 1..newCount) {
            val prev = currentMap[n]
            if (prev != null) {
                seats.add(prev)
            } else {
                seats.add(SeatSlot(number = n, isLocked = false))
            }
        }
        seatCount = newCount
        hasHostTopLayout = hasHost
        isCrazyPkActive = false
        crazyPkRunning = false
        selectedSeatIndex = -1
        showSeatLayoutSheet = false
        val layoutLabel = if (hasHost) "Has a host" else "No host"
        toastMsg = if (isHindi) "$newCount सीट रूम लागू ($layoutLabel)" else "$newCount seats applied ($layoutLabel)"
    }

    LaunchedEffect(chatLines.size) {
        if (chatLines.isNotEmpty()) {
            runCatching {
                listState.animateScrollToItem((chatLines.size - 1).coerceAtLeast(0))
            }
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2000L)
            toastMsg = null
        }
    }

    LaunchedEffect(showCommentInput) {
        if (showCommentInput) {
            delay(80L)
            runCatching { chatFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(acceptedJoins, room.id) {
        val joinsForRoom = acceptedJoins.filter { it.roomId == room.id }
        joinsForRoom.forEach { req ->
            val existingIdx = seats.indexOfFirst { it.occupantId == req.toUserId }
            val chosenIdx = when {
                existingIdx >= 0 -> existingIdx
                req.targetSeatNumber != null -> {
                    val requested = seats.indexOfFirst { it.number == req.targetSeatNumber && it.occupantName == null }
                    if (requested >= 1) requested else -1
                }
                else -> -1
            }.let { idx ->
                when {
                    idx >= 0 -> idx
                    else -> {
                        val openUnlocked = (1 until seats.size).firstOrNull { !seats[it].isLocked && seats[it].occupantName == null }
                        openUnlocked ?: (1 until seats.size).firstOrNull { seats[it].occupantName == null } ?: -1
                    }
                }
            }
            if (chosenIdx in seats.indices) {
                val targetSeat = seats[chosenIdx]
                seats[chosenIdx] = targetSeat.copy(
                    isLocked = false,
                    occupantName = req.toUserName,
                    occupantId = req.toUserId,
                    avatarRes = req.toAvatarRes,
                    isMuted = false
                )
                chatLines.add(
                    PartyChatLine(
                        id = nextChatId++,
                        sender = req.toUserName,
                        text = "${req.toUserName} (ID: ${req.toUserId}) ne Room Seat #${targetSeat.number} join ki aur My Friends me save ho gaye!",
                        isGift = true
                    )
                )
                toastMsg = "${req.toUserName} (ID: ${req.toUserId}) Seat #${targetSeat.number} par aa gaye!"
            }
            inviteTargetSeatNumber = null
            IdInviteStore.consumeAcceptedJoin(req.requestId)
        }
    }

    fun sendChatMessage(text: String, isGift: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        chatLines.add(
            PartyChatLine(
                id = nextChatId++,
                sender = playerName.ifBlank { "You" },
                text = clean,
                isGift = isGift
            )
        )
        if (isGift) sentGiftsCount += 1
        draftMessage = ""
        showCommentInput = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(activeTheme.top, activeTheme.mid, activeTheme.bottom)))
            .testTag("party_8seat_room_screen")
    ) {
        // Switch entire room backdrop immediately when Crazy PK, uploaded Photo/GIF, or ready-made background is active!
        val customTheme = activeCustomTheme
        val selectedCatalogBg = ROOM_BG_CATALOG.firstOrNull { it.id == activeBgId }
        if (isCrazyPkActive) {
            PartyCrazyPkRoomBackdrop(modifier = Modifier.fillMaxSize())
        } else if (customTheme != null) {
            CustomRoomThemeBackdrop(theme = customTheme, modifier = Modifier.fillMaxSize())
        } else if (selectedCatalogBg != null) {
            RoomBgFullBackdrop(item = selectedCatalogBg, modifier = Modifier.fillMaxSize())
        } else {
            // Warm DJ club turntable bokeh background matching selected theme
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft stage light wash
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(activeTheme.glow.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.42f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.42f),
                    radius = size.width * 0.65f
                )
                // Stylized DJ turntable deck silhouette bottom-right
                val deckCenter = Offset(size.width * 0.80f, size.height * 0.60f)
                drawCircle(Color.Black.copy(alpha = 0.28f), size.width * 0.34f, deckCenter)
                drawCircle(Color(0xFFFFB74D).copy(alpha = 0.18f), size.width * 0.28f, deckCenter, style = Stroke(4f))
                drawCircle(Color(0xFFFFB74D).copy(alpha = 0.14f), size.width * 0.18f, deckCenter, style = Stroke(3f))
                drawCircle(Color(0xFFFF9800).copy(alpha = 0.22f), size.width * 0.08f, deckCenter)

                // Subtle equalizer bokeh lights
                listOf(
                    Triple(0.18f, 0.25f, 34f) to Color(0xFFFFAB40),
                    Triple(0.84f, 0.20f, 42f) to Color(0xFFFF7043),
                    Triple(0.62f, 0.40f, 22f) to Color(0xFFFFD54F),
                    Triple(0.28f, 0.72f, 28f) to Color(0xFFFF8F00)
                ).forEach { (geom, tint) ->
                    drawCircle(
                        color = tint.copy(alpha = 0.14f),
                        radius = geom.third,
                        center = Offset(size.width * geom.first, size.height * geom.second)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ================= CLEAN TRANSPARENT HEADER (NO yellow background & NO red-marked buttons!) =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(top = topInset + 6.dp, bottom = 8.dp)
                    .testTag("party_golden_header")
            ) {
                // TOP ROW: Back + Avatar + PUNJAB CLUB / 4.2k / 👥 + 👑 + ➕ + •••
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("party_room_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showOnlineDialog = true }
                            .testTag("party_online_pill")
                    ) {
                        Text(
                            text = if (isCrazyPkActive) "CRAZY PK • 6v6" else "PUNJAB CLUB",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.42f))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "4.2k",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "${if (isCrazyPkActive) 12 else maxOf(12, seatedCount)} online",
                                color = PureWhite.copy(alpha = 0.9f),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // 1. Invite to join the channel (Share arrow ↗)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.34f))
                                .clickable {
                                    inviteTargetSeatNumber = null
                                    showInviteSheet = true
                                }
                                .testTag("party_room_top_share"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Reply,
                                contentDescription = "Invite to join the channel",
                                tint = PureWhite,
                                modifier = Modifier
                                    .size(19.dp)
                                    .graphicsLayer { scaleX = -1f }
                            )
                        }
                        // 2. Billboard / Announcement popup (📋)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.34f))
                                .clickable {
                                    if (isRoomAdmin) showAnnouncementDialog = true else adminOnlyNotice()
                                }
                                .testTag("party_room_top_billboard"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assignment,
                                contentDescription = "Room Billboard",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        // 3. Party / Data / Room Settings Menu (≡)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.34f))
                                .clickable { showChannelScreen = true }
                                .testTag("party_room_top_settings"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Channel & Room Settings",
                                tint = PureWhite,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Top strip: No.99+ rank badge | ❤ Lv. 1 Heart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.Black.copy(alpha = 0.64f))
                            .border(1.5.dp, Color(0xFFC084FC).copy(alpha = 0.85f), RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("room_rank_99_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFD946EF), Color(0xFF7C3AED))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "99+",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "No.99+",
                            color = Color(0xFFFDF4FF),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    RoomHeartLevelPill(
                        level = computeHeartLevel(heartPoints),
                        onClick = { showHeartTaskSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // ================= DYNAMIC SEAT GRID (Normal 8+ Seats OR 6v6 Crazy PK with Seat #1 = Admin!) =================
                if (isCrazyPkActive) {
                    PartyRoomCrazyPkArena(
                        redSeats = crazyPkRedSeats,
                        blueSeats = crazyPkBlueSeats,
                        isRunning = crazyPkRunning,
                        countdownSeconds = crazyPkSecondsLeft,
                        isHindi = isHindi,
                        onStartOrReset = {
                            if (crazyPkRunning) {
                                crazyPkSecondsLeft = 300
                                toastMsg = if (isHindi) "PK टाइमर रीस्टार्ट!" else "PK Timer Reset!"
                            } else {
                                crazyPkRunning = true
                                crazyPkSecondsLeft = 300
                                sendChatMessage(if (isHindi) "Crazy PK Battle (6v6 • सीट 1 = एडमिन) शुरू हो गया! 05:00" else "Crazy PK Battle (6v6 • Seat 1 = Admin) started! 05:00", isGift = true)
                            }
                        },
                        onSeatClick = { member ->
                            val list = if (member.isRedTeam) crazyPkRedSeats else crazyPkBlueSeats
                            val idx = list.indexOfFirst { it.seatNumber == member.seatNumber }
                            if (idx >= 0) {
                                list[idx] = member.copy(diamondScore = member.diamondScore + 10)
                            }
                            if (member.isAdmin) {
                                activeProfileTarget = SeatProfileTarget(
                                    seatNumber = 1,
                                    userName = member.name,
                                    avatarRes = member.avatarRes,
                                    isAdmin = true,
                                    isHost = member.isRedTeam
                                )
                            }
                            val roleTag = if (member.isAdmin) " (ADMIN)" else ""
                            toastMsg = if (isHindi) "${member.name}$roleTag को +10k PK सपोर्ट मिला!" else "+10k PK support to ${member.name}$roleTag!"
                            sendChatMessage("$myName ने ${member.name}$roleTag (${if (member.isRedTeam) "Red" else "Blue"}) को +10k PK सपोर्ट दिया!", isGift = true)
                        },
                        onExitPk = {
                            isCrazyPkActive = false
                            crazyPkRunning = false
                            toastMsg = if (isHindi) "PK बंद किया गया — नॉर्मल सीटें चालू!" else "PK closed — Normal seats restored!"
                        }
                    )
                } else {
                val cols = if (seatCount == 10 || seatCount == 15 || seatCount == 20) 5 else 4
                val rowGap = when {
                    seatCount >= 20 -> 8.dp
                    seatCount >= 15 -> 10.dp
                    else -> 12.dp
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                ) {
                    val computedFiveColSize = ((maxWidth / 5f) - 10.dp).coerceIn(52.dp, 64.dp)
                    val computedFourColSize = ((maxWidth / 4f) - 18.dp).coerceIn(60.dp, 74.dp)
                    val circleSize = when {
                        cols == 5 -> computedFiveColSize
                        else -> computedFourColSize
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("party_8seat_grid"),
                        verticalArrangement = Arrangement.spacedBy(rowGap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val bigStickerSeatNumber = activeBigSticker?.let { big ->
                            seats.firstOrNull { it.occupantName == big.senderName }?.number ?: 1
                        }
                        val gridStartIndex = if (hasHostTopLayout && seats.isNotEmpty() && seatCount != 20) {
                            SeatTile(
                                seat = seats[0],
                                isHost = true,
                                isHindi = isHindi,
                                circleSize = circleSize,
                                bigSticker = if (seats[0].number == bigStickerSeatNumber) activeBigSticker else null,
                                onClick = {
                                    val s0 = seats[0]
                                    if (s0.occupantName != null) {
                                        activeProfileTarget = SeatProfileTarget(
                                            seatNumber = s0.number,
                                            userName = s0.occupantName,
                                            avatarRes = s0.avatarRes ?: room.avatarRes,
                                            isSeatLocked = s0.isLocked,
                                            isMuted = s0.isMuted,
                                            isAdmin = s0.isAdmin || s0.number == 1,
                                            isHost = s0.number == 1,
                                            userId = s0.occupantId
                                        )
                                    } else {
                                        selectedSeatIndex = 0
                                    }
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            )
                            1
                        } else {
                            0
                        }

                        val remaining = seats.drop(gridStartIndex)
                        val rows = remaining.chunked(cols)
                        rows.forEachIndexed { _, rowSeats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowSeats.forEach { seat ->
                                    val seatIdx = seats.indexOfFirst { it.number == seat.number }
                                    SeatTile(
                                        seat = seat,
                                        isHost = seat.number == 1,
                                        isHindi = isHindi,
                                        circleSize = circleSize,
                                        bigSticker = if (seat.number == bigStickerSeatNumber) activeBigSticker else null,
                                        onClick = {
                                            if (seatIdx >= 0) {
                                                val clicked = seats[seatIdx]
                                                if (clicked.occupantName != null) {
                                                    activeProfileTarget = SeatProfileTarget(
                                                        seatNumber = clicked.number,
                                                        userName = clicked.occupantName,
                                                        avatarRes = clicked.avatarRes ?: room.avatarRes,
                                                        isSeatLocked = clicked.isLocked,
                                                        isMuted = clicked.isMuted,
                                                        isAdmin = clicked.isAdmin || clicked.number == 1,
                                                        isHost = clicked.number == 1,
                                                        userId = clicked.occupantId
                                                    )
                                                } else {
                                                    selectedSeatIndex = seatIdx
                                                }
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cols - rowSeats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ================= MIDDLE: Safety Notice + Daily Gift Pack + Live Chat =================
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 64.dp)
                    .testTag("party_room_chat_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(chatLines, key = { it.id }) { line ->
                    when {
                        line.isSafetyNotice -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NoticeCardBg)
                                    .padding(horizontal = 12.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    text = line.text,
                                    color = Color(0xFFFCD34D),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                        line.isDailyPack -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NoticeCardBg)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = line.text,
                                    color = PureWhite,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(PureWhite)
                                        .clickable { showDailyPackDialog = true }
                                        .padding(horizontal = 18.dp, vertical = 5.dp)
                                        .testTag("party_daily_pack_more")
                                ) {
                                    Text(
                                        text = if (isHindi) "और देखें" else "View More",
                                        color = Color(0xFF92400E),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        line.stickerResId != null || line.stickerEmoji != null || !line.stickerGifPath.isNullOrBlank() -> {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NoticeCardBg)
                                    .then(
                                        if (line.isVipEmoji) {
                                            Modifier.border(1.2.dp, Color(0xFFFBBF24), RoundedCornerShape(14.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        val matchingSeat = seats.find { it.occupantName == line.sender }
                                        activeProfileTarget = SeatProfileTarget(
                                            seatNumber = matchingSeat?.number,
                                            userName = line.sender,
                                            avatarRes = matchingSeat?.avatarRes ?: room.avatarRes,
                                            isSeatLocked = matchingSeat?.isLocked ?: false,
                                            isMuted = matchingSeat?.isMuted ?: false,
                                            isAdmin = matchingSeat?.isAdmin ?: (line.sender == hostDisplayName),
                                            isHost = line.sender == hostDisplayName
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (line.isVipEmoji) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFFF59E0B), Color(0xFFFFD54F))
                                                    )
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "VIP",
                                                color = Color(0xFF422006),
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 9.5.sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    Text(
                                        text = line.sender,
                                        color = ClubYellow,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                                if (!line.stickerGifPath.isNullOrBlank()) {
                                    AnimatedGifStickerImage(
                                        filePath = line.stickerGifPath,
                                        contentDescription = line.text,
                                        size = 76.dp
                                    )
                                } else if (line.stickerResId != null) {
                                    Image(
                                        painter = painterResource(id = line.stickerResId),
                                        contentDescription = line.text,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(72.dp)
                                    )
                                } else if (!line.stickerEmoji.isNullOrBlank()) {
                                    Text(
                                        text = line.stickerEmoji,
                                        fontSize = 48.sp,
                                        fontFamily = FontFamily.Default,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (line.isGift) Color(0xFFB45309).copy(alpha = 0.85f)
                                        else NoticeCardBg
                                    )
                                    .clickable {
                                        val matchingSeat = seats.find { it.occupantName == line.sender }
                                        activeProfileTarget = SeatProfileTarget(
                                            seatNumber = matchingSeat?.number,
                                            userName = line.sender,
                                            avatarRes = matchingSeat?.avatarRes ?: room.avatarRes,
                                            isSeatLocked = matchingSeat?.isLocked ?: false,
                                            isMuted = matchingSeat?.isMuted ?: false,
                                            isAdmin = matchingSeat?.isAdmin ?: (line.sender == hostDisplayName),
                                            isHost = line.sender == hostDisplayName
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${line.sender}:",
                                        color = if (line.isGift) Color(0xFFFEF08A) else ClubYellow,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                    Text(
                                        text = line.text,
                                        color = PureWhite,
                                        fontFamily = fontFamily,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full Emoji + Sticker + Quick Reply + Gift Panel opens as root overlay below

            // Clean white pill chat box (no emoji panel!) with cyan #00C9FF Send arrow
            if (showCommentInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BottomBarBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50.dp))
                            .background(PureWhite)
                            .padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { draftMessage = it },
                            placeholder = {
                                Text(
                                    text = "Send a message...",
                                    color = Color(0xFF9CA3AF),
                                    fontFamily = fontFamily,
                                    fontSize = 15.sp
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF1F2430),
                                unfocusedTextColor = Color(0xFF1F2430),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                cursorColor = Color(0xFF00C9FF)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(chatFocusRequester)
                                .testTag("party_room_chat_input")
                        )
                        IconButton(
                            onClick = {
                                showCommentInput = false
                                showEmojiBar = true
                            },
                            modifier = Modifier.testTag("party_room_input_emoji_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                                contentDescription = "Emojis and stickers",
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = { sendChatMessage(draftMessage) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00C9FF))
                                .testTag("party_room_chat_send")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = PureWhite
                            )
                        }
                    }
                }
            }

            // ================= BOTTOM BAR (Exact Match to Screenshot!) =================
            // + | [ एक संदेश भेजें... 😊 ] | Mic | 4-Grid Apps | Treasure Chest | Gift Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BottomBarBg)
                    .padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = bottomInset + 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { showQuickPlusSheet = true },
                    modifier = Modifier.testTag("party_bottom_plus")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Quick Actions",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Clean white message pill (no emoji button!)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(PureWhite)
                        .clickable {
                            showCommentInput = !showCommentInput
                        }
                        .padding(start = 16.dp, end = 4.dp)
                        .testTag("party_bottom_chat"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Send a message...",
                        color = Color(0xFF6B7280),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            showCommentInput = false
                            showEmojiBar = !showEmojiBar
                        },
                        modifier = Modifier.testTag("party_bottom_emoji_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                            contentDescription = "Open emojis and stickers",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00C9FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = PureWhite,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Mic / Voice Changer button (tap or press-and-hold opens Voice Changer!)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (micOn) SeatGreen else Color.Transparent)
                        .combinedClickable(
                            onClick = {
                                if (micOn) {
                                    micOn = false
                                    voiceEngine.stopLiveMic()
                                    seats.indices.firstOrNull { seats[it].occupantName == myName || it == 0 }?.let { idx ->
                                        seats[idx] = seats[idx].copy(isMicOn = false)
                                    }
                                    toastMsg = if (isHindi) "माइक बंद (Mute)" else "Mic Muted"
                                } else {
                                    seats.indices.firstOrNull { seats[it].occupantName == myName || it == 0 }?.let { idx ->
                                        seats[idx] = seats[idx].copy(isMuted = false, isMicOn = true)
                                    }
                                    if (voiceEngine.hasMicPermission()) {
                                        micOn = true
                                        voiceEngine.startLiveMic(voiceMode)
                                        toastMsg = if (isHindi) "माइक खुल गया (Unmuted)!" else "Mic ON (Unmuted)!"
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onLongClick = {
                                showVoiceChangerSheet = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                        .testTag("party_bottom_mic"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = if (micOn) "Mute Mic" else "Unmute Mic",
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                    if (voiceMode != VoiceChangerMode.ORIGINAL) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(voiceMode.badgeColor)
                                .border(1.5.dp, PureWhite, CircleShape)
                        )
                    }
                }

                // 4-Square Grid / Games & Room Tools button (next to Mute)
                IconButton(
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.testTag("party_bottom_settings")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Games and Room Tools",
                        tint = PureWhite,
                        modifier = Modifier.size(25.dp)
                    )
                }

                // Golden Treasure Chest circle (matches screenshot!)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF7F1D1D), Color(0xFF3B0A0A)))
                        )
                        .border(2.2.dp, Color(0xFFFACC15), CircleShape)
                        .clickable { showDailyPackDialog = true }
                        .testTag("party_bottom_chest"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PACK",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }

                // Orange-Gold Gift Box circle (enlarged!)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFFACC15)))
                        )
                        .border(2.2.dp, PureWhite.copy(alpha = 0.90f), CircleShape)
                        .clickable {
                            giftSheetInitialTab = 0
                            showGiftSheet = true
                        }
                        .testTag("party_bottom_gift"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Gift",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Full-screen Party / Data / Room Settings screen (opened from top-right 3-line menu ≡!)
        // Placed before overlays/toasts so Invite, Billboard, Edit Title, and Toasts appear cleanly on top.
        if (showChannelScreen) {
            PartyChannelAndSettingsScreen(
                roomTitle = roomTitle,
                hostName = room.hostName.ifBlank { "afvv4819" },
                hostAvatarRes = room.avatarRes,
                onlineCount = seatedCount,
                billboardText = roomAnnouncement,
                activeThemeIndex = activeThemeIndex,
                giftCount = sentGiftsCount,
                allSeatsLocked = allSeatsLocked,
                isHindi = isHindi,
                isAdmin = isRoomAdmin,
                canManageThemes = canManageThemes,
                onBack = { showChannelScreen = false },
                onOpenEditTitle = {
                    if (isRoomAdmin) {
                        draftTitle = roomTitle
                        showEditRoomDialog = true
                    } else adminOnlyNotice()
                },
                onOpenBillboard = {
                    if (isRoomAdmin) showAnnouncementDialog = true else adminOnlyNotice()
                },
                onSelectTheme = { idx ->
                    activeCustomTheme = null
                    activeThemeIndex = idx
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, null)
                    ThemeAdminAccess.saveRoomThemeIndex(context, roomThemeKey, idx)
                },
                roomKey = roomThemeKey,
                currentUserName = myName,
                selectedBgId = activeBgId,
                onSelectReadyBg = { item ->
                    activeBgId = item.id
                    activeCustomTheme = null
                    activeThemeIndex = item.mappedThemeIndex
                    isCrazyPkActive = false
                    RoomBackgroundStore.saveActiveBgId(context, roomThemeKey, item.id)
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, null)
                    ThemeAdminAccess.saveRoomThemeIndex(context, roomThemeKey, item.mappedThemeIndex)
                },
                onSelectUploadedBg = { uploaded ->
                    val customItem = RoomBackgroundStore.toCustomThemeItem(uploaded)
                    activeBgId = uploaded.id
                    activeCustomTheme = customItem
                    isCrazyPkActive = false
                    RoomBackgroundStore.saveActiveBgId(context, roomThemeKey, uploaded.id)
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, customItem)
                },
                onOpenInvite = { showInviteSheet = true },
                onToggleAllSeatsLock = { checked ->
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                    } else {
                        allSeatsLocked = checked
                        for (i in 1 until seats.size) {
                            seats[i] = seats[i].copy(
                                isLocked = checked,
                                occupantName = if (checked) null else seats[i].occupantName,
                                avatarRes = if (checked) null else seats[i].avatarRes
                            )
                        }
                        toastMsg = if (checked) "All seats locked" else "All seats unlocked"
                    }
                },
                onClearChat = {
                    chatLines.clear()
                    chatLines.add(
                        PartyChatLine(nextChatId++, "Safety", "चैट साफ़ कर दी गई है। सकारात्मक बातें करें!", isSafetyNotice = true)
                    )
                    toastMsg = "Chat cleared!"
                },
                onCloseRoom = {
                    showChannelScreen = false
                    onBack()
                },
                onNotify = { msg -> toastMsg = msg }
            )
        }

        // Transient Toast
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 56.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF3E1F08).copy(alpha = 0.94f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(toastMsg.orEmpty(), color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }

        // Edit Room Title Dialog (triggered by "संपादित करो")
        if (showEditRoomDialog) {
            OverlayModal(onDismiss = { showEditRoomDialog = false }, center = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHindi) "रूम का नाम बदलें" else "Edit Room Name",
                        color = PureWhite,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = ClubYellow,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showEditRoomDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(if (isHindi) "रद्द करें" else "Cancel") }
                        Button(
                            onClick = {
                                if (draftTitle.isNotBlank()) roomTitle = draftTitle.trim()
                                showEditRoomDialog = false
                                toastMsg = if (isHindi) "रूम नाम अपडेट हो गया!" else "Room updated!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SeatGold),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(if (isHindi) "सेव करें" else "Save", fontWeight = FontWeight.Black) }
                    }
                }
            }
        }

        // Online Listeners Modal (triggered by "ऑनलाइन: X >")
        if (showOnlineDialog) {
            OverlayModal(onDismiss = { showOnlineDialog = false }, center = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "ऑनलाइन सदस्य ($seatedCount)" else "Online Members ($seatedCount)",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    seats.filter { it.occupantName != null }.forEach { occupant ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (occupant.avatarRes != null) {
                                Image(
                                    painter = painterResource(id = occupant.avatarRes),
                                    contentDescription = occupant.occupantName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(36.dp).clip(CircleShape)
                                )
                            }
                            Text(
                                text = "${occupant.occupantName} (${if (occupant.number == 1) "Host" else "क्र.${occupant.number}"})",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Button(
                        onClick = { showOnlineDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = SeatGold),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("OK", fontWeight = FontWeight.Black) }
                }
            }
        }

        // Exact "+" Tool Center Bottom Sheet matching screenshot!
        if (showQuickPlusSheet) {
            PartyPlusToolsSheet(
                isHindi = isHindi,
                queueEnabled = queueEnabled,
                musicEnabled = musicEnabled,
                allSeatsLocked = allSeatsLocked,
                safeModeEnabled = safeModeEnabled,
                activeThemeIndex = activeThemeIndex,
                counterValue = counterValue,
                currentSeatCount = seatCount,
                onDismiss = { showQuickPlusSheet = false },
                onOpenSeatLayoutPicker = { showSeatLayoutSheet = true },
                onToggleQueue = {
                    queueEnabled = !queueEnabled
                    toastMsg = if (queueEnabled) "कतार चालू" else "कतार बंद"
                },
                onToggleMusic = {
                    showMusicPlayerBar = true
                },
                onToggleAllSeatsLock = { checked ->
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                    } else {
                        allSeatsLocked = checked
                        for (i in 1 until seats.size) {
                            seats[i] = seats[i].copy(
                                isLocked = checked,
                                occupantName = if (checked) null else seats[i].occupantName,
                                avatarRes = if (checked) null else seats[i].avatarRes
                            )
                        }
                        toastMsg = if (checked) "सभी सीटें लॉक" else "सभी सीटें खुल गईं"
                    }
                },
                onToggleSafeMode = { safeModeEnabled = it },
                onSelectTheme = { idx ->
                    if (!canManageThemes) return@PartyPlusToolsSheet
                    activeCustomTheme = null
                    activeThemeIndex = idx
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, null)
                    ThemeAdminAccess.saveRoomThemeIndex(context, roomThemeKey, idx)
                    val th = PARTY_ROOM_THEMES[idx]
                    toastMsg = "थीम: ${if (isHindi) th.labelHi else th.labelEn}"
                },
                onApplyTemplate = { title ->
                    roomTitle = title
                    sendChatMessage(if (isHindi) "नया रूम टेम्पलेट: $title" else "Template applied: $title", isGift = true)
                    toastMsg = "$title शुरू!"
                },
                onEditRoomName = {
                    draftTitle = roomTitle
                    showEditRoomDialog = true
                },
                onOpenRules = { showInfoNotice = true },
                onClearChat = {
                    chatLines.clear()
                    chatLines.add(
                        PartyChatLine(nextChatId++, "Safety", "चैट साफ़ कर दी गई है। सकारात्मक बातें करें!", isSafetyNotice = true)
                    )
                    toastMsg = "चैट साफ़ हो गई"
                },
                onLeaveRoom = onBack,
                onPostEvent = { text, isGift ->
                    sendChatMessage(text, isGift = isGift)
                },
                onUpdateCounter = { counterValue = it },
                onStartCrazyPk = {
                    isCrazyPkActive = true
                    crazyPkRunning = false
                    crazyPkSecondsLeft = 300
                    toastMsg = if (isHindi) "Crazy PK (6v6 • सीट 1 = एडमिन) शुरू!" else "Crazy PK (6v6 • Seat 1 = Admin) ready!"
                },
                senderName = myName,
                activeCustomTheme = activeCustomTheme,
                savedCustomThemes = savedCustomThemes,
                onApplyCustomTheme = { item ->
                    if (!canManageThemes) return@PartyPlusToolsSheet
                    activeCustomTheme = item
                    isCrazyPkActive = false
                    if (savedCustomThemes.none { it.id == item.id }) {
                        savedCustomThemes.add(0, item)
                        ThemeAdminAccess.saveSavedCustomThemes(context, roomThemeKey, savedCustomThemes)
                    }
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, item)
                    toastMsg = if (item.type == CustomThemeMediaType.GIF) {
                        "${item.name} GIF थीम लग गई जी!"
                    } else {
                        "${item.name} Photo थीम लग गई जी!"
                    }
                },
                onRemoveCustomTheme = { item ->
                    if (!canManageThemes) return@PartyPlusToolsSheet
                    savedCustomThemes.removeAll { it.id == item.id }
                    ThemeAdminAccess.saveSavedCustomThemes(context, roomThemeKey, savedCustomThemes)
                    if (activeCustomTheme?.id == item.id) {
                        activeCustomTheme = null
                        ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, null)
                    }
                    toastMsg = "थीम हटा दी गई जी!"
                },
                onClearCustomTheme = {
                    if (!canManageThemes) return@PartyPlusToolsSheet
                    activeCustomTheme = null
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, null)
                    toastMsg = "थीम हटा दी गई जी!"
                },
                canManageThemes = canManageThemes,
                onOpenPunjabHub = {
                    showPunjabHub = true
                }
            )
        }

        // Exact 8 / 10 / 15 / 20 Seat Layout Picker Sheet (opened via "+" -> Room Seat)
        if (showSeatLayoutSheet) {
            PartySeatLayoutSheet(
                currentCount = seatCount,
                currentHasHost = hasHostTopLayout,
                isHindi = isHindi,
                onDismiss = { showSeatLayoutSheet = false },
                onConfirm = { newCount, hasHost ->
                    applySeatLayout(newCount, hasHost)
                }
            )
        }

        // Exact "Invite to join the channel" white bottom sheet
        if (showInviteSheet) {
            PartyInviteSheet(
                roomTitle = roomTitle,
                isHindi = isHindi,
                onDismiss = {
                    inviteTargetSeatNumber = null
                    showInviteSheet = false
                },
                onNotify = { msg -> toastMsg = msg },
                onShareToRoomChat = { text -> sendChatMessage(text, isGift = true) },
                roomId = room.id,
                targetSeatNumber = inviteTargetSeatNumber,
                onInviteRequestSent = { showInviteSheet = false }
            )
        }

        // Exact white Edit / 0/500 / SAVE / 3 notification attempts dialog
        if (showAnnouncementDialog) {
            PartyAnnouncementDialog(
                initialText = roomAnnouncement,
                attemptsLeft = notificationAttemptsLeft,
                onDismiss = { showAnnouncementDialog = false },
                onSave = { text, notify ->
                    roomAnnouncement = text
                    if (notify && notificationAttemptsLeft > 0) {
                        notificationAttemptsLeft -= 1
                    }
                    if (text.isNotEmpty()) {
                        sendChatMessage(text, isGift = true)
                    }
                    showAnnouncementDialog = false
                    toastMsg = if (notify) {
                        if (isHindi) "सेव हो गया और सदस्यों को सूचना भेजी गई!" else "Saved & members notified!"
                    } else {
                        if (isHindi) "घोषणा सेव हो गई!" else "Announcement saved!"
                    }
                }
            )
        }

        // Daily Gift Pack Dialog (triggered by Treasure Chest or "और देखें")
        if (showDailyPackDialog) {
            OverlayModal(onDismiss = { showDailyPackDialog = false }, center = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHindi) "दैनिक उपहार पैक" else "Daily Gift Pack",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        text = if (isHindi) "पार्टी रूम में आज का बोनस गिफ्ट और रोज़ स्टिकर पाएं।" else "Claim today's party room rose and celebration sticker!",
                        color = PureWhite.copy(alpha = 0.88f),
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            showDailyPackDialog = false
                            sendChatMessage(if (isHindi) "दैनिक उपहार पैक प्राप्त किया!" else "Claimed Daily Gift Pack!", isGift = true)
                            toastMsg = if (isHindi) "बधाई हो! गिफ्ट पैक मिल गया" else "Daily Gift Pack claimed!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SeatGold),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(if (isHindi) "पैक खोलें" else "Claim Pack", fontWeight = FontWeight.Black) }
                }
            }
        }

        // Compact dark seat popup menu (आमंत्रण, लॉक/अनलॉक, बैठें/बदलें) matching video
        if (selectedSeatIndex in seats.indices) {
            val seat = seats[selectedSeatIndex]
            val isAlreadySeated = seats.any { it.occupantName == myName }
            CompactSeatPopupMenu(
                seatNumber = seat.number,
                isLocked = seat.isLocked,
                isUserAlreadySeated = isAlreadySeated,
                canToggleLock = isRoomAdmin,
                isHindi = isHindi,
                onDismiss = { selectedSeatIndex = -1 },
                onInvite = {
                    inviteTargetSeatNumber = seat.number
                    selectedSeatIndex = -1
                    showInviteSheet = true
                },
                onToggleLock = {
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                        selectedSeatIndex = -1
                        return@CompactSeatPopupMenu
                    }
                    val newLock = !seat.isLocked
                    seats[selectedSeatIndex] = seat.copy(
                        isLocked = newLock,
                        occupantName = if (newLock) null else seat.occupantName,
                        occupantId = if (newLock) null else seat.occupantId,
                        avatarRes = if (newLock) null else seat.avatarRes,
                        isMuted = false
                    )
                    toastMsg = if (newLock) "सीट क्र.${seat.number} लॉक" else "सीट क्र.${seat.number} अनलॉक"
                    selectedSeatIndex = -1
                },
                onSitOrSwitch = {
                    val oldIdx = seats.indexOfFirst { it.occupantName == myName }
                    if (oldIdx >= 0 && oldIdx != selectedSeatIndex) {
                        seats[oldIdx] = seats[oldIdx].copy(
                            occupantName = null,
                            occupantId = null,
                            avatarRes = null,
                            isMuted = false
                        )
                    }
                    seats[selectedSeatIndex] = seat.copy(
                        isLocked = false,
                        occupantName = myName,
                        occupantId = myUserId,
                        avatarRes = userProfile.avatarRes
                    )
                    toastMsg = if (oldIdx >= 0 && oldIdx != selectedSeatIndex) {
                        if (isHindi) "सीट क्र.${seat.number} पर बदल गए!" else "Switched to Seat ${seat.number}!"
                    } else {
                        if (isHindi) "सीट क्र.${seat.number} पर बैठ गए!" else "Seated on Seat ${seat.number}!"
                    }
                    selectedSeatIndex = -1
                }
            )
        }

        // Room Tools & Gameplay Sheet (4-Grid button next to Mute)
        if (showSettingsSheet) {
            RoomGameplayToolsSheet(
                isHindi = isHindi,
                isRoomAdmin = isRoomAdmin,
                onDismiss = { showSettingsSheet = false },
                onOpenLudo = { showLudoGame = true },
                onOpenCrazyZoo = { showCrazyZooGame = true },
                onOpenTripleStar = { showTripleStarGame = true },
                onOpenMagicLamp = { showMagicLampGame = true },
                onOpenAnimalPop = { showAnimalPopGame = true },
                onOpenCatOrDog = { showCatOrDogGame = true },
                onOpenGreedyPro = { showGreedyProGame = true },
                onOpenZooJackpot = { showZooJackpotGame = true },
                onOpenBhedYudh = { showSheepPuzzlesGame = true },
                onTriggerTool = { _, chatText ->
                    sendChatMessage(chatText, isGift = true)
                },
                adminSettingsContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "सीट क्र.2–क्र.8 लॉक करें" else "Lock seats NO.2–NO.8",
                            color = PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = allSeatsLocked,
                            onCheckedChange = { checked ->
                                allSeatsLocked = checked
                                for (i in 1 until seats.size) {
                                    seats[i] = seats[i].copy(
                                        isLocked = checked,
                                        occupantName = if (checked) null else seats[i].occupantName,
                                        avatarRes = if (checked) null else seats[i].avatarRes
                                    )
                                }
                                toastMsg = if (checked) "सभी सीटें लॉक" else "सभी सीटें खुल गईं"
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = ClubYellow)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = SeatGreen, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isHindi) "सेफ रूम फ़िल्टर" else "Safe Room Filter",
                                color = PureWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = safeModeEnabled,
                            onCheckedChange = { safeModeEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = SeatGreen)
                        )
                    }

                    Button(
                        onClick = {
                            showSettingsSheet = false
                            showChannelScreen = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF111827)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("party_open_full_settings_btn")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "पूरी रूम सेटिंग खोलें" else "Open Full Room Settings",
                            fontWeight = FontWeight.Black
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                chatLines.clear()
                                chatLines.add(
                                    PartyChatLine(nextChatId++, "Safety", "चैट साफ़ कर दी गई है। सकारात्मक बातें करें!", isSafetyNotice = true)
                                )
                                showSettingsSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(if (isHindi) "चैट साफ़ करें" else "Clear Chat", fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                showSettingsSheet = false
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(if (isHindi) "बाहर निकलें" else "Leave Room", fontWeight = FontWeight.Bold) }
                    }
                }
            )
        }

        // Info / Rules Notice Dialog
        if (showInfoNotice) {
            OverlayModal(onDismiss = { showInfoNotice = false }, center = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "सुरक्षा और नियम" else "Room Safety & Rules",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "1. सिर्फ सकारात्मक और सुरक्षित बातें करें।\n2. कोई भी गलत, जुआ, स्पैम या अवैध कंटेंट सख्त मना है।\n3. किसी भी खाली सीट (क्र.2–क्र.8) पर टैप करके बैठें या लॉक करें।"
                        } else {
                            "1. Keep audio and chat positive and safe.\n2. Illegal, gambling, spam, or Child Endangerment content is strictly prohibited.\n3. Tap any seat (NO.2–NO.8) to lock, unlock, or join."
                        },
                        color = PureWhite.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Button(
                        onClick = { showInfoNotice = false },
                        colors = ButtonDefaults.buttonColors(containerColor = SeatGold),
                        modifier = Modifier.align(Alignment.End).height(48.dp)
                    ) { Text("OK", fontWeight = FontWeight.Black) }
                }
            }
        }

        // Punjab Club Gifting & Seat Hit Sheet
        if (showGiftSheet) {
            ClubGiftAndHitSheet(
                isHindi = isHindi,
                senderName = myName,
                seatCount = seatCount,
                initialTab = giftSheetInitialTab,
                initialSeat = giftSheetInitialSeat,
                onDismiss = { showGiftSheet = false },
                onSendGift = { gift, targetSeat ->
                    val isDiamondGift = gift.price > 0
                    val chatMsg = "$myName ne Seat $targetSeat wale ko ${gift.name} bheja!"
                    sendChatMessage(chatMsg, isGift = isDiamondGift)
                    if (isDiamondGift) {
                        heartPoints += gift.price
                        diamondsGiftedToday += gift.price
                    }
                    showGiftSheet = false
                    activeGiftShow = ActiveGiftShow(
                        id = System.currentTimeMillis(),
                        gift = gift,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onHitSeat = { hit, targetSeat ->
                    val chatMsg = "$myName ne Seat $targetSeat wale ko ${hit.label} mara!"
                    sendChatMessage(chatMsg, isGift = true)
                    showGiftSheet = false
                    activeSeatHitShow = ActiveSeatHitShow(
                        id = System.currentTimeMillis(),
                        item = hit,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onOpenPkBattle = {
                    showGiftSheet = false
                    showPkBattleModal = true
                }
            )
        }

        if (showVoiceChangerSheet) {
            VoiceChangerSheet(
                selectedMode = voiceMode,
                micOn = micOn,
                isHindi = isHindi,
                onSelectMode = { mode ->
                    voiceMode = mode
                    voiceEngine.updateMode(mode)
                    voiceEngine.playPreview(mode)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toastMsg = if (isHindi) "${mode.labelEn} (${mode.labelHi}) आवाज़ चालू!" else "${mode.labelEn} voice active!"
                },
                onTestVoice = {
                    voiceEngine.playPreview(voiceMode)
                    toastMsg = "${voiceMode.labelEn} voice preview"
                },
                onToggleLiveMic = {
                    if (micOn) {
                        micOn = false
                        voiceEngine.stopLiveMic()
                        toastMsg = if (isHindi) "माइक बंद" else "Mic OFF"
                    } else if (voiceEngine.hasMicPermission()) {
                        micOn = true
                        voiceEngine.startLiveMic(voiceMode)
                        toastMsg = if (isHindi) "माइक चालू • ${voiceMode.labelEn}" else "Mic ON • ${voiceMode.labelEn}"
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onDismiss = { showVoiceChangerSheet = false }
            )
        }

        // Full-screen Gift & Seat Hit Animations
        FullScreenGiftAnimationOverlay(
            show = activeGiftShow,
            onFinished = { activeGiftShow = null }
        )
        FullScreenSeatHitOverlay(
            show = activeSeatHitShow,
            onFinished = { activeSeatHitShow = null }
        )

        if (showPkBattleModal) {
            PkBattleModal(
                isHindi = isHindi,
                teamAName = myName,
                teamBName = hostDisplayName.ifBlank { "Guest User" },
                onDismiss = { showPkBattleModal = false },
                onPostEvent = { msg -> sendChatMessage(msg, isGift = true) }
            )
        }

        // User Profile Card (opens on ANY occupied seat / ID / chat sender click!)
        activeProfileTarget?.let { target ->
            UserSeatProfileSheet(
                target = target,
                isHindi = isHindi,
                currentUserName = myName,
                onDismiss = { activeProfileTarget = null },
                onEditProfile = {
                    activeProfileTarget = null
                    showEditProfileScreen = true
                },
                onViewFullProfile = {
                    activeProfileTarget = null
                    showFullProfileScreen = true
                },
                onMentionInChat = { mention ->
                    draftMessage = mention
                    activeProfileTarget = null
                    showCommentInput = true
                },
                onOpenChat = { user ->
                    draftMessage = "@${user.userName} "
                    activeProfileTarget = null
                    showCommentInput = true
                },
                onOpenGiftForUser = { user ->
                    giftSheetInitialSeat = user.seatNumber ?: 2
                    giftSheetInitialTab = 0
                    activeProfileTarget = null
                    showGiftSheet = true
                },
                onOpenSeatHitForUser = { user ->
                    giftSheetInitialSeat = user.seatNumber ?: 2
                    giftSheetInitialTab = 1
                    activeProfileTarget = null
                    showGiftSheet = true
                },
                onLeaveAndLock = { user ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = seats[sIdx]
                        if (s.isLocked) {
                            seats[sIdx] = s.copy(isLocked = false)
                            toastMsg = if (isHindi) "सीट क्र.${s.number} अनलॉक हो गई" else "Seat ${s.number} unlocked"
                            sendChatMessage("Seat ${s.number} unlock kar di gayi!")
                        } else {
                            seats[sIdx] = s.copy(
                                isLocked = true,
                                occupantName = if (s.number == 1) s.occupantName else null,
                                avatarRes = if (s.number == 1) s.avatarRes else null,
                                isMuted = false
                            )
                            toastMsg = if (isHindi) "सीट क्र.${s.number} छोड़कर लॉक कर दी गई!" else "Seat ${s.number} left & locked!"
                            sendChatMessage("${user.userName} ki seat (${s.number}) chhodkar lock kar di gayi!")
                        }
                    } else {
                        toastMsg = if (isHindi) "लॉक सिर्फ सीट यूज़र के लिए है" else "Lock applies to seated users"
                    }
                    activeProfileTarget = null
                },
                onLeaveSeat = { user ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = seats[sIdx]
                        seats[sIdx] = s.copy(occupantName = null, avatarRes = null, isMuted = false)
                        toastMsg = if (isHindi) "${user.userName} ने सीट क्र.${s.number} छोड़ दी!" else "${user.userName} left Seat ${s.number}!"
                        sendChatMessage("${user.userName} ne Seat ${s.number} chhod di!")
                    } else {
                        toastMsg = if (isHindi) "यूज़र अभी किसी सीट पर नहीं है" else "User is not on a seat"
                    }
                    activeProfileTarget = null
                },
                onToggleAdmin = { user ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    val newAdmin = !user.isAdmin
                    if (sIdx >= 0) {
                        seats[sIdx] = seats[sIdx].copy(isAdmin = newAdmin)
                    }
                    activeProfileTarget = user.copy(isAdmin = newAdmin)
                    toastMsg = if (newAdmin) {
                        "${user.userName} को एडमिन बनाया गया!"
                    } else {
                        "एडमिन पद हटा दिया गया (${user.userName})"
                    }
                    sendChatMessage(
                        if (newAdmin) "${user.userName} ko room admin banaya gaya!"
                        else "${user.userName} ko admin se hata diya gaya!"
                    )
                },
                onToggleMute = { user ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    val newMuted = !user.isMuted
                    if (sIdx >= 0) {
                        seats[sIdx] = seats[sIdx].copy(isMuted = newMuted)
                    }
                    activeProfileTarget = user.copy(isMuted = newMuted)
                    toastMsg = if (newMuted) {
                        "${user.userName} का माइक बंद कर दिया गया!"
                    } else {
                        "${user.userName} का माइक चालू कर दिया गया!"
                    }
                    sendChatMessage(
                        if (newMuted) "${user.userName} ka mic band (Mute) kar diya gaya!"
                        else "${user.userName} ka mic chalu (Unmute) kar diya gaya!"
                    )
                },
                onMuteDuration = { user, duration ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        seats[sIdx] = seats[sIdx].copy(isMuted = true)
                    }
                    activeProfileTarget = user.copy(isMuted = true)
                    toastMsg = if (isHindi) "${user.userName} को $duration के लिए मूक किया गया!" else "${user.userName} muted for $duration!"
                    sendChatMessage("${user.userName} ko $duration ke liye mute kar diya gaya!")
                },
                onBlockUser = { user ->
                    val sIdx = user.seatNumber?.let { n -> seats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = seats[sIdx]
                        if (s.number != 1) {
                            seats[sIdx] = s.copy(occupantName = null, avatarRes = null, isMuted = false, isAdmin = false)
                        }
                    }
                    if (!blockedUserNames.contains(user.userName)) {
                        blockedUserNames.add(user.userName)
                    }
                    toastMsg = if (isHindi) "${user.userName} को ब्लॉक करके रूम से हटा दिया गया!" else "${user.userName} blocked & removed from room!"
                    sendChatMessage("${user.userName} ko block karke room se nikal diya gaya!")
                    activeProfileTarget = null
                },
                onReportUser = { user, reason ->
                    toastMsg = if (isHindi) "रिपोर्ट दर्ज की गई: $reason (${user.userName})" else "Report submitted: $reason (${user.userName})"
                }
            )
        }

        if (showFullProfileScreen) {
            BackHandler { showFullProfileScreen = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(92f)
            ) {
                MeProfileHubScreen(
                    isHindi = isHindi,
                    playerName = myName,
                    onSetLanguage = {},
                    onLogout = {
                        showFullProfileScreen = false
                        onBack()
                    },
                    onBack = { showFullProfileScreen = false }
                )
            }
        }

        if (showEditProfileScreen) {
            val savedProfile by UserProfileStore.observe(context).collectAsState()
            EditProfileScreen(
                isHindi = isHindi,
                initialProfile = savedProfile,
                onBack = { showEditProfileScreen = false },
                onSaved = { updated ->
                    showEditProfileScreen = false
                    val sIdx = seats.indexOfFirst {
                        UserProfileStore.isSelfUser(it.occupantName.orEmpty(), myName, updated.nickname)
                    }
                    if (sIdx >= 0) {
                        seats[sIdx] = seats[sIdx].copy(
                            occupantName = updated.nickname,
                            avatarRes = updated.avatarRes
                        )
                    }
                    toastMsg = if (isHindi) "प्रोफाइल सेव हो गई!" else "Profile saved!"
                }
            )
        }

        if (showHeartTaskSheet) {
            ChatRoomHeartTaskSheet(
                heartPoints = heartPoints,
                hammerCount = hammerCount,
                diamondsGiftedToday = diamondsGiftedToday,
                isFollowingHost = isFollowingHost,
                isHindi = isHindi,
                onDismiss = { showHeartTaskSheet = false },
                onSendGift = {
                    showHeartTaskSheet = false
                    giftSheetInitialTab = 0
                    showGiftSheet = true
                },
                onClaimHeartPoints = { pts, notice ->
                    heartPoints += pts
                    toastMsg = notice
                    sendChatMessage(notice, isGift = true)
                },
                onEarnHammer = { notice ->
                    hammerCount += 1
                    toastMsg = notice
                    sendChatMessage(notice, isGift = true)
                },
                onSmashEgg = {
                    if (hammerCount > 0) {
                        hammerCount -= 1
                        heartPoints += 150
                        ClubRoomDemoWallet.coins += 200
                        toastMsg = if (isHindi) "अंडा टूटा! +200 कॉइन और +150 हार्ट मिले!" else "Egg smashed! +200 Coins & +150 Heart!"
                        sendChatMessage("$myName ne golden egg toda aur +200 Coins jeete!", isGift = true)
                    } else {
                        toastMsg = if (isHindi) "पहले हैमर टास्क पूरा करके हैमर पाएं!" else "Complete Hammer Task first to earn hammers!"
                    }
                }
            )
        }

        if (showEmojiBar) {
            FullEmojiStickerPanelSheet(
                isHindi = isHindi,
                senderName = myName,
                isOwner = canManageThemes,
                draftMessage = draftMessage,
                onDraftChange = { draftMessage = it },
                onSendMessage = { msg -> sendChatMessage(msg) },
                onSendGift = { gift, targetSeat ->
                    val chatMsg = "$myName ने ${gift.name} सीट क्र.$targetSeat को भेजा!"
                    sendChatMessage(chatMsg, isGift = true)
                    showEmojiBar = false
                    activeGiftShow = ActiveGiftShow(
                        id = System.currentTimeMillis(),
                        gift = gift,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                },
                onDismiss = { showEmojiBar = false },
                onOpenGiftPack = { showDailyPackDialog = true },
                onJoinRoom = { isFollowingHost = true },
                onSendBigSticker = { emoji, label, drawableRes ->
                    chatLines.add(
                        PartyChatLine(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerEmoji = emoji.ifBlank { null },
                            stickerResId = drawableRes
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = emoji,
                        label = label,
                        senderName = myName,
                        drawableRes = drawableRes
                    )
                    showEmojiBar = false
                },
                onSendEmoji = { emoji, label, isVip ->
                    chatLines.add(
                        PartyChatLine(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerEmoji = emoji.ifBlank { null },
                            isVipEmoji = isVip
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = emoji,
                        label = label,
                        senderName = myName,
                        isVip = isVip
                    )
                    showEmojiBar = false
                },
                onSendGifEmoji = { gifPath, label ->
                    chatLines.add(
                        PartyChatLine(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerGifPath = gifPath
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = "",
                        label = label,
                        senderName = myName,
                        gifFilePath = gifPath
                    )
                    showEmojiBar = false
                }
            )
        }

        if (showPunjabHub) {
            PunjabClubAllInOneHubScreen(
                displayName = myName,
                onBack = { showPunjabHub = false },
                canManageThemes = canManageThemes,
                onCustomThemeChanged = { item ->
                    if (!canManageThemes) return@PunjabClubAllInOneHubScreen
                    activeCustomTheme = item
                    ThemeAdminAccess.saveActiveCustomTheme(context, roomThemeKey, item)
                    if (item != null) {
                        isCrazyPkActive = false
                        if (savedCustomThemes.none { it.id == item.id }) {
                            savedCustomThemes.add(0, item)
                            ThemeAdminAccess.saveSavedCustomThemes(context, roomThemeKey, savedCustomThemes)
                        }
                    }
                }
            )
        }

        if (showTripleStarGame) {
            TripleStarDiamondGameOverlay(
                onClose = { showTripleStarGame = false },
                onBigWin = { winAmount, mult ->
                    sendChatMessage(
                        "$myName ne TRIPLE STAR DIAMOND me ${mult}X (+${TripleStarDiamondEngine.formatCoins(winAmount)} Free Coins) jeeta!",
                        isGift = true
                    )
                }
            )
        }

        val switchRoomGame: (RoomMiniGame) -> Unit = { target ->
            showLudoGame = (target == RoomMiniGame.LUDO_LORD)
            showZooJackpotGame = (target == RoomMiniGame.ZOO_JACKPOT)
            showGreedyProGame = (target == RoomMiniGame.GREEDY_PRO)
            showCatOrDogGame = (target == RoomMiniGame.CAT_OR_DOG)
            showAnimalPopGame = (target == RoomMiniGame.ANIMAL_POP)
            showMagicLampGame = (target == RoomMiniGame.MAGIC_LAMP)
            showCrazyZooGame = (target == RoomMiniGame.CRAZY_ZOO)
            showTripleStarGame = (target == RoomMiniGame.TRIPLE_STAR)
        }

        if (showLudoGame) {
            LudoLordOverlayScreen(
                playerName = myName,
                isHindi = isHindi,
                dockedInRoom = true,
                onClose = { showLudoGame = false },
                onSwitchGame = switchRoomGame,
                onWinReward = { winAmount ->
                    sendChatMessage(
                        "$myName ne LUDO LORD me Jeet Haasil Ki! +${TripleStarDiamondEngine.formatCoins(winAmount.toLong())} Coins!",
                        isGift = true
                    )
                }
            )
        }

        if (showCrazyZooGame) {
            CrazyZooGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showCrazyZooGame = false },
                onSwitchGame = switchRoomGame,
                onRoundWin = { winAmount, winner ->
                    sendChatMessage(
                        "$myName ne CRAZY ZOO me ${winner.label} par +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showMagicLampGame) {
            MagicLampGameOverlay(
                dockedInRoom = true,
                onClose = { showMagicLampGame = false },
                onSwitchGame = switchRoomGame,
                onBigWin = { winAmount ->
                    sendChatMessage(
                        "$myName ne MAGIC LAMP me +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showAnimalPopGame) {
            AnimalPopGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showAnimalPopGame = false },
                onSwitchGame = switchRoomGame,
                onBigWin = { winAmount ->
                    sendChatMessage(
                        "$myName ne ANIMAL POP me +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showCatOrDogGame) {
            CatOrDogGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showCatOrDogGame = false },
                onSwitchGame = switchRoomGame,
                onRoundWin = { winAmount, winningSide ->
                    sendChatMessage(
                        "$myName ne CAT or DOG me ${winningSide.label} par +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showGreedyProGame) {
            GreedyProGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showGreedyProGame = false },
                onSwitchGame = switchRoomGame,
                onRoundWin = { winAmount, winningFood ->
                    sendChatMessage(
                        "$myName ne GREEDY PRO me ${winningFood.label} par +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showZooJackpotGame) {
            ZooJackpotGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showZooJackpotGame = false },
                onSwitchGame = switchRoomGame,
                onBigWin = { winAmount ->
                    sendChatMessage(
                        "$myName ne ZOO JACKPOT me +${TripleStarDiamondEngine.formatCoins(winAmount)} Free Diamonds jeeta!",
                        isGift = true
                    )
                }
            )
        }

        if (showSheepPuzzlesGame) {
            SheepPuzzlesChatRoomScreen(
                isHindi = isHindi,
                playerName = myName,
                coins = ClubRoomDemoWallet.coins.toInt(),
                onBack = { showSheepPuzzlesGame = false }
            )
        }

        // Live Room Music Indicator Pill when playing with bar minimized
        if (musicController.isPlaying && !showMusicPlayerBar && !showMusicPlaylistScreen && !showAddMusicScreen) {
            val activeTitle = musicController.currentTrack?.title ?: "Room Music"
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topInset + 54.dp, end = 12.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xD910B981))
                    .border(1.dp, PureWhite.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                    .clickable { showMusicPlayerBar = true }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("party_live_music_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = activeTitle,
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(105.dp)
                )
            }
        }

        // Bottom Room Music Player Overlay
        if (showMusicPlayerBar && !showMusicPlaylistScreen && !showAddMusicScreen) {
            RoomMusicBottomBar(
                controller = musicController,
                onDismiss = { showMusicPlayerBar = false },
                onOpenPlaylist = { showMusicPlaylistScreen = true },
                onOpenAddMusic = { showAddMusicScreen = true }
            )
        }

        // Green Full-Screen Playlist Screen
        if (showMusicPlaylistScreen && !showAddMusicScreen) {
            RoomMusicPlaylistScreen(
                controller = musicController,
                onBack = { showMusicPlaylistScreen = false },
                onOpenAddMusic = { showAddMusicScreen = true }
            )
        }

        // Green Full-Screen Add Music Phone Scanner Screen
        if (showAddMusicScreen) {
            RoomAddMusicScreen(
                controller = musicController,
                onBack = { showAddMusicScreen = false },
                onTracksAdded = { added ->
                    showAddMusicScreen = false
                    showMusicPlaylistScreen = true
                    if (added.isNotEmpty()) {
                        sendChatMessage("$myName ने रूम प्लेलिस्ट में ${added.size} गाना जोड़ा — सब सुन सकते हैं!", isGift = true)
                    }
                }
            )
        }
    }
}

@Composable
private fun OverlayModal(
    onDismiss: () -> Unit,
    center: Boolean,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss),
        contentAlignment = if (center) Alignment.Center else Alignment.BottomCenter
    ) {
        Surface(
            shape = if (center) RoundedCornerShape(20.dp) else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color(0xFF2B180C),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (center) Modifier.padding(horizontal = 24.dp) else Modifier)
                .clickable(enabled = false) {}
        ) {
            content()
        }
    }
}

@Composable
private fun SeatTile(
    seat: SeatSlot,
    isHost: Boolean,
    isHindi: Boolean,
    circleSize: androidx.compose.ui.unit.Dp = 56.dp,
    bigSticker: ActiveBigSticker? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seatCircleBg = Color.Black.copy(alpha = 0.36f)
    val seatCircleBorder = when (seat.number) {
        1 -> Color(0xFFFACC15).copy(alpha = 0.85f)
        else -> Color.White.copy(alpha = 0.32f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 1.dp)
            .testTag("party_seat_${seat.number}")
    ) {
        Box(
            modifier = Modifier.size(circleSize + 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (seat.occupantName != null && seat.avatarRes != null) {
                Image(
                    painter = painterResource(id = seat.avatarRes),
                    contentDescription = seat.occupantName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .border(2.5.dp, Color(0xFFFACC15), CircleShape)
                )
                if (seat.isMuted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .border(1.5.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MicOff,
                            contentDescription = "Muted",
                            tint = PureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            } else if (seat.isLocked) {
                Box(
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(seatCircleBg)
                        .border(1.8.dp, PureWhite.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = PureWhite.copy(alpha = 0.88f),
                        modifier = Modifier.size(circleSize * 0.48f)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(seatCircleBg)
                        .border(1.8.dp, seatCircleBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Open seat",
                        tint = PureWhite.copy(alpha = 0.90f),
                        modifier = Modifier.size(circleSize * 0.52f)
                    )
                }
            }
            if (bigSticker != null) {
                SeatDpBigStickerOverlay(sticker = bigSticker)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (isHost && seat.occupantName != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = PureWhite, modifier = Modifier.size(10.dp))
                }
                Text(
                    text = seat.occupantName,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = seat.occupantName ?: "NO.${seat.number}",
                color = PureWhite.copy(alpha = 0.96f),
                fontFamily = brandFontFamily(isHindi),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (seat.occupantName != null && !seat.occupantId.isNullOrBlank()) {
            Text(
                text = "ID: ${seat.occupantId}",
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("party_seat_id_${seat.number}")
            )
        }
    }
}

@Composable
private fun TopCircleAction(
    icon: ImageVector,
    desc: String,
    testTag: String,
    flipHorizontal: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(TopPillBg)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = PureWhite,
            modifier = Modifier
                .size(20.dp)
                .then(
                    if (flipHorizontal) {
                        androidx.compose.ui.Modifier.graphicsLayer { scaleX = -1f }
                    } else {
                        Modifier
                    }
                )
        )
    }
}
