package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-diamonds-only Cat or Dog boxing arena showdown.
 * Layout faithfully mirrors the uploaded recording:
 * - Top center semicircular "Remaining Xs" notch + right utility circles (? / ♪ / Stats / X)
 * - Balance pill + "Today +X" row inside the arena header
 * - Full-bleed boxing ring with metallic "CAT or DOG" emblem + wooden "Round #" plaque
 * - Billowy animated "... PKing ..." smoke fight cloud with flying impact sparks
 * - Beveled metallic "CAT×2" (blue) & "DOG×2" (red-amber) dual cards with Pool & You rows
 * - Bottom console: auto | 200 | 1K | 5K | Custom + "1. Select amount  2. Select Duel Outcome"
 * Completely unlocked for everyone (no VIP1 lock, no real money, no cash-out).
 */
enum class DuelSide(
    val label: String,
    val badge: String,
    val accent: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val darkBg: Color
) {
    CAT("CAT", "C", Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E), Color(0xFF102A3D)),
    DOG("DOG", "D", Color(0xFFF97316), Color(0xFFB45309), Color(0xFF7C2D12), Color(0xFF321E14))
}

private enum class DuelPhase { PICKING, PKING, RESULT }

private object CatOrDogEngine {
    const val PREFS = "cat_or_dog_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    private const val KEY_TODAY_WON = "today_won"
    private const val KEY_ROUND = "round_number"
    private const val KEY_HISTORY = "history_csv"
    const val DEFAULT_START = 50_000L
    const val FREE_REFILL = 25_000L
    const val PICK_SECONDS = 12
    const val PK_SECONDS = 3
    const val RESULT_SECONDS = 4
    val quickChips = listOf(200L, 1_000L, 5_000L)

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
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_ROUND, 2914)

    fun saveRound(context: Context, round: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_ROUND, round).apply()
    }

    fun loadHistory(context: Context): List<DuelSide> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_HISTORY, "") ?: ""
        if (raw.isBlank()) return listOf(DuelSide.CAT, DuelSide.DOG, DuelSide.CAT, DuelSide.CAT, DuelSide.DOG, DuelSide.CAT)
        return raw.split(",").mapNotNull { runCatching { DuelSide.valueOf(it) }.getOrNull() }.takeLast(14)
    }

    fun saveHistory(context: Context, history: List<DuelSide>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_HISTORY, history.takeLast(14).joinToString(",") { it.name }).apply()
    }
}

@Composable
fun CatOrDogGameOverlay(
    playerName: String = "You",
    dockedInRoom: Boolean = false,
    onClose: () -> Unit,
    onRoundWin: ((winAmount: Long, winner: DuelSide) -> Unit)? = null,
    onSwitchGame: ((RoomMiniGame) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var diamonds by remember { mutableLongStateOf(CatOrDogEngine.loadDiamonds(context)) }
    var todayWon by remember { mutableLongStateOf(CatOrDogEngine.loadTodayWon(context)) }
    var roundNumber by remember { mutableIntStateOf(CatOrDogEngine.loadRound(context)) }
    var history by remember { mutableStateOf(CatOrDogEngine.loadHistory(context)) }

    var selectedChip by remember { mutableLongStateOf(200L) }
    var isAutoOn by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var showRules by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("500") }

    var phase by remember { mutableStateOf(DuelPhase.PICKING) }
    var secondsLeft by remember { mutableIntStateOf(CatOrDogEngine.PICK_SECONDS) }
    var catPick by remember { mutableLongStateOf(0L) }
    var dogPick by remember { mutableLongStateOf(0L) }
    var lastCatPick by remember { mutableLongStateOf(0L) }
    var lastDogPick by remember { mutableLongStateOf(0L) }
    var winner by remember { mutableStateOf<DuelSide?>(null) }
    var lastRoundWon by remember { mutableLongStateOf(0L) }
    var note by remember { mutableStateOf<String?>(null) }

    val inf = rememberInfiniteTransition(label = "duel_fx")
    val fightShake by inf.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(80, easing = LinearEasing), RepeatMode.Reverse),
        label = "shake"
    )
    val cloudBreath by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cloud"
    )
    val winnerPulse by inf.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "win_pulse"
    )

    fun placePick(side: DuelSide) {
        if (phase != DuelPhase.PICKING) return
        if (diamonds < selectedChip) {
            note = "Low! Tap + for Free +25K"
            return
        }
        diamonds -= selectedChip
        CatOrDogEngine.saveDiamonds(context, diamonds)
        if (side == DuelSide.CAT) catPick += selectedChip else dogPick += selectedChip
        note = "Picked ${side.label} (+${TripleStarDiamondEngine.formatCompact(selectedChip)})"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    LaunchedEffect(Unit) {
        while (true) {
            phase = DuelPhase.PICKING
            winner = null
            lastRoundWon = 0L
            catPick = 0L
            dogPick = 0L
            note = null

            if (isAutoOn && (lastCatPick > 0L || lastDogPick > 0L)) {
                val totalNeeded = lastCatPick + lastDogPick
                if (diamonds >= totalNeeded) {
                    diamonds -= totalNeeded
                    CatOrDogEngine.saveDiamonds(context, diamonds)
                    catPick = lastCatPick
                    dogPick = lastDogPick
                    note = "Auto repeat active!"
                } else {
                    isAutoOn = false
                }
            }

            for (sec in CatOrDogEngine.PICK_SECONDS downTo 1) {
                secondsLeft = sec
                delay(1_000L)
            }

            if (catPick > 0L || dogPick > 0L) {
                lastCatPick = catPick
                lastDogPick = dogPick
            }

            phase = DuelPhase.PKING
            for (sec in CatOrDogEngine.PK_SECONDS downTo 1) {
                secondsLeft = sec
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(1_000L)
            }

            val roundWinner = if (Random.nextBoolean()) DuelSide.CAT else DuelSide.DOG
            winner = roundWinner
            val stakedOnWinner = if (roundWinner == DuelSide.CAT) catPick else dogPick
            if (stakedOnWinner > 0L) {
                val payout = stakedOnWinner * 2L
                diamonds += payout
                todayWon += payout
                lastRoundWon = payout
                CatOrDogEngine.saveDiamonds(context, diamonds)
                CatOrDogEngine.saveTodayWon(context, todayWon)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onRoundWin?.invoke(payout, roundWinner)
            }

            history = (history + roundWinner).takeLast(14)
            CatOrDogEngine.saveHistory(context, history)
            roundNumber += 1
            CatOrDogEngine.saveRound(context, roundNumber)

            phase = DuelPhase.RESULT
            for (sec in CatOrDogEngine.RESULT_SECONDS downTo 1) {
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
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1F1812), Color(0xFF141114), Color(0xFF0A090B))
                    )
                )
                .then(
                    if (dockedInRoom) Modifier.navigationBarsPadding()
                    else Modifier.fillMaxSize().padding(top = topInset).navigationBarsPadding()
                )
                .clickable(enabled = false) {}
                .testTag("cat_or_dog_panel")
        ) {
            // Subtle background boxing arena photo extending smoothly behind the upper panel
            Image(
                painter = painterResource(R.drawable.cat_or_dog_arena_1798126494050),
                contentDescription = "Cat or Dog Boxing Ring",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (dockedInRoom) 320.dp else 480.dp)
                    .offset(x = if (phase == DuelPhase.PKING) fightShake.dp else 0.dp)
            )
            // Moody amber-to-obsidian vertical fade matching the video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (dockedInRoom) 320.dp else 480.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.65f),
                            0.25f to Color.Black.copy(alpha = 0.14f),
                            0.72f to Color.Black.copy(alpha = 0.28f),
                            1.0f to Color(0xFF100E11)
                        )
                    )
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Top Mini-Game Thumbnail Strip (when docked inside room)
                if (dockedInRoom && onSwitchGame != null) {
                    RoomMiniGameSwitcherBar(
                        activeGame = RoomMiniGame.CAT_OR_DOG,
                        onSelectGame = onSwitchGame
                    )
                }

                // Top Header Bar: Remaining Semicircular Notch (center) + Utility Circles (right)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    // Center "Remaining X" dark bevel pill
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                            .background(Color(0xFF171310).copy(alpha = 0.92f))
                            .border(1.dp, Color(0xFF92400E), RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when (phase) {
                                DuelPhase.PICKING -> "Remaining"
                                DuelPhase.PKING -> "Fighting"
                                DuelPhase.RESULT -> "Next Round"
                            },
                            color = Color(0xFFFDE68A),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 9.sp
                        )
                        Text(
                            text = "$secondsLeft",
                            color = if (phase == DuelPhase.PKING) Color(0xFFFACC15) else PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.testTag("duel_timer_text")
                        )
                    }

                    // Right golden-ring circular icons (? / Music / Stats / X) matching video
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DuelCircleIconBtn(icon = Icons.Rounded.HelpOutline, desc = "Rules") { showRules = true }
                        DuelCircleIconBtn(
                            icon = if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            desc = "Sound"
                        ) { soundOn = !soundOn }
                        DuelCircleIconBtn(icon = Icons.Rounded.BarChart, desc = "History") { showHistoryDialog = true }
                        DuelCircleIconBtn(
                            icon = Icons.Rounded.Close,
                            desc = "Close",
                            tag = "duel_close_btn"
                        ) { onClose() }
                    }
                }

                // Sub-row: Diamond Balance Pill + Today Won (left)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1A1612).copy(alpha = 0.88f))
                            .border(1.dp, Color(0xFFD97706).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(start = 7.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${TripleStarDiamondEngine.formatCompact(diamonds)} D",
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp,
                            modifier = Modifier.testTag("duel_balance_value")
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A))
                                .clickable {
                                    diamonds += CatOrDogEngine.FREE_REFILL
                                    CatOrDogEngine.saveDiamonds(context, diamonds)
                                    note = "+25K Free Diamonds!"
                                }
                                .testTag("duel_refill_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Free refill", tint = PureWhite, modifier = Modifier.size(13.dp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color(0xFF78350F), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("Today", color = Color(0xFFD6D3D1), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "+${TripleStarDiamondEngine.formatCompact(todayWon)}",
                            color = Color(0xFF4ADE80),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Boxing Arena Hero Zone (transparent so background arena shines through!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (dockedInRoom) 196.dp else 330.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Metallic "CAT or DOG" Title + Wooden "Round #" Plaque at top center
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CAT",
                                style = TextStyle(
                                    color = Color(0xFFFDE68A),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (dockedInRoom) 22.sp else 28.sp,
                                    shadow = Shadow(Color(0xFF0C4A6E), Offset(2f, 2f), 8f)
                                )
                            )
                            Text(
                                text = "or",
                                style = TextStyle(
                                    color = Color(0xFFFCA5A5),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (dockedInRoom) 13.sp else 16.sp,
                                    shadow = Shadow(Color.Black, Offset(1f, 1f), 4f)
                                )
                            )
                            Text(
                                text = "DOG",
                                style = TextStyle(
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (dockedInRoom) 22.sp else 28.sp,
                                    shadow = Shadow(Color(0xFF7C2D12), Offset(2f, 2f), 8f)
                                )
                            )
                        }

                        // Wooden / Bronze plaque: Round 2914
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF451A03), Color(0xFF78350F), Color(0xFF451A03)))
                                )
                                .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                .padding(horizontal = 14.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Round $roundNumber",
                                color = Color(0xFFFEF3C7),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Giant Billowy Smoke Fight Cloud during PKing phase (matching 00:12 & 00:21 in video!)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = phase == DuelPhase.PKING,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(if (dockedInRoom) 132.dp else 188.dp)
                                .scale(cloudBreath),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val puffs = listOf(
                                    Triple(0.24f * w, 0.56f * h, 0.28f * h),
                                    Triple(0.40f * w, 0.40f * h, 0.34f * h),
                                    Triple(0.58f * w, 0.38f * h, 0.35f * h),
                                    Triple(0.75f * w, 0.56f * h, 0.28f * h),
                                    Triple(0.49f * w, 0.62f * h, 0.32f * h)
                                )
                                puffs.forEach { (cx, cy, r) ->
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF64748B).copy(alpha = 0.0f)),
                                            center = Offset(cx, cy),
                                            radius = r * 1.15f
                                        ),
                                        radius = r * 1.15f,
                                        center = Offset(cx, cy)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "... Pking ...",
                                    style = TextStyle(
                                        color = Color(0xFFB45309),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 22.sp,
                                        shadow = Shadow(Color(0xFFFDE68A), Offset.Zero, 10f)
                                    )
                                )
                            }
                        }
                    }

                    // Dramatic Winner Spotlight Emblem (matching 00:23 in video!)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = phase == DuelPhase.RESULT && winner != null,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        val w = winner ?: DuelSide.CAT
                        Column(
                            modifier = Modifier
                                .scale(winnerPulse)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(listOf(w.headerStart, w.darkBg))
                                )
                                .border(3.5.dp, Color(0xFFFDE68A), RoundedCornerShape(24.dp))
                                .padding(horizontal = 26.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = w.label,
                                style = TextStyle(
                                    color = Color(0xFFFFF59D),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    shadow = Shadow(Color.Black, Offset(2f, 2f), 8f)
                                )
                            )
                            Text(
                                text = if (lastRoundWon > 0L) "+${TripleStarDiamondEngine.formatCoins(lastRoundWon)} Free Diamonds!"
                                else if (catPick > 0L || dogPick > 0L) "Next round starting soon!"
                                else "×2 Winner!",
                                color = if (lastRoundWon > 0L) Color(0xFF4ADE80) else PureWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Compact status toast inside bottom of ring
                    if (note != null && phase == DuelPhase.PICKING) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)
                                .border(1.dp, Color(0xFFFACC15), RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = note ?: "",
                                color = Color(0xFFFEF08A),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Dual Metallic Bevel Cards: CAT×2 | DOG×2 (matching 00:01–00:23!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DuelBevelCard(
                        side = DuelSide.CAT,
                        you = catPick,
                        isWinner = phase == DuelPhase.RESULT && winner == DuelSide.CAT,
                        enabled = phase == DuelPhase.PICKING,
                        modifier = Modifier.weight(1f).testTag("duel_pick_cat"),
                        onClick = { placePick(DuelSide.CAT) }
                    )
                    DuelBevelCard(
                        side = DuelSide.DOG,
                        you = dogPick,
                        isWinner = phase == DuelPhase.RESULT && winner == DuelSide.DOG,
                        enabled = phase == DuelPhase.PICKING,
                        modifier = Modifier.weight(1f).testTag("duel_pick_dog"),
                        onClick = { placePick(DuelSide.DOG) }
                    )
                }

                // Bottom Metallic Console: auto | 💎200 | 💎1K | 💎5K | Custom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF1F1A17), Color(0xFF0E0C0B)))
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // auto pill
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isAutoOn) Brush.verticalGradient(listOf(Color(0xFF16A34A), Color(0xFF14532D)))
                                else Brush.verticalGradient(listOf(Color(0xFF574435), Color(0xFF2D221B)))
                            )
                            .border(1.dp, if (isAutoOn) Color(0xFF86EFAC) else Color(0xFF92400E), RoundedCornerShape(10.dp))
                            .clickable { isAutoOn = !isAutoOn }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("duel_auto_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAutoOn) "AUTO" else "auto",
                            color = Color(0xFFFEF3C7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // 200 | 1K | 5K glossy bevel pills
                    CatOrDogEngine.quickChips.forEach { chip ->
                        val selected = selectedChip == chip
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF1E3A8A)))
                                    else Brush.verticalGradient(listOf(Color(0xFF2A2D36), Color(0xFF16181F)))
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(0xFFFDE047) else Color(0xFF64748B).copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedChip = chip }
                                .padding(vertical = 7.dp)
                                .testTag("duel_chip_$chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = TripleStarDiamondEngine.formatCompact(chip),
                                color = if (selected) Color(0xFFFEF9C3) else PureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }

                    // Crimson Custom pill matching video
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF991B1B), Color(0xFF450A0A))))
                            .border(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .clickable { showCustomDialog = true }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("duel_custom_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Custom", color = Color(0xFFFEE2E2), fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Exact numbered guide line from the video footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0A090B))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "1. Select amount  →  2. Select Duel Outcome",
                        color = Color(0xFFA8A29E),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Compact recent streak dots
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        history.takeLast(6).forEach { side ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(side.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(side.badge, color = PureWhite, fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                if (!dockedInRoom) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Entertainment only • Completely unlocked with free virtual diamonds (no VIP required).",
                        color = Color(0xFF78716C),
                        fontSize = 10.5.sp,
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
                    val v = customInput.toLongOrNull()?.coerceIn(10L, 25_000L) ?: 200L
                    selectedChip = v
                    showCustomDialog = false
                }) { Text("Set", fontWeight = FontWeight.Black) }
            },
            dismissButton = { TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") } }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Recent Duel Results", fontWeight = FontWeight.Black) },
            text = {
                if (history.isEmpty()) {
                    Text("Waiting for first round result!", fontSize = 12.5.sp)
                } else {
                    LazyColumn(modifier = Modifier.height(160.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(history.reversed().withIndex().toList()) { (idx, side) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Round ${roundNumber - 1 - idx}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    text = "${side.label} ×2",
                                    color = if (side == DuelSide.CAT) Color(0xFF0369A1) else Color(0xFFC2410C),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistoryDialog = false }) { Text("Close") } }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Cat or Dog Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "1. Select a free virtual diamond amount (200, 1K, 5K, or Custom).\n" +
                        "2. Tap CAT×2 or DOG×2 before the countdown finishes.\n\n" +
                        "After the Pking smoke cloud clears, the winning fighter awards ×2 in free virtual diamonds. Toggle auto to repeat your previous round automatically.\n\n" +
                        "100% unlocked for all members — entertainment only, no VIP1 lock and no real money.",
                    fontSize = 12.5.sp
                )
            },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("OK", fontWeight = FontWeight.Black) } }
        )
    }
}

@Composable
private fun DuelCircleIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    tag: String? = null,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = if (tag != null) Modifier.testTag(tag) else Modifier
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF1F1A17).copy(alpha = 0.88f))
                .border(1.2.dp, Color(0xFFD97706), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = desc, tint = Color(0xFFFDE68A), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun DuelBevelCard(
    side: DuelSide,
    you: Long,
    isWinner: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = when {
        isWinner -> Color(0xFFFDE047)
        you > 0L -> side.accent
        else -> Color(0xFF57534E)
    }
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF161314).copy(alpha = if (enabled) 0.94f else 0.78f))
            .border(if (isWinner || you > 0L) 2.5.dp else 1.2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Beveled metallic header badge matching CATx2 / DOGx2 in video
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(side.headerStart, side.headerEnd)))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${side.label}×2",
                color = if (isWinner) Color(0xFFFEF08A) else PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("Pool", color = Color(0xFFA8A29E), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${TripleStarDiamondEngine.formatCompact(you)} D",
                    color = PureWhite,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("You", color = Color(0xFFA8A29E), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${TripleStarDiamondEngine.formatCompact(you)} D",
                    color = if (you > 0L) Color(0xFF4ADE80) else Color(0xFFFDE68A),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * Home tab featured card banner for Cat or Dog using generated boxing arena artwork.
 */
@Composable
fun CatOrDogBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.cat_or_dog_arena_1798126494050),
            contentDescription = "Cat or Dog Game Banner",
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
                    text = "CAT or DOG",
                    style = TextStyle(
                        color = Color(0xFFFDE68A),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color.Black, Offset(2f, 2f), 10f)
                    )
                )
                Text(
                    text = "Boxing Duel • ×2 • Unlocked Free",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFF97316))))
                    .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("PLAY", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
