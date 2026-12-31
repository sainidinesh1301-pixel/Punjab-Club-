package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlossyDieCanvas
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.LudoPawnCanvas
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class FlyingReactionEvent(
    val id: Long,
    val throwable: LudoLordThrowable,
    val targetSeat: Int,
    val label: String
)

/**
 * Single unified Ludo Lord experience launched identically from BOTH:
 * 1) Outside Hot Games
 * 2) Inside Room 4-Dots gameplay tools
 */
@Composable
fun LudoLordOverlayScreen(
    playerName: String,
    isHindi: Boolean,
    dockedInRoom: Boolean = false,
    onClose: () -> Unit,
    onSwitchGame: ((RoomMiniGame) -> Unit)? = null,
    onWinReward: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfile by UserProfileStore.observe(context).collectAsState()
    val myUserId = userProfile.userId.ifBlank { OWNER_USER_ID }
    val myDisplayName = userProfile.nickname.ifBlank { playerName.ifBlank { "P R Saini" } }
    val savedFriends by IdInviteStore.observeFriends(context).collectAsState()

    LaunchedEffect(myDisplayName, myUserId, userProfile.avatarRes) {
        LudoLordStore.ensureLoaded(context, myDisplayName, myUserId, userProfile.avatarRes)
    }

    val ludoState by LudoLordStore.stateFlow.collectAsState()
    var activeMatch by remember { mutableStateOf<LudoLordMatchState?>(null) }
    var localPlayerCount by remember { mutableIntStateOf(4) }

    var showLuckyWheel by remember { mutableStateOf(false) }
    var showTasks by remember { mutableStateOf(false) }
    var showCustomizeTab by remember { mutableStateOf<Int?>(null) }
    var showTeamUp by remember { mutableStateOf(false) }
    var bannerToast by remember { mutableStateOf<String?>(null) }
    var soundMuted by remember { mutableStateOf(LudoLordSoundEngine.isMuted) }

    LaunchedEffect(bannerToast) {
        if (bannerToast != null) {
            delay(2500L)
            bannerToast = null
        }
    }

    fun startLudoMatch(mode: LudoLordPlayMode) {
        LudoLordStore.incrementTaskProgress(context, "play_match")
        activeMatch = LudoLordRules.createMatch(
            playMode = mode,
            teamFormat = ludoState.teamFormat,
            localPlayerCount = localPlayerCount
        )
    }

    BackHandler(onBack = {
        when {
            showLuckyWheel -> showLuckyWheel = false
            showTasks -> showTasks = false
            showCustomizeTab != null -> showCustomizeTab = null
            showTeamUp -> showTeamUp = false
            activeMatch != null -> activeMatch = null
            else -> onClose()
        }
    })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1244), Color(0xFF131D66), Color(0xFF070D33))
                )
            )
            .zIndex(50f)
            .testTag("ludo_lord_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            if (dockedInRoom && onSwitchGame != null) {
                RoomMiniGameSwitcherBar(
                    activeGame = RoomMiniGame.LUDO_LORD,
                    onSelectGame = onSwitchGame
                )
            }

            // Unified Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B144A).copy(alpha = 0.92f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeMatch != null) {
                        IconButton(
                            onClick = { activeMatch = null },
                            modifier = Modifier.testTag("ludo_lord_back_to_hub")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ludo_lord_icon_1798363882632),
                            contentDescription = "Ludo Lord",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.5.dp, ClubYellow, RoundedCornerShape(10.dp))
                        )
                    }
                    Column {
                        Text(
                            text = "LUDO LORD",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = activeMatch?.let { "${it.playMode.title} • ${it.teamFormat.label}" }
                                ?: "ID: $myUserId",
                            color = Color(0xFFBFD2FF),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            soundMuted = !soundMuted
                            LudoLordSoundEngine.isMuted = soundMuted
                        },
                        modifier = Modifier.testTag("ludo_lord_sound_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (soundMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (soundMuted) "Unmute Sound" else "Mute Sound",
                            tint = if (soundMuted) Color(0xFF94A3B8) else ClubYellow
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFF1A2980))
                            .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("ludo_lord_coins_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldCoinIcon(size = 16.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${ClubRoomDemoWallet.coins}",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("ludo_lord_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Ludo Lord", tint = PureWhite)
                    }
                }
            }

            val currentMatch = activeMatch
            if (currentMatch == null) {
                LudoLordLobbyHub(
                    state = ludoState,
                    isHindi = isHindi,
                    localPlayerCount = localPlayerCount,
                    onSelectLocalPlayerCount = { localPlayerCount = it },
                    onStartMode = ::startLudoMatch,
                    onOpenLuckyWheel = { showLuckyWheel = true },
                    onOpenTasks = { showTasks = true },
                    onOpenCustomize = { tab -> showCustomizeTab = tab },
                    onOpenTeamUp = { showTeamUp = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LudoLordActiveBoardView(
                    state = ludoState,
                    match = currentMatch,
                    onUpdateMatch = { activeMatch = it },
                    onBackToHub = { activeMatch = null },
                    onOpenLuckyWheel = { showLuckyWheel = true },
                    onOpenTasks = { showTasks = true },
                    onOpenCustomize = { showCustomizeTab = 0 },
                    onOpenTeamUp = { showTeamUp = true },
                    onFeedback = { bannerToast = it },
                    onWinReward = onWinReward,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AnimatedVisibility(
            visible = bannerToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 58.dp, start = 16.dp, end = 16.dp)
                .zIndex(90f)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF0A1A6E).copy(alpha = 0.96f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = bannerToast.orEmpty(),
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showLuckyWheel) {
        LudoLordLuckyWheelDialog(
            state = ludoState,
            onDismiss = { showLuckyWheel = false },
            onFeedback = { bannerToast = it }
        )
    }
    if (showTasks) {
        LudoLordTasksDialog(
            state = ludoState,
            onDismiss = { showTasks = false },
            onFeedback = { bannerToast = it }
        )
    }
    if (showCustomizeTab != null) {
        LudoLordCustomizeDialog(
            state = ludoState,
            initialTab = showCustomizeTab ?: 0,
            onDismiss = { showCustomizeTab = null },
            onFeedback = { bannerToast = it }
        )
    }
    if (showTeamUp) {
        LudoLordTeamUpDialog(
            state = ludoState,
            savedFriends = savedFriends,
            myUserId = myUserId,
            myName = myDisplayName,
            onDismiss = { showTeamUp = false },
            onStartMatch = { mode -> startLudoMatch(mode) },
            onFeedback = { bannerToast = it }
        )
    }
}

@Composable
private fun LudoLordLobbyHub(
    state: LudoLordState,
    isHindi: Boolean,
    localPlayerCount: Int,
    onSelectLocalPlayerCount: (Int) -> Unit,
    onStartMode: (LudoLordPlayMode) -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCustomize: (Int) -> Unit,
    onOpenTeamUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ludo_lord_banner_1798363882004)
    } else {
        null
    }
    val claimableCount = LudoLordStore.claimableTasksCount(state)
    val equippedPawn = LudoLordCatalog.findPawn(state.equippedPawnId)
    val equippedDice = LudoLordCatalog.findDice(state.equippedDiceId)
    val equippedBoard = LudoLordCatalog.findBoard(state.equippedBoardId)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Green FOLLOW button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF22C55E))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .clickable { onOpenTeamUp() }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("ludo_green_follow_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = null, tint = ClubYellow, modifier = Modifier.size(16.dp))
                    Text("+ FOLLOW", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }

        // Ludo Lord Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shadow(10.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .border(2.dp, ClubYellow, RoundedCornerShape(22.dp))
        ) {
            AsyncImage(
                model = R.drawable.ludo_lord_banner_1798363882004,
                contentDescription = "Ludo Lord Royal Banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ROYAL LUDO LORD",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        text = if (isHindi) "ऑनलाइन • लोकल • कंप्यूटर • टीम अप" else "Online • Local • Computer • Team Up",
                        color = PureWhite,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF22C55E))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("32,450 LIVE", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
                }
            }
        }

        // Quick Action Row: Lucky Wheel | Tasks | Team Up Invite
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HubFeatureButton(
                title = "Lucky Wheel",
                subtitle = if (state.freeWheelSpinsLeft > 0) "${state.freeWheelSpinsLeft} Free" else "Spin Now",
                icon = Icons.Rounded.AutoAwesome,
                topColor = Color(0xFFF59E0B),
                bottomColor = Color(0xFFD97706),
                badgeText = if (state.freeWheelSpinsLeft > 0) "${state.freeWheelSpinsLeft}" else null,
                testTag = "ludo_lord_lucky_wheel_btn",
                onClick = onOpenLuckyWheel,
                modifier = Modifier.weight(1f)
            )
            HubFeatureButton(
                title = "Tasks",
                subtitle = if (claimableCount > 0) "$claimableCount Claim!" else "Earn Coins",
                icon = Icons.Rounded.TaskAlt,
                topColor = Color(0xFF10B981),
                bottomColor = Color(0xFF047857),
                badgeText = if (claimableCount > 0) "$claimableCount" else null,
                testTag = "ludo_lord_tasks_btn",
                onClick = onOpenTasks,
                modifier = Modifier.weight(1f)
            )
            HubFeatureButton(
                title = "Team Up",
                subtitle = "Invite Friends",
                icon = Icons.Rounded.Group,
                topColor = Color(0xFFEC4899),
                bottomColor = Color(0xFFBE185D),
                badgeText = null,
                testTag = "ludo_lord_team_up_btn",
                onClick = onOpenTeamUp,
                modifier = Modifier.weight(1f)
            )
        }

        // 3 Core Play Modes: ONLINE | LOCAL | COMPUTER
        Text(
            text = if (isHindi) "गेम मोड चुनें" else "SELECT GAME MODE",
            color = ClubYellow,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )

        ModeLaunchCard(
            title = "ONLINE",
            subtitle = "Play 4P Classic or 2v2 Team Up • Win +500 Coins",
            icon = Icons.Rounded.Public,
            gradientColors = listOf(Color(0xFF2563EB), Color(0xFF1E3A8A)),
            badge = "LIVE",
            testTag = "ludo_lord_mode_online",
            onClick = { onStartMode(LudoLordPlayMode.ONLINE) }
        )

        // LOCAL with 2P / 3P / 4P selector right inside card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4C1D95))))
                .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .clickable { onStartMode(LudoLordPlayMode.LOCAL) }
                .padding(14.dp)
                .testTag("ludo_lord_mode_local"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.People, contentDescription = "LOCAL", tint = ClubYellow, modifier = Modifier.size(26.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("LOCAL", color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    Text("Pass & Play with friends on 1 phone", color = Color(0xFFE9D5FF), fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(ClubYellow)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("PLAY", color = InkBlack, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4).forEach { count ->
                    val selected = localPlayerCount == count
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (selected) ClubYellow else Color.Black.copy(alpha = 0.25f))
                            .clickable { onSelectLocalPlayerCount(count) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("ludo_lord_local_${count}p"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${count}P Local",
                            color = if (selected) InkBlack else PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }

        ModeLaunchCard(
            title = "COMPUTER",
            subtitle = "Play offline vs Smart AI • Win +300 Coins",
            icon = Icons.Rounded.Computer,
            gradientColors = listOf(Color(0xFF059669), Color(0xFF065F46)),
            badge = "AI",
            testTag = "ludo_lord_mode_computer",
            onClick = { onStartMode(LudoLordPlayMode.COMPUTER) }
        )

        // Pawns, Dices, Boards Customization Shelf
        Text(
            text = "PAWNS • DICES • BOARDS",
            color = ClubYellow,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CustomizeQuickCard(
                label = "Pawns",
                activeName = equippedPawn.name,
                testTag = "ludo_lord_open_pawns",
                onClick = { onOpenCustomize(0) },
                preview = { LudoPawnCanvas(color = equippedPawn.accent, style = equippedPawn.style, size = 34.dp) },
                modifier = Modifier.weight(1f)
            )
            CustomizeQuickCard(
                label = "Dices",
                activeName = equippedDice.name,
                testTag = "ludo_lord_open_dices",
                onClick = { onOpenCustomize(1) },
                preview = {
                    GlossyDieCanvas(
                        value = 6,
                        size = 34.dp,
                        baseTopColor = equippedDice.topColor,
                        baseBottomColor = equippedDice.bottomColor,
                        borderColor = equippedDice.borderColor,
                        pipColor = equippedDice.pipColor
                    )
                },
                modifier = Modifier.weight(1f)
            )
            CustomizeQuickCard(
                label = "Boards",
                activeName = equippedBoard.name,
                testTag = "ludo_lord_open_boards",
                onClick = { onOpenCustomize(2) },
                preview = {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(equippedBoard.trackBg)
                            .border(2.dp, equippedBoard.frameColor, RoundedCornerShape(8.dp))
                            .padding(3.dp)
                    ) {
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(Modifier.weight(1f).fillMaxSize().background(equippedBoard.redColor))
                            Box(Modifier.weight(1f).fillMaxSize().background(equippedBoard.blueColor))
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Interactive Throwables Preview Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF15206A))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tap Opponent DP -> Emoji Gift Box",
                    color = ClubYellow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "Gulab • Safed Ketli Chai • Tamatar • Chappal (25 Coins 1st time/ID)",
                    color = Color(0xFFD5E1FF),
                    fontSize = 10.5.sp
                )
            }
            Text(
                text = "🌹☕🍅🩴",
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun HubFeatureButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    badgeText: String?,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = PureWhite, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = PureWhite.copy(alpha = 0.9f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color(0xFFFF1744))
                    .border(1.dp, PureWhite, CircleShape)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(badgeText, color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun ModeLaunchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    badge: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = ClubYellow, modifier = Modifier.size(26.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFFFF1744))
                        .padding(horizontal = 7.dp, vertical = 1.dp)
                ) {
                    Text(badge, color = PureWhite, fontWeight = FontWeight.Black, fontSize = 9.sp)
                }
            }
            Text(subtitle, color = PureWhite.copy(alpha = 0.88f), fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(ClubYellow)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("PLAY", color = InkBlack, fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CustomizeQuickCard(
    label: String,
    activeName: String,
    testTag: String,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF15226D))
            .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        preview()
        Text(label, color = PureWhite, fontWeight = FontWeight.Black, fontSize = 12.sp)
        Text(
            text = activeName,
            color = ClubYellow,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LudoLordActiveBoardView(
    state: LudoLordState,
    match: LudoLordMatchState,
    onUpdateMatch: (LudoLordMatchState) -> Unit,
    onBackToHub: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenTeamUp: () -> Unit,
    onFeedback: (String) -> Unit,
    onWinReward: ((Int) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val seats = state.teamSeats
    val boardTheme = LudoLordCatalog.findBoard(state.equippedBoardId)
    val pawnTheme = LudoLordCatalog.findPawn(state.equippedPawnId)
    val diceTheme = LudoLordCatalog.findDice(state.equippedDiceId)

    // Selected target & DP-triggered Emoji Gift Box popup
    val opponentSeats = remember(match.activeSeats, seats) {
        match.activeSeats.filter { it != 0 }.mapNotNull { idx -> seats.getOrNull(idx) }
    }
    var selectedTargetSeatIndex by remember(match.activeSeats) {
        mutableIntStateOf(opponentSeats.firstOrNull()?.seatIndex ?: 1)
    }
    var giftBoxTargetSeat by remember { mutableStateOf<Int?>(null) }

    // Window coordinates for root container and each seat's DP circle so flying gifts land dead-center on their DP
    var rootOffsetInWindow by remember { mutableStateOf(Offset.Zero) }
    val seatWindowCenters = remember { mutableStateMapOf<Int, Offset>() }

    // Flying projectile + impact animation state
    var activeFlyingReaction by remember { mutableStateOf<FlyingReactionEvent?>(null) }
    val flyProgress = remember { Animatable(0f) }

    fun sendGiftToSeat(throwable: LudoLordThrowable, targetSeatGuest: LudoLordSeatGuest) {
        selectedTargetSeatIndex = targetSeatGuest.seatIndex
        val outcome = LudoLordStore.throwReaction(
            context = context,
            targetId = targetSeatGuest.userId,
            targetName = targetSeatGuest.name,
            throwable = throwable
        )
        onFeedback(outcome.message)
        if (outcome.success) {
            giftBoxTargetSeat = null
            LudoLordSoundEngine.playGiftSound(throwable)
            activeFlyingReaction = FlyingReactionEvent(
                id = System.currentTimeMillis(),
                throwable = throwable,
                targetSeat = targetSeatGuest.seatIndex,
                label = outcome.message
            )
            scope.launch {
                flyProgress.snapTo(0f)
                flyProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1350, easing = LinearEasing)
                )
                activeFlyingReaction = null
            }
        }
    }

    // Track reward once on match finish
    var rewardGranted by remember(match.winnerLabel) { mutableStateOf(false) }
    LaunchedEffect(match.winnerLabel) {
        if (match.winnerLabel != null && !rewardGranted) {
            rewardGranted = true
            LudoLordStore.incrementTaskProgress(context, "win_match")
            val youWon = match.winnerLabel.contains("You", ignoreCase = true) ||
                match.winnerLabel.contains(seats[0].name, ignoreCase = true)
            if (youWon) {
                ClubRoomDemoWallet.coins += match.matchRewardCoins
                ClubRoomDemoWallet.persist()
                onWinReward?.invoke(match.matchRewardCoins)
            }
        }
    }

    // Auto AI turn for COMPUTER / ONLINE non-human seats
    LaunchedEffect(match.currentTurnSeat, match.awaitingRoll, match.awaitingMoveSelection, match.winnerLabel) {
        if (match.winnerLabel != null) return@LaunchedEffect
        if (match.currentTurnSeat in match.humanSeats) return@LaunchedEffect

        if (match.awaitingRoll) {
            delay(650L)
            LudoLordSoundEngine.playDiceRollSound()
            val (afterRoll, _) = LudoLordRules.rollDiceForTurn(match, seats)
            onUpdateMatch(afterRoll)
        } else if (match.awaitingMoveSelection) {
            delay(600L)
            val chosenToken = LudoLordRules.chooseAiToken(match)
            if (chosenToken >= 0) {
                val outcome = LudoLordRules.applyTokenMove(match, chosenToken, seats)
                if (outcome.capturedEnemy) {
                    LudoLordSoundEngine.playCaptureSound()
                } else if (outcome.reachedHome) {
                    LudoLordSoundEngine.playHomeSound()
                }
                onUpdateMatch(outcome.nextState)
            }
        }
    }

    fun performHumanRoll() {
        if (match.winnerLabel != null || !match.awaitingRoll || match.currentTurnSeat !in match.humanSeats) return
        LudoLordSoundEngine.playDiceRollSound()
        val (afterRoll, rolledSix) = LudoLordRules.rollDiceForTurn(match, seats)
        if (rolledSix) {
            LudoLordStore.incrementTaskProgress(context, "roll_six")
        }
        onUpdateMatch(afterRoll)
    }

    fun performHumanTokenTap(seat: Int, tokenIdx: Int) {
        if (match.winnerLabel != null || !match.awaitingMoveSelection || seat != match.currentTurnSeat) return
        if (seat !in match.humanSeats || tokenIdx !in match.movableTokenIndices) return
        val outcome = LudoLordRules.applyTokenMove(match, tokenIdx, seats)
        if (outcome.capturedEnemy) {
            LudoLordSoundEngine.playCaptureSound()
            LudoLordStore.incrementTaskProgress(context, "capture_pawn")
        } else if (outcome.reachedHome) {
            LudoLordSoundEngine.playHomeSound()
        }
        onUpdateMatch(outcome.nextState)
    }

    val pulseTransition = rememberInfiniteTransition(label = "movable_pawn_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(460), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOffsetInWindow = coords.positionInWindow()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Quick Utility Bar inside active game (Lucky Wheel, Tasks, Pawns/Dices/Boards, Team Up)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickToolPill("Lucky Wheel", Icons.Rounded.AutoAwesome, "board_lucky_wheel_btn", onOpenLuckyWheel)
                QuickToolPill("Tasks", Icons.Rounded.TaskAlt, "board_tasks_btn", onOpenTasks)
                QuickToolPill("Pawns/Dice/Board", Icons.Rounded.Palette, "board_customize_btn", onOpenCustomize)
                QuickToolPill("Team Up", Icons.Rounded.Group, "board_team_up_btn", onOpenTeamUp)
            }

            // Top Seats: Seat 1 (Red) & Seat 2 (Green) — Tap DP to open Emoji Gift Box!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SeatCornerCard(
                    guest = seats[1],
                    seatColor = boardTheme.redColor,
                    isActiveTurn = match.currentTurnSeat == 1,
                    isTargeted = selectedTargetSeatIndex == 1,
                    enabled = 1 in match.activeSeats,
                    onAvatarWindowCenterChanged = { seatWindowCenters[1] = it },
                    onSelectTarget = {
                        selectedTargetSeatIndex = 1
                        giftBoxTargetSeat = 1
                    },
                    testTag = "ludo_seat_dp_1",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                SeatCornerCard(
                    guest = seats[2],
                    seatColor = boardTheme.greenColor,
                    isActiveTurn = match.currentTurnSeat == 2,
                    isTargeted = selectedTargetSeatIndex == 2,
                    enabled = 2 in match.activeSeats,
                    onAvatarWindowCenterChanged = { seatWindowCenters[2] = it },
                    onSelectTarget = {
                        selectedTargetSeatIndex = 2
                        giftBoxTargetSeat = 2
                    },
                    testTag = "ludo_seat_dp_2",
                    modifier = Modifier.weight(1f)
                )
            }

            // 15x15 Playable Ludo Board with Pawns
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(10.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(boardTheme.frameColor)
                    .border(3.dp, ClubYellow, RoundedCornerShape(18.dp))
                    .padding(5.dp)
            ) {
                val boardPxSize = maxWidth
                val cellDp = boardPxSize / 15f

                // Static 15x15 Ludo Board Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellW = size.width / 15f
                    val cellH = size.height / 15f

                    // Track base
                    drawRect(boardTheme.trackBg, Offset.Zero, size)

                    // Draw 15x15 grid lines
                    for (i in 0..15) {
                        drawLine(boardTheme.trackLine, Offset(i * cellW, 0f), Offset(i * cellW, size.height), strokeWidth = 1.4f)
                        drawLine(boardTheme.trackLine, Offset(0f, i * cellH), Offset(size.width, i * cellH), strokeWidth = 1.4f)
                    }

                    // 4 Home Columns + Start Squares
                    for (c in 1..5) drawRect(boardTheme.redColor.copy(alpha = 0.85f), Offset(c * cellW, 7 * cellH), Size(cellW, cellH))
                    drawRect(boardTheme.redColor, Offset(1 * cellW, 6 * cellH), Size(cellW, cellH))

                    for (r in 1..5) drawRect(boardTheme.greenColor.copy(alpha = 0.85f), Offset(7 * cellW, r * cellH), Size(cellW, cellH))
                    drawRect(boardTheme.greenColor, Offset(8 * cellW, 1 * cellH), Size(cellW, cellH))

                    for (c in 9..13) drawRect(boardTheme.yellowColor.copy(alpha = 0.85f), Offset(c * cellW, 7 * cellH), Size(cellW, cellH))
                    drawRect(boardTheme.yellowColor, Offset(13 * cellW, 8 * cellH), Size(cellW, cellH))

                    for (r in 9..13) drawRect(boardTheme.blueColor.copy(alpha = 0.85f), Offset(7 * cellW, r * cellH), Size(cellW, cellH))
                    drawRect(boardTheme.blueColor, Offset(6 * cellW, 13 * cellH), Size(cellW, cellH))

                    // Star safe squares
                    LudoLordBoardGeometry.starTrackIndices.forEach { idx ->
                        val (sc, sr) = LudoLordBoardGeometry.outerTrack[idx]
                        val cx = (sc + 0.5f) * cellW
                        val cy = (sr + 0.5f) * cellH
                        drawCircle(Color(0xFF94A3B8).copy(alpha = 0.35f), cellW * 0.34f, Offset(cx, cy))
                        drawCircle(ClubYellow, cellW * 0.18f, Offset(cx, cy))
                    }

                    // 4 Corner Yards (6x6 each)
                    fun drawYard(startCol: Int, startRow: Int, color: Color) {
                        val left = startCol * cellW
                        val top = startRow * cellH
                        drawRect(color, Offset(left, top), Size(6 * cellW, 6 * cellH))
                        drawRoundRect(
                            color = PureWhite.copy(alpha = 0.94f),
                            topLeft = Offset(left + cellW * 0.65f, top + cellH * 0.65f),
                            size = Size(cellW * 4.7f, cellH * 4.7f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                        )
                        listOf(1.8f to 1.8f, 4.2f to 1.8f, 1.8f to 4.2f, 4.2f to 4.2f).forEach { (dx, dy) ->
                            drawCircle(
                                color = color.copy(alpha = 0.32f),
                                radius = cellW * 0.56f,
                                center = Offset(left + dx * cellW, top + dy * cellH)
                            )
                            drawCircle(
                                color = color,
                                radius = cellW * 0.56f,
                                center = Offset(left + dx * cellW, top + dy * cellH),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                    drawYard(0, 0, boardTheme.redColor)
                    drawYard(9, 0, boardTheme.greenColor)
                    drawYard(9, 9, boardTheme.yellowColor)
                    drawYard(0, 9, boardTheme.blueColor)

                    // Center 3x3 Finish Triangles (6..8, 6..8)
                    val cx = 7.5f * cellW
                    val cy = 7.5f * cellH
                    val cl = 6f * cellW
                    val cr = 9f * cellW
                    val ct = 6f * cellH
                    val cb = 9f * cellH
                    drawPath(Path().apply { moveTo(cl, ct); lineTo(cx, cy); lineTo(cl, cb); close() }, boardTheme.redColor)
                    drawPath(Path().apply { moveTo(cl, ct); lineTo(cr, ct); lineTo(cx, cy); close() }, boardTheme.greenColor)
                    drawPath(Path().apply { moveTo(cr, ct); lineTo(cr, cb); lineTo(cx, cy); close() }, boardTheme.yellowColor)
                    drawPath(Path().apply { moveTo(cl, cb); lineTo(cr, cb); lineTo(cx, cy); close() }, boardTheme.blueColor)
                    drawCircle(ClubYellow, cellW * 0.42f, Offset(cx, cy))
                }

                // Render active Pawns across the board
                val seatColors = listOf(boardTheme.blueColor, boardTheme.redColor, boardTheme.greenColor, boardTheme.yellowColor)
                val pawnVisualSize = (cellDp * 1.15f).coerceAtLeast(18.dp)

                match.activeSeats.forEach { seatIdx ->
                    val color = seatColors[seatIdx]
                    for (tIdx in 0 until 4) {
                        val prog = match.tokenProgress[seatIdx][tIdx]
                        val gridPos = LudoLordBoardGeometry.tokenGridPosition(seatIdx, tIdx, prog)
                        val isMovable = match.awaitingMoveSelection &&
                            seatIdx == match.currentTurnSeat &&
                            seatIdx in match.humanSeats &&
                            tIdx in match.movableTokenIndices

                        val offsetX = cellDp * gridPos.x - pawnVisualSize / 2f
                        val offsetY = cellDp * gridPos.y - pawnVisualSize / 2f

                        Box(
                            modifier = Modifier
                                .offset(x = offsetX, y = offsetY)
                                .then(
                                    if (isMovable) {
                                        Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { performHumanTokenTap(seatIdx, tIdx) }
                                            .testTag("ludo_movable_pawn_${seatIdx}_$tIdx")
                                    } else {
                                        Modifier
                                    }
                                )
                                .size(pawnVisualSize)
                                .scale(if (isMovable) pulseScale else 1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isMovable) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .border(2.5.dp, ClubYellow, CircleShape)
                                        .background(ClubYellow.copy(alpha = 0.25f))
                                )
                            }
                            LudoPawnCanvas(
                                color = color,
                                style = pawnTheme.style,
                                size = pawnVisualSize * 0.92f
                            )
                        }
                    }
                }
            }

            // Bottom Seats + Interactive Dice & Roll Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeatCornerCard(
                    guest = seats[0],
                    seatColor = boardTheme.blueColor,
                    isActiveTurn = match.currentTurnSeat == 0,
                    isTargeted = false,
                    enabled = true,
                    onAvatarWindowCenterChanged = { seatWindowCenters[0] = it },
                    onSelectTarget = null,
                    testTag = "ludo_seat_dp_0",
                    modifier = Modifier.weight(1f)
                )

                // Center Dice Roll Pad
                val canHumanRoll = match.awaitingRoll && match.currentTurnSeat in match.humanSeats && match.winnerLabel == null
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (canHumanRoll) Color(0xFF1E3A8A) else Color(0xFF111827))
                        .border(2.dp, if (canHumanRoll) ClubYellow else Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                        .clickable(enabled = canHumanRoll) { performHumanRoll() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("ludo_lord_roll_dice_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyDieCanvas(
                        value = match.diceValue,
                        size = 42.dp,
                        baseTopColor = diceTheme.topColor,
                        baseBottomColor = diceTheme.bottomColor,
                        borderColor = diceTheme.borderColor,
                        pipColor = diceTheme.pipColor
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (canHumanRoll) "ROLL" else if (match.awaitingMoveSelection) "MOVE" else "WAIT",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "#${match.diceValue}",
                            color = PureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                SeatCornerCard(
                    guest = seats[3],
                    seatColor = boardTheme.yellowColor,
                    isActiveTurn = match.currentTurnSeat == 3,
                    isTargeted = selectedTargetSeatIndex == 3,
                    enabled = 3 in match.activeSeats,
                    onAvatarWindowCenterChanged = { seatWindowCenters[3] = it },
                    onSelectTarget = {
                        selectedTargetSeatIndex = 3
                        giftBoxTargetSeat = 3
                    },
                    testTag = "ludo_seat_dp_3",
                    modifier = Modifier.weight(1f)
                )
            }

            // Turn Status Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF172554))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = match.statusText,
                    color = ClubYellow,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Cross-Board DP-to-DP Flying Projectile + Custom DP Impact Overlay (Safed Ketli Chai / Gulab / Tamatar / Chappal)
        val fly = activeFlyingReaction
        if (fly != null) {
            val startCenter = seatWindowCenters[0]?.let { it - rootOffsetInWindow } ?: Offset(140f, 1180f)
            val endCenter = seatWindowCenters[fly.targetSeat]?.let { it - rootOffsetInWindow } ?: when (fly.targetSeat) {
                1 -> Offset(140f, 190f)
                2 -> Offset(760f, 190f)
                else -> Offset(760f, 1180f)
            }
            LudoGiftFlightAndDpImpactOverlay(
                throwable = fly.throwable,
                startCenter = startCenter,
                endCenter = endCenter,
                progress = flyProgress.value,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(70f)
            )
        }

        // White Floating Emoji Gift Box Popup when tapping another player's DP!
        val boxSeat = giftBoxTargetSeat
        if (boxSeat != null) {
            val boxGuest = seats.getOrNull(boxSeat)
            if (boxGuest != null) {
                LudoEmojiGiftBoxPopup(
                    target = boxGuest,
                    chappalCostForTarget = LudoLordStore.chappalCostForTarget(boxGuest.userId),
                    onSelectGift = { chosenGift -> sendGiftToSeat(chosenGift, boxGuest) },
                    onDismiss = { giftBoxTargetSeat = null }
                )
            }
        }
    }

    if (match.winnerLabel != null) {
        Dialog(onDismissRequest = {}) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ludo_lord_win_dialog"),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF10194E)
            ) {
                Column(
                    modifier = Modifier
                        .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Winner",
                        tint = ClubYellow,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = match.winnerLabel,
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "+${match.matchRewardCoins} Coins Reward!",
                        color = Color(0xFF4ADE80),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onBackToHub,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = PureWhite),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Ludo Hub", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                onUpdateMatch(
                                    LudoLordRules.createMatch(match.playMode, match.teamFormat, match.activeSeats.size)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Play Again", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolPill(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .background(Color(0xFF1E2D84))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = ClubYellow, modifier = Modifier.size(14.dp))
        Text(label, color = PureWhite, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun SeatCornerCard(
    guest: LudoLordSeatGuest,
    seatColor: Color,
    isActiveTurn: Boolean,
    isTargeted: Boolean,
    enabled: Boolean,
    onAvatarWindowCenterChanged: (Offset) -> Unit,
    onSelectTarget: (() -> Unit)?,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (!enabled) Color(0xFF0F172A).copy(alpha = 0.45f)
                else if (isActiveTurn) seatColor.copy(alpha = 0.28f)
                else Color(0xFF132066)
            )
            .border(
                width = when {
                    isActiveTurn -> 2.dp
                    isTargeted -> 1.8.dp
                    else -> 1.dp
                },
                color = when {
                    isActiveTurn -> ClubYellow
                    isTargeted -> Color(0xFF38BDF8)
                    else -> seatColor.copy(alpha = 0.55f)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .then(
                if (enabled && onSelectTarget != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onSelectTarget)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(34.dp)) {
            Image(
                painter = painterResource(guest.avatarRes),
                contentDescription = guest.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .border(2.dp, seatColor, CircleShape)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInWindow()
                        val sz = coords.size
                        onAvatarWindowCenterChanged(
                            Offset(
                                x = pos.x + sz.width / 2f,
                                y = pos.y + sz.height / 2f
                            )
                        )
                    }
            )
            if (enabled && onSelectTarget != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(ClubYellow)
                        .border(1.dp, InkBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎁", fontSize = 7.sp)
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (enabled) guest.name else "Empty",
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (enabled) {
                    if (onSelectTarget != null) "Tap DP • ${guest.userId}" else "ID:${guest.userId}"
                } else "-",
                color = if (isTargeted) Color(0xFF7DD3FC) else Color(0xFFBFD2FF),
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isActiveTurn) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Turn",
                tint = ClubYellow,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
