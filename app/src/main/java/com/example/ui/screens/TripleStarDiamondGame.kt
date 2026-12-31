package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

private data class TsdCoinParticle(
    val xFraction: Float,
    val speed: Float,
    val size: Float,
    val phase: Float,
    val spinRate: Float,
    val isGem: Boolean
)

/**
 * Full-screen Triple Star Diamond 3-reel classic spinner game.
 * Shares identical visuals, mechanics, and free virtual-coin wallet between
 * the Room 4-dots button (next to Mute) and the Home screen Hot Games feed.
 * Entertainment only — no real money or cash-out.
 */
@Composable
fun TripleStarDiamondGameOverlay(
    onClose: () -> Unit,
    onBigWin: ((winAmount: Long, multiplier: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var credits by remember { mutableLongStateOf(TripleStarDiamondEngine.loadCredits(context)) }
    var bestWin by remember { mutableLongStateOf(TripleStarDiamondEngine.loadBestWin(context)) }
    var betIndex by remember { mutableIntStateOf(2) }
    var spinCount by remember { mutableIntStateOf(0) }
    var activeTheme by remember { mutableStateOf(DiamondSlotTheme.RUBY) }
    var isAutoOn by remember { mutableStateOf(false) }
    var showPaytable by remember { mutableStateOf(false) }

    var isSpinning by remember { mutableStateOf(false) }
    var reelSpinning by remember { mutableStateOf(listOf(false, false, false)) }
    var displayedReels by remember {
        mutableStateOf(
            listOf(
                listOf(DiamondSlotSymbol.BAR_DOUBLE, DiamondSlotSymbol.RED_SEVEN, DiamondSlotSymbol.BAR_SINGLE),
                listOf(DiamondSlotSymbol.BAR_TRIPLE, DiamondSlotSymbol.GEM_MEDALLION, DiamondSlotSymbol.RED_SEVEN),
                listOf(DiamondSlotSymbol.BAR_SINGLE, DiamondSlotSymbol.RED_SEVEN, DiamondSlotSymbol.BAR_DOUBLE)
            )
        )
    }

    var lastWinAmount by remember { mutableLongStateOf(0L) }
    var lastWinMultiplier by remember { mutableIntStateOf(0) }
    var lastWinHeadline by remember { mutableStateOf("") }
    var showWinCelebration by remember { mutableStateOf(false) }
    var isMegaWinBanner by remember { mutableStateOf(false) }
    var tickerSeed by remember { mutableLongStateOf(0L) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val burstProgress = remember { Animatable(0f) }
    val particles = remember {
        List(44) {
            TsdCoinParticle(
                xFraction = 0.05f + Random.nextFloat() * 0.90f,
                speed = 0.65f + Random.nextFloat() * 0.85f,
                size = 11f + Random.nextFloat() * 14f,
                phase = Random.nextFloat() * 0.30f,
                spinRate = 6f + Random.nextFloat() * 8f,
                isGem = it % 5 == 0
            )
        }
    }

    val bet = TripleStarDiamondEngine.betSteps[betIndex]

    val infinite = rememberInfiniteTransition(label = "tsd_fx")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(780, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow"
    )

    fun triggerSpin() {
        if (isSpinning) return
        if (credits < bet) {
            isAutoOn = false
            statusNotice = "Coins low! Tap FREE COINS"
            return
        }
        scope.launch {
            statusNotice = null
            lastWinAmount = 0L
            lastWinMultiplier = 0
            lastWinHeadline = ""
            isMegaWinBanner = false
            showWinCelebration = false

            credits -= bet
            TripleStarDiamondEngine.saveCredits(context, credits)
            spinCount += 1
            tickerSeed += bet * 3L

            val result = TripleStarDiamondEngine.generateSpin(bet, spinCount)
            activeTheme = result.theme
            isSpinning = true
            reelSpinning = listOf(true, true, true)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            val totalTicks = 18
            for (tick in 0 until totalTicks) {
                val r1Done = tick >= 9
                val r2Done = tick >= 13
                val r3Done = tick >= 17
                displayedReels = listOf(
                    if (r1Done) result.reels[0] else List(3) { TripleStarDiamondEngine.randomSymbol() },
                    if (r2Done) result.reels[1] else List(3) { TripleStarDiamondEngine.randomSymbol() },
                    if (r3Done) result.reels[2] else List(3) { TripleStarDiamondEngine.randomSymbol() }
                )
                reelSpinning = listOf(!r1Done, !r2Done, !r3Done)
                delay(58L)
            }

            displayedReels = result.reels
            reelSpinning = listOf(false, false, false)
            isSpinning = false

            if (result.winAmount > 0L) {
                credits += result.winAmount
                TripleStarDiamondEngine.saveCredits(context, credits)
                if (result.winAmount > bestWin) {
                    bestWin = result.winAmount
                    TripleStarDiamondEngine.saveBestWin(context, bestWin)
                }
                lastWinAmount = result.winAmount
                lastWinMultiplier = result.winMultiplier
                lastWinHeadline = result.headline
                isMegaWinBanner = result.isMegaJackpot
                showWinCelebration = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)

                if (result.winMultiplier >= 15) {
                    onBigWin?.invoke(result.winAmount, result.winMultiplier)
                }

                burstProgress.snapTo(0f)
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = if (result.isMegaJackpot) 2100 else 1250, easing = LinearEasing)
                )
                showWinCelebration = false
            }
        }
    }

    LaunchedEffect(isAutoOn, isSpinning) {
        if (isAutoOn && !isSpinning) {
            delay(if (lastWinAmount > 0L) 680L else 420L)
            if (isAutoOn && !isSpinning) {
                triggerSpin()
            }
        }
    }

    val heroTintColor = when (activeTheme) {
        DiamondSlotTheme.RUBY -> null
        DiamondSlotTheme.AMETHYST -> Color(0xFF9C27B0)
        DiamondSlotTheme.CRIMSON_50X -> Color(0xFFE53935)
        DiamondSlotTheme.GOLD_100X -> Color(0xFFFFB300)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF14020B), activeTheme.secondaryGem.copy(alpha = 0.72f), Color(0xFF0A0208))
                )
            )
            .clickable(enabled = false) {}
            .testTag("triple_star_diamond_screen")
    ) {
        // Gleaming bottom carpet of 3D gold coins & cyan diamonds (matches the video!)
        Image(
            painter = painterResource(R.drawable.tsd_coin_pile_1798111965776),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(170.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(190.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A0208), Color.Transparent, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset + 4.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row: Close | LED Bonus Meter | Free Play Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        isAutoOn = false
                        onClose()
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .testTag("tsd_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close game", tint = PureWhite)
                }

                ArcadeLedMeter(glowAlpha = glowAlpha)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = "FREE COINS",
                        color = Color(0xFFFFF59D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Ultra-Glossy Vegas Marquee Canopy Header (real generated art!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.5.dp, activeTheme.cabinetBorder, RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.tsd_diamond_hero_1798111944847),
                    contentDescription = "Triple Star Diamond Marquee",
                    contentScale = ContentScale.Crop,
                    colorFilter = heroTintColor?.let { ColorFilter.tint(it.copy(alpha = 0.42f), BlendMode.SrcAtop) },
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.45f))
                            )
                        )
                )
                // Arched Heavy-Outlined TRIPLE STAR wordmark at top
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TRIPLE STAR",
                        style = TextStyle(
                            color = Color.Black,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            letterSpacing = 1.5.sp,
                            drawStyle = Stroke(width = 10f)
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "TRIPLE STAR",
                        style = TextStyle(
                            brush = Brush.verticalGradient(listOf(PureWhite, Color(0xFFFFF59D), Color(0xFFD1D5DB))),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            letterSpacing = 1.5.sp,
                            shadow = Shadow(activeTheme.glowColor, Offset.Zero, 18f)
                        ),
                        maxLines = 1
                    )
                }

                // Glowing Metallic DIAMOND wordmark at bottom of canopy
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "DIAMOND",
                        style = TextStyle(
                            color = Color.Black,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 33.sp,
                            letterSpacing = 2.sp,
                            drawStyle = Stroke(width = 12f)
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "DIAMOND",
                        style = TextStyle(
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFF80AB), activeTheme.primaryGem)),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 33.sp,
                            letterSpacing = 2.sp,
                            shadow = Shadow(activeTheme.glowColor, Offset.Zero, 22f)
                        ),
                        maxLines = 1
                    )
                }
            }

            // Twin Black Digital Jackpot Counters + Center Ornate Multiplier Crest
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LcdTickerPair(
                    topValue = TripleStarDiamondEngine.formatCoins(82_431_000_000L + tickerSeed),
                    bottomValue = TripleStarDiamondEngine.formatCoins(1_282_000_000L + tickerSeed / 2),
                    border = activeTheme.cabinetBorder,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .scale(if (lastWinAmount > 0L) pulse else 1f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(activeTheme.primaryGem, Color(0xFF1F0610)))
                        )
                        .border(3.dp, Color(0xFFFFEA00), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = activeTheme.label,
                            color = Color(0xFFFFF59D),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = activeTheme.multiplierBadgeText,
                            style = TextStyle(
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                shadow = Shadow(Color(0xFFFFD54F), Offset.Zero, 14f)
                            )
                        )
                        Text(
                            text = "TIMES WIN",
                            color = PureWhite.copy(alpha = 0.85f),
                            fontSize = 6.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                LcdTickerPair(
                    topValue = TripleStarDiamondEngine.formatCoins(3_689_000_000L + tickerSeed / 3),
                    bottomValue = TripleStarDiamondEngine.formatCoins(bestWin),
                    border = activeTheme.cabinetBorder,
                    modifier = Modifier.weight(1f)
                )
            }

            // Curved Mechanical 3-Reel Glossy White Drum Cabinet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF3F3F46), Color(0xFF09090B), Color(0xFF3F3F46)))
                    )
                    .border(
                        width = if (lastWinAmount > 0L) 4.dp else 3.dp,
                        color = if (lastWinAmount > 0L) Color(0xFFFFEA00) else activeTheme.cabinetBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (reelIdx in 0 until 3) {
                        val reelSymbols = displayedReels[reelIdx]
                        val spinningNow = reelSpinning[reelIdx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    // Authentic cylindrical vertical glossy white reel shading!
                                    Brush.verticalGradient(
                                        0f to Color(0xFF6B7280),
                                        0.16f to Color(0xFFE5E7EB),
                                        0.48f to PureWhite,
                                        0.84f to Color(0xFFE5E7EB),
                                        1f to Color(0xFF6B7280)
                                    )
                                )
                                .border(
                                    width = if (lastWinAmount > 0L && !spinningNow) 2.5.dp else 1.5.dp,
                                    color = if (lastWinAmount > 0L && !spinningNow) Color(0xFFFFEA00) else Color(0xFF1F2937),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(vertical = 4.dp, horizontal = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                reelSymbols.forEachIndexed { rowIdx, symbol ->
                                    VegasReelSymbolView(
                                        symbol = symbol,
                                        isCenterRow = rowIdx == 1,
                                        isWinning = lastWinAmount > 0L && rowIdx == 1 && !spinningNow,
                                        theme = activeTheme,
                                        dimFactor = if (rowIdx == 1) 1f else 0.72f
                                    )
                                    if (rowIdx < 2) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(Color(0xFF9CA3AF).copy(alpha = 0.65f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Glowing Center Red/Gold Payline Laser Bars
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(6.dp)
                        .height(30.dp)
                        .background(if (lastWinAmount > 0L) Color(0xFFFFEA00) else Color(0xFFFF1744))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(6.dp)
                        .height(30.dp)
                        .background(if (lastWinAmount > 0L) Color(0xFFFFEA00) else Color(0xFFFF1744))
                )

                // HUGE 25X / 35X / 50X / 100X Burst RIGHT OVER the Center of the Reels (just like the video!)
                if (showWinCelebration && lastWinMultiplier > 0) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(activeTheme.glowColor.copy(alpha = 0.22f * glowAlpha)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.scale(pulse)) {
                                Text(
                                    text = "${lastWinMultiplier}X",
                                    style = TextStyle(
                                        color = Color(0xFF2B0A00),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 68.sp,
                                        drawStyle = Stroke(width = 16f)
                                    )
                                )
                                Text(
                                    text = "${lastWinMultiplier}X",
                                    style = TextStyle(
                                        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFEA00), Color(0xFFF59E0B))),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 68.sp,
                                        shadow = Shadow(activeTheme.primaryGem, Offset.Zero, 30f)
                                    )
                                )
                            }
                            Text(
                                text = "+${TripleStarDiamondEngine.formatCoins(lastWinAmount)}",
                                style = TextStyle(
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    shadow = Shadow(Color.Black, Offset(2f, 3f), 10f)
                                ),
                                modifier = Modifier.testTag("tsd_win_banner")
                            )
                        }
                    }
                }
            }

            // Virtual Credits Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier.border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = "CREDITS: ${TripleStarDiamondEngine.formatCoins(credits)}",
                        color = Color(0xFFFFF59D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("tsd_credits_value")
                    )
                }
                Text(
                    text = statusNotice
                        ?: if (lastWinAmount > 0L) lastWinHeadline
                        else if (isSpinning) "SPINNING..."
                        else "Virtual Coins • No Real Money",
                    color = if (lastWinAmount > 0L) Color(0xFFFFEA00) else PureWhite.copy(alpha = 0.88f),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Exact Video Bottom Arcade Console: BET + | BET - | i | FREE COINS | AUTO | SPIN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ArcadeChromePill(
                    topText = "BET",
                    bottomText = "+",
                    modifier = Modifier.weight(0.75f),
                    enabled = !isSpinning && betIndex < TripleStarDiamondEngine.betSteps.lastIndex,
                    testTag = "tsd_bet_plus"
                ) { betIndex += 1 }

                ArcadeChromePill(
                    topText = "BET",
                    bottomText = "-",
                    modifier = Modifier.weight(0.75f),
                    enabled = !isSpinning && betIndex > 0,
                    testTag = "tsd_bet_minus"
                ) { betIndex -= 1 }

                // Circular white Paytable "i"
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(PureWhite, Color(0xFFD1D5DB))))
                        .border(2.dp, Color(0xFF475569), CircleShape)
                        .clickable { showPaytable = true }
                        .testTag("tsd_info_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("i", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 20.sp)
                }

                // FREE COINS pill (shows current Bet + adds +50K free virtual coins)
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(PureWhite, Color(0xFFE5E7EB))))
                        .border(2.dp, Color(0xFF475569), RoundedCornerShape(14.dp))
                        .clickable {
                            credits += TripleStarDiamondEngine.FREE_REFILL_AMOUNT
                            TripleStarDiamondEngine.saveCredits(context, credits)
                            statusNotice = "+50K Free Coins added!"
                        }
                        .padding(vertical = 5.dp, horizontal = 4.dp)
                        .testTag("tsd_refill_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "FREE +50K",
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "BET ${TripleStarDiamondEngine.formatCompact(bet)}",
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            maxLines = 1,
                            modifier = Modifier.testTag("tsd_bet_value")
                        )
                    }
                }

                // AUTO pill
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isAutoOn) Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A)))
                            else Brush.verticalGradient(listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8)))
                        )
                        .border(2.dp, PureWhite, RoundedCornerShape(14.dp))
                        .clickable { isAutoOn = !isAutoOn }
                        .padding(vertical = 10.dp)
                        .testTag("tsd_auto_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAutoOn) "STOP" else "AUTO",
                        color = if (isAutoOn) PureWhite else Color(0xFF0C4A6E),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp
                    )
                }

                // Large Glossy Cyan SPIN circle button (exact match!)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (isSpinning) listOf(Color(0xFF94A3B8), Color(0xFF334155))
                                else listOf(Color(0xFF7DD3FC), Color(0xFF0EA5E9), Color(0xFF0369A1))
                            )
                        )
                        .border(3.dp, PureWhite, CircleShape)
                        .clickable(enabled = !isSpinning) { triggerSpin() }
                        .testTag("tsd_spin_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SPIN",
                        style = TextStyle(
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            shadow = Shadow(Color(0xFF0C4A6E), Offset(1f, 2f), 4f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(52.dp)) // Shows gleaming 3D gold coins & cyan gems below console!
        }

        // Shockwave Ring + 3D Tumbling Gold Coins & Cyan Diamonds Explosion!
        if (showWinCelebration) {
            val t = burstProgress.value
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.56f)
                val ringRadius = size.width * (0.12f + t * 0.85f)
                drawCircle(
                    color = activeTheme.glowColor.copy(alpha = (1f - t).coerceIn(0f, 1f) * 0.7f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 18f * (1f - t * 0.6f))
                )
                particles.forEach { p ->
                    val localT = ((t - p.phase) / (1f - p.phase)).coerceIn(0f, 1f)
                    if (localT > 0f && localT < 1f) {
                        val x = size.width * p.xFraction + sin(localT * 9f + p.phase * 15f) * 36f
                        val y = size.height * (0.98f - localT * 1.05f * p.speed)
                        drawGlossyCoinOrGem(
                            x = x,
                            y = y,
                            r = p.size * (1f - localT * 0.18f),
                            tilt = localT * p.spinRate + p.phase * 10f,
                            isGem = p.isGem
                        )
                    }
                }
            }

            if (isMegaWinBanner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 148.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.scale(pulse)
                    ) {
                        Text(
                            text = if (lastWinMultiplier >= 100) "MEGA JACKPOT" else "MEGA WIN",
                            style = TextStyle(
                                brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFF5252), Color(0xFFD50000))),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp,
                                shadow = Shadow(Color(0xFFFFEA00), Offset.Zero, 26f)
                            )
                        )
                    }
                }
            }
        }

        // Paytable Modal
        if (showPaytable) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable { showPaytable = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1F1020),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .border(2.dp, activeTheme.cabinetBorder, RoundedCornerShape(20.dp))
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Paytable (Free Virtual Coins)",
                                color = Color(0xFFFFEA00),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            IconButton(onClick = { showPaytable = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                            }
                        }
                        DiamondSlotSymbol.entries.reversed().forEach { sym ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("3× ${sym.shortTitle}", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${sym.triplePayoutMultiplier}X", color = Color(0xFFFACC15), fontWeight = FontWeight.Black, fontSize = 13.5.sp)
                            }
                        }
                        Text(
                            text = "Entertainment only. All coins are free virtual points with no real-money value or cash-out.",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LcdTickerPair(
    topValue: String,
    bottomValue: String,
    border: Color,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF140507))
            .border(1.5.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 5.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = topValue,
            color = Color(0xFFFFEA00),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(border.copy(alpha = 0.4f)))
        Text(
            text = bottomValue,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ArcadeChromePill(
    topText: String,
    bottomText: String,
    modifier: Modifier,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(PureWhite, Color(0xFFCBD5E1))))
            .border(2.dp, Color(0xFF475569), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 5.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = topText,
                color = if (enabled) Color(0xFF0F172A) else Color(0xFF94A3B8),
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                lineHeight = 9.5.sp
            )
            Text(
                text = bottomText,
                color = if (enabled) Color(0xFF0F172A) else Color(0xFF94A3B8),
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                lineHeight = 16.sp
            )
        }
    }
}
