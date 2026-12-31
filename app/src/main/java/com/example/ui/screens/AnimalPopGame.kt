package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.alpha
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
 * Pure entertainment, free virtual-diamonds-only Animal Pop 7x7 cascading cluster game.
 * No real money, no cash-out, no paid unlock popups.
 */
enum class PopAnimal(
    val label: String,
    @DrawableRes val imageRes: Int?,
    val tileBg: Color,
    val tileBorder: Color,
    val payoutBase: Int,
    val weight: Int
) {
    RABBIT("Rabbit", R.drawable.zoo_rabbit_1798113971502, Color(0xFFE5E7EB), Color(0xFF93C5FD), 2, 20),
    CAT("Cat", R.drawable.zoo_cat_1798113971195, Color(0xFFFDE6DC), Color(0xFFFDA4AF), 2, 19),
    DOG("Dog", R.drawable.zoo_dog_1798113971207, Color(0xFFE0F2FE), Color(0xFF7DD3FC), 3, 17),
    MONKEY("Monkey", R.drawable.zoo_monkey_1798113970950, Color(0xFFFFEDD5), Color(0xFFFDBA74), 3, 15),
    DOLPHIN("Dolphin", R.drawable.zoo_dolphin_1798113991543, Color(0xFFCFFAFE), Color(0xFF22D3EE), 4, 13),
    PANDA("Panda", R.drawable.zoo_panda_1798113991866, Color(0xFFF3E8FF), Color(0xFFC084FC), 5, 11),
    LION("Lion", R.drawable.zoo_lion_1798113989463, Color(0xFFFEF08A), Color(0xFFF59E0B), 8, 8),
    WILD("WILD", null, Color(0xFF7E22CE), Color(0xFFFEF08A), 12, 4)
}

private data class PopSpinRecord(
    val bet: Long,
    val win: Long,
    val combos: Int
)

private object AnimalPopEngine {
    const val GRID_SIZE = 7
    const val MIN_CLUSTER = 5
    const val PREFS = "animal_pop_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    private const val KEY_BEST_WIN = "best_win"
    private const val KEY_XP = "player_xp"
    private const val KEY_DAILY_DAY = "daily_claim_day"
    private const val KEY_CLAIMED_LEVEL = "claimed_level_reward"
    const val DEFAULT_START = 50_000L
    const val FREE_REFILL = 25_000L
    const val DAILY_BONUS = 5_000L
    const val LEVEL_REWARD_STEP = 2_000L
    val betSteps = listOf(5L, 10L, 25L, 50L, 100L, 250L)

    private val weightedPool: List<PopAnimal> = PopAnimal.entries.flatMap { a -> List(a.weight) { a } }
    private val nonWildAnimals: List<PopAnimal> = PopAnimal.entries.filter { it != PopAnimal.WILD }

    fun randomTile(): PopAnimal = weightedPool[Random.nextInt(weightedPool.size)]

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

    fun loadBestWin(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_BEST_WIN, 0L)

    fun saveBestWin(context: Context, win: Long) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (win > prefs.getLong(KEY_BEST_WIN, 0L)) {
            prefs.edit().putLong(KEY_BEST_WIN, win).apply()
        }
    }

    fun loadXp(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_XP, 0)

    fun saveXp(context: Context, xp: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_XP, xp).apply()
    }

    fun loadClaimedLevel(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_CLAIMED_LEVEL, 0)

    fun saveClaimedLevel(context: Context, level: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_CLAIMED_LEVEL, level).apply()
    }

    fun canClaimDaily(context: Context): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_DAILY_DAY, -1L) != today
    }

    fun markDailyClaimed(context: Context) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(KEY_DAILY_DAY, today).apply()
    }

    /** Generates a 7x7 board, occasionally seeding a guaranteed fun cluster for lively pops. */
    fun generateBoard(seedCluster: Boolean): List<MutableList<PopAnimal>> {
        val board = List(GRID_SIZE) { MutableList(GRID_SIZE) { randomTile() } }
        if (seedCluster) {
            val chosen = nonWildAnimals.random()
            val startR = Random.nextInt(GRID_SIZE - 2)
            val startC = Random.nextInt(GRID_SIZE - 2)
            val shape = listOf(
                0 to 0, 0 to 1, 1 to 0, 1 to 1,
                if (Random.nextBoolean()) 2 to 0 else 0 to 2
            )
            shape.forEach { (dr, dc) ->
                val r = (startR + dr).coerceIn(0, GRID_SIZE - 1)
                val c = (startC + dc).coerceIn(0, GRID_SIZE - 1)
                board[r][c] = chosen
            }
            if (Random.nextInt(3) == 0) {
                board[(startR + 1).coerceIn(0, GRID_SIZE - 1)][(startC + 2).coerceIn(0, GRID_SIZE - 1)] = PopAnimal.WILD
            }
        }
        return board
    }

    /** Finds all orthogonally connected clusters of 5+ matching animals (WILD connects any). */
    fun findClusters(board: List<List<PopAnimal>>): Pair<Set<Pair<Int, Int>>, Long> {
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        val matched = mutableSetOf<Pair<Int, Int>>()
        var scoreUnits = 0L

        for (target in nonWildAnimals) {
            val visited = Array(GRID_SIZE) { BooleanArray(GRID_SIZE) }
            for (r in 0 until GRID_SIZE) {
                for (c in 0 until GRID_SIZE) {
                    if (visited[r][c]) continue
                    if (board[r][c] != target && board[r][c] != PopAnimal.WILD) continue
                    val cluster = mutableListOf<Pair<Int, Int>>()
                    val queue = ArrayDeque<Pair<Int, Int>>()
                    queue.add(r to c)
                    visited[r][c] = true
                    var hasTarget = false
                    while (queue.isNotEmpty()) {
                        val (cr, cc) = queue.removeFirst()
                        cluster.add(cr to cc)
                        if (board[cr][cc] == target) hasTarget = true
                        for ((dr, dc) in dirs) {
                            val nr = cr + dr
                            val nc = cc + dc
                            if (nr in 0 until GRID_SIZE && nc in 0 until GRID_SIZE && !visited[nr][nc]) {
                                val cell = board[nr][nc]
                                if (cell == target || cell == PopAnimal.WILD) {
                                    visited[nr][nc] = true
                                    queue.add(nr to nc)
                                }
                            }
                        }
                    }
                    if (hasTarget && cluster.size >= MIN_CLUSTER) {
                        matched.addAll(cluster)
                        scoreUnits += (target.payoutBase * (cluster.size - 3)).toLong().coerceAtLeast(1L)
                    }
                }
            }
        }
        return matched to scoreUnits
    }

    /** Collapses removed cells downward per column and refills top rows with new tiles. */
    fun cascadeBoard(
        board: List<List<PopAnimal>>,
        removed: Set<Pair<Int, Int>>
    ): List<MutableList<PopAnimal>> {
        val next = List(GRID_SIZE) { MutableList(GRID_SIZE) { PopAnimal.RABBIT } }
        for (c in 0 until GRID_SIZE) {
            val survivors = mutableListOf<PopAnimal>()
            for (r in GRID_SIZE - 1 downTo 0) {
                if (!removed.contains(r to c)) {
                    survivors.add(board[r][c])
                }
            }
            while (survivors.size < GRID_SIZE) {
                survivors.add(randomTile())
            }
            for (i in 0 until GRID_SIZE) {
                next[GRID_SIZE - 1 - i][c] = survivors[i]
            }
        }
        return next
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimalPopGameOverlay(
    playerName: String = "Player",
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

    var diamonds by remember { mutableLongStateOf(AnimalPopEngine.loadDiamonds(context)) }
    var bestWin by remember { mutableLongStateOf(AnimalPopEngine.loadBestWin(context)) }
    var xp by remember { mutableIntStateOf(AnimalPopEngine.loadXp(context)) }
    var claimedLevel by remember { mutableIntStateOf(AnimalPopEngine.loadClaimedLevel(context)) }
    var dailyAvailable by remember { mutableStateOf(AnimalPopEngine.canClaimDaily(context)) }
    var betIndex by remember { mutableIntStateOf(0) } // default 5
    var isAutoOn by remember { mutableStateOf(false) }
    var isSpinning by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }

    var showRules by remember { mutableStateOf(false) }
    var showRecords by remember { mutableStateOf(false) }
    var showRanking by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    var board by remember { mutableStateOf(AnimalPopEngine.generateBoard(seedCluster = false).map { it.toList() }) }
    var poppingCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var totalRoundWin by remember { mutableLongStateOf(0L) }
    var comboCount by remember { mutableIntStateOf(0) }
    var showWinBanner by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    val records = remember { mutableStateListOf<PopSpinRecord>() }

    val bet = AnimalPopEngine.betSteps[betIndex]
    val level = xp / 100
    val levelProgress = (xp % 100) / 100f
    val wildCount = remember(board) { board.flatten().count { it == PopAnimal.WILD } }

    BackHandler {
        if (isAutoOn || isSpinning) showQuitConfirm = true else onClose()
    }

    val inf = rememberInfiniteTransition(label = "pop_fx")
    val pulse by inf.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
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
            isSpinning = true
            showWinBanner = false
            statusText = null
            totalRoundWin = 0L
            comboCount = 0
            poppingCells = emptySet()

            diamonds -= bet
            AnimalPopEngine.saveDiamonds(context, diamonds)
            xp += 5
            AnimalPopEngine.saveXp(context, xp)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            // Brief cascade shuffle feel
            val seedWin = Random.nextInt(100) < 58
            var currentBoard = AnimalPopEngine.generateBoard(seedCluster = seedWin).map { it.toList() }
            board = currentBoard
            delay(200L)

            var roundWin = 0L
            var chain = 0
            while (chain < 5) {
                val (cluster, units) = AnimalPopEngine.findClusters(currentBoard)
                if (cluster.isEmpty()) break
                chain += 1
                comboCount = chain
                poppingCells = cluster
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(340L)

                val stepWin = (bet * units * chain) / 2L
                val payout = stepWin.coerceAtLeast(bet)
                roundWin += payout
                totalRoundWin = roundWin

                currentBoard = AnimalPopEngine.cascadeBoard(currentBoard, cluster).map { it.toList() }
                poppingCells = emptySet()
                board = currentBoard
                delay(240L)
            }

            if (roundWin > 0L) {
                diamonds += roundWin
                AnimalPopEngine.saveDiamonds(context, diamonds)
                if (roundWin > bestWin) {
                    bestWin = roundWin
                    AnimalPopEngine.saveBestWin(context, roundWin)
                }
                showWinBanner = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (roundWin >= bet * 6L) onBigWin?.invoke(roundWin)
                delay(if (isAutoOn) 650L else 1_100L)
                showWinBanner = false
            }

            records.add(0, PopSpinRecord(bet = bet, win = roundWin, combos = chain))
            if (records.size > 15) records.removeAt(records.lastIndex)
            isSpinning = false
        }
    }

    LaunchedEffect(isAutoOn, isSpinning) {
        if (isAutoOn && !isSpinning) {
            delay(300L)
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
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1042), Color(0xFF2B1058), Color(0xFF110A2B))
                    )
                )
                .border(
                    width = if (dockedInRoom) 2.dp else 0.dp,
                    color = if (dockedInRoom) Color(0xFFC084FC) else Color.Transparent,
                    shape = if (dockedInRoom) RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp) else RoundedCornerShape(0.dp)
                )
                .then(
                    if (dockedInRoom) Modifier.navigationBarsPadding()
                    else Modifier.fillMaxSize().padding(top = topInset + 4.dp).navigationBarsPadding()
                )
                .clickable(enabled = false) {}
                .testTag("animal_pop_panel"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (dockedInRoom && onSwitchGame != null) {
                RoomMiniGameSwitcherBar(
                    activeGame = RoomMiniGame.ANIMAL_POP,
                    onSelectGame = onSwitchGame
                )
            }
            // Top Header: ANIMAL POP | Balance + | Sound / Help / Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF140C33))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(
                        painter = painterResource(R.drawable.animal_pop_icon_1798117059030),
                        contentDescription = "Animal Pop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFFACC15), CircleShape)
                    )
                    Column {
                        Text(
                            text = "ANIMAL POP",
                            style = TextStyle(
                                color = Color(0xFFFDE68A),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                shadow = Shadow(Color(0xFFE879F9), Offset.Zero, 8f)
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Lv.$level", color = Color(0xFF67E8F9), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(levelProgress.coerceIn(0.08f, 1f))
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFF22D3EE), Color(0xFFE879F9))))
                                )
                            }
                        }
                    }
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
                            text = "${TripleStarDiamondEngine.formatCompact(diamonds)} D",
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("pop_balance_value")
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB))
                                .clickable {
                                    diamonds += AnimalPopEngine.FREE_REFILL
                                    AnimalPopEngine.saveDiamonds(context, diamonds)
                                    statusText = "+25K Free Diamonds!"
                                }
                                .testTag("pop_refill_btn"),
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
                        modifier = Modifier.testTag("pop_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite, modifier = Modifier.size(19.dp))
                    }
                }
            }

            // Neon TOTAL WIN [Diamond] REWARDS Banner
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFFC026D3), Color(0xFF6D28D9))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("TOTAL", color = Color(0xFFFDE68A), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Text("WIN", color = PureWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.72f))
                        .padding(horizontal = 8.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = TripleStarDiamondEngine.formatCoins(totalRoundWin),
                        color = Color(0xFF67E8F9),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("pop_total_win_value")
                    )
                }
                Text(
                    text = if (comboCount > 1) "x$comboCount" else "REWARDS",
                    color = if (comboCount > 1) Color(0xFFFFEA00) else Color(0xFFFDE68A),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Main Play Row: Left Badges | 7x7 Grid | Right Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Left mini badges (DAILY + BIG WIN)
                Column(
                    modifier = Modifier.width(if (dockedInRoom) 44.dp else 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PopSideBadge(
                        label = if (dailyAvailable) "DAILY!" else "DONE",
                        accent = if (dailyAvailable) Color(0xFFF59E0B) else Color(0xFF475569),
                        onClick = {
                            if (dailyAvailable) {
                                diamonds += AnimalPopEngine.DAILY_BONUS
                                AnimalPopEngine.saveDiamonds(context, diamonds)
                                AnimalPopEngine.markDailyClaimed(context)
                                dailyAvailable = false
                                statusText = "+5K Daily Bonus Claimed!"
                            } else {
                                statusText = "Daily Bonus claimed today!"
                            }
                        }
                    )
                    val levelRewardReady = level > claimedLevel
                    PopSideBadge(
                        label = if (levelRewardReady) "LV.$level\nCLAIM!" else "LEVEL\nREWARD",
                        accent = if (levelRewardReady) Color(0xFF22C55E) else Color(0xFF6366F1),
                        onClick = {
                            if (level > claimedLevel) {
                                val bonus = AnimalPopEngine.LEVEL_REWARD_STEP * (level - claimedLevel)
                                diamonds += bonus
                                claimedLevel = level
                                AnimalPopEngine.saveDiamonds(context, diamonds)
                                AnimalPopEngine.saveClaimedLevel(context, level)
                                statusText = "+${TripleStarDiamondEngine.formatCompact(bonus)} Level Reward!"
                            } else {
                                val left = 100 - (xp % 100)
                                statusText = "Need $left XP for Lv.${level + 1} Reward!"
                            }
                        }
                    )
                    PopSideBadge(
                        label = "BIG\n${TripleStarDiamondEngine.formatCompact(bestWin)}",
                        accent = Color(0xFFEC4899),
                        onClick = { showRanking = true }
                    )
                }

                // 7x7 Cascading Animal Grid
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0F172A)))
                        )
                        .border(
                            2.dp,
                            Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFE879F9), Color(0xFFFACC15))),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(4.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (r in 0 until AnimalPopEngine.GRID_SIZE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (c in 0 until AnimalPopEngine.GRID_SIZE) {
                                    val tile = board[r][c]
                                    val isPopping = poppingCells.contains(r to c)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .scale(if (isPopping) pulse else 1f)
                                            .alpha(if (isPopping) 0.92f else 1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(tile.tileBg)
                                            .border(
                                                width = if (isPopping) 2.dp else 1.dp,
                                                color = if (isPopping) Color(0xFFFFEA00) else tile.tileBorder,
                                                shape = RoundedCornerShape(6.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (tile.imageRes != null) {
                                            Image(
                                                painter = painterResource(tile.imageRes),
                                                contentDescription = tile.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(1.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF06B6D4))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "WILD",
                                                    color = Color(0xFFFEF08A),
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = if (dockedInRoom) 8.sp else 9.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating WIN Celebration Popup
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showWinBanner && totalRoundWin > 0L,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309)))
                                )
                                .border(2.5.dp, Color(0xFFFEF08A), RoundedCornerShape(20.dp))
                                .padding(horizontal = 22.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "WIN",
                                style = TextStyle(
                                    color = Color(0xFFFEF08A),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
                                )
                            )
                            Text(
                                text = TripleStarDiamondEngine.formatCoins(totalRoundWin),
                                style = TextStyle(
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 26.sp,
                                    shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
                                )
                            )
                        }
                    }
                }

                // Right mini badges (RANK + RECORD + WILD count)
                Column(
                    modifier = Modifier.width(if (dockedInRoom) 44.dp else 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PopSideBadge(
                        label = "RANK",
                        accent = Color(0xFF8B5CF6),
                        onClick = { showRanking = true }
                    )
                    PopSideBadge(
                        label = "LOG",
                        accent = Color(0xFF0EA5E9),
                        onClick = { showRecords = true }
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF4C1D95),
                        modifier = Modifier.border(1.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "W:$wildCount",
                            color = Color(0xFFFEF08A),
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Status Line
            Text(
                text = statusText ?: if (isSpinning) {
                    if (comboCount > 1) "Combo x$comboCount Cascading..." else "Popping clusters..."
                } else {
                    "Match 5+ connected animals • Free Virtual Diamonds"
                },
                color = if (statusText?.startsWith("+") == true) Color(0xFF4ADE80) else Color(0xFFD8B4FE),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)
            )

            // Bottom Console: Bet Pills + Big Glossy Cyan SPIN (Long press to auto-spin)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A).copy(alpha = 0.88f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(5L, 10L, 50L).forEach { chipBet ->
                        val chipIdx = AnimalPopEngine.betSteps.indexOf(chipBet).coerceAtLeast(0)
                        val selected = bet == chipBet
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)))
                                    else Brush.horizontalGradient(listOf(Color(0xFF1E293B), Color(0xFF334155)))
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !isSpinning) { betIndex = chipIdx }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("pop_bet_chip_$chipBet"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$chipBet D", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Text(
                        text = "+",
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color(0xFF312E81))
                            .clickable(enabled = !isSpinning) {
                                betIndex = (betIndex + 1) % AnimalPopEngine.betSteps.size
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("pop_bet_cycle_btn")
                    )
                }

                // Glossy Cyan-Blue SPIN Pill
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isAutoOn) listOf(Color(0xFFEF4444), Color(0xFF991B1B))
                                else listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1))
                            )
                        )
                        .border(2.dp, Color(0xFFBAE6FD), RoundedCornerShape(24.dp))
                        .combinedClickable(
                            onClick = { if (isAutoOn) isAutoOn = false else spinOnce() },
                            onLongClick = { isAutoOn = !isAutoOn }
                        )
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                        .testTag("pop_spin_btn"),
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
                    color = Color(0xFFC4B5FD),
                    fontSize = 10.5.sp,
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
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable { if (isAutoOn || isSpinning) showQuitConfirm = true else onClose() },
            contentAlignment = Alignment.BottomCenter
        ) { panel() }
    } else {
        Box(modifier = modifier.fillMaxSize()) { panel() }
    }

    if (showQuitConfirm) {
        AlertDialog(
            onDismissRequest = { showQuitConfirm = false },
            title = { Text("Quit Animal Pop?", fontWeight = FontWeight.Bold) },
            text = { Text("Auto-spin will stop when you leave.") },
            confirmButton = {
                TextButton(onClick = { showQuitConfirm = false; isAutoOn = false; onClose() }) {
                    Text("Yes", fontWeight = FontWeight.Black, color = Color(0xFF0284C7))
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitConfirm = false }) { Text("Stay") }
            }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Animal Pop Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Connect 5 or more matching animals (up, down, left, or right) anywhere on the 7×7 board to pop them and trigger cascading combos!\n\n" +
                        "WILD tiles match any neighboring animal. Every chain combo boosts your round reward.\n\n" +
                        "Long-press SPIN for Auto-Spin, claim the DAILY bonus once a day, and tap + anytime for +25K free virtual diamonds. Entertainment only.",
                    fontSize = 12.5.sp
                )
            },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }

    if (showRecords) {
        AlertDialog(
            onDismissRequest = { showRecords = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = Color(0xFF0284C7))
                    Text("Recent Spins", fontWeight = FontWeight.Black)
                }
            },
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
                                Text("Bet ${rec.bet} D • ${rec.combos}x combo", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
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

    if (showRanking) {
        AlertDialog(
            onDismissRequest = { showRanking = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B))
                    Text("Best Score", fontWeight = FontWeight.Black)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("$playerName (You)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Level: Lv.$level ($xp XP)", fontSize = 12.sp)
                    Text("Highest Single Win: ${TripleStarDiamondEngine.formatCoins(bestWin)} D", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Current Balance: ${TripleStarDiamondEngine.formatCoins(diamonds)} D", fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showRanking = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }
}

@Composable
private fun PopSideBadge(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.25f))
            .border(1.dp, accent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = PureWhite,
            fontSize = 8.5.sp,
            lineHeight = 9.5.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Home tab featured card banner for Animal Pop using generated 3D cosmic artwork.
 */
@Composable
fun AnimalPopBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.animal_pop_banner_1798117058225),
            contentDescription = "Animal Pop Game Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                )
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
                    text = "ANIMAL POP",
                    style = TextStyle(
                        color = Color(0xFFFDE68A),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color(0xFFE879F9), Offset.Zero, 12f)
                    )
                )
                Text(
                    text = "7×7 Cascade • WILD • Free Diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("SPIN", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
