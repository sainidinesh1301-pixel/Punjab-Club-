package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-diamonds-only Greedy Pro 8-basket Ferris Wheel game.
 * Mirrors the uploaded carnival chef cat food wheel recording.
 * Zero real money, zero cash-out, zero paid promo popups.
 */
enum class GreedyFood(
    val label: String,
    val emoji: String,
    val mult: Int,
    val isSalad: Boolean,
    val angleDeg: Float,
    val weight: Int,
    val isHot: Boolean = false
) {
    EGG_TOAST("Egg Toast", "", 10, false, 270f, 10),
    HOT_DOG("Hot Dog", "", 15, false, 315f, 7),
    CHICKEN("Chicken", "", 25, false, 0f, 4),
    STEAK("Steak", "", 45, false, 45f, 2),
    CARROT("Carrot", "", 5, true, 90f, 18),
    CORN("Corn", "", 5, true, 135f, 18),
    TOMATO("Tomato", "", 5, true, 180f, 18),
    SALAD("Cabbage", "", 5, true, 225f, 18, isHot = true)
}

private enum class GreedyPhase { SELECTING, SPINNING, RESULT }

private object GreedyProEngine {
    const val PREFS = "greedy_pro_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    private const val KEY_TODAY_WON = "today_won"
    private const val KEY_ROUND = "round_number"
    private const val KEY_HISTORY = "history_csv"
    const val DEFAULT_START = 50_000L
    const val FREE_REFILL = 25_000L
    const val SELECT_SECONDS = 15
    const val SPIN_SECONDS = 4
    const val RESULT_SECONDS = 4
    val quickChips = listOf(10L, 1_000L, 5_000L)

    private val weightedPool = GreedyFood.entries.flatMap { f -> List(f.weight) { f } }

    fun pickWinner(): GreedyFood = weightedPool[Random.nextInt(weightedPool.size)]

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

    fun loadTodayWon(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_TODAY_WON, 0L)

    fun saveTodayWon(context: Context, value: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_TODAY_WON, value.coerceAtLeast(0L)).apply()
    }

    fun loadRound(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_ROUND, 1737)

    fun saveRound(context: Context, round: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_ROUND, round).apply()
    }

    fun loadHistory(context: Context): List<GreedyFood> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_HISTORY, "") ?: ""
        if (raw.isBlank()) {
            return listOf(
                GreedyFood.CARROT, GreedyFood.TOMATO, GreedyFood.HOT_DOG,
                GreedyFood.STEAK, GreedyFood.CHICKEN, GreedyFood.EGG_TOAST,
                GreedyFood.CORN, GreedyFood.SALAD
            )
        }
        return raw.split(",").mapNotNull { runCatching { GreedyFood.valueOf(it) }.getOrNull() }.takeLast(10)
    }

    fun saveHistory(context: Context, history: List<GreedyFood>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, history.takeLast(10).joinToString(",") { it.name }).apply()
    }
}

@Composable
fun GreedyProGameOverlay(
    playerName: String = "You",
    dockedInRoom: Boolean = false,
    onClose: () -> Unit,
    onRoundWin: ((winAmount: Long, winner: GreedyFood) -> Unit)? = null,
    onSwitchGame: ((RoomMiniGame) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var diamonds by remember { mutableLongStateOf(GreedyProEngine.loadDiamonds(context)) }
    var todayWon by remember { mutableLongStateOf(GreedyProEngine.loadTodayWon(context)) }
    var roundNumber by remember { mutableIntStateOf(GreedyProEngine.loadRound(context)) }
    var history by remember { mutableStateOf(GreedyProEngine.loadHistory(context)) }

    var selectedChip by remember { mutableLongStateOf(10L) }
    var soundOn by remember { mutableStateOf(true) }
    var showRules by remember { mutableStateOf(false) }
    var showRank by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("100") }

    var phase by remember { mutableStateOf(GreedyPhase.SELECTING) }
    var secondsLeft by remember { mutableIntStateOf(GreedyProEngine.SELECT_SECONDS) }
    var highlightedIndex by remember { mutableIntStateOf(-1) }
    var winner by remember { mutableStateOf<GreedyFood?>(null) }
    var roundBetTotal by remember { mutableLongStateOf(0L) }
    var roundWonTotal by remember { mutableLongStateOf(0L) }
    var note by remember { mutableStateOf<String?>(null) }

    val picks = remember { mutableStateMapOf<GreedyFood, Long>() }
    val lastPicks = remember { mutableStateMapOf<GreedyFood, Long>() }

    val inf = rememberInfiniteTransition(label = "greedy_fx")
    val winPulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    fun addFoodPick(food: GreedyFood) {
        if (phase != GreedyPhase.SELECTING) return
        if (diamonds < selectedChip) {
            note = "Low! Tap + for Free +25K"
            return
        }
        diamonds -= selectedChip
        GreedyProEngine.saveDiamonds(context, diamonds)
        picks[food] = (picks[food] ?: 0L) + selectedChip
        note = "${food.label} +${TripleStarDiamondEngine.formatCompact(selectedChip)}"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun pickGroup(isSaladGroup: Boolean) {
        if (phase != GreedyPhase.SELECTING) return
        val targets = GreedyFood.entries.filter { it.isSalad == isSaladGroup }
        val needed = selectedChip * targets.size
        if (diamonds < needed) {
            note = "Need $needed! Tap + for Free +25K"
            return
        }
        diamonds -= needed
        GreedyProEngine.saveDiamonds(context, diamonds)
        targets.forEach { f -> picks[f] = (picks[f] ?: 0L) + selectedChip }
        note = if (isSaladGroup) "All 4 Salad picked!" else "All 4 Pizza/Meat picked!"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun followPrevious() {
        if (phase != GreedyPhase.SELECTING) return
        if (lastPicks.isEmpty()) {
            note = "Pick a food first round!"
            return
        }
        val needed = lastPicks.values.sum()
        if (diamonds < needed) {
            note = "Low! Tap + for Free +25K"
            return
        }
        diamonds -= needed
        GreedyProEngine.saveDiamonds(context, diamonds)
        lastPicks.forEach { (food, amt) -> picks[food] = (picks[food] ?: 0L) + amt }
        note = "Repeated previous round!"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Main Wheel Loop: SELECTING -> SPINNING (marquee around 8 baskets!) -> RESULT (plate reveal!)
    LaunchedEffect(Unit) {
        while (true) {
            phase = GreedyPhase.SELECTING
            winner = null
            highlightedIndex = -1
            roundBetTotal = 0L
            roundWonTotal = 0L
            picks.clear()
            note = null

            for (sec in GreedyProEngine.SELECT_SECONDS downTo 1) {
                secondsLeft = sec
                delay(1_000L)
            }

            if (picks.isNotEmpty()) {
                lastPicks.clear()
                lastPicks.putAll(picks)
            }
            roundBetTotal = picks.values.sum()

            // Spinning light chase around the 8 ferris baskets!
            phase = GreedyPhase.SPINNING
            val chosen = GreedyProEngine.pickWinner()
            val targetIdx = GreedyFood.entries.indexOf(chosen)
            val totalSteps = 16 + targetIdx
            for (step in 0..totalSteps) {
                highlightedIndex = step % GreedyFood.entries.size
                secondsLeft = (((totalSteps - step) * 4) / totalSteps).coerceAtLeast(1)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val waitMs = if (step > totalSteps - 5) 220L else 120L
                delay(waitMs)
            }
            highlightedIndex = targetIdx
            winner = chosen

            val staked = picks[chosen] ?: 0L
            if (staked > 0L) {
                val won = staked * chosen.mult.toLong()
                diamonds += won
                todayWon += won
                roundWonTotal = won
                GreedyProEngine.saveDiamonds(context, diamonds)
                GreedyProEngine.saveTodayWon(context, todayWon)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onRoundWin?.invoke(won, chosen)
            }

            history = (history + chosen).takeLast(10)
            GreedyProEngine.saveHistory(context, history)
            roundNumber += 1
            GreedyProEngine.saveRound(context, roundNumber)

            phase = GreedyPhase.RESULT
            for (sec in GreedyProEngine.RESULT_SECONDS downTo 1) {
                secondsLeft = sec
                delay(1_000L)
            }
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
                .testTag("greedy_pro_panel")
        ) {
            // Sunny Golden Carnival Background
            Image(
                painter = painterResource(R.drawable.greedy_pro_bg_1798130937474),
                contentDescription = "Greedy Pro Carnival",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFFFFF8E1).copy(alpha = 0.25f))
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                if (dockedInRoom && onSwitchGame != null) {
                    RoomMiniGameSwitcherBar(
                        activeGame = RoomMiniGame.GREEDY_PRO,
                        onSelectGame = onSwitchGame
                    )
                }

                // Sky-Blue Header Bar ("Greedy pro" | Sound / ? / Close)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0284C7))))
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.width(44.dp))
                    Text(
                        text = "Greedy pro",
                        style = TextStyle(
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            shadow = Shadow(Color(0xFF0C4A6E), Offset(1f, 2f), 4f)
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { soundOn = !soundOn }) {
                            Icon(
                                if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = "Sound",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { showRules = true }) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = "Rules", tint = PureWhite, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("greedy_close_btn")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Ferris Wheel Play Zone with Round Plaque, Rank Crown, Salad & Pizza Buttons
                val wheelHeight = if (dockedInRoom) 248.dp else 330.dp
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(wheelHeight)
                        .padding(horizontal = 6.dp)
                ) {
                    val density = LocalDensity.current
                    val wPx = with(density) { maxWidth.toPx() }
                    val hPx = with(density) { maxHeight.toPx() }
                    val cx = wPx / 2f
                    val cy = hPx / 2f + with(density) { 4.dp.toPx() }
                    val radiusPx = (minOf(wPx, hPx) * 0.37f)
                    val basketSizeDp = if (dockedInRoom) 58.dp else 72.dp
                    val basketHalfPx = with(density) { (basketSizeDp / 2f).toPx() }

                    // Round # badge top-left
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E293B).copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 8.dp, start = 4.dp)
                            .border(1.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "Round\n$roundNumber",
                            color = PureWhite,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Rank Crown button top-right
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 4.dp)
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                            .border(2.dp, PureWhite, CircleShape)
                            .clickable { showRank = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = "Best Score", tint = PureWhite, modifier = Modifier.size(22.dp))
                    }

                    // Salad quick-pick button bottom-left
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 8.dp, start = 2.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF15803D))
                            .border(1.5.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                            .clickable(enabled = phase == GreedyPhase.SELECTING) { pickGroup(isSaladGroup = true) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("greedy_salad_group_btn"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Salad", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    // Pizza/Meat quick-pick button bottom-right
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 8.dp, end = 2.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFC2410C))
                            .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                            .clickable(enabled = phase == GreedyPhase.SELECTING) { pickGroup(isSaladGroup = false) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("greedy_pizza_group_btn"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Pizza", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    // Red & Gold Ferris Wheel Frame Spokes
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Outer crimson ring
                        drawCircle(
                            color = Color(0xFFDC2626),
                            radius = radiusPx,
                            center = Offset(cx, cy),
                            style = Stroke(width = 14f)
                        )
                        // Inner gold rim
                        drawCircle(
                            color = Color(0xFFFACC15),
                            radius = radiusPx * 0.72f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 6f)
                        )
                        // 8 spokes to each basket
                        GreedyFood.entries.forEach { food ->
                            val rad = food.angleDeg * (PI / 180.0)
                            val ex = cx + (radiusPx * cos(rad)).toFloat()
                            val ey = cy + (radiusPx * sin(rad)).toFloat()
                            drawLine(
                                color = Color(0xFFEF4444),
                                start = Offset(cx, cy),
                                end = Offset(ex, ey),
                                strokeWidth = 9f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Center Chef Cat Hub + Countdown Timer
                    Box(
                        modifier = Modifier
                            .offset {
                                val hubHalf = with(density) { (if (dockedInRoom) 40.dp else 48.dp).toPx() }
                                IntOffset((cx - hubHalf).roundToInt(), (cy - hubHalf).roundToInt())
                            }
                            .size(if (dockedInRoom) 80.dp else 96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.greedy_pro_chef_icon_1798130939570),
                            contentDescription = "Chef Cat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(3.dp, Color(0xFFFACC15), CircleShape)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFDE047))
                                .border(1.5.dp, Color(0xFF92400E), RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when (phase) {
                                    GreedyPhase.SELECTING -> "Select time"
                                    GreedyPhase.SPINNING -> "Spinning!"
                                    GreedyPhase.RESULT -> "Result"
                                },
                                color = Color(0xFF78350F),
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 8.sp
                            )
                            Text(
                                text = "${secondsLeft}s",
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }

                    // 8 Food Dome Baskets positioned smoothly on the circle!
                    GreedyFood.entries.forEachIndexed { idx, food ->
                        val rad = food.angleDeg * (PI / 180.0)
                        val bx = cx + (radiusPx * cos(rad)).toFloat() - basketHalfPx
                        val by = cy + (radiusPx * sin(rad)).toFloat() - basketHalfPx
                        val staked = picks[food] ?: 0L
                        val isActive = highlightedIndex == idx

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(bx.roundToInt(), by.roundToInt()) }
                                .size(basketSizeDp)
                                .scale(if (isActive) 1.15f else 1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isActive) Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)))
                                    else Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFFFEF3C7)))
                                )
                                .border(
                                    width = when {
                                        isActive -> 3.dp
                                        staked > 0L -> 2.5.dp
                                        else -> 1.5.dp
                                    },
                                    color = when {
                                        isActive -> Color(0xFFFF1744)
                                        staked > 0L -> Color(0xFF16A34A)
                                        else -> Color(0xFFD97706)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = phase == GreedyPhase.SELECTING) { addFoodPick(food) }
                                .testTag("greedy_food_${food.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = food.label,
                                    color = Color(0xFF1E293B),
                                    fontSize = if (dockedInRoom) 9.sp else 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFDC2626))
                                        .padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = "1:${food.mult}",
                                        color = PureWhite,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                            if (food.isHot) {
                                Text(
                                    text = "Hot",
                                    color = PureWhite,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .clip(RoundedCornerShape(bottomEnd = 6.dp))
                                        .background(Color(0xFF16A34A))
                                        .padding(horizontal = 3.dp)
                                )
                            }
                            if (staked > 0L) {
                                Text(
                                    text = TripleStarDiamondEngine.formatCompact(staked),
                                    color = PureWhite,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(RoundedCornerShape(bottomStart = 6.dp))
                                        .background(Color(0xFF0284C7))
                                        .padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }

                    // Plate Result Reveal Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = phase == GreedyPhase.RESULT && winner != null,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        val w = winner ?: GreedyFood.CARROT
                        Column(
                            modifier = Modifier
                                .scale(if (roundWonTotal > 0L) winPulse else 1f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF1E293B).copy(alpha = 0.94f))
                                .border(3.dp, Color(0xFFFACC15), RoundedCornerShape(22.dp))
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (roundWonTotal > 0L) "YOU WIN!" else if (roundBetTotal > 0L) "NICE TRY!" else "ROUND RESULT",
                                color = if (roundWonTotal > 0L) Color(0xFFFEF08A) else PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .border(3.dp, Color(0xFFE2E8F0), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = w.label,
                                    color = Color(0xFF1E293B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            Text(
                                text = "${w.label} (1:${w.mult})",
                                color = Color(0xFFFDE68A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Bet $roundBetTotal  •  Win $roundWonTotal",
                                color = if (roundWonTotal > 0L) Color(0xFF4ADE80) else Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Instruction Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A).copy(alpha = 0.78f))
                        .padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = note ?: "How to participate: Select price → Select food",
                        color = if (note?.startsWith("+") == true) Color(0xFF4ADE80) else Color(0xFFFEF08A),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Balance + Today Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = TripleStarDiamondEngine.formatCompact(diamonds),
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            modifier = Modifier.testTag("greedy_balance_value")
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A))
                                .clickable {
                                    diamonds += GreedyProEngine.FREE_REFILL
                                    GreedyProEngine.saveDiamonds(context, diamonds)
                                    note = "+25K Free Diamonds added!"
                                }
                                .testTag("greedy_refill_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Free refill", tint = PureWhite, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(
                        text = "Today +${TripleStarDiamondEngine.formatCompact(todayWon)}",
                        color = Color(0xFF4ADE80),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Bottom Console: Customize | 10 | 1K | 5K | Follow Previous Game
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFDE68A))
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF78350F))
                            .clickable { showCustomDialog = true }
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                            .testTag("greedy_custom_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Customize", color = PureWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                    }

                    GreedyProEngine.quickChips.forEach { chip ->
                        val selected = selectedChip == chip
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF0284C7) else Color(0xFF1E293B))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedChip = chip }
                                .padding(vertical = 7.dp)
                                .testTag("greedy_chip_$chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = TripleStarDiamondEngine.formatCompact(chip),
                                color = PureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))))
                            .border(1.5.dp, PureWhite, RoundedCornerShape(10.dp))
                            .clickable(enabled = phase == GreedyPhase.SELECTING) { followPrevious() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("greedy_follow_prev_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Follow\nPrevious",
                            color = PureWhite,
                            fontSize = 8.5.sp,
                            lineHeight = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Result History Food Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFB45309))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("Result", color = Color(0xFFFEF3C7), fontSize = 10.sp, fontWeight = FontWeight.Black)
                    history.takeLast(8).reversed().forEachIndexed { i, food ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (i == 0) Color(0xFFFEF08A) else PureWhite.copy(alpha = 0.88f))
                                .border(if (i == 0) 2.dp else 0.5.dp, Color(0xFFDC2626), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = food.label.take(2).uppercase(),
                                color = Color(0xFF1E293B),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                if (!dockedInRoom) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Entertainment only • Free virtual diamonds have no real-money value.",
                        color = Color(0xFF451A03),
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
                .clickable(onClick = onClose),
            contentAlignment = Alignment.BottomCenter
        ) { panel() }
    } else {
        Box(modifier = modifier.fillMaxSize()) { panel() }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Custom Free Amount", fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { s -> customInput = s.filter { it.isDigit() }.take(6) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    label = { Text("Virtual Diamonds") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = customInput.toLongOrNull()?.coerceIn(10L, 25_000L) ?: 100L
                    selectedChip = v
                    showCustomDialog = false
                }) { Text("Set", fontWeight = FontWeight.Black) }
            },
            dismissButton = { TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") } }
        )
    }

    if (showRank) {
        AlertDialog(
            onDismissRequest = { showRank = false },
            title = { Text("Greedy Pro Stats", fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("$playerName (You)", fontWeight = FontWeight.Bold)
                    Text("Today Won: ${TripleStarDiamondEngine.formatCoins(todayWon)}", fontWeight = FontWeight.Bold)
                    Text("Balance: ${TripleStarDiamondEngine.formatCoins(diamonds)}")
                    Text("Round: #$roundNumber")
                }
            },
            confirmButton = { TextButton(onClick = { showRank = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Greedy Pro Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "1. Select a free virtual diamond amount (10, 1K, 5K, or Customize).\n" +
                        "2. Tap any food basket around the Ferris Wheel — or tap Salad (all 4 1:5 veggies) / Pizza (all 4 savory foods).\n" +
                        "3. Tap Follow Previous to repeat last round in one tap!\n\n" +
                        "Entertainment only — completely free virtual diamonds with no real money or paid promos.",
                    fontSize = 12.5.sp
                )
            },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }
}

/**
 * Home tab featured card banner for Greedy Pro using generated carnival festival artwork.
 */
@Composable
fun GreedyProBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.greedy_pro_bg_1798130937474),
            contentDescription = "Greedy Pro Game Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f))))
        )
        Image(
            painter = painterResource(R.drawable.greedy_pro_chef_icon_1798130939570),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.Center)
                .size(74.dp)
                .clip(CircleShape)
                .border(2.5.dp, Color(0xFFFACC15), CircleShape)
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
                    text = "GREEDY PRO",
                    style = TextStyle(
                        color = Color(0xFFFDE68A),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color.Black, Offset(2f, 2f), 10f)
                    )
                )
                Text(
                    text = "8-Food Wheel • 1:45 • Free Diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("PLAY", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
