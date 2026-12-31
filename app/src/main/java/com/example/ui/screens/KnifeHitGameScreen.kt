package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MobileGreen
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val NavyTop = Color(0xFF0A2450)
private val NavyMid = Color(0xFF061634)
private val NavyBottom = Color(0xFF030B1D)
private val NavyLine = Color(0xFF173F7A)

private val YouBlue = Color(0xFF2196F3)
private val YouBlueDark = Color(0xFF0D47A1)

private val DiscBlack = Color(0xFF0A0D12)
private val DiscRimDark = Color(0xFF232A36)
private val HagoYellow = Color(0xFFFFD600)
private val HagoOrange = Color(0xFFFF6D00)
private val HagoOrangeDark = Color(0xFFE65100)

private val SteelBlade = Color(0xFFE8EEF5)
private val SteelDark = Color(0xFF64748B)
private val RedHandle = Color(0xFFE53935)
private val YellowHandle = Color(0xFFFFD600)
private val BigKnifeHandle = Color(0xFF4E342E)
private val HitFlashGold = Color(0xFFFFE066)

private const val MATCH_TIMER_SECONDS = 120
private const val MAX_LEVEL = 9
private const val HAGO_BOX_COUNT = 12
private const val LOSE_ENCOURAGE_MSG = "Koi gal nahi ji! Phir se try karo!"

private enum class KnifeGameState {
    PLAYING,
    KNIFE_FALLING,
    SECOND_CHANCE,
    SHATTERING,
    ENDED
}

private enum class WheelStyle {
    YELLOW_WOOD,
    HAGO_BLACK_DISC,
    ORANGE_STAR,
    CANDY_RED_PINK,
    CANDY_LIGHT_PINK
}

private data class StuckKnife(
    val angleDeg: Float,
    val handleColor: Color
)

private data class LevelSpec(
    val level: Int,
    val title: String,
    val style: WheelStyle,
    val baseSpeed: Float,
    val knivesToThrow: Int,
    val presetKnives: List<StuckKnife>,
    val chunkA: Color,
    val chunkB: Color,
    val isBoss: Boolean = false
)

// Levels 1..9 — starts very slow on Level 1, exact HAGO wheel order!
private val gameLevels = listOf(
    LevelSpec(
        level = 1,
        title = "Lakdi Peeli Chakri",
        style = WheelStyle.YELLOW_WOOD,
        baseSpeed = 58f, // Very slow & gentle on Level 1!
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(30f, RedHandle),
            StuckKnife(210f, YellowHandle)
        ),
        chunkA = Color(0xFFFFD54F),
        chunkB = Color(0xFFC58210)
    ),
    LevelSpec(
        level = 2,
        title = "Lakdi Peeli Chakri",
        style = WheelStyle.YELLOW_WOOD,
        baseSpeed = 76f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(25f, RedHandle),
            StuckKnife(145f, YellowHandle),
            StuckKnife(265f, RedHandle)
        ),
        chunkA = Color(0xFFFFD54F),
        chunkB = Color(0xFFC58210)
    ),
    LevelSpec(
        level = 3,
        title = "BOSS FIGHT • HAGO Disc",
        style = WheelStyle.HAGO_BLACK_DISC,
        baseSpeed = 98f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(20f, YellowHandle),
            StuckKnife(200f, RedHandle)
        ),
        chunkA = DiscBlack,
        chunkB = HagoOrange,
        isBoss = true
    ),
    LevelSpec(
        level = 4,
        title = "Santra Chakri",
        style = WheelStyle.ORANGE_STAR,
        baseSpeed = 108f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(40f, RedHandle),
            StuckKnife(220f, YellowHandle)
        ),
        chunkA = Color(0xFFFFCA28),
        chunkB = Color(0xFFFB8C00)
    ),
    LevelSpec(
        level = 5,
        title = "Santra Chakri",
        style = WheelStyle.ORANGE_STAR,
        baseSpeed = 122f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(30f, YellowHandle),
            StuckKnife(150f, RedHandle),
            StuckKnife(270f, YellowHandle)
        ),
        chunkA = Color(0xFFFFB300),
        chunkB = Color(0xFFE65100)
    ),
    LevelSpec(
        level = 6,
        title = "BOSS FIGHT • HAGO Disc",
        style = WheelStyle.HAGO_BLACK_DISC,
        baseSpeed = 130f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(20f, RedHandle),
            StuckKnife(140f, YellowHandle),
            StuckKnife(260f, RedHandle)
        ),
        chunkA = DiscBlack,
        chunkB = HagoOrange,
        isBoss = true
    ),
    LevelSpec(
        level = 7,
        title = "Gulabi Toffee",
        style = WheelStyle.CANDY_RED_PINK,
        baseSpeed = 134f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(50f, RedHandle),
            StuckKnife(230f, YellowHandle)
        ),
        chunkA = Color(0xFFE53935),
        chunkB = Color(0xFFF48FB1)
    ),
    LevelSpec(
        level = 8,
        title = "Halki Gulabi Toffee",
        style = WheelStyle.CANDY_LIGHT_PINK,
        baseSpeed = 142f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(15f, YellowHandle),
            StuckKnife(135f, RedHandle),
            StuckKnife(255f, YellowHandle)
        ),
        chunkA = Color(0xFFF8BBD0),
        chunkB = PureWhite
    ),
    LevelSpec(
        level = 9,
        title = "BOSS FIGHT • HAGO Disc",
        style = WheelStyle.HAGO_BLACK_DISC,
        baseSpeed = 152f,
        knivesToThrow = 6,
        presetKnives = listOf(
            StuckKnife(0f, YellowHandle),
            StuckKnife(120f, RedHandle),
            StuckKnife(240f, YellowHandle)
        ),
        chunkA = DiscBlack,
        chunkB = HagoOrange,
        isBoss = true
    )
)

private fun specForLevel(level: Int): LevelSpec =
    gameLevels.find { it.level == level } ?: gameLevels.first()

private data class WheelShard(
    val vx: Float,
    val vy: Float,
    val rot: Float,
    val vRot: Float,
    val color: Color,
    val w: Float,
    val h: Float
)

private data class FloatingKnifeEmoji(
    val id: Long,
    val emoji: String,
    val xFrac: Float,
    val yNorm: Float
)

@Composable
fun KnifeHitGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Solo mode: only YOU starting at Level 1 with Timer 120!
    var level by remember { mutableIntStateOf(1) }
    var timerSec by remember { mutableIntStateOf(MATCH_TIMER_SECONDS) }
    var knivesLeft by remember { mutableIntStateOf(6) }
    var usedSecondChanceOnLevel by remember { mutableStateOf(false) }

    var gameState by remember { mutableStateOf(KnifeGameState.PLAYING) }
    var didWin by remember { mutableStateOf(false) }
    var endedByTime by remember { mutableStateOf(false) }
    var endMessage by remember { mutableStateOf("") }

    var bannerText by remember { mutableStateOf<String?>(null) }
    var bannerIsAlert by remember { mutableStateOf(false) }
    var showBossOverlay by remember { mutableStateOf(false) }
    var showLevelUpOverlay by remember { mutableStateOf(false) }
    var levelUpNumber by remember { mutableIntStateOf(1) }

    val stuckKnives = remember {
        mutableStateListOf<StuckKnife>().apply { addAll(specForLevel(1).presetKnives) }
    }
    val shards = remember { mutableStateListOf<WheelShard>() }
    val floatingEmojis = remember { mutableStateListOf<FloatingKnifeEmoji>() }
    var emojiSeq by remember { mutableIntStateOf(1) }

    var wheelAngleDeg by remember { mutableFloatStateOf(0f) }
    var currentSpeedDeg by remember { mutableFloatStateOf(specForLevel(1).baseSpeed) }
    val hitPulse = remember { Animatable(0f) }
    val throwProgress = remember { Animatable(0f) }
    var isThrowing by remember { mutableStateOf(false) }
    var shatterProgress by remember { mutableFloatStateOf(0f) }
    var fallProgress by remember { mutableFloatStateOf(0f) }

    val spec = specForLevel(level)

    fun loadLevel(targetLevel: Int, resetSecondChance: Boolean) {
        val clamped = targetLevel.coerceIn(1, MAX_LEVEL)
        val next = specForLevel(clamped)
        level = clamped
        knivesLeft = next.knivesToThrow
        stuckKnives.clear()
        stuckKnives.addAll(next.presetKnives)
        shards.clear()
        shatterProgress = 0f
        fallProgress = 0f
        currentSpeedDeg = next.baseSpeed
        isThrowing = false
        if (resetSecondChance) {
            usedSecondChanceOnLevel = false
        }
        gameState = KnifeGameState.PLAYING
    }

    fun retrySameLevelFromSecondChance() {
        loadLevel(targetLevel = level, resetSecondChance = false)
    }

    fun retryAfterLose() {
        if (endedByTime) {
            // Full fresh solo run when timer hit 0
            timerSec = MATCH_TIMER_SECONDS
            didWin = false
            endedByTime = false
            endMessage = ""
            bannerText = null
            showBossOverlay = false
            showLevelUpOverlay = false
            loadLevel(1, resetSecondChance = true)
        } else {
            // Same level restart on knife collision LOSE
            if (timerSec < 15) timerSec = 30
            didWin = false
            endedByTime = false
            endMessage = ""
            bannerText = null
            loadLevel(level, resetSecondChance = true)
        }
    }

    fun launchEmoji(emoji: String) {
        floatingEmojis.add(
            FloatingKnifeEmoji(
                id = (emojiSeq++).toLong(),
                emoji = emoji,
                xFrac = 0.20f + Random.nextFloat() * 0.60f,
                yNorm = 0.85f
            )
        )
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Solo Timer 120 -> 0 (no opponent!)
    LaunchedEffect(gameState) {
        if (gameState != KnifeGameState.PLAYING) return@LaunchedEffect
        while (gameState == KnifeGameState.PLAYING) {
            delay(1000L)
            if (timerSec > 0) timerSec -= 1

            if (timerSec <= 0) {
                endedByTime = true
                didWin = false
                endMessage = LOSE_ENCOURAGE_MSG
                gameState = KnifeGameState.ENDED
            }
        }
    }

    // Auto-dismiss notification banner
    LaunchedEffect(bannerText) {
        if (bannerText != null) {
            delay(2000L)
            bannerText = null
        }
    }

    // Floating emojis loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(32L)
            for (i in floatingEmojis.indices.reversed()) {
                val fe = floatingEmojis[i]
                val nextY = fe.yNorm - 0.018f
                if (nextY < 0.08f) floatingEmojis.removeAt(i) else floatingEmojis[i] = fe.copy(yNorm = nextY)
            }
        }
    }

    // Gentle spinning wheel: very slow on Level 1, gradual speed-up with occasional pauses/reversals
    LaunchedEffect(gameState, level) {
        if (gameState != KnifeGameState.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        var modeTimer = 0f
        var dir = 1f
        var speedMult = 1f
        while (gameState == KnifeGameState.PLAYING) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    modeTimer += dt
                    val interval = if (level == 1) 3.4f else 2.4f
                    if (modeTimer > interval) {
                        modeTimer = 0f
                        val r = Random.nextInt(100)
                        when {
                            level == 1 -> {
                                // Keep Level 1 calm, steady, and slow!
                                speedMult = if (r < 25) 0.72f else 1.0f
                                dir = 1f
                            }
                            r < 18 -> speedMult = 0f
                            r < 38 -> {
                                dir = -dir
                                speedMult = 1.08f
                            }
                            r < 68 -> speedMult = 1.24f
                            else -> speedMult = 0.65f
                        }
                    }
                    val target = spec.baseSpeed * dir * speedMult
                    currentSpeedDeg += (target - currentSpeedDeg) * (dt * 4.5f).coerceAtMost(1f)
                    wheelAngleDeg = ((wheelAngleDeg + currentSpeedDeg * dt) % 360f + 360f) % 360f
                }
                lastNanos = nanos
            }
        }
    }

    // Knife-on-knife collision: give 1 SECOND CHANCE on this level before showing LOSE!
    LaunchedEffect(gameState) {
        if (gameState != KnifeGameState.KNIFE_FALLING) return@LaunchedEffect
        fallProgress = 0f
        val startMs = System.currentTimeMillis()
        while (fallProgress < 1f) {
            delay(16L)
            fallProgress = ((System.currentTimeMillis() - startMs) / 680f).coerceAtMost(1f)
        }

        if (!usedSecondChanceOnLevel) {
            usedSecondChanceOnLevel = true
            gameState = KnifeGameState.SECOND_CHANCE
        } else {
            didWin = false
            endedByTime = false
            endMessage = LOSE_ENCOURAGE_MSG
            gameState = KnifeGameState.ENDED
        }
    }

    // Wheel shatter -> flying shards -> BOSS FIGHT (before Levels 3, 6, 9) -> Level X!
    LaunchedEffect(gameState) {
        if (gameState != KnifeGameState.SHATTERING) return@LaunchedEffect
        shards.clear()
        val dirs = listOf(
            -260f to -220f, 260f to -220f, -240f to 220f, 240f to 220f,
            0f to -300f, -310f to 10f, 310f to 10f, 0f to 280f
        )
        dirs.forEachIndexed { idx, (vx, vy) ->
            shards.add(
                WheelShard(
                    vx = vx * 1.2f + Random.nextFloat() * 50f - 25f,
                    vy = vy * 1.15f + Random.nextFloat() * 50f - 25f,
                    rot = Random.nextFloat() * 360f,
                    vRot = Random.nextFloat() * 580f - 290f,
                    color = if (idx % 2 == 0) spec.chunkA else spec.chunkB,
                    w = 46f + Random.nextFloat() * 22f,
                    h = 30f + Random.nextFloat() * 16f
                )
            )
        }

        shatterProgress = 0f
        val startMs = System.currentTimeMillis()
        while (shatterProgress < 1f) {
            delay(16L)
            shatterProgress = ((System.currentTimeMillis() - startMs) / 760f).coerceAtMost(1f)
        }

        if (level >= MAX_LEVEL) {
            didWin = true
            endedByTime = true
            endMessage = "Badhai ji! Saare Levels Jeet Gaye!"
            gameState = KnifeGameState.ENDED
            return@LaunchedEffect
        }

        val nextLv = level + 1
        val nextSpec = specForLevel(nextLv)
        if (nextSpec.isBoss) {
            showBossOverlay = true
            delay(1100L)
            showBossOverlay = false
        }

        levelUpNumber = nextLv
        showLevelUpOverlay = true
        delay(850L)
        showLevelUpOverlay = false

        loadLevel(nextLv, resetSecondChance = true)
    }

    fun throwKnife() {
        if (gameState != KnifeGameState.PLAYING || knivesLeft <= 0 || isThrowing) return
        isThrowing = true
        val prevCount = knivesLeft
        knivesLeft -= 1
        scope.launch {
            throwProgress.snapTo(0f)
            throwProgress.animateTo(1f, animationSpec = tween(durationMillis = 85, easing = LinearEasing))

            val impactAngle = ((180f - wheelAngleDeg) % 360f + 360f) % 360f
            val collided = stuckKnives.any { k ->
                val d = abs(k.angleDeg - impactAngle)
                d < 18f || d > 342f
            }

            if (collided) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                throwProgress.snapTo(0f)
                isThrowing = false
                gameState = KnifeGameState.KNIFE_FALLING
            } else {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val handleColor = if (prevCount % 2 == 0) YellowHandle else RedHandle
                stuckKnives.add(StuckKnife(impactAngle, handleColor))
                scope.launch {
                    hitPulse.snapTo(1f)
                    hitPulse.animateTo(0f, animationSpec = tween(140))
                }
                throwProgress.snapTo(0f)
                isThrowing = false
                if (knivesLeft == 0) {
                    gameState = KnifeGameState.SHATTERING
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = ::throwKnife
            )
            .testTag("knife_hit_screen")
    ) {
        // Dark navy vertical-line wall background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(NavyTop, NavyMid, NavyBottom)))
            val stripeW = 46.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(NavyLine.copy(alpha = 0.58f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.5f)
                x += stripeW
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = topInset + 4.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. TOP BAR: Back | YOU Level X (Blue) | BIG Timer 120 (Solo Mode!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .testTag("knife_hit_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }

                Spacer(modifier = Modifier.width(8.dp))

                PlayerHeaderPill(
                    label = "YOU",
                    levelText = "Level $level",
                    topColor = YouBlue,
                    bottomColor = YouBlueDark,
                    borderColor = Color(0xFF90CAF9),
                    isLeft = true,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(10.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (timerSec <= 15) Color(0xFFD50000) else Color(0xFF0A1630))
                        .border(3.dp, ClubYellow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TIME", color = ClubYellow, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$timerSec",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Banner / Stage pill
            Box(modifier = Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                if (bannerText != null) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = true,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (bannerIsAlert) Color(0xFFC62828) else Color(0xFFEF6C00))
                                .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = bannerText.orEmpty(),
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (spec.isBoss) {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFB71C1C), Color(0xFFD84315), Color(0xFFB71C1C))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0E2A5C), Color(0xFF153B7E))
                                    )
                                }
                            )
                            .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                            .padding(horizontal = 14.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (spec.isBoss) "LEVEL $level • BOSS FIGHT" else "LEVEL $level • ${spec.title}",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            // 2. ARENA
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val arenaW = maxWidth
                val arenaH = maxHeight

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onPress = { throwKnife() })
                        }
                ) {
                    val cx = size.width * 0.50f
                    val cy = size.height * 0.36f
                    val radius = (size.minDimension * 0.27f).coerceAtLeast(86.dp.toPx())
                    val pulse = hitPulse.value * 9f
                    val center = Offset(cx, cy - pulse)

                    if (gameState != KnifeGameState.SHATTERING) {
                        if (spec.isBoss) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(HagoOrange.copy(alpha = 0.26f), Color.Transparent),
                                    center = center,
                                    radius = radius * 1.38f
                                ),
                                radius = radius * 1.38f,
                                center = center
                            )
                        }

                        stuckKnives.forEach { k ->
                            rotate(degrees = wheelAngleDeg + k.angleDeg - 180f, pivot = center) {
                                drawKnifeSprite(
                                    cx = cx,
                                    tipY = center.y + radius - 26f,
                                    scale = 1.06f,
                                    handleColor = k.handleColor
                                )
                            }
                        }

                        if (hitPulse.value > 0f) {
                            drawCircle(HitFlashGold.copy(alpha = hitPulse.value * 0.45f), radius + 22f, center)
                        }

                        rotate(degrees = wheelAngleDeg, pivot = center) {
                            drawWheelByStyle(spec.style, center, radius, textMeasurer)
                        }

                        // Upright dead-centered HAGO yellow badge on BOSS levels (3, 6, 9)
                        if (spec.style == WheelStyle.HAGO_BLACK_DISC) {
                            drawHagoCenterBadge(center, radius * 0.50f, textMeasurer)
                        }
                    } else {
                        val t = shatterProgress
                        shards.forEach { s ->
                            val sx = center.x + s.vx * t
                            val sy = center.y + s.vy * t + 340f * t * t
                            rotate(degrees = s.rot + s.vRot * t, pivot = Offset(sx, sy)) {
                                drawRoundRect(
                                    color = s.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                                    topLeft = Offset(sx - s.w / 2f, sy - s.h / 2f),
                                    size = Size(s.w, s.h),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }

                    when (gameState) {
                        KnifeGameState.PLAYING -> if (knivesLeft > 0 || isThrowing) {
                            val startY = size.height * 0.77f
                            val endY = cy + radius + 8f
                            val curY = startY + (endY - startY) * throwProgress.value
                            drawKnifeSprite(cx = cx, tipY = curY, scale = 1.40f, handleColor = BigKnifeHandle)
                        }
                        KnifeGameState.KNIFE_FALLING -> {
                            val fy = (cy + radius + 10f) + fallProgress * (size.height * 0.65f)
                            val rot = fallProgress * 460f
                            val fx = cx + fallProgress * 55f
                            rotate(degrees = rot, pivot = Offset(fx, fy + 40f)) {
                                drawKnifeSprite(cx = fx, tipY = fy, scale = 1.30f, handleColor = RedHandle)
                            }
                        }
                        else -> Unit
                    }
                }

                // LEFT SIDE: 6 small knives
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.36f))
                        .border(1.2.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(6) { idx ->
                        SmallKnifeSlot(
                            active = idx < knivesLeft,
                            modifier = Modifier.size(width = 34.dp, height = 16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HagoOrange)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$knivesLeft",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                }

                // Solo mode: clean right edge (no opponent tool button)

                // Floating reaction pills
                floatingEmojis.forEach { fe ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = arenaW * fe.xFrac - 24.dp,
                                y = arenaH * fe.yNorm - 14.dp
                            )
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .border(1.dp, ClubYellow, RoundedCornerShape(50.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = fe.emoji,
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }

                // BOSS FIGHT Overlay (before Levels 3, 6, 9)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showBossOverlay,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFB71C1C), Color(0xFF4A0000))))
                            .border(3.5.dp, ClubYellow, RoundedCornerShape(22.dp))
                            .padding(horizontal = 28.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "BOSS FIGHT",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            letterSpacing = 1.8.sp
                        )
                    }
                }

                // Level Up Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = showLevelUpOverlay,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF0A1F44).copy(alpha = 0.94f))
                            .border(3.dp, ClubYellow, RoundedCornerShape(22.dp))
                            .padding(horizontal = 32.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Level $levelUpNumber",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp
                        )
                    }
                }
            }

            Text(
                text = "Tap anywhere  •  $knivesLeft knives left  •  Mauka: ${if (usedSecondChanceOnLevel) "0" else "1"}",
                color = PureWhite.copy(alpha = 0.88f),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            // 3. BOTTOM 4 EMOJIS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50.dp))
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Sad", "Haha", "Cry", "Mad").forEachIndexed { idx, label ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clickable { launchEmoji(label) }
                            .testTag("knife_emoji_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 4. SECOND CHANCE POPUP (1 baar mauka — do not show LOSE immediately!)
        if (gameState == KnifeGameState.SECOND_CHANCE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF0E2347),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(3.dp, ClubYellow, RoundedCornerShape(26.dp))
                        .testTag("knife_second_chance_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "1 Mauka Aur!",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Chaku takra gaya, par aapko 1 baar aur mauka mil raha hai! Level $level se hi shuru hoga.",
                            color = PureWhite.copy(alpha = 0.92f),
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = ::retrySameLevelFromSecondChance,
                            colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("knife_second_chance_retry")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Phir Se Khelo", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // 5. END DIALOG: WIN / LOSE
        if (gameState == KnifeGameState.ENDED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (didWin) Color(0xFF0E2B1E) else Color(0xFF2B0B14),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .border(3.dp, if (didWin) ClubYellow else Color(0xFFFF5252), RoundedCornerShape(26.dp))
                        .testTag("knife_end_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (didWin) "WIN" else "LOSE",
                            color = if (didWin) ClubYellow else Color(0xFFFF8A80),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (didWin) endMessage else LOSE_ENCOURAGE_MSG,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.30f))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("YOUR LEVEL", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Level $level", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("TIME LEFT", color = ClubYellow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${timerSec}s", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = ::retryAfterLose,
                            colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("knife_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Phir Se Khelo", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = MobileGreen, contentColor = PureWhite),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("PUNJAB CLUB HOME", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHeaderPill(
    label: String,
    levelText: String,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(vertical = 5.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (isLeft) MiniAvatar(Color(0xFF1565C0))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
        ) {
            Text(label, color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 9.5.sp, maxLines = 1)
            Text(levelText, color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, maxLines = 1)
        }
        if (!isLeft) MiniAvatar(Color(0xFFAD1457))
    }
}

@Composable
private fun MiniAvatar(bgColor: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, PureWhite, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Person, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SmallKnifeSlot(active: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.alpha(if (active) 1f else 0.16f)) {
        val h = size.height
        val w = size.width
        val cy = h / 2f
        drawRoundRect(
            color = if (active) Color(0xFFD84315) else Color.White,
            topLeft = Offset(0f, cy - h * 0.22f),
            size = Size(w * 0.30f, h * 0.44f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = if (active) ClubYellow else Color.White,
            topLeft = Offset(w * 0.28f, cy - h * 0.44f),
            size = Size(w * 0.10f, h * 0.88f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        val blade = Path().apply {
            moveTo(w * 0.38f, cy - h * 0.24f)
            lineTo(w, cy)
            lineTo(w * 0.38f, cy + h * 0.24f)
            close()
        }
        drawPath(blade, if (active) SteelBlade else Color.White)
    }
}

private fun DrawScope.drawWheelByStyle(
    style: WheelStyle,
    center: Offset,
    radius: Float,
    textMeasurer: TextMeasurer
) {
    when (style) {
        WheelStyle.YELLOW_WOOD -> {
            // Thick dark wood bark outer rim
            drawCircle(Color(0xFF5D3411), radius, center)
            // Warm golden-yellow cut wood interior
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFD54F), Color(0xFFF5B727), Color(0xFFC58210)),
                    center = center,
                    radius = radius * 0.89f
                ),
                radius = radius * 0.89f,
                center = center
            )
            // Concentric growth rings
            drawCircle(Color(0xFFB56E0C).copy(alpha = 0.55f), radius * 0.72f, center, style = Stroke(4.5f))
            drawCircle(Color(0xFFB56E0C).copy(alpha = 0.45f), radius * 0.50f, center, style = Stroke(4f))
            drawCircle(Color(0xFFB56E0C).copy(alpha = 0.35f), radius * 0.28f, center, style = Stroke(3.5f))
            drawCircle(Color(0xFF8C4E12), radius * 0.11f, center)
            // Subtle radial grain marks so wheel spin is immediately obvious!
            drawLine(Color(0xFFB56E0C).copy(alpha = 0.5f), center, Offset(center.x, center.y - radius * 0.84f), strokeWidth = 4f)
            drawLine(Color(0xFFB56E0C).copy(alpha = 0.45f), center, Offset(center.x + radius * 0.70f, center.y + radius * 0.42f), strokeWidth = 3.5f)
            drawLine(Color(0xFFB56E0C).copy(alpha = 0.45f), center, Offset(center.x - radius * 0.68f, center.y + radius * 0.45f), strokeWidth = 3.5f)
            // Small natural wood knot oval
            drawOval(Color(0xFFB56E0C).copy(alpha = 0.65f), Offset(center.x - radius * 0.42f, center.y - radius * 0.28f), Size(22f, 14f))
            // Outer bark border polish
            drawCircle(Color(0xFF3E2209), radius, center, style = Stroke(5f))
        }
        WheelStyle.HAGO_BLACK_DISC -> {
            drawCircle(DiscBlack, radius, center)
            drawCircle(DiscRimDark, radius, center, style = Stroke(7f))
            drawCircle(Color.White.copy(alpha = 0.08f), radius * 0.72f, center, style = Stroke(2.5f))
            val qStyle = TextStyle(
                color = PureWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontFamily = PoppinsFontFamily
            )
            val qLayout = textMeasurer.measure("?", style = qStyle)
            for (i in 0 until HAGO_BOX_COUNT) {
                val angRad = (Math.PI * 2.0 * i) / HAGO_BOX_COUNT
                val bx = center.x + (cos(angRad) * (radius - 16f)).toFloat()
                val by = center.y + (sin(angRad) * (radius - 16f)).toFloat()
                rotate(degrees = i * (360f / HAGO_BOX_COUNT) + 90f, pivot = Offset(bx, by)) {
                    drawRoundRect(
                        color = HagoOrange,
                        topLeft = Offset(bx - 12f, by - 12f),
                        size = Size(24f, 24f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawRoundRect(
                        color = HagoOrangeDark,
                        topLeft = Offset(bx - 12f, by - 12f),
                        size = Size(24f, 24f),
                        cornerRadius = CornerRadius(5f, 5f),
                        style = Stroke(2f)
                    )
                    drawText(qLayout, topLeft = Offset(bx - qLayout.size.width / 2f, by - qLayout.size.height / 2f))
                }
            }
        }
        WheelStyle.ORANGE_STAR -> {
            drawCircle(Color(0xFFFFF8E1), radius, center)
            for (i in 0 until 8) {
                drawArc(
                    color = if (i % 2 == 0) Color(0xFFFFCA28) else Color(0xFFFF9800),
                    startAngle = i * 45f + 2f,
                    sweepAngle = 41f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
                    size = Size(radius * 1.72f, radius * 1.72f)
                )
            }
            drawCircle(Color(0xFFFB8C00), radius, center, style = Stroke(18f))
            drawCircle(Color(0xFFFFE082), radius - 10f, center, style = Stroke(4f))
            drawWhiteStar(center, outerR = radius * 0.30f, innerR = radius * 0.13f)
        }
        WheelStyle.CANDY_RED_PINK -> {
            for (i in 0 until 12) {
                drawArc(
                    color = if (i % 2 == 0) Color(0xFFE53935) else Color(0xFFF48FB1),
                    startAngle = i * 30f,
                    sweepAngle = 30f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f)
                )
            }
            drawCircle(Color(0xFFFFEBEE), radius * 0.24f, center)
            drawCircle(Color(0xFFB71C1C), radius, center, style = Stroke(14f))
        }
        WheelStyle.CANDY_LIGHT_PINK -> {
            for (i in 0 until 12) {
                drawArc(
                    color = if (i % 2 == 0) Color(0xFFF8BBD0) else PureWhite,
                    startAngle = i * 30f,
                    sweepAngle = 30f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f)
                )
            }
            drawCircle(Color(0xFFFCE4EC), radius * 0.26f, center)
            drawCircle(Color(0xFFEC407A), radius, center, style = Stroke(14f))
        }
    }
}

private fun DrawScope.drawHagoCenterBadge(
    center: Offset,
    innerRadius: Float,
    textMeasurer: TextMeasurer
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF176), HagoYellow, Color(0xFFFFC107)),
            center = center,
            radius = innerRadius
        ),
        radius = innerRadius,
        center = center
    )
    drawCircle(HagoOrange, innerRadius, center, style = Stroke(width = 5f))
    val hagoStyle = TextStyle(
        color = DiscBlack,
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 20.sp,
        letterSpacing = 1.sp
    )
    val hagoLayout = textMeasurer.measure("HAGO", style = hagoStyle)
    drawText(
        textLayoutResult = hagoLayout,
        topLeft = Offset(
            x = center.x - hagoLayout.size.width / 2f,
            y = center.y - hagoLayout.size.height / 2f
        )
    )
}

private fun DrawScope.drawWhiteStar(center: Offset, outerR: Float, innerR: Float) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (PI / 2.0) + (i * PI / 5.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y - (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, PureWhite)
    drawPath(path, Color(0xFFFB8C00), style = Stroke(width = 3f))
}

private fun DrawScope.drawKnifeSprite(cx: Float, tipY: Float, scale: Float, handleColor: Color) {
    val bladeW = 12f * scale
    val bladeH = 68f * scale
    val guardW = 32f * scale
    val guardH = 10f * scale
    val handleW = 13f * scale
    val handleH = 40f * scale

    val bladePath = Path().apply {
        moveTo(cx, tipY)
        lineTo(cx - bladeW / 2f, tipY + bladeH)
        lineTo(cx + bladeW / 2f, tipY + bladeH)
        close()
    }
    drawPath(bladePath, SteelBlade)
    drawPath(bladePath, SteelDark, style = Stroke(width = 2.2f))
    drawLine(SteelDark, Offset(cx, tipY + 4f), Offset(cx, tipY + bladeH), strokeWidth = 2.2f)
    drawRoundRect(
        color = ClubYellow,
        topLeft = Offset(cx - guardW / 2f, tipY + bladeH),
        size = Size(guardW, guardH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF5D4037),
        topLeft = Offset(cx - guardW / 2f, tipY + bladeH),
        size = Size(guardW, guardH),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 1.8f)
    )
    drawRoundRect(
        color = handleColor,
        topLeft = Offset(cx - handleW / 2f, tipY + bladeH + guardH),
        size = Size(handleW, handleH),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(cx - handleW / 2f, tipY + bladeH + guardH),
        size = Size(handleW, handleH),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 1.6f)
    )
    drawCircle(PureWhite.copy(alpha = 0.90f), 2.8f * scale, Offset(cx, tipY + bladeH + guardH + handleH * 0.55f))
}
