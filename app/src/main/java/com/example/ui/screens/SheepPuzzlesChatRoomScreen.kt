package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.PunjabiBeatPlayer
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.PlayerAvatarCircle
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private data class SheepRoomSeat(
    val number: Int,
    val imageRes: Int,
    val ringColor: Color,
    val isSpeaking: Boolean = false
)

private enum class SheepMsgKind { RANKING, NOTICE, ENTER, CHAT, GIFT }

private data class SheepChatMsg(
    val id: Long,
    val kind: SheepMsgKind,
    val sender: String = "",
    val badge: String = "VIP 7",
    val level: Int = 32,
    val text: String = ""
)

@Stable
private class SheepArenaSimulation {
    val units = mutableListOf<ArenaUnit>()
    val clashes = mutableListOf<LaneClash>()
    val popups = mutableListOf<ArenaHitPopup>()

    var frameTick by mutableLongStateOf(0L)
    var topHealth by mutableIntStateOf(100)
    var bottomHealth by mutableIntStateOf(100)

    var chargeMsLeft by mutableIntStateOf(0)
    var frozenMsLeft by mutableIntStateOf(0)
    var frozenLane by mutableIntStateOf(-1)
    var magicMsLeft by mutableIntStateOf(0)
    var superBannerMsLeft by mutableIntStateOf(0)

    var chargeCooldownMs by mutableIntStateOf(0)
    var frozenCooldownMs by mutableIntStateOf(0)
    var magicCooldownMs by mutableIntStateOf(0)

    var tapLaneFlash by mutableIntStateOf(-1)
    var tapLaneFlashMs by mutableIntStateOf(0)
    var spawnRingProgress by mutableFloatStateOf(1f)

    var roundWinner by mutableStateOf<String?>(null)
    var roundResetMs by mutableIntStateOf(0)
    var animTimeSec by mutableFloatStateOf(0f)

    private var nextId = 1L
    private var redSpawnTimerMs = 0
    private var allySpawnTimerMs = 0
    private var userSpawnCooldownMs = 0

    init {
        seedOpeningWave()
    }

    fun seedOpeningWave() {
        units.clear()
        clashes.clear()
        popups.clear()
        // Immediate lively action across lanes on launch!
        spawnUnit(lane = 0, y = 0.22f, isBlue = false, sizeTier = 1)
        spawnUnit(lane = 1, y = 0.14f, isBlue = false, sizeTier = 0)
        spawnUnit(lane = 1, y = 0.78f, isBlue = true, sizeTier = 1)
        spawnUnit(lane = 2, y = 0.28f, isBlue = false, sizeTier = 2)
        spawnUnit(lane = 2, y = 0.68f, isBlue = true, sizeTier = 1)
        spawnUnit(lane = 2, y = 0.79f, isBlue = true, sizeTier = 0)
        spawnUnit(lane = 3, y = 0.18f, isBlue = false, sizeTier = 1)
        spawnUnit(lane = 3, y = 0.85f, isBlue = true, sizeTier = 1)
        spawnUnit(lane = 4, y = 0.34f, isBlue = false, sizeTier = 0)
        spawnUnit(lane = 4, y = 0.74f, isBlue = true, sizeTier = 2)
    }

    fun resetRound() {
        topHealth = 100
        bottomHealth = 100
        chargeMsLeft = 0
        frozenMsLeft = 0
        frozenLane = -1
        magicMsLeft = 0
        superBannerMsLeft = 0
        roundWinner = null
        roundResetMs = 0
        seedOpeningWave()
        frameTick++
    }

    fun spawnPlayerLane(lane: Int): Boolean {
        if (roundWinner != null) return false
        if (userSpawnCooldownMs > 0) return false
        val laneBlueCount = units.count { it.lane == lane && it.isBlue }
        if (laneBlueCount >= 7) return false
        val tier = if (magicMsLeft > 0) 2 else if (Random.nextInt(100) < 35) 2 else 1
        spawnUnit(lane = lane, y = 0.93f, isBlue = true, sizeTier = tier)
        tapLaneFlash = lane
        tapLaneFlashMs = 360
        userSpawnCooldownMs = 220
        spawnRingProgress = 0.15f
        frameTick++
        return true
    }

    fun triggerCharge(): Boolean {
        if (chargeCooldownMs > 0 || roundWinner != null) return false
        chargeMsLeft = 5000
        chargeCooldownMs = 9000
        // Immediate Charge rush across 3 lanes!
        listOf(1, 2, 3).forEach { l ->
            spawnUnit(lane = l, y = 0.90f, isBlue = true, sizeTier = 1)
        }
        frameTick++
        return true
    }

    fun triggerFrozen(): Boolean {
        if (frozenCooldownMs > 0 || roundWinner != null) return false
        // Pick lane with the most Red enemies
        val busiestLane = (0..4).maxByOrNull { l -> units.count { it.lane == l && !it.isBlue } } ?: 1
        frozenLane = busiestLane
        frozenMsLeft = 4500
        frozenCooldownMs = 10000
        frameTick++
        return true
    }

    fun triggerMagic(): Boolean {
        if (magicCooldownMs > 0 || roundWinner != null) return false
        magicMsLeft = 5500
        magicCooldownMs = 11000
        superBannerMsLeft = 2200
        // Spawn giant Super Sheep in center lanes + heal leader slightly
        spawnUnit(lane = 2, y = 0.88f, isBlue = true, sizeTier = 2)
        spawnUnit(lane = 0, y = 0.90f, isBlue = true, sizeTier = 2)
        bottomHealth = (bottomHealth + 6).coerceAtMost(100)
        frameTick++
        return true
    }

    private fun spawnUnit(lane: Int, y: Float, isBlue: Boolean, sizeTier: Int) {
        val weight = when (sizeTier) {
            2 -> 3.6f
            1 -> 2.1f
            else -> 1.3f
        }
        val baseSpeed = when (sizeTier) {
            2 -> 0.15f
            1 -> 0.19f
            else -> 0.24f
        }
        units.add(
            ArenaUnit(
                id = nextId++,
                lane = lane.coerceIn(0, 4),
                y = y,
                isBlue = isBlue,
                sizeTier = sizeTier,
                weight = weight,
                baseSpeed = baseSpeed,
                phase = Random.nextFloat() * 6.28f
            )
        )
    }

    fun step(dtMs: Int, onWinReward: () -> Unit, onGoalHit: () -> Unit) {
        val dt = (dtMs.coerceIn(1, 50)) / 1000f
        animTimeSec += dt

        if (tapLaneFlashMs > 0) {
            tapLaneFlashMs = (tapLaneFlashMs - dtMs).coerceAtLeast(0)
            if (tapLaneFlashMs == 0) tapLaneFlash = -1
        }
        if (userSpawnCooldownMs > 0) {
            userSpawnCooldownMs = (userSpawnCooldownMs - dtMs).coerceAtLeast(0)
        }
        spawnRingProgress = (spawnRingProgress + dt * 1.4f).coerceAtMost(1f)

        if (chargeMsLeft > 0) chargeMsLeft = (chargeMsLeft - dtMs).coerceAtLeast(0)
        if (frozenMsLeft > 0) {
            frozenMsLeft = (frozenMsLeft - dtMs).coerceAtLeast(0)
            if (frozenMsLeft == 0) frozenLane = -1
        }
        if (magicMsLeft > 0) magicMsLeft = (magicMsLeft - dtMs).coerceAtLeast(0)
        if (superBannerMsLeft > 0) superBannerMsLeft = (superBannerMsLeft - dtMs).coerceAtLeast(0)

        if (chargeCooldownMs > 0) chargeCooldownMs = (chargeCooldownMs - dtMs).coerceAtLeast(0)
        if (frozenCooldownMs > 0) frozenCooldownMs = (frozenCooldownMs - dtMs).coerceAtLeast(0)
        if (magicCooldownMs > 0) magicCooldownMs = (magicCooldownMs - dtMs).coerceAtLeast(0)

        // Update floating damage popups
        val popIter = popups.iterator()
        while (popIter.hasNext()) {
            val p = popIter.next()
            p.lifeMs -= dtMs
            p.y -= dt * 0.08f
            if (p.lifeMs <= 0) popIter.remove()
        }

        if (roundWinner != null) {
            roundResetMs -= dtMs
            if (roundResetMs <= 0) {
                resetRound()
            }
            frameTick++
            return
        }

        // Auto-spawn Red enemies in waves
        redSpawnTimerMs += dtMs
        if (redSpawnTimerMs >= 1050) {
            redSpawnTimerMs = 0
            val openLanes = (0..4).filter { it != frozenLane && units.count { u -> u.lane == it && !u.isBlue } < 6 }
            if (openLanes.isNotEmpty()) {
                val lane = openLanes.random()
                val tier = when (Random.nextInt(100)) {
                    in 0..42 -> 0
                    in 43..80 -> 1
                    else -> 2
                }
                spawnUnit(lane = lane, y = 0.05f, isBlue = false, sizeTier = tier)
                // Occasional double train like the video
                if (Random.nextInt(100) < 35 && units.count { it.lane == lane && !it.isBlue } < 5) {
                    spawnUnit(lane = lane, y = 0.11f, isBlue = false, sizeTier = 0)
                }
            }
        }

        // Auto-spawn friendly Blue squadmates (from the 5 room members!)
        allySpawnTimerMs += dtMs
        if (allySpawnTimerMs >= 1250) {
            allySpawnTimerMs = 0
            val targetLane = (0..4).maxByOrNull { l ->
                val redThreat = units.count { it.lane == l && !it.isBlue }
                val blueDefense = units.count { it.lane == l && it.isBlue }
                redThreat - blueDefense
            } ?: Random.nextInt(5)
            if (units.count { it.lane == targetLane && it.isBlue } < 6) {
                val tier = if (magicMsLeft > 0) 2 else Random.nextInt(0, 2)
                spawnUnit(lane = targetLane, y = 0.94f, isBlue = true, sizeTier = tier)
            }
        }

        // Per-lane physics: marching, train spacing, head-on clashes & pushing
        clashes.clear()
        val toRemove = mutableSetOf<Long>()
        val minSpacing = 0.064f

        for (lane in 0..4) {
            val isLaneFrozen = (lane == frozenLane && frozenMsLeft > 0)
            val reds = units.filter { it.lane == lane && !it.isBlue }.sortedByDescending { it.y } // frontmost (highest y) first
            val blues = units.filter { it.lane == lane && it.isBlue }.sortedBy { it.y } // frontmost (lowest y) first

            val frontRed = reds.firstOrNull()
            val frontBlue = blues.firstOrNull()

            if (frontRed != null && frontBlue != null && frontRed.y + 0.062f >= frontBlue.y) {
                // Head-on clash in this lane!
                var redTrainCount = 1
                for (i in 1 until reds.size) {
                    if (abs(reds[i - 1].y - reds[i].y) <= 0.095f) redTrainCount++ else break
                }
                var blueTrainCount = 1
                for (i in 1 until blues.size) {
                    if (abs(blues[i].y - blues[i - 1].y) <= 0.095f) blueTrainCount++ else break
                }

                val redCluster = reds.take(redTrainCount)
                val blueCluster = blues.take(blueTrainCount)

                var redForce = redCluster.sumOf { it.weight.toDouble() }.toFloat()
                if (isLaneFrozen) redForce *= 0.25f

                var blueForce = blueCluster.sumOf { it.weight.toDouble() }.toFloat()
                if (chargeMsLeft > 0) blueForce *= 1.55f
                if (magicMsLeft > 0) blueForce *= 1.45f

                val netVel = ((redForce - blueForce) * 0.048f).coerceIn(-0.22f, 0.22f)
                val midY = ((frontRed.y + frontBlue.y) * 0.5f).coerceIn(0.08f, 0.92f)
                clashes.add(LaneClash(lane = lane, y = midY, redForce = redForce, blueForce = blueForce))

                redCluster.forEach { u ->
                    u.clashing = true
                    u.clashTimeMs += dtMs
                    if (!isLaneFrozen || netVel < 0f) {
                        u.y += netVel * dt
                    }
                    if (u.clashTimeMs > 2200 && blueForce > redForce * 1.15f && u === frontRed) {
                        toRemove.add(u.id)
                    }
                }
                blueCluster.forEach { u ->
                    u.clashing = true
                    u.clashTimeMs += dtMs
                    u.y += netVel * dt
                    if (u.clashTimeMs > 2200 && redForce > blueForce * 1.15f && u === frontBlue) {
                        toRemove.add(u.id)
                    }
                }

                // Rear units not yet touching the clashing train march up behind them
                reds.drop(redTrainCount).forEachIndexed { idx, u ->
                    u.clashing = false
                    if (!isLaneFrozen) {
                        val ahead = if (idx == 0) redCluster.last() else reds[redTrainCount + idx - 1]
                        val nextY = u.y + u.baseSpeed * dt
                        u.y = minOf(nextY, ahead.y - minSpacing)
                    }
                }
                blues.drop(blueTrainCount).forEachIndexed { idx, u ->
                    u.clashing = false
                    val ahead = if (idx == 0) blueCluster.last() else blues[blueTrainCount + idx - 1]
                    val mult = (if (chargeMsLeft > 0) 1.75f else 1f) * (if (magicMsLeft > 0) 1.2f else 1f)
                    val nextY = u.y - u.baseSpeed * mult * dt
                    u.y = maxOf(nextY, ahead.y + minSpacing)
                }
            } else {
                // Free running in lane (respecting teammate spacing so trains look neat!)
                reds.forEachIndexed { idx, u ->
                    u.clashing = false
                    u.clashTimeMs = 0
                    if (!isLaneFrozen) {
                        val nextY = u.y + u.baseSpeed * dt
                        u.y = if (idx == 0) nextY else minOf(nextY, reds[idx - 1].y - minSpacing)
                    }
                }
                blues.forEachIndexed { idx, u ->
                    u.clashing = false
                    u.clashTimeMs = 0
                    val mult = (if (chargeMsLeft > 0) 1.75f else 1f) * (if (magicMsLeft > 0) 1.2f else 1f)
                    val nextY = u.y - u.baseSpeed * mult * dt
                    u.y = if (idx == 0) nextY else maxOf(nextY, blues[idx - 1].y + minSpacing)
                }
            }
        }

        // Check goal arrivals (damage leader hearts from 100 down!)
        units.forEach { u ->
            if (u.id in toRemove) return@forEach
            val dmg = when (u.sizeTier) {
                2 -> 7
                1 -> 4
                else -> 3
            }
            if (u.isBlue && u.y <= 0.03f) {
                toRemove.add(u.id)
                topHealth = (topHealth - dmg).coerceAtLeast(0)
                popups.add(ArenaHitPopup(nextId++, u.lane, 0.08f, "-$dmg", Color(0xFFFFEB3B)))
                onGoalHit()
            } else if (!u.isBlue && u.y >= 0.97f) {
                toRemove.add(u.id)
                bottomHealth = (bottomHealth - dmg).coerceAtLeast(0)
                popups.add(ArenaHitPopup(nextId++, u.lane, 0.92f, "-$dmg", Color(0xFFFF5252)))
                onGoalHit()
            } else if (u.y < -0.05f || u.y > 1.05f) {
                toRemove.add(u.id)
            }
        }

        if (toRemove.isNotEmpty()) {
            units.removeAll { it.id in toRemove }
        }

        // Check round end
        if (topHealth <= 0) {
            roundWinner = "BLUE"
            roundResetMs = 2800
            onWinReward()
        } else if (bottomHealth <= 0) {
            roundWinner = "RED"
            roundResetMs = 2800
        }

        frameTick++
    }
}

@Composable
fun SheepPuzzlesChatRoomScreen(
    isHindi: Boolean,
    playerName: String,
    coins: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptic = LocalHapticFeedback.current
    val displayName = playerName.ifBlank { "devika" }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val topSeats = remember {
        listOf(
            SheepRoomSeat(1, R.drawable.img_player_avatar_1797738287552, Color(0xFFFF5252), isSpeaking = true),
            SheepRoomSeat(2, R.drawable.img_opponent_tiger_1797738288025, Color(0xFF40C4FF)),
            SheepRoomSeat(3, R.drawable.img_opponent_fox_1797738286452, Color(0xFFFF80AB)),
            SheepRoomSeat(4, R.drawable.img_opponent_panda_1797738286384, Color(0xFFFFD54F), isSpeaking = true),
            SheepRoomSeat(5, R.drawable.img_player_avatar_1797738287552, Color(0xFF69F0AE)),
            SheepRoomSeat(6, R.drawable.img_opponent_tiger_1797738288025, Color(0xFFB388FF)),
            SheepRoomSeat(7, R.drawable.img_opponent_panda_1797738286384, Color(0xFFFFAB40)),
            SheepRoomSeat(8, R.drawable.img_opponent_fox_1797738286452, Color(0xFF4FC3F7))
        )
    }

    val sim = remember { SheepArenaSimulation() }
    val beatPlayer = remember { PunjabiBeatPlayer() }
    DisposableEffect(Unit) { onDispose { beatPlayer.stop() } }

    val chatMessages = remember {
        mutableStateListOf(
            SheepChatMsg(1L, SheepMsgKind.RANKING, text = "1st 50700 Lucky  •  2nd 44900 ANNIE  •  3rd 41100 Ira"),
            SheepChatMsg(2L, SheepMsgKind.NOTICE, text = "Members eliminate bricks to provide sheep to leader. Release sheep to cause damage!"),
            SheepChatMsg(3L, SheepMsgKind.ENTER, sender = "SAZZ", badge = "VIP 14", level = 47, text = "Entered the room"),
            SheepChatMsg(4L, SheepMsgKind.CHAT, sender = "Rahi", badge = "VIP 7", level = 32, text = "Charge aur Frozen power dabao!")
        )
    }
    var draftMsg by remember { mutableStateOf("") }
    var unreadMail by remember { mutableIntStateOf(21) }
    val listState = rememberLazyListState()

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    // Smooth 60fps simulation loop using real frame delta
    LaunchedEffect(sim) {
        var lastMs = withFrameMillis { it }
        while (true) {
            withFrameMillis { nowMs ->
                val dt = (nowMs - lastMs).toInt().coerceIn(1, 50)
                lastMs = nowMs
                sim.step(
                    dtMs = dt,
                    onWinReward = {
                        ClubRoomDemoWallet.coins += 250
                        chatMessages.add(
                            SheepChatMsg(
                                id = System.currentTimeMillis(),
                                kind = SheepMsgKind.GIFT,
                                sender = displayName,
                                text = "won SHEEP & PUZZLES round! +250 Coins"
                            )
                        )
                    },
                    onGoalHit = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A8575), Color(0xFF17BD9B), Color(0xFF149E92))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // 1. TOP 8 NUMBERED SEATS BAR (Back + 8 circular seats + Collapse chevron)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = topInset + 2.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        beatPlayer.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("sheep_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    topSeats.forEach { seat ->
                        Box(
                            modifier = Modifier.size(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PlayerAvatarCircle(
                                imageRes = seat.imageRes,
                                size = 32.dp,
                                borderColor = seat.ringColor,
                                borderWidth = if (seat.isSpeaking) 2.2.dp else 1.4.dp,
                                contentDescription = "Seat ${seat.number}"
                            )
                            // Bottom-left seat number pill
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (seat.number == 1) Color(0xFFE53935) else Color(0xFF1976D2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${seat.number}",
                                    color = PureWhite,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            // Bottom-right mic dot
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC112233)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (seat.isSpeaking) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                    contentDescription = null,
                                    tint = if (seat.isSpeaking) Color(0xFF69F0AE) else PureWhite,
                                    modifier = Modifier.size(7.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = {
                        beatPlayer.stop()
                        onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 2. SHEEP & PUZZLES HEADER STRIP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SHEEP & PUZZLES",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.5.sp,
                    letterSpacing = 0.4.sp,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0x66063D34))
                        .border(1.dp, ClubYellow.copy(alpha = 0.85f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldCoinIcon(size = 14.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${ClubRoomDemoWallet.coins}",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Room",
                    tint = PureWhite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(22.dp)
                        .clickable {
                            chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.NOTICE, text = "Tap any of the 5 green lanes to launch your sheep!"))
                        }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.PersonAddAlt1,
                    contentDescription = "Invite",
                    tint = PureWhite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(22.dp)
                        .clickable {
                            chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.ENTER, sender = "Prince", text = "Joined Sheep & Puzzles!"))
                        }
                )
            }

            // 3. GREEN BATTLE ARENA (Left Leaders & Winged Powers | Right 5-Lane Live Grass Field)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.22f)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF5EAA28))
                    .border(2.dp, Color(0xFF3E7F16), RoundedCornerShape(8.dp))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // LEFT SIDEBAR PANEL (Exact match to video: Leaders, Fence, Member count, Powers, Active Token)
                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF66B22C))
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Ping + Red Leader Avatar + 100 Heart
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color(0xFFB2FF59), modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("168ms", color = Color(0xFFB2FF59), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PlayerAvatarCircle(
                                    imageRes = R.drawable.img_player_avatar_1797738287552,
                                    size = 36.dp,
                                    borderColor = Color(0xFFFF5252),
                                    borderWidth = 2.dp,
                                    contentDescription = "Red Leader"
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${sim.topHealth}",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        modifier = Modifier.testTag("sheep_top_health")
                                    )
                                    Text("HP", color = PureWhite.copy(alpha = 0.85f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            SidebarAnimalToken(isBlue = false, size = 32.dp, ringColor = Color(0xFF9C5E28))
                        }

                        // Wooden Fence + Members Count Badge (5)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            WoodenFenceDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF478B1A))
                                    .padding(horizontal = 8.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = Color(0xFFB9F6CA), modifier = Modifier.size(10.dp))
                                Text("5", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }

                        // 3 Winged Powers (Charge, Frozen, Magic) + Ready Token Slot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            SheepWingedPowerButton(
                                label = "Charge",
                                emoji = "2X",
                                circleColor = Color(0xFF26C6DA),
                                active = sim.chargeMsLeft > 0,
                                cooldownSec = (sim.chargeCooldownMs + 999) / 1000,
                                testTagLabel = "sheep_power_charge",
                                onClick = {
                                    if (sim.triggerCharge()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.GIFT, sender = displayName, text = "used Charge!"))
                                    }
                                }
                            )
                            SheepWingedPowerButton(
                                label = "Frozen",
                                emoji = "ICE",
                                circleColor = Color(0xFFFFB300),
                                active = sim.frozenMsLeft > 0,
                                cooldownSec = (sim.frozenCooldownMs + 999) / 1000,
                                testTagLabel = "sheep_power_frozen",
                                onClick = {
                                    if (sim.triggerFrozen()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.GIFT, sender = displayName, text = "froze lane ${sim.frozenLane + 1} with Frozen!"))
                                    }
                                }
                            )
                            SheepWingedPowerButton(
                                label = "Magic",
                                emoji = "SP",
                                circleColor = Color(0xFF2979FF),
                                active = sim.magicMsLeft > 0,
                                cooldownSec = (sim.magicCooldownMs + 999) / 1000,
                                testTagLabel = "sheep_power_magic",
                                onClick = {
                                    if (sim.triggerMagic()) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.GIFT, sender = displayName, text = "cast Magic Super Sheep!"))
                                    }
                                }
                            )
                        }

                        // Active Queue Slot + Bottom Blue Leader Avatar + 100 Heart
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SidebarAnimalToken(
                                isBlue = true,
                                size = 34.dp,
                                ringColor = Color(0xFF8D5422),
                                progressRing = sim.spawnRingProgress
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PlayerAvatarCircle(
                                    imageRes = R.drawable.img_opponent_panda_1797738286384,
                                    size = 36.dp,
                                    borderColor = Color(0xFF29B6F6),
                                    borderWidth = 2.dp,
                                    contentDescription = "Blue Leader"
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${sim.bottomHealth}",
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        modifier = Modifier.testTag("sheep_bottom_health")
                                    )
                                    Text("HP", color = PureWhite.copy(alpha = 0.85f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }

                    // RIGHT 5-LANE LIVE GRASS BATTLEFIELD (Clipped cleanly!)
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        val fieldWidth = maxWidth
                        val fieldHeight = maxHeight

                        // 60FPS Single Canvas rendering all lanes, ice, sheep/pandas & clashes
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Read observable tick so Canvas redraws smoothly every frame
                            @Suppress("UNUSED_VARIABLE")
                            val tick = sim.frameTick

                            drawGrassFieldBackground(laneCount = 5)

                            val laneW = size.width / 5f
                            // Tap lane flash highlight at bottom
                            if (sim.tapLaneFlash in 0..4 && sim.tapLaneFlashMs > 0) {
                                val alpha = (sim.tapLaneFlashMs / 360f) * 0.48f
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFFFFEB3B).copy(alpha = alpha)),
                                        startY = size.height * 0.55f,
                                        endY = size.height
                                    ),
                                    topLeft = Offset(sim.tapLaneFlash * laneW, size.height * 0.55f),
                                    size = Size(laneW, size.height * 0.45f)
                                )
                            }

                            // Frozen lane ice boulder overlay
                            if (sim.frozenLane in 0..4 && sim.frozenMsLeft > 0) {
                                drawFrozenLaneEffect(sim.frozenLane, laneCount = 5, phase = sim.animTimeSec)
                            }

                            // Draw all Red & Blue running sheep/pandas sorted top-to-bottom for clean depth
                            val sortedUnits = sim.units.sortedBy { it.y }
                            sortedUnits.forEach { unit ->
                                drawArenaAnimalUnit(
                                    unit = unit,
                                    laneCount = 5,
                                    chargeActive = sim.chargeMsLeft > 0,
                                    magicActive = sim.magicMsLeft > 0,
                                    animTimeSec = sim.animTimeSec
                                )
                            }

                            // Draw head-on lane clashes (flags + tug-of-war bar + burst)
                            sim.clashes.forEach { clash ->
                                drawLaneClashEffect(
                                    clash = clash,
                                    laneCount = 5,
                                    animTimeSec = sim.animTimeSec
                                )
                            }
                        }

                        // Floating hit popups (-4 ❤️, -7 ❤️)
                        sim.popups.forEach { popup ->
                            val xDp = fieldWidth * ((popup.lane + 0.5f) / 5f) - 20.dp
                            val yDp = fieldHeight * popup.y - 10.dp
                            Text(
                                text = popup.text,
                                color = popup.color,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                modifier = Modifier.offset(x = xDp, y = yDp)
                            )
                        }

                        // Fiery "Super!" banner when Magic is active (matches frame_25!)
                        if (sim.superBannerMsLeft > 0) {
                            Text(
                                text = "Super!",
                                color = Color(0xFFFFEA00),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0x99D84315))
                                    .padding(horizontal = 14.dp, vertical = 2.dp)
                            )
                        }

                        // 5 Interactive Tap-to-Spawn Lane Columns
                        Row(modifier = Modifier.fillMaxSize()) {
                            for (laneIdx in 0..4) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("sheep_lane_$laneIdx")
                                        .clickable {
                                            if (sim.spawnPlayerLane(laneIdx)) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                )
                            }
                        }

                        // Subtle bottom "Tap lane to send sheep" hint pill
                        if (sim.animTimeSec < 4.5f) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0x99000000))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "भेड़ भेजने के लिए किसी भी लाइन पर टैप करें!" else "Tap any lane to send sheep!",
                                    color = PureWhite,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Round Victory / Auto-restart banner
                        sim.roundWinner?.let { winner ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.56f))
                                    .clickable { sim.resetRound() },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                if (winner == "BLUE") listOf(Color(0xFF0288D1), Color(0xFF01579B))
                                                else listOf(Color(0xFFD32F2F), Color(0xFF8E0000))
                                            )
                                        )
                                        .border(2.dp, ClubYellow, RoundedCornerShape(18.dp))
                                        .padding(horizontal = 20.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (winner == "BLUE") "BLUE TEAM WINS!" else "RED TEAM WINS!",
                                        color = ClubYellow,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (winner == "BLUE") "+250 Free Coins • Next round starting..." else "Next round starting...",
                                        color = PureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. MIDDLE LIVE CHAT PANEL (Exact translucent teal chat area with top pill handle)
            Column(
                modifier = Modifier
                    .weight(0.78f)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x660D6E68), Color(0xAA084E4E))
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 4.dp)
                        .width(34.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(PureWhite.copy(alpha = 0.42f))
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(chatMessages, key = { it.id }) { msg ->
                        when (msg.kind) {
                            SheepMsgKind.RANKING -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x3DFFFFFF))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = Color(0xFFFFF59D),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            SheepMsgKind.NOTICE -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x33FFFFFF))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = PureWhite.copy(alpha = 0.95f),
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                            }
                            SheepMsgKind.ENTER -> Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x4D0D7A96))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF37474F))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(msg.badge, color = Color(0xFF80DEEA), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                                Text(msg.sender, color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                Text(msg.text, color = Color(0xFFFFE082), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            SheepMsgKind.CHAT -> Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x44004D40))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF2E7D32))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(msg.badge, color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("${msg.sender}:", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(msg.text, color = PureWhite, fontSize = 12.sp)
                            }
                            SheepMsgKind.GIFT -> Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x664A148C))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${msg.sender} ${msg.text}", color = Color(0xFFFF80AB), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 5. BOTTOM MESSAGE BAR & ROOM ACTION BUTTONS (Send a message... + Smiley + Inbox(21) + 4-dots + Gift)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A6E6D))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draftMsg.isEmpty()) {
                            Text("Send a message...", color = PureWhite.copy(alpha = 0.78f), fontSize = 12.5.sp)
                        }
                        BasicTextField(
                            value = draftMsg,
                            onValueChange = { draftMsg = it },
                            singleLine = true,
                            textStyle = TextStyle(color = PureWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                            cursorBrush = SolidColor(ClubYellow),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sheep_chat_input")
                        )
                    }
                    IconButton(
                        onClick = {
                            val toSend = draftMsg.ifBlank { "Go Blue Sheep!" }
                            chatMessages.add(
                                SheepChatMsg(
                                    id = System.currentTimeMillis(),
                                    kind = SheepMsgKind.CHAT,
                                    sender = displayName,
                                    text = toSend
                                )
                            )
                            draftMsg = ""
                        }
                    ) {
                        Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }

                // Mail icon with 21 badge
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = {
                            unreadMail = 0
                            chatMessages.add(SheepChatMsg(System.currentTimeMillis(), SheepMsgKind.NOTICE, text = "All room messages read!"))
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Rounded.MailOutline, contentDescription = "Messages", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                    if (unreadMail > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFE53935))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("$unreadMail", color = PureWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                // 4-dots button (back to room tools/games)
                IconButton(
                    onClick = {
                        beatPlayer.stop()
                        onBack()
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.GridView, contentDescription = "Room Games", tint = PureWhite, modifier = Modifier.size(20.dp))
                }

                // Gift box button (sends gift boost + spawns a Super Sheep!)
                IconButton(
                    onClick = {
                        sim.spawnPlayerLane(Random.nextInt(5))
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        chatMessages.add(
                            SheepChatMsg(
                                id = System.currentTimeMillis(),
                                kind = SheepMsgKind.GIFT,
                                sender = displayName,
                                text = "sent Lucky Gift!"
                            )
                        )
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFFFCA28), Color(0xFFFF8F00)))
                        )
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = "Send Gift", tint = PureWhite, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
