package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.max
import kotlin.random.Random

private val CARROM_SEVEN_SEATS = listOf(
    R.drawable.img_player_avatar_1797738287552,
    R.drawable.img_opponent_tiger_1797738288025,
    R.drawable.img_opponent_fox_1797738286452,
    R.drawable.img_khwaish_avatar_1797768513415,
    R.drawable.img_clay_luna_avatar_1797745380585,
    R.drawable.img_opponent_panda_1797738286384,
    R.drawable.img_punjab_club_sher_hero
)

@Composable
fun CarromPartyGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val pucks = remember { mutableStateListOf<CarromPuck>().apply { addAll(createInitialCarromPucks()) } }
    var physicsVersion by remember { mutableIntStateOf(0) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    var waitingForSettle by remember { mutableStateOf(false) }
    var shotPocketedCoin by remember { mutableStateOf(false) }
    var playerScore by remember { mutableIntStateOf(0) }
    var vavaScore by remember { mutableIntStateOf(0) }
    var queenOwner by remember { mutableStateOf<String?>(null) }
    var strikerBaselineX by remember { mutableFloatStateOf(0.50f) }
    var aimStart by remember { mutableStateOf<Offset?>(null) }
    var aimCurrent by remember { mutableStateOf<Offset?>(null) }
    var micOn by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(true) }
    var musicOn by remember { mutableStateOf(true) }
    var isFollowed by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showMessageDialog by remember { mutableStateOf(false) }
    var messageDraft by remember { mutableStateOf("") }
    var latestSender by remember { mutableStateOf("Vava") }
    var latestMessage by remember { mutableStateOf("Nice to meet you !") }
    var coolBurstVisible by remember { mutableStateOf(false) }
    var gameEnded by remember { mutableStateOf(false) }

    val inf = rememberInfiniteTransition(label = "carrom_float")
    val floatingPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "floatingPhase"
    )

    fun resetMatch() {
        pucks.clear()
        pucks.addAll(createInitialCarromPucks())
        playerScore = 0
        vavaScore = 0
        queenOwner = null
        isPlayerTurn = true
        waitingForSettle = false
        shotPocketedCoin = false
        strikerBaselineX = 0.50f
        aimStart = null
        aimCurrent = null
        gameEnded = false
        latestSender = "Vava"
        latestMessage = "Nice to meet you !"
    }

    fun placeStrikerForTurn(forPlayer: Boolean) {
        val striker = pucks.firstOrNull { it.kind == PuckKind.STRIKER } ?: return
        striker.pocketed = false
        striker.vx = 0f
        striker.vy = 0f
        striker.y = if (forPlayer) PLAYER_BASELINE_Y else BOT_BASELINE_Y
        striker.x = if (forPlayer) strikerBaselineX.coerceIn(0.24f, 0.76f) else (0.34f + Random.nextFloat() * 0.32f)
    }

    fun checkGameEnd() {
        if (pucks.count { it.kind != PuckKind.STRIKER && !it.pocketed } == 0) {
            gameEnded = true
        }
    }

    LaunchedEffect(coolBurstVisible) {
        if (coolBurstVisible) {
            delay(1400L)
            coolBurstVisible = false
        }
    }

    // 60fps Carrom physics simulation
    LaunchedEffect(waitingForSettle) {
        if (!waitingForSettle) return@LaunchedEffect
        var last = 0L
        while (waitingForSettle) {
            withFrameNanos { now ->
                if (last == 0L) {
                    last = now
                    return@withFrameNanos
                }
                val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.032f)
                last = now
                stepCarromPhysics(pucks, dt) { pkt ->
                    if (pkt.kind == PuckKind.STRIKER) {
                        latestSender = if (isPlayerTurn) "You" else "Vava"
                        latestMessage = "Striker foul!"
                    } else {
                        shotPocketedCoin = true
                        val pts = pkt.kind.points
                        if (isPlayerTurn) {
                            playerScore += pts
                            latestSender = "You"
                            latestMessage = if (pkt.kind == PuckKind.QUEEN) { queenOwner = "You"; "Pocketed Queen! +50" } else "Scored +$pts!"
                        } else {
                            vavaScore += pts
                            latestSender = "Vava"
                            latestMessage = if (pkt.kind == PuckKind.QUEEN) { queenOwner = "Vava"; "Got the Queen! +50" } else "Scored +$pts!"
                        }
                    }
                }
                physicsVersion += 1
                if (!anyPuckMoving(pucks)) {
                    waitingForSettle = false
                    checkGameEnd()
                    if (!gameEnded) {
                        if (!shotPocketedCoin) isPlayerTurn = !isPlayerTurn
                        shotPocketedCoin = false
                        placeStrikerForTurn(isPlayerTurn)
                        physicsVersion += 1
                    }
                }
            }
        }
    }

    // Smart bot turn for Vava
    LaunchedEffect(isPlayerTurn, waitingForSettle, gameEnded) {
        if (!isPlayerTurn && !waitingForSettle && !gameEnded) {
            delay(950L)
            val striker = pucks.firstOrNull { it.kind == PuckKind.STRIKER } ?: return@LaunchedEffect
            val target = pucks.firstOrNull { it.kind == PuckKind.QUEEN && !it.pocketed }
                ?: pucks.firstOrNull { it.kind != PuckKind.STRIKER && !it.pocketed }
                ?: return@LaunchedEffect
            placeStrikerForTurn(forPlayer = false)
            val dx = target.x - striker.x
            val dy = target.y - striker.y
            val dist = max(hypot(dx, dy), 0.01f)
            val speed = 1.05f + Random.nextFloat() * 0.35f
            striker.vx = (dx / dist) * speed
            striker.vy = (dy / dist) * speed
            shotPocketedCoin = false
            waitingForSettle = true
        }
    }

    @Suppress("UNUSED_VARIABLE")
    val pv = physicsVersion

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF5D1D0D), Color(0xFF421409), Color(0xFF2D0D05))
                )
            )
            .testTag("carrom_party_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset + 4.dp, bottom = bottomInset + 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
                    // Header: Girl avatar + Party room + purple (+)  |  99+ + Setting + Power
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_khwaish_avatar_1797768513415),
                                    contentDescription = "Host",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.5.dp, Color(0xFFFFB74D), RoundedCornerShape(10.dp))
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Party room",
                                            color = PureWhite,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(if (isFollowed) Color(0xFF22C55E) else Color(0xFFA855F7))
                                                .clickable {
                                                    isFollowed = !isFollowed
                                                    latestSender = "System"
                                                    latestMessage = if (isFollowed) "Followed Party room!" else "Unfollowed"
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Follow", tint = PureWhite, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(Color(0xFF6B7280).copy(alpha = 0.7f))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text("10", color = PureWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(Color(0xFFB45309))
                                                .padding(horizontal = 6.dp, vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = PureWhite, modifier = Modifier.size(9.dp))
                                            Text("Family", color = PureWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(Icons.Rounded.People, contentDescription = null, tint = PureWhite, modifier = Modifier.size(12.dp))
                                        Text("99+", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                    )
                                }
                                IconButton(
                                    onClick = { showSettings = true },
                                    modifier = Modifier.testTag("carrom_settings_btn")
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier.testTag("carrom_power_btn")
                                ) {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Exit", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // Seat Row: 7 photos (Seat 2 has big laughing yellow emoji below!) + Lock + 2 Search circles
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            CARROM_SEVEN_SEATS.forEachIndexed { idx, resId ->
                                Box(contentAlignment = Alignment.BottomCenter) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = "Seat ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .border(1.2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Locked seat", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                            }
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Find seat", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                                }
                            }
                        }

                        // 3 tiny golden-orange utility circles under right seats (🎵, ?, ↺)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 10.dp, top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniGoldCircle(Icons.Rounded.MusicNote, "Music", musicOn) {
                                musicOn = !musicOn
                                latestSender = "Room"
                                latestMessage = if (musicOn) "Music ON" else "Music OFF"
                            }
                            MiniGoldCircle(Icons.AutoMirrored.Rounded.HelpOutline, "Rules", false) {
                                showRules = true
                            }
                            MiniGoldCircle(Icons.Rounded.Refresh, "Restart", false) {
                                resetMatch()
                            }
                        }
                    }

                    // CENTER: Overlapping Vava Girl Photo (top-right) + Wooden Carrom Board + Overlapping Bearded Boy Photo (bottom-left)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CarromBoardCanvas(
                            pucks = pucks,
                            textMeasurer = textMeasurer,
                            aimStart = aimStart,
                            aimCurrent = aimCurrent,
                            showHeroLogo = !waitingForSettle && playerScore == 0 && vavaScore == 0,
                            floatingPhase = floatingPhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .padding(horizontal = 6.dp)
                                .pointerInput(isPlayerTurn, waitingForSettle, gameEnded) {
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            if (!isPlayerTurn || waitingForSettle || gameEnded) return@detectDragGestures
                                            aimStart = start
                                            aimCurrent = start
                                        },
                                        onDrag = { change, _ ->
                                            if (!isPlayerTurn || waitingForSettle || gameEnded) return@detectDragGestures
                                            aimCurrent = change.position
                                        },
                                        onDragEnd = {
                                            val s = aimStart
                                            val c = aimCurrent
                                            aimStart = null
                                            aimCurrent = null
                                            if (s != null && c != null && isPlayerTurn && !waitingForSettle && !gameEnded) {
                                                val dx = s.x - c.x
                                                val dy = s.y - c.y
                                                val dist = hypot(dx, dy)
                                                if (dist > 14f) {
                                                    val striker = pucks.firstOrNull { it.kind == PuckKind.STRIKER }
                                                    if (striker != null) {
                                                        val power = (dist / 120f).coerceIn(0.4f, 1.55f)
                                                        striker.vx = (dx / dist) * power
                                                        striker.vy = (dy / dist) * power
                                                        shotPocketedCoin = false
                                                        waitingForSettle = true
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }
                                            }
                                        },
                                        onDragCancel = { aimStart = null; aimCurrent = null }
                                    )
                                }
                                .testTag("carrom_board_canvas")
                        )

                        // Top-Right Overlapping Golden-Ringed Girl Photo (Vava)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-6).dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_clay_luna_avatar_1797745380585),
                                contentDescription = "Vava",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .border(3.dp, if (!isPlayerTurn) ClubYellow else Color(0xFFFFCA28), CircleShape)
                            )
                            Text(
                                text = "Vava • $vavaScore",
                                color = PureWhite,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .offset(y = (-6).dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF421409))
                                    .border(1.dp, ClubYellow, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }

                        // Bottom-Left Overlapping Golden-Ringed Bearded Guy Photo (You)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = (-2).dp, y = 4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_player_avatar_1797738287552),
                                contentDescription = "You",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .border(3.dp, if (isPlayerTurn) ClubYellow else Color(0xFFFFCA28), CircleShape)
                            )
                            Text(
                                text = "You • $playerScore",
                                color = ClubYellow,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .offset(y = (-6).dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF421409))
                                    .border(1.dp, ClubYellow, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }

                    // Bronze metallic Striker slide rail right below the board
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF8D5524), Color(0xFFD99A64), Color(0xFF6B3A1B)))
                            )
                            .border(1.5.dp, Color(0xFFFFD180), RoundedCornerShape(50.dp))
                            .padding(horizontal = 8.dp)
                    ) {
                        Slider(
                            value = strikerBaselineX,
                            onValueChange = { nx ->
                                strikerBaselineX = nx
                                if (isPlayerTurn && !waitingForSettle) {
                                    pucks.firstOrNull { it.kind == PuckKind.STRIKER }?.x = nx
                                    physicsVersion += 1
                                }
                            },
                            valueRange = 0.24f..0.76f,
                            enabled = isPlayerTurn && !waitingForSettle && !gameEnded,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFF8E1),
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            ),
                            modifier = Modifier.height(34.dp).testTag("carrom_striker_slider")
                        )
                    }

                    // Bottom Brown Chat Bubble + Action Toolbar + Big Sunglasses Emoji 😎!
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_clay_luna_avatar_1797745380585),
                                    contentDescription = latestSender,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(20.dp).clip(CircleShape)
                                )
                                Text(latestSender, color = Color(0xFFFFD180), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.36f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = latestMessage,
                                    color = PureWhite,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("carrom_chat_message")
                                )
                            }

                            // Bottom Bar: Speaker | Mic | Say Hi | Mail (Message) | Gamepad
                            Row(
                                modifier = Modifier.fillMaxWidth(0.78f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { speakerOn = !speakerOn },
                                    modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
                                ) {
                                    Icon(
                                        imageVector = if (speakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                        contentDescription = "Speaker",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        micOn = !micOn
                                        latestSender = "You"
                                        latestMessage = if (micOn) "Mic ON" else "Mic OFF"
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (micOn) Color(0xFF16A34A) else Color.White.copy(alpha = 0.14f))
                                        .testTag("carrom_mic_btn")
                                ) {
                                    Icon(
                                        imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                        contentDescription = "Mic",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color.Black.copy(alpha = 0.34f))
                                        .clickable {
                                            latestSender = "You"
                                            latestMessage = "Hi everyone!"
                                        }
                                        .padding(horizontal = 12.dp)
                                        .testTag("carrom_say_hi_btn"),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text("Say Hi", color = PureWhite.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1)
                                }
                                Box(contentAlignment = Alignment.TopEnd) {
                                    IconButton(
                                        onClick = { showMessageDialog = true },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .testTag("carrom_message_btn")
                                    ) {
                                        Icon(Icons.Rounded.Email, contentDescription = "Message", tint = PureWhite, modifier = Modifier.size(18.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                    )
                                }
                                IconButton(
                                    onClick = { resetMatch() },
                                    modifier = Modifier.clip(CircleShape).background(Color(0xFF7C3AED).copy(alpha = 0.65f))
                                ) {
                                    Icon(Icons.Rounded.SportsEsports, contentDescription = "Restart Game", tint = PureWhite, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Corner Nice Shot pill on bottom-right corner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-2).dp, y = (-4).dp)
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF421409))
                                .border(2.dp, ClubYellow, CircleShape)
                                .clickable {
                                    coolBurstVisible = true
                                    latestSender = "You"
                                    latestMessage = "Nice shot!"
                                }
                                .testTag("carrom_sunglasses_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("NICE", color = ClubYellow, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
        }

        // Cool reaction flash
        AnimatedVisibility(
            visible = coolBurstVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF421409).copy(alpha = 0.92f))
                    .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text("Nice shot!", color = ClubYellow, fontWeight = FontWeight.Black, fontSize = 24.sp)
            }
        }

        // Settings Dialog
        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                containerColor = Color(0xFF2D0D05),
                title = { Text("Party Room Settings", color = ClubYellow, fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Room Music", color = PureWhite)
                            Switch(checked = musicOn, onCheckedChange = { musicOn = it })
                        }
                        TextButton(onClick = { resetMatch(); showSettings = false }) {
                            Text("Restart Carrom Match", color = ClubYellow, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSettings = false }) {
                        Text("OK", color = ClubYellow, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Rules Dialog
        if (showRules) {
            AlertDialog(
                onDismissRequest = { showRules = false },
                containerColor = Color(0xFF2D0D05),
                title = { Text("Carrom Rules", color = ClubYellow, fontWeight = FontWeight.Black) },
                text = {
                    Text(
                        text = if (isHindi) "• Striker ko slider se set karke ungli se kheench kar chhodo.\n• Safed / Kaali goti = +10 pts.\n• Laal Queen = +50 pts (sabse keemti)!\n• Zyada score wala jeetega!"
                        else "• Slide Striker on the bronze rail, pull back & release to shoot.\n• White / Black coin = +10 pts.\n• Red Queen = +50 pts!\n• Highest score wins!",
                        color = PureWhite.copy(alpha = 0.9f),
                        fontSize = 13.5.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showRules = false }) {
                        Text("OK", color = ClubYellow, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Message Input Dialog
        if (showMessageDialog) {
            AlertDialog(
                onDismissRequest = { showMessageDialog = false },
                containerColor = Color(0xFF2D0D05),
                title = { Text("Send Message", color = ClubYellow, fontWeight = FontWeight.Black) },
                text = {
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { messageDraft = it },
                        singleLine = true,
                        placeholder = { Text("Say Hi...", color = Color.LightGray) }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (messageDraft.isNotBlank()) {
                                latestSender = "You"
                                latestMessage = messageDraft.trim()
                            }
                            messageDraft = ""
                            showMessageDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color.Black)
                    ) {
                        Text("Send", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMessageDialog = false }) {
                        Text("Cancel", color = PureWhite)
                    }
                }
            )
        }

        // Winner Overlay
        if (gameEnded) {
            val iWon = playerScore >= vavaScore
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .testTag("carrom_winner_overlay"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF421409),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(3.dp, ClubYellow, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (iWon) "YOU WIN!" else "VAVA WINS!",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp
                        )
                        Text(
                            text = "You: $playerScore pts  •  Vava: $vavaScore pts",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (queenOwner != null) {
                            Text("Queen (+50): $queenOwner", color = Color(0xFFFDE047), fontSize = 12.5.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Exit", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { resetMatch() },
                                colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF421409)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("carrom_play_again_btn")
                            ) {
                                Text("PLAY AGAIN", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniGoldCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFFFB8C00) else Color(0xFFD97706))
            .border(1.dp, Color(0xFFFFE082), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = PureWhite, modifier = Modifier.size(14.dp))
    }
}
