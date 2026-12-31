package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val AP_GRID_SIZE = 6

private data class PopCell(
    val id: Int,
    val kind: AnimalTileKind,
    val multiplier: Int? = null,
    val hasChest: Boolean = false,
    val isVisible: Boolean = true,
    val isMatchedGlow: Boolean = false,
    val isPopping: Boolean = false
)

private data class SpinRecord(
    val spinNumber: Int,
    val wonCrystals: Int,
    val status: String
)

private var nextApCellId = 1

private fun randomAnimal(allowWild: Boolean = true): AnimalTileKind {
    if (allowWild && Random.nextFloat() < 0.08f) return AnimalTileKind.WILD
    val regs = AnimalTileKind.entries.filter { it != AnimalTileKind.WILD }
    return regs[Random.nextInt(regs.size)]
}

private fun makeCell(
    kind: AnimalTileKind,
    r: Int,
    c: Int,
    visible: Boolean = true
): PopCell {
    val mult = when {
        kind == AnimalTileKind.WILD -> null
        Random.nextFloat() < 0.10f -> listOf(2, 2, 3, 4).random()
        else -> null
    }
    val chest = kind != AnimalTileKind.WILD && mult == null && Random.nextFloat() < 0.055f
    return PopCell(
        id = nextApCellId++,
        kind = kind,
        multiplier = mult,
        hasChest = chest,
        isVisible = visible
    )
}

private fun createCleanBoard(withCenterWild: Boolean = true, allVisible: Boolean = true): List<List<PopCell>> {
    val regs = AnimalTileKind.entries.filter { it != AnimalTileKind.WILD }
    val g = MutableList(AP_GRID_SIZE) { MutableList(AP_GRID_SIZE) { PopCell(0, AnimalTileKind.DOG) } }
    for (r in 0 until AP_GRID_SIZE) {
        for (c in 0 until AP_GRID_SIZE) {
            val forbidden = mutableSetOf<AnimalTileKind>()
            if (c >= 2 && g[r][c - 1].kind == g[r][c - 2].kind) forbidden.add(g[r][c - 1].kind)
            if (r >= 2 && g[r - 1][c].kind == g[r - 2][c].kind) forbidden.add(g[r - 1][c].kind)
            val choices = regs.filterNot { it in forbidden }
            val pick = if (withCenterWild && ((r == 2 && c == 3) || (r == 4 && c == 2))) {
                AnimalTileKind.WILD
            } else {
                choices[Random.nextInt(choices.size)]
            }
            g[r][c] = makeCell(pick, r, c, visible = allVisible)
        }
    }
    return g
}

private fun createVideoOpeningBoard(): List<List<PopCell>> {
    val b = createCleanBoard(withCenterWild = true, allVisible = true).map { it.toMutableList() }
    // Ensure prominent 2x/3x badges and WILD + chest tiles on first view just like frame 00:00
    b[0][1] = b[0][1].copy(multiplier = 2)
    b[2][3] = PopCell(nextApCellId++, AnimalTileKind.WILD, isVisible = true)
    b[4][2] = PopCell(nextApCellId++, AnimalTileKind.WILD, isVisible = true)
    b[2][4] = b[2][4].copy(hasChest = true, multiplier = null)
    b[4][5] = b[4][5].copy(multiplier = 4)
    return b
}

private fun createShowcaseSpinBoard(): List<List<PopCell>> {
    val b = createCleanBoard(withCenterWild = false, allVisible = false).map { it.toMutableList() }
    // Place guaranteed colorful dolphin cluster on the right & lions + WILD in the lower center (matching 00:03–00:08!)
    b[3][5] = PopCell(nextApCellId++, AnimalTileKind.DOLPHIN, isVisible = false)
    b[4][5] = PopCell(nextApCellId++, AnimalTileKind.DOLPHIN, multiplier = 2, isVisible = false)
    b[5][5] = PopCell(nextApCellId++, AnimalTileKind.DOLPHIN, isVisible = false)
    b[4][4] = PopCell(nextApCellId++, AnimalTileKind.DOLPHIN, isVisible = false)
    b[4][1] = PopCell(nextApCellId++, AnimalTileKind.LION, isVisible = false)
    b[5][1] = PopCell(nextApCellId++, AnimalTileKind.LION, isVisible = false)
    b[5][2] = PopCell(nextApCellId++, AnimalTileKind.LION, isVisible = false)
    b[3][3] = PopCell(nextApCellId++, AnimalTileKind.WILD, isVisible = false)
    b[2][3] = PopCell(nextApCellId++, AnimalTileKind.WILD, isVisible = false)
    b[1][1] = b[1][1].copy(multiplier = 2)
    b[2][4] = b[2][4].copy(hasChest = true, multiplier = null)
    return b
}

private fun findMatches(grid: List<List<PopCell>>): Set<Pair<Int, Int>> {
    val matched = mutableSetOf<Pair<Int, Int>>()
    val regs = AnimalTileKind.entries.filter { it != AnimalTileKind.WILD }

    for (target in regs) {
        // Horizontal 3+
        for (r in 0 until AP_GRID_SIZE) {
            var c = 0
            while (c < AP_GRID_SIZE) {
                val cell = grid[r][c]
                if (cell.isVisible && (cell.kind == target || cell.kind == AnimalTileKind.WILD)) {
                    var end = c
                    var hasTarget = cell.kind == target
                    while (end + 1 < AP_GRID_SIZE) {
                        val next = grid[r][end + 1]
                        if (next.isVisible && (next.kind == target || next.kind == AnimalTileKind.WILD)) {
                            end += 1
                            if (next.kind == target) hasTarget = true
                        } else break
                    }
                    if (end - c + 1 >= 3 && hasTarget) {
                        for (k in c..end) matched.add(r to k)
                    }
                    c = end + 1
                } else c += 1
            }
        }
        // Vertical 3+
        for (c in 0 until AP_GRID_SIZE) {
            var r = 0
            while (r < AP_GRID_SIZE) {
                val cell = grid[r][c]
                if (cell.isVisible && (cell.kind == target || cell.kind == AnimalTileKind.WILD)) {
                    var end = r
                    var hasTarget = cell.kind == target
                    while (end + 1 < AP_GRID_SIZE) {
                        val next = grid[end + 1][c]
                        if (next.isVisible && (next.kind == target || next.kind == AnimalTileKind.WILD)) {
                            end += 1
                            if (next.kind == target) hasTarget = true
                        } else break
                    }
                    if (end - r + 1 >= 3 && hasTarget) {
                        for (k in r..end) matched.add(k to c)
                    }
                    r = end + 1
                } else r += 1
            }
        }
    }
    return matched
}

private fun injectMatch(
    grid: List<List<PopCell>>,
    row: Int,
    startCol: Int,
    len: Int,
    kind: AnimalTileKind,
    withWild: Boolean
): List<List<PopCell>> {
    val g = grid.map { it.toMutableList() }
    for (i in 0 until len) {
        val c = (startCol + i).coerceIn(0, AP_GRID_SIZE - 1)
        val k = if (withWild && i == len / 2) AnimalTileKind.WILD else kind
        g[row][c] = makeCell(k, row, c, visible = true)
    }
    return g
}

private fun applyGravity(grid: List<List<PopCell>>, removed: Set<Pair<Int, Int>>): List<List<PopCell>> {
    val out = MutableList(AP_GRID_SIZE) { MutableList(AP_GRID_SIZE) { PopCell(0, AnimalTileKind.DOG) } }
    for (c in 0 until AP_GRID_SIZE) {
        val survivors = mutableListOf<PopCell>()
        for (r in AP_GRID_SIZE - 1 downTo 0) {
            if ((r to c) !in removed && grid[r][c].isVisible) {
                survivors.add(grid[r][c].copy(isMatchedGlow = false, isPopping = false))
            }
        }
        var write = AP_GRID_SIZE - 1
        for (s in survivors) {
            out[write][c] = s
            write -= 1
        }
        while (write >= 0) {
            out[write][c] = makeCell(randomAnimal(allowWild = true), write, c, visible = true)
            write -= 1
        }
    }
    return out
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimalPopGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    DisposableEffect(Unit) {
        onDispose { AnimalPopSound.release() }
    }

    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val scope = rememberCoroutineScope()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var diamondBalance by remember { mutableIntStateOf(0) }
    var totalWin by remember { mutableIntStateOf(0) }
    var betAmount by remember { mutableIntStateOf(5) }
    var starMultiplier by remember { mutableIntStateOf(2) }
    var isSpinning by remember { mutableStateOf(false) }
    var turboMode by remember { mutableStateOf(false) }
    var autoSpinEnabled by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var showHandHint by remember { mutableStateOf(true) }
    var spinCount by remember { mutableIntStateOf(0) }
    var bonusTimerSec by remember { mutableIntStateOf(0) }
    var showWinBanner by remember { mutableStateOf(false) }
    var winBannerAmount by remember { mutableIntStateOf(0) }
    var showUnlockPopup by remember { mutableStateOf(false) }
    var pendingReward by remember { mutableIntStateOf(0) }
    var showRecordDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var statusToast by remember { mutableStateOf<String?>(null) }

    val records = remember { mutableStateListOf<SpinRecord>() }
    var grid by remember { mutableStateOf(createVideoOpeningBoard()) }

    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(1700L)
            statusToast = null
        }
    }

    // Mini countdown badge (like 0:18 in frame 00:25!)
    LaunchedEffect(bonusTimerSec > 0) {
        while (bonusTimerSec > 0) {
            delay(1000L)
            bonusTimerSec -= 1
        }
    }

    val infinite = rememberInfiniteTransition(label = "ap_anim")
    val wildPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(680, easing = LinearEasing), RepeatMode.Reverse),
        label = "wildPulse"
    )
    val handOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "handBounce"
    )

    fun runSpin() {
        if (isSpinning || showUnlockPopup) return
        scope.launch {
            isSpinning = true
            showHandHint = false
            spinCount += 1
            totalWin = 0
            showWinBanner = false
            AnimalPopSound.playSpin(soundOn)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

            val pace = if (turboMode) 0.55f else 1f

            // Phase 1: Drop old tiles out rapidly row-by-row leaving deep blue sockets (00:01–00:02)
            for (r in AP_GRID_SIZE - 1 downTo 0) {
                grid = grid.mapIndexed { ri, row ->
                    if (ri == r) row.map { it.copy(isVisible = false, isMatchedGlow = false, isPopping = false) }
                    else row
                }
                delay((42L * pace).toLong())
            }

            // Phase 2: Prepare fresh board and rain columns in (00:02–00:03)
            var nextBoard = if (spinCount == 1) createShowcaseSpinBoard() else createCleanBoard(withCenterWild = true, allVisible = false)
            grid = nextBoard
            for (c in 0 until AP_GRID_SIZE) {
                nextBoard = nextBoard.mapIndexed { _, row ->
                    row.mapIndexed { ci, cell ->
                        if (ci == c) cell.copy(isVisible = true) else cell
                    }
                }
                grid = nextBoard
                delay((58L * pace).toLong())
            }
            delay((180L * pace).toLong())

            // Phase 3: Exact cascade pops synced 1:1 with TOTAL WIN (0 -> 4 -> 11 -> 13 -> 15 on spin #1!)
            val showcaseSteps = listOf(4, 7, 2, 2)
            var cascade = 0
            val maxCascades = if (spinCount == 1) showcaseSteps.size else 4

            while (cascade < maxCascades) {
                var matches = findMatches(grid)
                if (matches.isEmpty()) {
                    if (spinCount == 1 && cascade < showcaseSteps.size) {
                        val regs = AnimalTileKind.entries.filter { it != AnimalTileKind.WILD }
                        val pick = regs[(cascade * 2) % regs.size]
                        val targetRow = (cascade + 1).coerceIn(1, 4)
                        val startCol = if (cascade % 2 == 0) 1 else 2
                        grid = injectMatch(grid, row = targetRow, startCol = startCol, len = 3, kind = pick, withWild = cascade == 1)
                        delay((120L * pace).toLong())
                        matches = findMatches(grid)
                    } else {
                        break
                    }
                }

                // Bright icy-white cluster lock glow (00:04–00:06)
                grid = grid.mapIndexed { r, row ->
                    row.mapIndexed { c, cell ->
                        if ((r to c) in matches) cell.copy(isMatchedGlow = true) else cell
                    }
                }
                delay((250L * pace).toLong())

                // Starburst POP flash (00:08, 00:15)
                grid = grid.mapIndexed { r, row ->
                    row.mapIndexed { c, cell ->
                        if ((r to c) in matches) cell.copy(isMatchedGlow = false, isPopping = true) else cell
                    }
                }
                val bonusMult = if (matches.any { (r, c) -> (grid[r][c].multiplier ?: 1) >= 2 }) 2 else 1
                val gain = if (spinCount == 1 && cascade < showcaseSteps.size) {
                    showcaseSteps[cascade]
                } else {
                    (matches.size * bonusMult)
                }
                totalWin += gain
                if (matches.any { (r, c) -> grid[r][c].hasChest }) {
                    starMultiplier = (starMultiplier + 1).coerceAtMost(9)
                }
                AnimalPopSound.playPop(soundOn, cascade)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay((280L * pace).toLong())

                // Collapse downward leaving crisp refill
                grid = applyGravity(grid, matches)
                delay((260L * pace).toLong())
                cascade += 1
            }

            // Phase 4: BIG golden angled WIN 15 celebration -> Exact Unlock Popup!
            if (totalWin > 0) {
                winBannerAmount = totalWin
                pendingReward = totalWin
                showWinBanner = true
                AnimalPopSound.playWinFanfare(soundOn)
                records.add(0, SpinRecord(spinCount, totalWin, "Pending"))
                delay(1350L)
                showWinBanner = false
                isSpinning = false
                showUnlockPopup = true
            } else {
                records.add(0, SpinRecord(spinCount, 0, "No Match"))
                isSpinning = false
            }
        }
    }

    // Persistent auto-spin loop (pauses neatly during popup)
    LaunchedEffect(autoSpinEnabled, isSpinning, showUnlockPopup) {
        if (autoSpinEnabled && !isSpinning && !showUnlockPopup) {
            delay(750L)
            if (autoSpinEnabled && !isSpinning && !showUnlockPopup) {
                runSpin()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("animal_pop_screen")
    ) {
        // 1. Night twilight sky + animated fireworks + mountain silhouette
        AnimalPopNightBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(top = topInset, bottom = bottomInset + 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Dark purple header bar: Avatar + ANIMAL POP | 4 translucent round buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1F123E).copy(alpha = 0.88f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_punjab_club_sher_hero),
                        contentDescription = "Animal Pop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ClubYellow, CircleShape)
                    )
                    Text(
                        text = "ANIMAL POP",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 0.6.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeaderCircleAction(
                        icon = if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = "Sound",
                        active = soundOn,
                        testTag = "animal_pop_music_btn",
                        onClick = {
                            soundOn = !soundOn
                            statusToast = if (soundOn) "Sound ON" else "Sound OFF"
                        }
                    )
                    HeaderCircleAction(
                        icon = Icons.Rounded.Bolt,
                        contentDescription = "Speed",
                        active = turboMode,
                        testTag = "animal_pop_speed_btn",
                        onClick = {
                            turboMode = !turboMode
                            statusToast = if (turboMode) "Turbo Spin ON" else "Normal Speed"
                        }
                    )
                    HeaderCircleAction(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Rules",
                        active = false,
                        testTag = "animal_pop_help_btn",
                        onClick = { showHelpDialog = true }
                    )
                    HeaderCircleAction(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        active = false,
                        testTag = "animal_pop_close_btn",
                        onClick = onBack
                    )
                }
            }

            // 3. Record Badge & Crystal Balance Pill ("0 +")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF2B1C5C).copy(alpha = 0.9f))
                        .border(1.5.dp, Color(0xFF7C4DFF), RoundedCornerShape(50.dp))
                        .clickable { showRecordDialog = true }
                        .padding(horizontal = 14.dp)
                        .testTag("animal_pop_record_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "Record",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                // Exact Crystal Balance Pill: Cyan Diamond + 0 + Pink (+) circle
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF14183D).copy(alpha = 0.92f))
                        .border(1.5.dp, Color(0xFF60A5FA), RoundedCornerShape(50.dp))
                        .clickable {
                            diamondBalance += 10
                            statusToast = "+10 crystals added!"
                        }
                        .padding(start = 12.dp, end = 8.dp)
                        .testTag("animal_pop_balance_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    CrystalDiamondIcon(size = 20.dp)
                    Text(
                        text = "$diamondBalance",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        modifier = Modifier.testTag("animal_pop_balance_text")
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFFF472B6), Color(0xFFDB2777)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add crystals", tint = PureWhite, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 4. MIDDLE 6x6 BOARD WITH OVERLAPPING "TOTAL WIN | 💎 15 | REWARDS" RIBBON
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Board container pushed slightly down so TOTAL WIN ribbon overlaps top border
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .aspectRatio(1f)
                        .shadow(16.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A2A66), Color(0xFF281A5C), Color(0xFF16204E))
                            )
                        )
                        .border(3.dp, Color(0xFF60A5FA), RoundedCornerShape(20.dp))
                        .padding(4.dp)
                        .border(1.5.dp, Color(0xFFA855F7).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(6.dp)
                        .testTag("animal_pop_board"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        for (r in 0 until AP_GRID_SIZE) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                            ) {
                                for (c in 0 until AP_GRID_SIZE) {
                                    val cell = grid[r][c]
                                    // Deep socket behind every cell (clearly visible when dropping!)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF111A44).copy(alpha = 0.9f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cell.isVisible) {
                                            AnimalArtworkTile(
                                                kind = cell.kind,
                                                multiplier = cell.multiplier,
                                                hasChest = cell.hasChest,
                                                isPopping = cell.isPopping,
                                                isMatchedGlow = cell.isMatchedGlow,
                                                wildPulse = wildPulse,
                                                modifier = Modifier
                                                    .graphicsLayer {
                                                        val s = when {
                                                            cell.isPopping -> 1.18f
                                                            cell.isMatchedGlow -> 1.07f
                                                            cell.kind == AnimalTileKind.WILD -> wildPulse
                                                            else -> 1f
                                                        }
                                                        scaleX = s
                                                        scaleY = s
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // BIG ANGLED GOLDEN "WIN 15" BANNER WITH CRYSTAL & SPARKLES
                    AnimalPopWinBanner(
                        visible = showWinBanner,
                        amount = winBannerAmount
                    )

                    // Optional floating bonus timer chip like 0:18 in frame 00:25
                    if (bonusTimerSec > 0) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFF0F172A).copy(alpha = 0.92f))
                                .border(1.5.dp, Color(0xFFFF4081), RoundedCornerShape(50.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CrystalDiamondIcon(size = 12.dp, primary = Color(0xFFFF4081), highlight = Color(0xFFFCE4EC), deep = Color(0xFF880E4F))
                            Text(
                                text = "0:${bonusTimerSec.toString().padStart(2, '0')}",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Overlapping vibrant pink ribbon: TOTAL WIN | 💎 15 | REWARDS
                Row(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(50.dp))
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFDB2777), Color(0xFFEC4899), Color(0xFFF43F5E), Color(0xFFDB2777))
                            )
                        )
                        .border(2.dp, Color(0xFFFBCFE8), RoundedCornerShape(50.dp))
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .testTag("animal_pop_total_win_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TOTAL",
                            color = Color(0xFFFFE082),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            lineHeight = 9.sp
                        )
                        Text(
                            text = "WIN",
                            color = Color(0xFFFFD54F),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            lineHeight = 13.sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFF1F123E).copy(alpha = 0.85f))
                            .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CrystalDiamondIcon(size = 18.dp)
                        Text(
                            text = "$totalWin",
                            color = if (totalWin > 0) ClubYellow else PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            modifier = Modifier.testTag("animal_pop_total_win_value")
                        )
                    }

                    Text(
                        text = "REWARDS",
                        color = Color(0xFFFFB74D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // 5. BOTTOM DOCK: [💎 5]  [★ 2]  [Glossy Blue SPIN + hand hint]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left purple-pink crystal stake pill (5 -> 10 -> 20 -> 50)
                Row(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF281959).copy(alpha = 0.92f))
                        .border(2.dp, Color(0xFFA855F7), RoundedCornerShape(50.dp))
                        .clickable {
                            betAmount = when (betAmount) {
                                5 -> 10
                                10 -> 20
                                20 -> 50
                                else -> 5
                            }
                            statusToast = "Stake: $betAmount"
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("animal_pop_stake_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrystalDiamondIcon(
                        size = 22.dp,
                        primary = Color(0xFFD946EF),
                        highlight = Color(0xFFFCE7F3),
                        deep = Color(0xFF701A75)
                    )
                    Text(
                        text = "$betAmount",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }

                // Middle star/clover bonus pill (2)
                Row(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF281959).copy(alpha = 0.92f))
                        .border(2.dp, Color(0xFF4ADE80), RoundedCornerShape(50.dp))
                        .clickable {
                            statusToast = "Bonus Multiplier: ${starMultiplier}x"
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("animal_pop_star_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Bonus multiplier",
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "$starMultiplier",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }

                // Right glossy electric-blue SPIN button + pointer hand hint!
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .height(50.dp)
                                .shadow(10.dp, RoundedCornerShape(50.dp))
                                .clip(RoundedCornerShape(50.dp))
                                .background(
                                    Brush.verticalGradient(
                                        when {
                                            autoSpinEnabled -> listOf(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF15803D))
                                            isSpinning -> listOf(Color(0xFF94A3B8), Color(0xFF475569))
                                            else -> listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF1E3A8A))
                                        }
                                    )
                                )
                                .border(2.dp, PureWhite.copy(alpha = 0.92f), RoundedCornerShape(50.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (autoSpinEnabled) {
                                            autoSpinEnabled = false
                                            statusToast = "Auto-spin stopped"
                                        } else {
                                            runSpin()
                                        }
                                    },
                                    onLongClick = {
                                        autoSpinEnabled = !autoSpinEnabled
                                        showHandHint = false
                                        statusToast = if (autoSpinEnabled) "Auto-spin ON" else "Auto-spin OFF"
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                )
                                .testTag("animal_pop_spin_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            // Top glossy specular strip
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 4.dp)
                                    .fillMaxWidth(0.72f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color.White.copy(alpha = 0.38f))
                            )
                            Text(
                                text = when {
                                    autoSpinEnabled -> "STOP"
                                    isSpinning -> "..."
                                    else -> "SPIN"
                                },
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 19.sp,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (autoSpinEnabled) "Auto-spin ON" else "Long press to auto-spin",
                            color = PureWhite.copy(alpha = 0.88f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 9.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // First-launch white animated hand hint pointing at SPIN (frame 00:00!)
                    if (showHandHint && !isSpinning) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = "Tap to spin",
                            tint = PureWhite,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = (-10).dp, y = handOffset.dp)
                                .size(38.dp)
                                .alpha(0.95f)
                        )
                    }
                }
            }
        }

        // Transient status toast pill
        AnimatedVisibility(
            visible = statusToast != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 92.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.92f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(statusToast.orEmpty(), color = ClubYellow, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
            }
        }

        // 6. Exact Hago Unlock Popup
        if (showUnlockPopup) {
            AnimalPopUnlockPopup(
                rewardAmount = pendingReward,
                onNoThanks = {
                    if (records.isNotEmpty()) records[0] = records[0].copy(status = "Skipped")
                    showUnlockPopup = false
                    bonusTimerSec = 18
                },
                onUnlock = {
                    val net = if (diamondBalance >= 10) pendingReward - 10 else pendingReward
                    diamondBalance += net
                    if (records.isNotEmpty()) records[0] = records[0].copy(status = "Unlocked")
                    statusToast = "Unlocked! +$pendingReward crystals"
                    showUnlockPopup = false
                    bonusTimerSec = 18
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            )
        }

        // 7. Record History Dialog
        if (showRecordDialog) {
            AlertDialog(
                onDismissRequest = { showRecordDialog = false },
                containerColor = Color(0xFF23184A),
                title = {
                    Text("Spin Record", color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                },
                text = {
                    if (records.isEmpty()) {
                        Text("Abhi koi spin nahi hua hai.", color = PureWhite.copy(alpha = 0.85f), fontFamily = fontFamily)
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(180.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(records) { rec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Spin #${rec.spinNumber}", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("+${rec.wonCrystals} (${rec.status})", color = ClubYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showRecordDialog = false }, modifier = Modifier.height(48.dp)) {
                        Text("OK", color = ClubYellow, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // 8. ? Rules Dialog
        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { showHelpDialog = false },
                containerColor = Color(0xFF23184A),
                title = {
                    Text("Animal Pop Rules", color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                },
                text = {
                    Text(
                        text = "• 6×6 board par SPIN dabao — tiles upar se girte hain.\n• 3 ya zyada ek jaise janwar (ya rainbow WILD) judne par POP hote hain.\n• 2x / 3x / 4x multiplier & treasure chest se TOTAL WIN badhta hai.\n• Long press SPIN se auto-spin chalu hota hai.",
                        color = PureWhite.copy(alpha = 0.9f),
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showHelpDialog = false }, modifier = Modifier.height(48.dp)) {
                        Text("OK", color = ClubYellow, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun HeaderCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF7C3AED) else Color(0xFF4C3A7A).copy(alpha = 0.85f))
                .border(1.dp, if (active) ClubYellow else Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) ClubYellow else PureWhite,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
