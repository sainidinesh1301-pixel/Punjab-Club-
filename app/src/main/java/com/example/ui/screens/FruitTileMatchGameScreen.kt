package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class FruitTileKind(val emoji: String, val label: String, val bgTint: Color) {
    BANANA("", "केला", Color(0xFFFFF8D6)),
    PEAR("", "नाशपाती", Color(0xFFEAF8DC)),
    CARROT("", "गाजर", Color(0xFFFFE8D6)),
    CHILI("", "मिर्ची", Color(0xFFFFE0E0)),
    PUMPKIN("", "कद्दू", Color(0xFFFFEBD2)),
    APPLE("", "सेब", Color(0xFFFFE2E2)),
    CHERRY("", "चेरी", Color(0xFFFFE0EC)),
    EGGPLANT("", "बैंगन", Color(0xFFEEE2FA)),
    WATERMELON("", "तरबूज", Color(0xFFE1F7E4)),
    ONION("", "प्याज", Color(0xFFF6E8F8)),
    TOMATO("", "टमाटर", Color(0xFFFFE4DE))
}

private data class BoardTile(
    val id: Int,
    val kind: FruitTileKind,
    val col: Float,  // grid units 0..5.0
    val row: Float,  // grid units 0..5.0
    val layer: Int   // 0 (bottom) .. 3 (top)
)

private enum class FruitMatchPhase {
    READY,
    WAITING_OPPONENT,
    PLAYING,
    WIN,
    LOSE
}

private const val TOTAL_TIMER_SECONDS = 180
private const val TRAY_CAPACITY = 7
private const val PLAYER_NAME_FIXED = "afv4819"
private const val OPPONENT_NAME_FIXED = "Lisandro"

private fun buildLayeredBoard(seed: Int): List<BoardTile> {
    val rng = Random(seed)
    val kinds = FruitTileKind.entries
    // 16 triples = 48 tiles (guarantees every single tile is solvable in groups of 3!)
    val pool = mutableListOf<FruitTileKind>()
    repeat(16) { idx ->
        val k = kinds[idx % kinds.size]
        pool.add(k)
        pool.add(k)
        pool.add(k)
    }
    pool.shuffle(rng)

    val positions = mutableListOf<Triple<Float, Float, Int>>()
    // Layer 0 (bottom base — 16 tiles, 4x4)
    for (r in 0..3) {
        for (c in 0..3) {
            positions.add(Triple(c * 1.15f + 0.35f, r * 1.15f + 0.35f, 0))
        }
    }
    // Layer 1 (offset 3x4 = 12 tiles)
    for (r in 0..2) {
        for (c in 0..3) {
            positions.add(Triple(c * 1.15f + 0.35f, r * 1.15f + 0.92f, 1))
        }
    }
    // Layer 2 (centered 3x4 = 12 tiles)
    for (r in 0..3) {
        for (c in 0..2) {
            positions.add(Triple(c * 1.15f + 0.92f, r * 1.15f + 0.35f, 2))
        }
    }
    // Layer 3 (top peak — 8 tiles)
    val topCoords = listOf(
        1.15f to 1.0f, 2.30f to 1.0f, 3.45f to 1.0f,
        1.72f to 2.15f, 2.88f to 2.15f,
        1.15f to 3.30f, 2.30f to 3.30f, 3.45f to 3.30f
    )
    topCoords.forEach { (cx, ry) ->
        positions.add(Triple(cx, ry, 3))
    }

    return positions.take(pool.size).mapIndexed { index, (col, row, layer) ->
        BoardTile(
            id = index + 1,
            kind = pool[index],
            col = col,
            row = row,
            layer = layer
        )
    }
}

private fun isTileBlocked(tile: BoardTile, allTiles: List<BoardTile>): Boolean {
    return allTiles.any { other ->
        other.layer > tile.layer &&
            abs(other.col - tile.col) < 0.88f &&
            abs(other.row - tile.row) < 0.88f
    }
}

@Composable
fun FruitTileMatchGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var roundSeed by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(FruitMatchPhase.READY) }
    var timerSec by remember { mutableIntStateOf(TOTAL_TIMER_SECONDS) }
    var playerScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var micOn by remember { mutableStateOf(false) }
    var isReconnecting by remember { mutableStateOf(false) }
    var disconnectTriggered by remember { mutableStateOf(false) }
    var activeEmoji by remember { mutableStateOf<String?>(null) }
    var matchToast by remember { mutableStateOf<String?>(null) }

    val boardTiles = remember(roundSeed) {
        mutableStateListOf<BoardTile>().apply { addAll(buildLayeredBoard(roundSeed)) }
    }
    val trayTiles = remember(roundSeed) { mutableStateListOf<BoardTile>() }

    // Opening phase sequence: READY -> Waiting for your opponent... -> PLAYING
    LaunchedEffect(roundSeed) {
        phase = FruitMatchPhase.READY
        timerSec = TOTAL_TIMER_SECONDS
        playerScore = 0
        opponentScore = 0
        isReconnecting = false
        disconnectTriggered = false
        matchToast = null
        delay(1100L)
        phase = FruitMatchPhase.WAITING_OPPONENT
        delay(1400L)
        phase = FruitMatchPhase.PLAYING
    }

    // Countdown timer + periodic "Connection lost, reconnecting..." pause simulation + Lisandro AI
    LaunchedEffect(phase, isReconnecting, roundSeed) {
        if (phase != FruitMatchPhase.PLAYING || isReconnecting) return@LaunchedEffect
        var ticks = 0
        while (phase == FruitMatchPhase.PLAYING && !isReconnecting && timerSec > 0) {
            delay(1000L)
            timerSec -= 1
            ticks += 1

            // Trigger a brief realistic "Connection lost, reconnecting..." pause once per match
            if (!disconnectTriggered && timerSec == 165) {
                disconnectTriggered = true
                isReconnecting = true
                return@LaunchedEffect
            }

            // Lisandro AI steadily clears fruit tiles to keep the 1v1 WIN bar exciting
            if (ticks % 4 == 0) {
                opponentScore += if (Random.nextFloat() < 0.35f) 3 else 1
            }

            if (timerSec <= 0) {
                phase = if (playerScore >= opponentScore) FruitMatchPhase.WIN else FruitMatchPhase.LOSE
            }
        }
    }

    // Automatically recover after 2.2s pause when Connection lost happens
    LaunchedEffect(isReconnecting) {
        if (isReconnecting) {
            delay(2200L)
            isReconnecting = false
        }
    }

    LaunchedEffect(activeEmoji) {
        if (activeEmoji != null) {
            delay(1600L)
            activeEmoji = null
        }
    }

    LaunchedEffect(matchToast) {
        if (matchToast != null) {
            delay(1200L)
            matchToast = null
        }
    }

    val totalCleared = (playerScore + opponentScore).coerceAtLeast(1)
    val targetWinFraction = if (playerScore == 0 && opponentScore == 0) {
        0.5f
    } else {
        (playerScore.toFloat() / totalCleared.toFloat()).coerceIn(0.12f, 0.88f)
    }
    val winFraction by animateFloatAsState(
        targetValue = targetWinFraction,
        animationSpec = tween(320),
        label = "win_bar_fraction"
    )

    fun handleRestart() {
        roundSeed += 1
    }

    fun handleTileTap(tile: BoardTile) {
        if (phase != FruitMatchPhase.PLAYING || isReconnecting) return
        if (isTileBlocked(tile, boardTiles)) return
        if (trayTiles.size >= TRAY_CAPACITY) return

        boardTiles.remove(tile)
        // Insert adjacent to identical tile if present for crisp readability
        val sameIdx = trayTiles.indexOfLast { it.kind == tile.kind }
        if (sameIdx >= 0) {
            trayTiles.add(sameIdx + 1, tile)
        } else {
            trayTiles.add(tile)
        }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        // Check for any triple match (3 identical tiles in tray -> vanish!)
        val matchGroup = trayTiles.groupBy { it.kind }.entries.firstOrNull { it.value.size >= 3 }
        if (matchGroup != null) {
            val toRemove = matchGroup.value.take(3)
            trayTiles.removeAll(toRemove)
            playerScore += 3
            matchToast = "${matchGroup.key.label} ×3! +3"
            if (boardTiles.isEmpty()) {
                phase = FruitMatchPhase.WIN
            }
        } else if (trayTiles.size >= TRAY_CAPACITY) {
            phase = FruitMatchPhase.LOSE
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F6E2A), Color(0xFF2E8B3D), Color(0xFF1B5B23))
                )
            )
            .testTag("fruit_tile_match_screen")
    ) {
        // Lush Meadow Grass Field Texture on Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bladeColor = Color(0xFF47B34B).copy(alpha = 0.25f)
            val flowerColor = Color(0xFFFFF59D).copy(alpha = 0.45f)
            val rng = Random(42)
            for (i in 0 until 80) {
                val x = rng.nextFloat() * size.width
                val y = rng.nextFloat() * size.height
                drawLine(
                    color = bladeColor,
                    start = Offset(x, y),
                    end = Offset(x + rng.nextFloat() * 10f - 5f, y - 16f - rng.nextFloat() * 14f),
                    strokeWidth = 3f
                )
            }
            for (i in 0 until 18) {
                val fx = rng.nextFloat() * size.width
                val fy = size.height * (0.22f + rng.nextFloat() * 0.52f)
                drawCircle(color = flowerColor, radius = 4.5f, center = Offset(fx, fy))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset + 6.dp, bottom = bottomInset + 8.dp)
        ) {
            // TOP HEADER: Back + afv4819 | BIG TIMER (180..) | Lisandro + Mic button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("fruit_match_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // LEFT Player: afv4819
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_player_avatar_1797738287552),
                            contentDescription = PLAYER_NAME_FIXED,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color(0xFF4ADE80), CircleShape)
                        )
                        if (activeEmoji != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 12.dp, y = (-10).dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF132A16).copy(alpha = 0.92f))
                                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = activeEmoji.orEmpty(),
                                    color = ClubYellow,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    Column {
                        Text(
                            text = PLAYER_NAME_FIXED,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$playerScore",
                            color = Color(0xFF86EFAC),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }

                // CENTER BIG TIMER (180, 179, 178...)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF132A16).copy(alpha = 0.85f))
                        .border(2.dp, ClubYellow, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("fruit_match_timer"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$timerSec",
                        color = if (timerSec <= 20) Color(0xFFFF6B6B) else ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                }

                // RIGHT Opponent: Lisandro
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = OPPONENT_NAME_FIXED,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$opponentScore",
                            color = Color(0xFFFCA5A5),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_opponent_tiger_1797738288025),
                        contentDescription = OPPONENT_NAME_FIXED,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, Color(0xFFF87171), CircleShape)
                    )
                }

                // TOP-RIGHT Mic button
                IconButton(
                    onClick = {
                        micOn = !micOn
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .testTag("fruit_match_mic_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (micOn) Color(0xFF22C55E) else Color.Black.copy(alpha = 0.45f))
                            .border(1.5.dp, PureWhite.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                            contentDescription = "Mic",
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // WIN BAR (Green left = my side, Red right = opponent side)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFFEF4444))
                        .border(2.dp, PureWhite, RoundedCornerShape(50.dp))
                        .testTag("fruit_match_win_bar")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(winFraction)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF16A34A), Color(0xFF4ADE80))
                                )
                            )
                    )
                    Text(
                        text = "WIN",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // Title badge showing Fruit Tile Match VS + remaining tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fruit Tile Match VS",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    text = "${boardTiles.size} टाइल बाकी",
                    color = ClubYellow,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // MIDDLE GREEN GRASS BOARD (Layered Fruit & Vegetable Tiles)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF56B847), Color(0xFF3E9C35), Color(0xFF2F8429))
                        )
                    )
                    .border(3.dp, Color(0xFF7B4A21), RoundedCornerShape(22.dp))
                    .testTag("fruit_match_board")
            ) {
                val boardW = maxWidth
                val boardH = maxHeight
                val tileSize = (minOf(boardW, boardH) / 5.7f).coerceIn(44.dp, 64.dp)
                val gridOriginX = (boardW - tileSize * 5.25f) / 2f
                val gridOriginY = (boardH - tileSize * 5.25f) / 2f

                val sortedTiles = boardTiles.sortedBy { it.layer }
                sortedTiles.forEach { tile ->
                    val blocked = isTileBlocked(tile, boardTiles)
                    val offsetX = gridOriginX + tileSize * tile.col
                    val offsetY = gridOriginY + tileSize * tile.row - (tile.layer * 3).dp

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    offsetX.toPx().roundToInt(),
                                    offsetY.toPx().roundToInt()
                                )
                            }
                            .size(tileSize)
                            .shadow(if (blocked) 2.dp else 7.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF9C6639))
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (blocked) Color(0xFFCBCBCB) else tile.kind.bgTint)
                            .border(
                                width = 1.8.dp,
                                color = if (blocked) Color(0xFF9E9E9E) else Color(0xFFD99A5B),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .alpha(if (blocked) 0.68f else 1f)
                            .clickable(enabled = !blocked && !isReconnecting && phase == FruitMatchPhase.PLAYING) {
                                handleTileTap(tile)
                            }
                            .testTag("board_tile_${tile.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tile.kind.label,
                            color = Color(0xFF1F2937),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }

                // Floating match celebration pill
                androidx.compose.animation.AnimatedVisibility(
                    visible = matchToast != null,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFF1B5E20).copy(alpha = 0.92f))
                            .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = matchToast.orEmpty(),
                            color = ClubYellow,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // BOTTOM LONG BROWN WOODEN 7-SLOT TRAY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF8C562B), Color(0xFF6B3E1D), Color(0xFF4F2D14))
                        )
                    )
                    .border(2.5.dp, Color(0xFFD5A060), RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("fruit_match_tray")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (slotIdx in 0 until TRAY_CAPACITY) {
                        val tile = trayTiles.getOrNull(slotIdx)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (tile != null) tile.kind.bgTint
                                    else Color(0xFF3E220D).copy(alpha = 0.58f)
                                )
                                .border(
                                    width = if (tile != null) 2.dp else 1.dp,
                                    color = if (tile != null) Color(0xFFE0A765) else Color(0xFF9C6639).copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (tile != null) {
                                Text(
                                    text = tile.kind.label,
                                    color = Color(0xFF1F2937),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // BOTTOM 4 EMOJI REACTION BUTTONS (😂, 😢, 😡, 😭) + BACK BUTTON
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Haha", "Sad", "Mad", "Cry").forEachIndexed { idx, label ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.36f))
                                .border(1.5.dp, PureWhite.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    activeEmoji = label
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                .testTag("fruit_emoji_btn_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5D3316),
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.5.dp, ClubYellow.copy(alpha = 0.8f), RoundedCornerShape(50.dp))
                        .testTag("fruit_bottom_back_btn")
                ) {
                    Text(
                        text = if (isHindi) "वापस" else "Back",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // OPENING PHASE OVERLAY: READY -> Waiting for your opponent...
        AnimatedVisibility(
            visible = phase == FruitMatchPhase.READY || phase == FruitMatchPhase.WAITING_OPPONENT,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF153D1B),
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .border(3.dp, ClubYellow, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (phase == FruitMatchPhase.READY) "READY" else "Waiting for your opponent...",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = if (phase == FruitMatchPhase.READY) 34.sp else 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("fruit_match_intro_text")
                        )
                        if (phase == FruitMatchPhase.WAITING_OPPONENT) {
                            CircularProgressIndicator(color = ClubYellow, modifier = Modifier.size(32.dp))
                            Text(
                                text = "$PLAYER_NAME_FIXED VS $OPPONENT_NAME_FIXED",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // CONNECTION LOST, RECONNECTING OVERLAY (pauses timer, board, and AI!)
        AnimatedVisibility(
            visible = isReconnecting && phase == FruitMatchPhase.PLAYING,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .testTag("fruit_reconnecting_overlay"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF1F2937),
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "Connection lost",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Connection lost, reconnecting",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        CircularProgressIndicator(color = Color(0xFFF59E0B), modifier = Modifier.size(26.dp))
                        Text(
                            text = "Game paused...",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // WIN / LOSE RESULT OVERLAY
        if (phase == FruitMatchPhase.WIN || phase == FruitMatchPhase.LOSE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (phase == FruitMatchPhase.WIN) Color(0xFF14532D) else Color(0xFF7F1D1D),
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .border(3.dp, ClubYellow, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (phase == FruitMatchPhase.WIN) "YOU WIN!" else "YOU LOSE",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp
                        )
                        Text(
                            text = "$PLAYER_NAME_FIXED: $playerScore  VS  $OPPONENT_NAME_FIXED: $opponentScore",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (phase == FruitMatchPhase.LOSE && trayTiles.size >= TRAY_CAPACITY) {
                            Text(
                                text = "पट्टी भर गई! Phir se koshish karo!",
                                color = PureWhite.copy(alpha = 0.85f),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { handleRestart() },
                                colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF141824)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("fruit_match_play_again")
                            ) {
                                Text("Play Again", fontWeight = FontWeight.Black)
                            }
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.4f), contentColor = PureWhite),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("fruit_match_exit")
                            ) {
                                Text("Back", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
