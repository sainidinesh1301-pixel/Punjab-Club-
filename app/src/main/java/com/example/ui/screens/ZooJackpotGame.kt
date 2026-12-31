package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-diamonds-only Zoo Jackpot 5x3 neon cabinet spinner.
 * Mirrors the uploaded neon purple 5-reel animal jackpot video:
 * - Glowing JACKPOT marquee + 7-digit digital odometer counter
 * - Real 3D animal portraits + SUPER / WILD / SCATTER / BONUS special tiles
 * - Lines (1-4), Cost, MAX, and glossy cyan SPIN (Long press to auto-spin)
 * Zero real money, zero cash-out, zero paid popups.
 */
enum class ZooSlotSym(
    val label: String,
    @DrawableRes val imageRes: Int?,
    val emoji: String?,
    val bgStart: Color,
    val bgEnd: Color,
    val mult: Int,
    val weight: Int
) {
    RABBIT("Rabbit", R.drawable.zoo_rabbit_1798113971502, null, Color(0xFF334155), Color(0xFF1E293B), 2, 18),
    CAT("Cat", R.drawable.zoo_cat_1798113971195, null, Color(0xFF4C1D35), Color(0xFF1E1B2E), 3, 17),
    DOG("Dog", R.drawable.zoo_dog_1798113971207, null, Color(0xFF1E3A5F), Color(0xFF0F172A), 3, 16),
    MONKEY("Monkey", R.drawable.zoo_monkey_1798113970950, null, Color(0xFF4E2A14), Color(0xFF1E1410), 4, 15),
    DOLPHIN("Dolphin", R.drawable.zoo_dolphin_1798113991543, null, Color(0xFF0E4A66), Color(0xFF082F49), 5, 12),
    PANDA("Panda", R.drawable.zoo_panda_1798113991866, null, Color(0xFF3B1F68), Color(0xFF1E1038), 6, 11),
    EAGLE("Eagle", R.drawable.zoo_eagle_1798113991212, null, Color(0xFF6B2A12), Color(0xFF2D120A), 8, 8),
    LION("Lion", R.drawable.zoo_lion_1798113989463, null, Color(0xFF78350F), Color(0xFF451A03), 10, 6),
    SUPER("SUPER", null, null, Color(0xFF9333EA), Color(0xFF4C1D95), 14, 5),
    BONUS("BONUS", null, null, Color(0xFFD97706), Color(0xFF92400E), 16, 4),
    SCATTER("SCATTER", null, null, Color(0xFFDB2777), Color(0xFF831843), 18, 4),
    WILD("WILD", null, null, Color(0xFF06B6D4), Color(0xFF7E22CE), 24, 4)
}

private data class ZooJackpotRecord(
    val lines: Int,
    val cost: Long,
    val win: Long
)

private object ZooJackpotEngine {
    const val PREFS = "zoo_jackpot_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    private const val KEY_BEST_WIN = "best_win"
    private const val KEY_JACKPOT = "jackpot_odometer"
    const val DEFAULT_START = 50_000L
    const val FREE_REFILL = 25_000L
    const val DEFAULT_JACKPOT = 73_646L
    val lineSteps = listOf(1, 2, 3, 4)
    val costSteps = listOf(1L, 5L, 10L, 25L, 50L, 100L)

    private val pool = ZooSlotSym.entries.flatMap { s -> List(s.weight) { s } }

    fun randomSym(): ZooSlotSym = pool[Random.nextInt(pool.size)]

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
            .edit().putLong(KEY_DIAMONDS, value.coerceAtLeast(0L)).apply()
    }

    fun loadJackpot(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_JACKPOT, DEFAULT_JACKPOT)

    fun saveJackpot(context: Context, value: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(KEY_JACKPOT, value).apply()
    }

    fun loadBestWin(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_BEST_WIN, 0L)

    fun saveBestWin(context: Context, win: Long) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (win > prefs.getLong(KEY_BEST_WIN, 0L)) {
            prefs.edit().putLong(KEY_BEST_WIN, win).apply()
        }
    }

    /** Generates 5 columns x 3 rows and evaluates up to 4 active paylines. */
    fun roll(lines: Int, costPerLine: Long): Triple<List<List<ZooSlotSym>>, Long, Set<Pair<Int, Int>>> {
        val grid = MutableList(5) { MutableList(3) { randomSym() } }
        val winRoll = Random.nextInt(100)
        if (winRoll < 44) {
            val row = if (winRoll < 24) 1 else Random.nextInt(3)
            val matchLen = if (winRoll < 6) 5 else if (winRoll < 18) 4 else 3
            val sym = when {
                winRoll < 6 -> listOf(ZooSlotSym.WILD, ZooSlotSym.SUPER, ZooSlotSym.BONUS).random()
                winRoll < 16 -> listOf(ZooSlotSym.LION, ZooSlotSym.EAGLE, ZooSlotSym.PANDA).random()
                else -> listOf(ZooSlotSym.RABBIT, ZooSlotSym.CAT, ZooSlotSym.DOG, ZooSlotSym.MONKEY, ZooSlotSym.DOLPHIN).random()
            }
            for (c in 0 until matchLen) {
                grid[c][row] = if (c == matchLen - 1 && Random.nextInt(4) == 0) ZooSlotSym.WILD else sym
            }
        }

        val paylines: List<List<Int>> = listOf(
            listOf(1, 1, 1, 1, 1), // center
            listOf(0, 0, 0, 0, 0), // top
            listOf(2, 2, 2, 2, 2), // bottom
            listOf(0, 1, 2, 1, 0)  // V-line
        )
        var totalWin = 0L
        val matched = mutableSetOf<Pair<Int, Int>>()
        for (l in 0 until lines.coerceIn(1, 4)) {
            val line = paylines[l]
            val lead = (0 until 5).map { c -> grid[c][line[c]] }.firstOrNull { it != ZooSlotSym.WILD } ?: ZooSlotSym.WILD
            var count = 0
            for (c in 0 until 5) {
                val cell = grid[c][line[c]]
                if (cell == lead || cell == ZooSlotSym.WILD) count += 1 else break
            }
            if (count >= 3) {
                val payout = costPerLine * lead.mult.toLong() * (count - 2).toLong()
                totalWin += payout
                for (c in 0 until count) matched.add(c to line[c])
            }
        }
        // Bonus Scatter win (3+ anywhere)
        val scatters = mutableListOf<Pair<Int, Int>>()
        for (c in 0 until 5) for (r in 0 until 3) {
            if (grid[c][r] == ZooSlotSym.SCATTER) scatters.add(c to r)
        }
        if (scatters.size >= 3) {
            totalWin += costPerLine * lines * 12L
            matched.addAll(scatters)
        }
        return Triple(grid, totalWin, matched)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ZooJackpotGameOverlay(
    playerName: String = "You",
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

    var diamonds by remember { mutableLongStateOf(ZooJackpotEngine.loadDiamonds(context)) }
    var jackpot by remember { mutableLongStateOf(ZooJackpotEngine.loadJackpot(context)) }
    var bestWin by remember { mutableLongStateOf(ZooJackpotEngine.loadBestWin(context)) }
    var linesIndex by remember { mutableIntStateOf(3) } // default 4 lines
    var costIndex by remember { mutableIntStateOf(1) } // default 5 per line
    var isSpinning by remember { mutableStateOf(false) }
    var isAutoOn by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }

    var showRules by remember { mutableStateOf(false) }
    var showRecords by remember { mutableStateOf(false) }
    var showRanking by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    var winAmount by remember { mutableLongStateOf(0L) }
    var showWinPopup by remember { mutableStateOf(false) }
    var matchedCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var note by remember { mutableStateOf<String?>(null) }
    val records = remember { mutableStateListOf<ZooJackpotRecord>() }

    var grid by remember {
        mutableStateOf(
            listOf(
                listOf(ZooSlotSym.EAGLE, ZooSlotSym.DOG, ZooSlotSym.MONKEY),
                listOf(ZooSlotSym.DOG, ZooSlotSym.DOG, ZooSlotSym.RABBIT),
                listOf(ZooSlotSym.SUPER, ZooSlotSym.PANDA, ZooSlotSym.CAT),
                listOf(ZooSlotSym.PANDA, ZooSlotSym.SUPER, ZooSlotSym.WILD),
                listOf(ZooSlotSym.LION, ZooSlotSym.PANDA, ZooSlotSym.BONUS)
            )
        )
    }

    val lines = ZooJackpotEngine.lineSteps[linesIndex]
    val costPerLine = ZooJackpotEngine.costSteps[costIndex]
    val totalStake = lines * costPerLine

    BackHandler {
        if (isAutoOn || isSpinning) showQuitConfirm = true else onClose()
    }

    val inf = rememberInfiniteTransition(label = "zj_fx")
    val winScale by inf.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    fun spinOnce() {
        if (isSpinning) return
        if (diamonds < totalStake) {
            isAutoOn = false
            note = "Low! Tap + for Free +25K"
            return
        }
        scope.launch {
            isSpinning = true
            showWinPopup = false
            matchedCells = emptySet()
            winAmount = 0L
            note = null

            diamonds -= totalStake
            ZooJackpotEngine.saveDiamonds(context, diamonds)
            jackpot += (totalStake / 2L).coerceAtLeast(1L)
            ZooJackpotEngine.saveJackpot(context, jackpot)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            val (finalGrid, won, hits) = ZooJackpotEngine.roll(lines, costPerLine)
            for (t in 0 until 14) {
                grid = List(5) { c ->
                    val stopped = t >= (9 + c)
                    if (stopped) finalGrid[c] else List(3) { ZooJackpotEngine.randomSym() }
                }
                delay(52L)
            }
            grid = finalGrid
            matchedCells = hits
            if (won > 0L) {
                diamonds += won
                winAmount = won
                showWinPopup = true
                ZooJackpotEngine.saveDiamonds(context, diamonds)
                if (won > bestWin) {
                    bestWin = won
                    ZooJackpotEngine.saveBestWin(context, won)
                }
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (won >= totalStake * 6L) onBigWin?.invoke(won)
                delay(if (isAutoOn) 650L else 1_150L)
                showWinPopup = false
            }

            records.add(0, ZooJackpotRecord(lines = lines, cost = totalStake, win = won))
            if (records.size > 15) records.removeAt(records.lastIndex)
            isSpinning = false
        }
    }

    LaunchedEffect(isAutoOn, isSpinning) {
        if (isAutoOn && !isSpinning) {
            delay(320L)
            if (isAutoOn && !isSpinning) spinOnce()
        }
    }

    val panel: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (dockedInRoom) RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    else RoundedCornerShape(0.dp)
                )
                .then(
                    if (dockedInRoom) Modifier.navigationBarsPadding()
                    else Modifier.fillMaxSize().padding(top = topInset).navigationBarsPadding()
                )
                .clickable(enabled = false) {}
                .testTag("zoo_jackpot_panel")
        ) {
            // Neon Magenta Curtain Stage Backdrop with Gold Coins Heap
            Image(
                painter = painterResource(R.drawable.zoo_jackpot_banner_1798132661492),
                contentDescription = "Zoo Jackpot Stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFF1A062E).copy(alpha = 0.42f))
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (dockedInRoom && onSwitchGame != null) {
                    RoomMiniGameSwitcherBar(
                        activeGame = RoomMiniGame.ZOO_JACKPOT,
                        onSelectGame = onSwitchGame
                    )
                }

                // Top Header Bar: Title | Balance + | Sound / Help / Close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2E0854).copy(alpha = 0.88f))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "ZOO JACKPOT",
                            style = TextStyle(
                                color = Color(0xFFFDE68A),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp,
                                shadow = Shadow(Color(0xFFEC4899), Offset.Zero, 10f)
                            )
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
                                .padding(start = 6.dp, end = 2.dp, top = 1.dp, bottom = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = TripleStarDiamondEngine.formatCompact(diamonds),
                                color = PureWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                modifier = Modifier.testTag("zj_balance_value")
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2563EB))
                                    .clickable {
                                        diamonds += ZooJackpotEngine.FREE_REFILL
                                        ZooJackpotEngine.saveDiamonds(context, diamonds)
                                        note = "+25K Free Diamonds!"
                                    }
                                    .testTag("zj_refill_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Free refill", tint = PureWhite, modifier = Modifier.size(13.dp))
                            }
                        }
                        IconButton(onClick = { soundOn = !soundOn }) {
                            Icon(
                                if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = "Sound",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        IconButton(onClick = { showRules = true }) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Rules", tint = Color(0xFFFDE68A), modifier = Modifier.size(17.dp))
                        }
                        IconButton(
                            onClick = { if (isAutoOn || isSpinning) showQuitConfirm = true else onClose() },
                            modifier = Modifier.testTag("zj_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite, modifier = Modifier.size(19.dp))
                        }
                    }
                }

                // Golden JACKPOT Marquee + 7-Digit Digital Odometer + Side Ranking/Record Pills
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "JACKPOT",
                            style = TextStyle(
                                color = Color(0xFFFFEA00),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                letterSpacing = 1.5.sp,
                                shadow = Shadow(Color(0xFFB45309), Offset(2f, 2f), 8f)
                            )
                        )
                        val odometer = jackpot.coerceIn(0L, 9_999_999L).toString().padStart(7, '0')
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E0B38))
                                .border(2.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            odometer.forEach { ch ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF09090B))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        color = Color(0xFFFEF08A),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    // Right Ranking & Record Mini Badges matching video
                    Column(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF7E22CE).copy(alpha = 0.9f),
                            modifier = Modifier
                                .border(1.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
                                .clickable { showRanking = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = "Ranking", tint = Color(0xFFFDE047), modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Rank", color = PureWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF0E7490).copy(alpha = 0.9f),
                            modifier = Modifier
                                .border(1.dp, Color(0xFF67E8F9), RoundedCornerShape(10.dp))
                                .clickable { showRecords = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.History, contentDescription = "Record", tint = PureWhite, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Log", color = PureWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Neon Purple 5x3 Animal Cabinet
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF1F0A3D), Color(0xFF3B0764)))
                        )
                        .border(
                            3.dp,
                            Brush.horizontalGradient(listOf(Color(0xFFE879F9), Color(0xFFFACC15), Color(0xFFE879F9))),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 5) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0D061A))
                                    .padding(2.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                for (row in 0 until 3) {
                                    val sym = grid[col][row]
                                    val isHit = matchedCells.contains(col to row)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(if (dockedInRoom) 56.dp else 72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Brush.verticalGradient(listOf(sym.bgStart, sym.bgEnd)))
                                            .border(
                                                width = if (isHit) 2.5.dp else 0.8.dp,
                                                color = if (isHit) Color(0xFFFFEA00) else Color(0xFFE879F9).copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (sym.imageRes != null) {
                                            Image(
                                                painter = painterResource(sym.imageRes),
                                                contentDescription = sym.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                            )
                                        } else {
                                            Text(
                                                text = sym.label,
                                                color = Color(0xFFFEF08A),
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = if (dockedInRoom) 10.sp else 12.sp,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Starburst WIN Popup Overlay matching video
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showWinPopup && winAmount > 0L,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Column(
                            modifier = Modifier
                                .scale(winScale)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFF92400E))))
                                .border(3.dp, Color(0xFFFFF59D), RoundedCornerShape(22.dp))
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "WIN",
                                style = TextStyle(
                                    color = Color(0xFFFFF59D),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp,
                                    shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
                                )
                            )
                            Text(
                                text = "+${TripleStarDiamondEngine.formatCoins(winAmount)}",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                // Helper line
                Text(
                    text = note ?: "Lines $lines × Cost $costPerLine = $totalStake • Free Virtual Diamonds",
                    color = if (note?.startsWith("+") == true) Color(0xFF4ADE80) else Color(0xFFFEF08A),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Bottom Arcade Console: Lines | Cost | MAX | Big Cyan SPIN (Long press to auto-spin)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1F0936).copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Lines Pill
                    Column(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3B0764))
                            .border(1.2.dp, Color(0xFFE879F9), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isSpinning) {
                                linesIndex = (linesIndex + 1) % ZooJackpotEngine.lineSteps.size
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("zj_lines_btn"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Lines", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text("$lines", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }

                    // Cost Pill
                    Column(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3B0764))
                            .border(1.2.dp, Color(0xFFE879F9), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isSpinning) {
                                costIndex = (costIndex + 1) % ZooJackpotEngine.costSteps.size
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("zj_cost_btn"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Cost", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text("$costPerLine", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }

                    // MAX Pill
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF6366F1), Color(0xFF312E81))))
                            .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isSpinning) {
                                linesIndex = ZooJackpotEngine.lineSteps.lastIndex
                                costIndex = ZooJackpotEngine.costSteps.lastIndex
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("zj_max_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MAX", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    Spacer(Modifier.weight(1f))

                    // Big Glossy Cyan SPIN Pill
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (isAutoOn) listOf(Color(0xFFEF4444), Color(0xFF991B1B))
                                    else listOf(Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFF1D4ED8))
                                )
                            )
                            .border(2.dp, Color(0xFFBAE6FD), RoundedCornerShape(24.dp))
                            .combinedClickable(
                                onClick = { if (isAutoOn) isAutoOn = false else spinOnce() },
                                onLongClick = { isAutoOn = !isAutoOn }
                            )
                            .padding(horizontal = 24.dp, vertical = 6.dp)
                            .testTag("zj_spin_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isAutoOn) "STOP" else "SPIN",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                lineHeight = 17.sp
                            )
                            Text(
                                text = if (isAutoOn) "Auto Active" else "Hold to auto-spin",
                                color = Color(0xFFE0F2FE),
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!dockedInRoom) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Entertainment only • Free virtual diamonds have no real-money value.",
                        color = Color(0xFFFDE68A),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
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
            title = { Text("Quit Zoo Jackpot?", fontWeight = FontWeight.Bold) },
            confirmButton = {
                TextButton(onClick = { showQuitConfirm = false; isAutoOn = false; onClose() }) {
                    Text("Yes", fontWeight = FontWeight.Black, color = Color(0xFF0284C7))
                }
            },
            dismissButton = { TextButton(onClick = { showQuitConfirm = false }) { Text("Stay") } }
        )
    }

    if (showRanking) {
        AlertDialog(
            onDismissRequest = { showRanking = false },
            title = { Text("Zoo Jackpot Stats", fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("$playerName (You)", fontWeight = FontWeight.Bold)
                    Text("Highest Single Win: ${TripleStarDiamondEngine.formatCoins(bestWin)}", fontWeight = FontWeight.Bold)
                    Text("Current Jackpot Pool: ${TripleStarDiamondEngine.formatCoins(jackpot)}")
                    Text("Balance: ${TripleStarDiamondEngine.formatCoins(diamonds)}")
                }
            },
            confirmButton = { TextButton(onClick = { showRanking = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }

    if (showRecords) {
        AlertDialog(
            onDismissRequest = { showRecords = false },
            title = { Text("Recent Spins", fontWeight = FontWeight.Black) },
            text = {
                if (records.isEmpty()) {
                    Text("Spin once to start your log!", fontSize = 12.5.sp)
                } else {
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(records) { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${rec.lines}L • Cost ${rec.cost}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (rec.win > 0L) "+${rec.win}" else "0",
                                    color = if (rec.win > 0L) Color(0xFF16A34A) else Color(0xFF64748B),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRecords = false }) { Text("Close") } }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Zoo Jackpot Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Pick 1–4 active paylines and free diamond cost per line (or tap MAX).\n\n" +
                        "Match 3–5 animal symbols left-to-right! WILD substitutes any animal, and 3+ SCATTER symbols pay anywhere on the board.\n\n" +
                        "Long-press SPIN for Auto-Spin, and tap + anytime for +25K free virtual diamonds. Entertainment only.",
                    fontSize = 12.5.sp
                )
            },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }
}

/**
 * Home tab featured card banner for Zoo Jackpot using generated neon stage artwork.
 */
@Composable
fun ZooJackpotBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.zoo_jackpot_banner_1798132661492),
            contentDescription = "Zoo Jackpot Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(R.drawable.zoo_jackpot_icon_1798132660129),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.Center)
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFFFACC15), RoundedCornerShape(16.dp))
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "ZOO JACKPOT",
                    style = TextStyle(
                        color = Color(0xFFFFEA00),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color(0xFFEC4899), Offset.Zero, 10f)
                    )
                )
                Text(
                    text = "5×3 Neon Slots • WILD • Free Diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF22D3EE), Color(0xFF7E22CE))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("SPIN", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
