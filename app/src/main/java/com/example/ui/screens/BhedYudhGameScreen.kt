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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BhedYudhCatalog
import com.example.ui.components.BhedPalette
import com.example.ui.components.CuteSheepSprite
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.LudoGreenBottom
import com.example.ui.components.LudoGreenTop
import com.example.ui.components.LudoOrangeBottom
import com.example.ui.components.LudoOrangeTop
import com.example.ui.components.MiniShopStallIcon
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private enum class SheepTier(val weight: Int, val sizeDp: Float) {
    SMALL(2, 42f),
    MEDIUM(4, 50f),
    LARGE(6, 58f)
}

private data class FieldSheep(
    val id: Long,
    val lane: Int,
    val yNorm: Float, // 0.0 top (Clay Luna) .. 1.0 bottom (afv4819)
    val isPlayer: Boolean,
    val tier: SheepTier,
    val skinId: String,
    val isStunned: Boolean = false,
    val isRetreating: Boolean = false,
    val phase: Float = 0f
)

private data class FloatingEmoji(
    val id: Long,
    val emoji: String,
    val xFrac: Float,
    val yNorm: Float
)

private data class BlockedLaneToast(
    val lane: Int,
    val ttlMs: Int = 1100
)

private enum class BhedResult { PLAYING, WON, LOST }

private fun randomTier(): SheepTier = when (Random.nextInt(100)) {
    in 0..45 -> SheepTier.SMALL
    in 46..80 -> SheepTier.MEDIUM
    else -> SheepTier.LARGE
}

@Composable
fun BhedYudhGameScreen(
    isHindi: Boolean,
    coins: Int,
    unlockedIds: Set<String>,
    equippedSkinId: String,
    onEquipSkin: (String) -> Unit,
    onDrawRandom: () -> Unit,
    onOpenBonus: () -> Unit,
    onWinReward: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val haptic = LocalHapticFeedback.current

    val enemyMaxHp = 80
    val playerMaxHp = 40

    var enemyHp by remember { mutableIntStateOf(enemyMaxHp) }
    var playerHp by remember { mutableIntStateOf(playerMaxHp) }
    var enemyHitDelta by remember { mutableIntStateOf(0) }
    var playerHitDelta by remember { mutableIntStateOf(0) }
    var enemyHitTimer by remember { mutableIntStateOf(0) }
    var playerHitTimer by remember { mutableIntStateOf(0) }

    var result by remember { mutableStateOf(BhedResult.PLAYING) }
    var showShopOverlay by remember { mutableStateOf(false) }

    BackHandler {
        if (showShopOverlay) {
            showShopOverlay = false
        } else {
            onBackHome()
        }
    }
    var showHelpTip by remember { mutableStateOf(false) }
    var micOn by remember { mutableStateOf(true) }
    var showHandHint by remember { mutableStateOf(true) }
    var countdown by remember { mutableIntStateOf(2) }
    var spawnCooldown by remember { mutableFloatStateOf(1f) } // 1f = ready!
    var laneFlashIndex by remember { mutableIntStateOf(-1) }
    var laneFlashTtl by remember { mutableIntStateOf(0) }
    var unitSeq by remember { mutableIntStateOf(1) }

    // Left vertical queue: index 0..2 waiting, index 3 active ready sheep!
    val queue = remember {
        mutableStateListOf(SheepTier.MEDIUM, SheepTier.SMALL, SheepTier.LARGE, SheepTier.MEDIUM)
    }
    var nextEnemyTier by remember { mutableStateOf(SheepTier.MEDIUM) }

    val sheepList = remember { mutableStateListOf<FieldSheep>() }
    val blockedToasts = remember { mutableStateListOf<BlockedLaneToast>() }
    val floatingEmojis = remember { mutableStateListOf<FloatingEmoji>() }

    // Gentle bob & hand pulse animations
    val inf = rememberInfiniteTransition(label = "bhed_fx")
    val animPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "bob_phase"
    )
    val handPulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "hand_pulse"
    )
    val cloudDrift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "cloud_drift"
    )

    fun resetBattle() {
        enemyHp = enemyMaxHp
        playerHp = playerMaxHp
        enemyHitDelta = 0
        playerHitDelta = 0
        enemyHitTimer = 0
        playerHitTimer = 0
        sheepList.clear()
        blockedToasts.clear()
        floatingEmojis.clear()
        queue.clear()
        queue.addAll(listOf(SheepTier.MEDIUM, SheepTier.SMALL, SheepTier.LARGE, SheepTier.MEDIUM))
        spawnCooldown = 1f
        countdown = 2
        showHandHint = true
        result = BhedResult.PLAYING
    }

    fun launchEmoji(emoji: String) {
        floatingEmojis.add(
            FloatingEmoji(
                id = (unitSeq++).toLong(),
                emoji = emoji,
                xFrac = 0.25f + Random.nextFloat() * 0.50f,
                yNorm = 0.88f
            )
        )
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun spawnPlayerSheepInLane(laneIndex: Int) {
        if (result != BhedResult.PLAYING || showShopOverlay) return
        val crowded = sheepList.count { it.isPlayer && it.lane == laneIndex } >= 4 ||
            sheepList.any { it.lane == laneIndex && it.yNorm > 0.82f }
        if (crowded) {
            blockedToasts.removeAll { it.lane == laneIndex }
            blockedToasts.add(BlockedLaneToast(lane = laneIndex))
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            return
        }
        if (spawnCooldown < 0.92f) {
            blockedToasts.removeAll { it.lane == laneIndex }
            blockedToasts.add(BlockedLaneToast(lane = laneIndex))
            return
        }

        val readyTier = queue.lastOrNull() ?: SheepTier.SMALL
        queue.removeAt(queue.lastIndex)
        queue.add(0, randomTier())

        sheepList.add(
            FieldSheep(
                id = (unitSeq++).toLong(),
                lane = laneIndex,
                yNorm = 0.90f,
                isPlayer = true,
                tier = readyTier,
                skinId = equippedSkinId,
                phase = Random.nextFloat() * 6f
            )
        )
        showHandHint = false
        spawnCooldown = 0f
        laneFlashIndex = laneIndex
        laneFlashTtl = 350
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Countdown 2 -> 1 -> go!
    LaunchedEffect(result, countdown) {
        if (result == BhedResult.PLAYING && countdown > 0) {
            delay(850L)
            countdown--
        }
    }

    // Real-time Hago-style lane pushing physics loop — runs continuously even behind SKIN SHOP!
    LaunchedEffect(result) {
        if (result != BhedResult.PLAYING) return@LaunchedEffect

        // Pre-populate 3 starting sheep so the meadow looks immediately alive like the video!
        if (sheepList.isEmpty()) {
            sheepList.add(FieldSheep((unitSeq++).toLong(), lane = 0, yNorm = 0.34f, isPlayer = false, tier = SheepTier.MEDIUM, skinId = "bhed"))
            sheepList.add(FieldSheep((unitSeq++).toLong(), lane = 2, yNorm = 0.14f, isPlayer = false, tier = SheepTier.SMALL, skinId = "bhed"))
            sheepList.add(FieldSheep((unitSeq++).toLong(), lane = 3, yNorm = 0.72f, isPlayer = false, tier = SheepTier.SMALL, skinId = "bhed"))
        }

        var tickMs = 0
        val dtMs = 45
        while (result == BhedResult.PLAYING) {
            delay(dtMs.toLong())
            tickMs += dtMs

            // Recharge active sheep queue ring smoothly (~0.58s) so player can spawn continuously!
            if (spawnCooldown < 1f) {
                spawnCooldown = (spawnCooldown + dtMs / 580f).coerceAtMost(1f)
            }

            // Decay flash & hit deltas
            if (laneFlashTtl > 0) {
                laneFlashTtl = (laneFlashTtl - dtMs).coerceAtLeast(0)
                if (laneFlashTtl == 0) laneFlashIndex = -1
            }
            if (enemyHitTimer > 0) {
                enemyHitTimer = (enemyHitTimer - dtMs).coerceAtLeast(0)
                if (enemyHitTimer == 0) enemyHitDelta = 0
            }
            if (playerHitTimer > 0) {
                playerHitTimer = (playerHitTimer - dtMs).coerceAtLeast(0)
                if (playerHitTimer == 0) playerHitDelta = 0
            }

            // Decay "No More Space" pills
            for (i in blockedToasts.indices.reversed()) {
                val nt = blockedToasts[i].ttlMs - dtMs
                if (nt <= 0) blockedToasts.removeAt(i) else blockedToasts[i] = blockedToasts[i].copy(ttlMs = nt)
            }

            // Float emoji reactions upward
            for (i in floatingEmojis.indices.reversed()) {
                val fe = floatingEmojis[i]
                val ny = fe.yNorm - 0.015f
                if (ny < 0.12f) floatingEmojis.removeAt(i) else floatingEmojis[i] = fe.copy(yNorm = ny)
            }

            // Periodic opponent (Clay Luna) black sheep spawn!
            if (tickMs % 2100 < dtMs) {
                val lane = Random.nextInt(0, 5)
                val laneCrowded = sheepList.any { !it.isPlayer && it.lane == lane && it.yNorm < 0.16f }
                if (!laneCrowded) {
                    sheepList.add(
                        FieldSheep(
                            id = (unitSeq++).toLong(),
                            lane = lane,
                            yNorm = 0.08f,
                            isPlayer = false,
                            tier = nextEnemyTier,
                            skinId = "bhed",
                            phase = Random.nextFloat() * 6f
                        )
                    )
                    nextEnemyTier = randomTier()
                }
            }

            // Lane-by-lane Hago pushing & clash logic
            val baseSpeed = 0.0085f
            val pushSpeed = 0.0055f
            val toRemove = mutableSetOf<Long>()

            for (lane in 0 until 5) {
                val laneIndices = sheepList.indices.filter { sheepList[it].lane == lane }
                val playerWeight = laneIndices.filter { sheepList[it].isPlayer }.sumOf { sheepList[it].tier.weight }
                val enemyWeight = laneIndices.filter { !sheepList[it].isPlayer }.sumOf { sheepList[it].tier.weight }
                val hasBoth = playerWeight > 0 && enemyWeight > 0

                // Check if opposite sheep are actually meeting head-to-head in this lane
                val touching = hasBoth && run {
                    val minPy = laneIndices.filter { sheepList[it].isPlayer }.minOf { sheepList[it].yNorm }
                    val maxEy = laneIndices.filter { !sheepList[it].isPlayer }.maxOf { sheepList[it].yNorm }
                    maxEy >= minPy - 0.115f && maxEy <= minPy + 0.14f
                }

                for (idx in laneIndices) {
                    val s = sheepList[idx]
                    val deltaY: Float
                    val stunned: Boolean
                    val retreating: Boolean

                    if (touching) {
                        when {
                            playerWeight > enemyWeight -> {
                                // White sheep push black sheep upward!
                                deltaY = -pushSpeed * (1f + (playerWeight - enemyWeight) * 0.20f)
                                stunned = !s.isPlayer
                                retreating = !s.isPlayer
                            }
                            enemyWeight > playerWeight -> {
                                // Black sheep push white sheep downward!
                                deltaY = pushSpeed * (1f + (enemyWeight - playerWeight) * 0.20f)
                                stunned = s.isPlayer
                                retreating = s.isPlayer
                            }
                            else -> {
                                // Never freeze! Lively continuous headbutt tug-of-war surge
                                val lanePhase = tickMs * 0.014 + lane * 1.3
                                deltaY = (sin(lanePhase).toFloat() * 0.0052f) - 0.0018f
                                stunned = false
                                retreating = false
                            }
                        }
                    } else {
                        deltaY = if (s.isPlayer) -baseSpeed else baseSpeed * 0.80f
                        stunned = false
                        retreating = false
                    }

                    val nextY = s.yNorm + deltaY
                    if (s.isPlayer && nextY <= 0.03f) {
                        toRemove.add(s.id)
                        enemyHp = (enemyHp - s.tier.weight).coerceAtLeast(0)
                        enemyHitDelta = -s.tier.weight
                        enemyHitTimer = 950
                        laneFlashIndex = lane
                        laneFlashTtl = 380
                    } else if (!s.isPlayer && nextY >= 0.97f) {
                        toRemove.add(s.id)
                        playerHp = (playerHp - s.tier.weight).coerceAtLeast(0)
                        playerHitDelta = -s.tier.weight
                        playerHitTimer = 950
                        laneFlashIndex = lane
                        laneFlashTtl = 380
                    } else {
                        sheepList[idx] = s.copy(yNorm = nextY, isStunned = stunned, isRetreating = retreating)
                    }
                }
            }

            // Safely remove breached sheep
            for (i in sheepList.indices.reversed()) {
                if (sheepList[i].id in toRemove) sheepList.removeAt(i)
            }

            // Win / Lose check
            if (enemyHp <= 0) {
                result = BhedResult.WON
                onWinReward()
            } else if (playerHp <= 0) {
                result = BhedResult.LOST
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. SKY + CLOUDS + ROLLING HILLS HEADER (exact Hago look!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topInset + 96.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.verticalGradient(listOf(BhedPalette.SkyTop, BhedPalette.SkyBottom))
                    )
                    // Continuously drifting puffy cartoon clouds
                    val c1 = ((w * 0.22f + cloudDrift * w * 1.25f) % (w + 160f)) - 80f
                    val c2 = ((w * 0.72f + cloudDrift * w * 0.90f) % (w + 160f)) - 80f
                    val c3 = ((w * 0.88f + cloudDrift * w * 1.10f) % (w + 160f)) - 80f
                    drawCloud(c1, h * 0.36f, 34f)
                    drawCloud(c2, h * 0.28f, 28f)
                    drawCloud(c3, h * 0.48f, 24f)
                    // Rolling green hills along bottom edge of sky
                    drawOval(BhedPalette.HillLight, Offset(-w * 0.12f, h * 0.62f), Size(w * 0.62f, h * 0.72f))
                    drawOval(BhedPalette.HillDark, Offset(w * 0.32f, h * 0.56f), Size(w * 0.78f, h * 0.78f))
                }

                // Top-left back circle + top-right green Mic circle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topInset + 4.dp, start = 10.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackHome,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.22f))
                            .testTag("bhed_game_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { micOn = !micOn }
                            .testTag("bhed_mic_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (micOn) Color(0xFF00C853) else Color(0xFF757575))
                                .border(1.5.dp, PureWhite, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                contentDescription = "Mic",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Opponent Wooden HP Bar (Clay Luna - 80 - green bar!) pinned near bottom of sky!
                WoodenHpBar(
                    name = "Clay Luna",
                    hp = enemyHp,
                    maxHp = enemyMaxHp,
                    hitDelta = enemyHitDelta,
                    avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
                    isTopOpponent = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 12.dp, end = 12.dp, bottom = 4.dp)
                )
            }

            // 2. MAIN GREEN FIELD: Left vertical queue + wooden fence + SHOP stall + 5 grass lanes!
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(BhedPalette.LaneDark)
            ) {
                // LEFT VERTICAL QUEUE RAIL (exact Hago layout!)
                Column(
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF5D9E1E), Color(0xFF72B729))
                            )
                        )
                        .padding(top = 6.dp, bottom = 6.dp, start = 4.dp, end = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Slot 1: Opponent incoming dark sheep inside wood hole socket
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFF7A451D), Color(0xFF432008))))
                            .border(2.dp, BhedPalette.WoodBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CuteSheepSprite(
                            skinId = "bhed",
                            isEnemy = true,
                            size = 36.dp,
                            facingDown = true
                        )
                    }

                    // Wooden fence gate divider (just like 00:02!)
                    Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
                        val plankColor = Color(0xFFA9672A)
                        val plankDark = Color(0xFF6B3A14)
                        val pw = size.width / 5f
                        for (i in 0 until 5) {
                            drawRoundRect(
                                plankColor,
                                Offset(i * pw + 2f, 2f),
                                Size(pw - 4f, size.height - 4f),
                                CornerRadius(4f, 4f)
                            )
                            drawRoundRect(
                                plankDark,
                                Offset(i * pw + 2f, 2f),
                                Size(pw - 4f, size.height - 4f),
                                CornerRadius(4f, 4f),
                                style = Stroke(1.6f)
                            )
                        }
                        drawRect(Color(0xFF8B4E1D), Offset(0f, size.height * 0.35f), Size(size.width, 5f))
                        drawRect(Color(0xFF8B4E1D), Offset(0f, size.height * 0.72f), Size(size.width, 5f))
                    }

                    // Upcoming 3 dim preview sheep + 1 bright active sheep with cooldown arc!
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        queue.forEachIndexed { idx, tier ->
                            val isActive = idx == queue.lastIndex
                            Box(
                                modifier = Modifier
                                    .size(if (isActive) 56.dp else 44.dp)
                                    .testTag("bhed_queue_slot_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                // White/tan circle background + radial cooldown ring for active slot
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (isActive) {
                                        drawCircle(PureWhite, radius = size.minDimension * 0.45f)
                                        drawCircle(Color(0xFF7D5229), radius = size.minDimension * 0.49f, style = Stroke(6f))
                                        drawArc(
                                            color = if (spawnCooldown >= 0.92f) Color(0xFF00B8D4) else Color(0xFFFFA726),
                                            startAngle = -90f,
                                            sweepAngle = spawnCooldown * 360f,
                                            useCenter = false,
                                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                                        )
                                    } else {
                                        drawCircle(Color(0xFF8A6B4A).copy(alpha = 0.78f), radius = size.minDimension * 0.46f)
                                        drawCircle(Color(0xFFD7C2A8), radius = size.minDimension * 0.46f, style = Stroke(3f))
                                    }
                                }
                                CuteSheepSprite(
                                    skinId = equippedSkinId,
                                    isEnemy = false,
                                    size = when (tier) {
                                        SheepTier.SMALL -> if (isActive) 34.dp else 26.dp
                                        SheepTier.MEDIUM -> if (isActive) 40.dp else 30.dp
                                        SheepTier.LARGE -> if (isActive) 46.dp else 34.dp
                                    },
                                    facingDown = true,
                                    modifier = Modifier.alpha(if (isActive) 1f else 0.70f)
                                )
                            }
                        }
                    }

                    // Red-and-white striped SHOP stall + shared coin count pill!
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showShopOverlay = true }
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("bhed_game_shop_btn")
                    ) {
                        MiniShopStallIcon()
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Black.copy(alpha = 0.38f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldCoinIcon(size = 12.dp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$coins",
                                color = ClubYellow,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // 5-LANE LUSH GREEN MEADOW FIELD
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    val fieldW = maxWidth
                    val fieldH = maxHeight
                    val laneW = fieldW / 5f

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val lw = size.width / 5f
                        for (i in 0 until 5) {
                            val base = if (i % 2 == 0) BhedPalette.LaneLight else BhedPalette.LaneDark
                            drawRect(base, Offset(i * lw, 0f), Size(lw, size.height))

                            // Bright lime flash when a sheep launches or breaches!
                            if (i == laneFlashIndex && laneFlashTtl > 0) {
                                drawRect(
                                    color = Color(0xFFCCFF90).copy(alpha = 0.36f * (laneFlashTtl / 380f)),
                                    topLeft = Offset(i * lw, 0f),
                                    size = Size(lw, size.height)
                                )
                            }

                            // Red glow at bottom when lane shows "No More Space"
                            if (blockedToasts.any { it.lane == i }) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFFD50000).copy(alpha = 0.55f)),
                                        startY = size.height * 0.68f,
                                        endY = size.height
                                    ),
                                    topLeft = Offset(i * lw, size.height * 0.68f),
                                    size = Size(lw, size.height * 0.32f)
                                )
                            }

                            // Subtle grass tuft flecks inside lane
                            val tuftColor = Color(0xFF538E1A).copy(alpha = 0.35f)
                            for (t in 0..7) {
                                val tx = i * lw + lw * (0.18f + ((t * 37 + i * 17) % 60) / 100f)
                                val ty = size.height * (0.06f + t * 0.12f)
                                drawLine(tuftColor, Offset(tx, ty), Offset(tx - 4f, ty - 7f), strokeWidth = 2f, cap = StrokeCap.Round)
                                drawLine(tuftColor, Offset(tx, ty), Offset(tx + 4f, ty - 6f), strokeWidth = 2f, cap = StrokeCap.Round)
                            }
                        }
                        // Soft lane divider borders
                        for (i in 1 until 5) {
                            drawLine(Color(0xFF4D8815).copy(alpha = 0.5f), Offset(i * lw, 0f), Offset(i * lw, size.height), strokeWidth = 2f)
                        }
                        // Subtle left wooden border divider between queue rail & lanes
                        drawRect(Color(0xFF8C4E22), Offset(0f, 0f), Size(5f, size.height))
                    }

                    // Active white & black sheep marching/pushing in their lanes!
                    sheepList.forEach { s ->
                        val spriteDp = s.tier.sizeDp.dp
                        val bob = sin((animPhase + s.phase).toDouble()).toFloat()
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = laneW * (s.lane + 0.5f) - spriteDp / 2f,
                                    y = fieldH * s.yNorm - spriteDp / 2f
                                )
                                .size(spriteDp),
                            contentAlignment = Alignment.Center
                        ) {
                            CuteSheepSprite(
                                skinId = s.skinId,
                                isEnemy = !s.isPlayer,
                                size = spriteDp,
                                facingDown = !s.isPlayer,
                                isStunned = s.isStunned,
                                showWhiteFlag = s.isRetreating,
                                bobOffset = bob
                            )
                            if (s.isStunned) {
                                Text(
                                    text = "Zz",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-6).dp)
                                )
                            }
                        }
                    }

                    // "No More Space" red pill inside blocked lane (exact video match!)
                    blockedToasts.forEach { bt ->
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = laneW * bt.lane + 3.dp,
                                    y = fieldH - 68.dp
                                )
                                .width(laneW - 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFD50000).copy(alpha = 0.90f))
                                .border(1.5.dp, PureWhite.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "No More\nSpace",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 8.5.sp,
                                    lineHeight = 9.5.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Floating text reaction bubbles
                    floatingEmojis.forEach { fe ->
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = fieldW * fe.xFrac - 22.dp,
                                    y = fieldH * fe.yNorm - 14.dp
                                )
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = fe.emoji,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Tappable 5 invisible full-height lane hitboxes
                    Row(modifier = Modifier.fillMaxSize()) {
                        repeat(5) { laneIdx ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { spawnPlayerSheepInLane(laneIdx) }
                                    .testTag("bhed_lane_btn_$laneIdx")
                            )
                        }
                    }

                    // Brief center countdown "2" -> "1"
                    if (countdown > 0 && result == BhedResult.PLAYING) {
                        Box(
                            modifier = Modifier.align(Alignment.Center),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$countdown",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 54.sp,
                                modifier = Modifier
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .padding(horizontal = 24.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Glowing cyan-outlined tap pointer on first turn
                    if (showHandHint && result == BhedResult.PLAYING && !showShopOverlay) {
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = laneW * 0.10f,
                                    y = fieldH * (0.56f + handPulse * 0.03f)
                                )
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E5FF).copy(alpha = 0.30f + handPulse * 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "TAP",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // 3. BOTTOM WOODEN BAR (afv4819 - Power 40 - orange bar!) + EMOJI REACTION BAR
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BhedPalette.LaneDark)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 4.dp, bottom = 6.dp, start = 10.dp, end = 10.dp)
            ) {
                WoodenHpBar(
                    name = "afv4819",
                    hp = playerHp,
                    maxHp = playerMaxHp,
                    hitDelta = playerHitDelta,
                    avatarRes = R.drawable.img_player_avatar_1797738287552,
                    isTopOpponent = false
                )
                Spacer(modifier = Modifier.height(6.dp))
                // Exact bottom reaction bar: ? | 😄 | 😡 | 😭 | 😤 | ✏️
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { showHelpTip = !showHelpTip }
                            .testTag("bhed_help_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF9800))
                                .border(2.dp, PureWhite, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.QuestionMark, contentDescription = "Help", tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                    }

                    listOf("Hi", "Go!", "GG", "Op!").forEachIndexed { idx, label ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { launchEmoji(label) }
                                .testTag("bhed_emoji_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { launchEmoji("Power!") }
                            .testTag("bhed_cheer_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Cheer", tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Quick rules popup when tapping ?
        AnimatedVisibility(
            visible = showHelpTip,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 112.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(BhedPalette.WoodOuter)
                    .border(2.dp, ClubYellow, RoundedCornerShape(16.dp))
                    .clickable { showHelpTip = false }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (isHindi) {
                        "किसी भी लेन पर टैप करके भेड़ भेजें! बड़ी भेड़ छोटी को धकेल कर हरा देगी!"
                    } else {
                        "Tap any grass lane to send sheep! Bigger sheep push weaker sheep back!"
                    },
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // In-game wooden SKIN SHOP modal (opens right over the live battlefield like video 00:28!)
        if (showShopOverlay) {
            BhedSkinShopModalOverlay(
                coins = coins,
                unlockedIds = unlockedIds,
                equippedId = equippedSkinId,
                showPlayButton = false,
                isHindi = isHindi,
                onEquipSkin = onEquipSkin,
                onDrawRandom = onDrawRandom,
                onCoinPillClick = onOpenBonus,
                onCloseOrPlay = { showShopOverlay = false }
            )
        }

        // WIN / LOSE OVERLAY
        if (result != BhedResult.PLAYING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.70f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = if (result == BhedResult.WON) BhedPalette.WoodOuter else Color(0xFF4E342E)
                ) {
                    Column(
                        modifier = Modifier
                            .border(3.dp, ClubYellow, RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (result == BhedResult.WON) {
                                "JEET GAYE JI!\nPUNJAB! PUNJAB! PUNJAB!"
                            } else {
                                "Haar Gaye!\nPhir Se Khelo!"
                            },
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            lineHeight = 29.sp,
                            textAlign = TextAlign.Center
                        )
                        if (result == BhedResult.WON) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoldCoinIcon(size = 22.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+${BhedYudhCatalog.WIN_REWARD_COINS} Coins!",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        GlossyGameButton(
                            text = if (isHindi) "फिर से खेलें" else "PLAY AGAIN",
                            icon = Icons.Rounded.Refresh,
                            topColor = LudoGreenTop,
                            bottomColor = LudoGreenBottom,
                            onClick = { resetBattle() },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        GlossyGameButton(
                            text = "PUNJAB CLUB HOME",
                            topColor = LudoOrangeTop,
                            bottomColor = LudoOrangeBottom,
                            onClick = onBackHome,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WoodenHpBar(
    name: String,
    hp: Int,
    maxHp: Int,
    hitDelta: Int,
    avatarRes: Int,
    isTopOpponent: Boolean,
    modifier: Modifier = Modifier
) {
    val ratio = (hp.toFloat() / maxHp).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        // Player name label above (top) or below (bottom) bar
        Text(
            text = name,
            color = if (isTopOpponent) Color(0xFFFFF8E1) else Color(0xFFFFE0B2),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier
                .align(if (isTopOpponent) Alignment.TopStart else Alignment.BottomStart)
                .padding(start = 52.dp)
        )

        // Rich brown wooden progress bar track
        Box(
            modifier = Modifier
                .align(if (isTopOpponent) Alignment.BottomCenter else Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 26.dp, top = if (isTopOpponent) 0.dp else 4.dp, bottom = if (isTopOpponent) 2.dp else 0.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BhedPalette.WoodOuter)
                .border(2.dp, BhedPalette.WoodBorder, RoundedCornerShape(8.dp))
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.verticalGradient(
                            if (isTopOpponent) {
                                listOf(BhedPalette.HpGreenTop, BhedPalette.HpGreenBottom)
                            } else {
                                listOf(BhedPalette.HpOrangeTop, BhedPalette.HpOrangeBottom)
                            }
                        )
                    )
            )
            // Centered HP number ("80" or "40")
            Text(
                text = "$hp",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.Center)
            )
            // Flashing red damage delta (-2, -4, -6) on right edge!
            if (hitDelta < 0) {
                Text(
                    text = "$hitDelta",
                    color = Color(0xFFFF5252),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp)
                )
            }
        }

        // Overlapping circular avatar on left edge!
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(46.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(BhedPalette.WoodDark)
                .border(2.5.dp, BhedPalette.WoodBorder, CircleShape)
        ) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(cx: Float, cy: Float, r: Float) {
    val c = Color.White.copy(alpha = 0.88f)
    drawCircle(c, r, Offset(cx, cy))
    drawCircle(c, r * 0.78f, Offset(cx - r * 0.9f, cy + r * 0.16f))
    drawCircle(c, r * 0.74f, Offset(cx + r * 0.92f, cy + r * 0.18f))
    drawRoundRect(c, Offset(cx - r * 1.45f, cy + r * 0.08f), Size(r * 2.9f, r * 0.82f), CornerRadius(r * 0.4f, r * 0.4f))
}
