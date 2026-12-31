package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-diamonds-only Magic Lamp 5x3 spinner.
 * No real money, no cash-out, no external payments.
 */
enum class LampSymbol(
    val display: String,
    val emoji: String?,
    val tint: Color,
    val valueMult: Int,
    val weight: Int
) {
    NINE("9", null, Color(0xFF4ADE80), 2, 22),
    TEN("10", null, Color(0xFF60A5FA), 3, 20),
    JACK("J", null, Color(0xFFFBBF24), 4, 18),
    QUEEN("Q", null, Color(0xFF38BDF8), 5, 16),
    KING("K", null, Color(0xFFF97316), 7, 13),
    CARPET("CARPET", null, Color(0xFFE879F9), 10, 10),
    CROWN("CROWN", null, Color(0xFFFACC15), 14, 8),
    PALACE("PALACE", null, Color(0xFF22D3EE), 20, 6),
    TIGER_WILD("WILD", null, Color(0xFFFFEA00), 30, 5)
}

private object MagicLampEngine {
    const val PREFS = "magic_lamp_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    const val DEFAULT_START = 50_000L
    const val FREE_REFILL = 25_000L
    val betSteps = listOf(10L, 50L, 100L, 250L, 500L, 1_000L)

    private val pool = LampSymbol.entries.flatMap { s -> List(s.weight) { s } }

    fun randomSymbol(): LampSymbol = pool[Random.nextInt(pool.size)]

    fun loadDiamonds(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_DIAMONDS)) {
            prefs.edit().putLong(KEY_DIAMONDS, DEFAULT_START).apply()
            return DEFAULT_START
        }
        return prefs.getLong(KEY_DIAMONDS, DEFAULT_START).coerceAtLeast(0L)
    }

    fun saveDiamonds(context: Context, value: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_DIAMONDS, value.coerceAtLeast(0L))
            .apply()
    }

    /** Generates a 5-column x 3-row grid + computes matching center/top/bottom payline virtual wins. */
    fun rollGrid(bet: Long): Triple<List<List<LampSymbol>>, Long, Set<Pair<Int, Int>>> {
        val grid = MutableList(5) { MutableList(3) { randomSymbol() } }
        val forceWinRoll = Random.nextInt(100)
        if (forceWinRoll < 38) {
            val row = if (forceWinRoll < 22) 1 else Random.nextInt(3)
            val matchCount = if (forceWinRoll < 6) 5 else if (forceWinRoll < 18) 4 else 3
            val sym = when {
                forceWinRoll < 5 -> LampSymbol.TIGER_WILD
                forceWinRoll < 14 -> listOf(LampSymbol.PALACE, LampSymbol.CROWN, LampSymbol.CARPET).random()
                else -> listOf(LampSymbol.KING, LampSymbol.QUEEN, LampSymbol.JACK, LampSymbol.TEN, LampSymbol.NINE).random()
            }
            for (c in 0 until matchCount) {
                grid[c][row] = if (c == matchCount - 1 && Random.nextInt(4) == 0) LampSymbol.TIGER_WILD else sym
            }
        }

        var totalWin = 0L
        val winCells = mutableSetOf<Pair<Int, Int>>()
        for (row in 0 until 3) {
            val lead = (0 until 5).map { grid[it][row] }.firstOrNull { it != LampSymbol.TIGER_WILD } ?: LampSymbol.TIGER_WILD
            var count = 0
            for (col in 0 until 5) {
                val cell = grid[col][row]
                if (cell == lead || cell == LampSymbol.TIGER_WILD) count += 1 else break
            }
            if (count >= 3) {
                val mult = lead.valueMult * (count - 2)
                totalWin += bet * mult.toLong()
                for (col in 0 until count) winCells.add(col to row)
            }
        }
        return Triple(grid, totalWin, winCells)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MagicLampGameOverlay(
    dockedInRoom: Boolean = false,
    onClose: () -> Unit,
    onBigWin: ((winAmount: Long) -> Unit)? = null,
    onSwitchGame: ((RoomMiniGame) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var diamonds by remember { mutableLongStateOf(MagicLampEngine.loadDiamonds(context)) }
    var betIndex by remember { mutableIntStateOf(2) } // default 100
    var speedFast by remember { mutableStateOf(false) }
    var isAutoOn by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var showRules by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    var isSpinning by remember { mutableStateOf(false) }
    var jackpotTick by remember { mutableLongStateOf(0L) }
    var lastWin by remember { mutableLongStateOf(0L) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var winCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var grid by remember {
        mutableStateOf(
            listOf(
                listOf(LampSymbol.PALACE, LampSymbol.JACK, LampSymbol.KING),
                listOf(LampSymbol.TEN, LampSymbol.KING, LampSymbol.NINE),
                listOf(LampSymbol.JACK, LampSymbol.QUEEN, LampSymbol.JACK),
                listOf(LampSymbol.CARPET, LampSymbol.TEN, LampSymbol.NINE),
                listOf(LampSymbol.CROWN, LampSymbol.TIGER_WILD, LampSymbol.TEN)
            )
        )
    }

    val bet = MagicLampEngine.betSteps[betIndex]

    BackHandler {
        if (isAutoOn || isSpinning) showQuitConfirm = true else onClose()
    }

    val inf = rememberInfiniteTransition(label = "lamp_fx")
    val pulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    fun spinOnce() {
        if (isSpinning) return
        if (diamonds < bet) {
            isAutoOn = false
            statusText = "Low! Tap + for Free +25K"
            return
        }
        scope.launch {
            statusText = null
            lastWin = 0L
            winCells = emptySet()
            diamonds -= bet
            MagicLampEngine.saveDiamonds(context, diamonds)
            jackpotTick += bet / 5L + 2L
            isSpinning = true
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            val (finalGrid, won, matched) = MagicLampEngine.rollGrid(bet)
            val tickDelay = if (speedFast) 38L else 62L
            val ticks = if (speedFast) 10 else 15
            for (t in 0 until ticks) {
                grid = List(5) { col ->
                    val stopped = t >= (ticks - 5 + col)
                    if (stopped) finalGrid[col] else List(3) { MagicLampEngine.randomSymbol() }
                }
                delay(tickDelay)
            }
            grid = finalGrid
            isSpinning = false
            if (won > 0L) {
                diamonds += won
                MagicLampEngine.saveDiamonds(context, diamonds)
                lastWin = won
                winCells = matched
                statusText = "WIN +${TripleStarDiamondEngine.formatCoins(won)}"
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (won >= bet * 10L) onBigWin?.invoke(won)
            }
        }
    }

    LaunchedEffect(isAutoOn, isSpinning) {
        if (isAutoOn && !isSpinning) {
            delay(if (lastWin > 0L) 600L else 320L)
            if (isAutoOn && !isSpinning) spinOnce()
        }
    }

    val panel: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (dockedInRoom) RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    else RoundedCornerShape(0.dp)
                )
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF2E1065), Color(0xFF140A2E)))
                )
                .border(
                    width = if (dockedInRoom) 2.dp else 0.dp,
                    color = if (dockedInRoom) Color(0xFFF59E0B) else Color.Transparent,
                    shape = if (dockedInRoom) RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp) else RoundedCornerShape(0.dp)
                )
                .then(
                    if (dockedInRoom) Modifier.navigationBarsPadding()
                    else Modifier.fillMaxSize().padding(top = topInset + 4.dp).navigationBarsPadding()
                )
                .clickable(enabled = false) {}
                .testTag("magic_lamp_panel"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (dockedInRoom && onSwitchGame != null) {
                RoomMiniGameSwitcherBar(
                    activeGame = RoomMiniGame.MAGIC_LAMP,
                    onSelectGame = onSwitchGame
                )
            }
            // Top Utility Bar: Title | Balance + | Sound / Help / Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1B4B))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "MAGIC LAMP",
                    style = TextStyle(
                        color = Color(0xFFFDE68A),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp,
                        letterSpacing = 1.sp,
                        shadow = Shadow(Color(0xFF38BDF8), Offset.Zero, 10f)
                    )
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
                            .padding(start = 7.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = TripleStarDiamondEngine.formatCompact(diamonds),
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("lamp_balance_value")
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB))
                                .clickable {
                                    diamonds += MagicLampEngine.FREE_REFILL
                                    MagicLampEngine.saveDiamonds(context, diamonds)
                                    statusText = "+25K Free Diamonds!"
                                }
                                .testTag("lamp_refill_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Free refill", tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
                    }

                    IconButton(onClick = { soundOn = !soundOn }) {
                        Icon(
                            if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Sound",
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { showRules = true }) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = "Rules", tint = Color(0xFFFDE68A), modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { if (isAutoOn || isSpinning) showQuitConfirm = true else onClose() },
                        modifier = Modifier.testTag("lamp_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Arabian Palace Hero Art + Glowing Jackpot Tickers (GRAND / MAJOR / MINOR / MINI)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (dockedInRoom) 136.dp else 210.dp)
                    .padding(horizontal = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.magic_lamp_hero_1798114843138),
                    contentDescription = "Magic Lamp Arabian Palace",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.45f))))
                )

                // GRAND / MAJOR / MINOR / MINI floating ornate tickers
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(top = 6.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LampJackpotBox("MAJOR", 2_688L + jackpotTick, Color(0xFF9333EA), Modifier.weight(1f))
                        Spacer(Modifier.width(6.dp))
                        LampJackpotBox("GRAND", 3_596L + jackpotTick * 2, Color(0xFFB45309), Modifier.weight(1.25f), isGrand = true)
                        Spacer(Modifier.width(6.dp))
                        LampJackpotBox("MINOR", 1_500L + jackpotTick / 2, Color(0xFF1D4ED8), Modifier.weight(1f))
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E1B4B).copy(alpha = 0.88f),
                        modifier = Modifier.border(1.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "MINI  ${TripleStarDiamondEngine.formatCoins(1_000L + jackpotTick / 3)}",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 5x3 Royal Purple Velvet Grid with Gold Filigree Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF3B0764), Color(0xFF1E1038), Color(0xFF3B0764)))
                    )
                    .border(2.5.dp, Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFFEF08A), Color(0xFFD97706))), RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (col in 0 until 5) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (row in 0 until 3) {
                                val sym = grid[col][row]
                                val isMatched = winCells.contains(col to row)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (dockedInRoom) 56.dp else 72.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isMatched) Brush.radialGradient(listOf(Color(0xFFFDE68A).copy(alpha = 0.45f), Color(0xFF4C1D95)))
                                            else Brush.verticalGradient(listOf(Color(0xFF2E1065), Color(0xFF1E0B4B)))
                                        )
                                        .border(
                                            width = if (isMatched) 2.dp else 0.8.dp,
                                            color = if (isMatched) Color(0xFFFFEA00) else Color(0xFFD97706).copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = sym.display,
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = sym.tint,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = if (sym.display.length > 2) {
                                                if (dockedInRoom) 11.sp else 13.sp
                                            } else {
                                                if (dockedInRoom) 24.sp else 30.sp
                                            },
                                            shadow = Shadow(Color.Black, Offset(2f, 2f), 4f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Status / Win Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = statusText ?: if (isSpinning) "Spinning..." else "Free Virtual Diamonds • Entertainment Only",
                    color = if (lastWin > 0L) Color(0xFFFFEA00) else Color(0xFFD8B4FE),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = if (lastWin > 0L) FontWeight.Black else FontWeight.Bold,
                    fontSize = if (lastWin > 0L) 13.5.sp else 11.sp,
                    modifier = if (lastWin > 0L) Modifier.scale(pulse).testTag("lamp_win_text") else Modifier
                )
            }

            // Bottom Console: Max | Big Sapphire Spin (Hold For Auto) + Bet -/+ | 1.0x Speed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Max Pill
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFF1E1B4B))))
                        .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(18.dp))
                        .clickable(enabled = !isSpinning) { betIndex = MagicLampEngine.betSteps.lastIndex }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("lamp_max_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Max", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }

                // Center Spin Oval + Bet Selector
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (isAutoOn) listOf(Color(0xFFEF4444), Color(0xFF991B1B))
                                    else listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF1E3A8A))
                                )
                            )
                            .border(2.5.dp, Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFEF08A), Color(0xFFF59E0B))), RoundedCornerShape(28.dp))
                            .combinedClickable(
                                onClick = { if (isAutoOn) isAutoOn = false else spinOnce() },
                                onLongClick = { isAutoOn = !isAutoOn }
                            )
                            .padding(horizontal = 30.dp, vertical = 7.dp)
                            .testTag("lamp_spin_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isAutoOn) "STOP" else "Spin",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                lineHeight = 19.sp
                            )
                            Text(
                                text = if (isAutoOn) "Auto Active" else "Hold For Auto",
                                color = Color(0xFFE0F2FE),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "‹",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = !isSpinning && betIndex > 0) { betIndex -= 1 }
                                .padding(horizontal = 6.dp)
                                .testTag("lamp_bet_minus")
                        )
                        Text(
                            text = "$bet",
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("lamp_bet_value")
                        )
                        Text(
                            text = "›",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = !isSpinning && betIndex < MagicLampEngine.betSteps.lastIndex) { betIndex += 1 }
                                .padding(horizontal = 6.dp)
                                .testTag("lamp_bet_plus")
                        )
                    }
                }

                // Speed Pill (1.0x / 2.0x)
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (speedFast) Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309)))
                            else Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFF1E1B4B)))
                        )
                        .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(18.dp))
                        .clickable { speedFast = !speedFast }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("lamp_speed_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Text(if (speedFast) "2.0" else "1.0", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                }
            }

            if (!dockedInRoom) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Entertainment only • All diamonds are free virtual points with no real-money value.",
                    color = Color(0xFFC4B5FD),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }
        }
    }

    if (dockedInRoom) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { if (isAutoOn || isSpinning) showQuitConfirm = true else onClose() },
            contentAlignment = Alignment.BottomCenter
        ) { panel() }
    } else {
        Box(modifier = modifier.fillMaxSize()) { panel() }
    }

    if (showQuitConfirm) {
        AlertDialog(
            onDismissRequest = { showQuitConfirm = false },
            title = { Text("Are you sure you want to quit?", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            confirmButton = {
                TextButton(onClick = { showQuitConfirm = false; isAutoOn = false; onClose() }) {
                    Text("Yes", fontWeight = FontWeight.Black, color = Color(0xFF0284C7))
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitConfirm = false }) { Text("No") }
            }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Magic Lamp Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Match 3, 4, or 5 symbols left-to-right on any of the 3 rows to win free virtual diamonds! " +
                        "Tiger WILD substitutes for any symbol.\n\n" +
                        "Hold Spin for Auto mode, tap 1.0/2.0 for turbo speed, and tap + anytime for +25K free diamonds.\n\n" +
                        "Entertainment only — no real money or cash-out.",
                    fontSize = 12.5.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) { Text("OK", fontWeight = FontWeight.Black) }
            }
        )
    }
}

@Composable
private fun LampJackpotBox(
    label: String,
    value: Long,
    bg: Color,
    modifier: Modifier,
    isGrand: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg.copy(alpha = 0.88f))
            .border(if (isGrand) 2.dp else 1.2.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
            .padding(vertical = 3.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color(0xFFFFF59D), fontWeight = FontWeight.Black, fontSize = if (isGrand) 9.sp else 7.5.sp)
        Text(
            text = TripleStarDiamondEngine.formatCoins(value),
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = if (isGrand) 13.5.sp else 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Home tab featured card banner for Magic Lamp using generated Arabian palace artwork.
 */
@Composable
fun MagicLampBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.magic_lamp_hero_1798114843138),
            contentDescription = "Magic Lamp Game Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f))))
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "MAGIC LAMP",
                    style = TextStyle(
                        color = Color(0xFFFFF59D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color(0xFF38BDF8), Offset.Zero, 12f)
                    )
                )
                Text(
                    text = "5×3 Palace Spin • WILD • Free Diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("SPIN", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
