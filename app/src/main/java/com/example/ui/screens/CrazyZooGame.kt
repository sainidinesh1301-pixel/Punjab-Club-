package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

/**
 * Crazy Zoo 8-Animal Wheel / 2x4 Grid game.
 * - `dockedInRoom = true`: renders over the lower half of Party/Live Room so seats remain visible above.
 * - `dockedInRoom = false`: renders full-screen from the Home screen Hot Games feed.
 * Uses free virtual diamonds only (no real money, no cash-out).
 */
@Composable
fun CrazyZooGameOverlay(
    playerName: String = "You",
    dockedInRoom: Boolean = false,
    onClose: () -> Unit,
    onRoundWin: ((winAmount: Long, winner: ZooAnimal) -> Unit)? = null,
    onSwitchGame: ((RoomMiniGame) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var diamonds by remember { mutableLongStateOf(CrazyZooEngine.loadDiamonds(context)) }
    var todayWon by remember { mutableLongStateOf(CrazyZooEngine.loadTodayWon(context)) }
    var history by remember { mutableStateOf(CrazyZooEngine.loadHistory(context)) }
    var selectedChip by remember { mutableLongStateOf(10L) }
    var isAutoOn by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var showRules by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("100") }

    var phase by remember { mutableStateOf(ZooPhase.BETTING) }
    var secondsLeft by remember { mutableIntStateOf(CrazyZooEngine.BETTING_SECONDS) }
    var highlightedIndex by remember { mutableIntStateOf(-1) }
    var roundWinner by remember { mutableStateOf<ZooAnimal?>(null) }
    var roundWonAmount by remember { mutableLongStateOf(0L) }
    var roundPodium by remember { mutableStateOf<List<ZooRoundWinner>>(emptyList()) }
    var roundTotalStaked by remember { mutableLongStateOf(0L) }
    var roundNote by remember { mutableStateOf<String?>(null) }

    val placedBets = remember { mutableStateMapOf<ZooAnimal, Long>() }
    val lastBets = remember { mutableStateMapOf<ZooAnimal, Long>() }

    fun placeBet(animal: ZooAnimal) {
        if (phase != ZooPhase.BETTING) return
        if (diamonds < selectedChip) {
            roundNote = "Diamonds low! Tap + for Free +25K"
            return
        }
        roundNote = null
        diamonds -= selectedChip
        CrazyZooEngine.saveDiamonds(context, diamonds)
        placedBets[animal] = (placedBets[animal] ?: 0L) + selectedChip
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Main round state machine: BETTING -> SPINNING -> RESULT -> loop
    LaunchedEffect(phase) {
        when (phase) {
            ZooPhase.BETTING -> {
                roundNote = null
                highlightedIndex = -1
                secondsLeft = CrazyZooEngine.BETTING_SECONDS

                // If Auto is enabled, replay previous round's virtual selections automatically
                if (isAutoOn && lastBets.isNotEmpty() && placedBets.isEmpty()) {
                    var totalNeeded = 0L
                    lastBets.values.forEach { totalNeeded += it }
                    if (diamonds >= totalNeeded) {
                        diamonds -= totalNeeded
                        CrazyZooEngine.saveDiamonds(context, diamonds)
                        lastBets.forEach { (animal, amt) -> placedBets[animal] = amt }
                        roundNote = "Auto repeated your last selection!"
                    } else {
                        isAutoOn = false
                        roundNote = "Auto paused — tap + for Free +25K"
                    }
                }

                while (secondsLeft > 0) {
                    delay(1_000L)
                    secondsLeft -= 1
                }
                phase = ZooPhase.SPINNING
            }

            ZooPhase.SPINNING -> {
                secondsLeft = CrazyZooEngine.SPIN_SECONDS
                val targetWinner = CrazyZooEngine.pickWinner()
                val targetIndex = ZooAnimal.entries.indexOf(targetWinner)
                val totalHops = 22 + targetIndex
                var cursor = 0
                for (hop in 0..totalHops) {
                    highlightedIndex = cursor % ZooAnimal.entries.size
                    val remaining = totalHops - hop
                    val delayMs = when {
                        remaining <= 3 -> 240L
                        remaining <= 7 -> 140L
                        else -> 80L
                    }
                    delay(delayMs)
                    secondsLeft = ((remaining * CrazyZooEngine.SPIN_SECONDS) / totalHops.coerceAtLeast(1)).coerceIn(0, CrazyZooEngine.SPIN_SECONDS)
                    cursor += 1
                }
                highlightedIndex = targetIndex
                roundWinner = targetWinner

                // Remember bets for Auto
                if (placedBets.isNotEmpty()) {
                    lastBets.clear()
                    lastBets.putAll(placedBets)
                }

                val staked = placedBets.values.sum()
                roundTotalStaked = staked
                val winAmt = (placedBets[targetWinner] ?: 0L) * targetWinner.multiplier.toLong()
                roundWonAmount = winAmt
                if (winAmt > 0L) {
                    diamonds += winAmt
                    todayWon += winAmt
                    CrazyZooEngine.saveDiamonds(context, diamonds)
                    CrazyZooEngine.saveTodayWon(context, todayWon)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRoundWin?.invoke(winAmt, targetWinner)
                }

                roundPodium = CrazyZooEngine.buildPodiumWinners(playerName, winAmt, targetWinner)
                val newHistory = (listOf(targetWinner) + history).take(10)
                history = newHistory
                CrazyZooEngine.saveHistory(context, newHistory)
                delay(450L)
                phase = ZooPhase.RESULT
            }

            ZooPhase.RESULT -> {
                secondsLeft = CrazyZooEngine.RESULT_SECONDS
                while (secondsLeft > 0) {
                    delay(1_000L)
                    secondsLeft -= 1
                }
                placedBets.clear()
                roundWinner = null
                phase = ZooPhase.BETTING
            }
        }
    }

    val panelContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    if (dockedInRoom) RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    else RoundedCornerShape(0.dp)
                )
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF4C1D95), Color(0xFF5B21B6), Color(0xFF3B0764))
                    )
                )
                .border(
                    width = if (dockedInRoom) 2.dp else 0.dp,
                    color = if (dockedInRoom) Color(0xFFC084FC) else Color.Transparent,
                    shape = if (dockedInRoom) RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp) else RoundedCornerShape(0.dp)
                )
                .then(if (dockedInRoom) Modifier.navigationBarsPadding() else Modifier.fillMaxSize().padding(top = topInset + 6.dp).navigationBarsPadding())
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .clickable(enabled = false) {}
                .testTag("crazy_zoo_panel"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (dockedInRoom && onSwitchGame != null) {
                RoomMiniGameSwitcherBar(
                    activeGame = RoomMiniGame.CRAZY_ZOO,
                    onSelectGame = onSwitchGame
                )
            }
            // Top Bar: Remaining Timer + Sound / Help / Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF2E1065)
                    ) {
                        Text(
                            text = "CRAZY ZOO",
                            color = Color(0xFFFDE68A),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = if (phase == ZooPhase.BETTING) "Remaining ${secondsLeft}s"
                        else if (phase == ZooPhase.SPINNING) "Spinning..."
                        else "Next in ${secondsLeft}s",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        modifier = Modifier.testTag("zoo_timer_text")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { soundOn = !soundOn }) {
                        Icon(
                            imageVector = if (soundOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Toggle sound",
                            tint = Color(0xFFE9D5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { showRules = true }) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Game rules",
                            tint = Color(0xFFE9D5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("zoo_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Crazy Zoo",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Full-screen hero banner preview when opened outside on Home screen
            if (!dockedInRoom) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, Color(0xFFFACC15), RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.crazy_zoo_banner_1798112993946),
                        contentDescription = "Crazy Zoo Carnival Stage",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    ) {
                        Text(
                            text = "FREE VIRTUAL COINS • NO REAL MONEY",
                            color = Color(0xFFFDE68A),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Balance + Today Won + Recent History Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Free Virtual Diamond Balance + "+" refill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2E1065))
                        .border(1.dp, Color(0xFFA855F7), RoundedCornerShape(16.dp))
                        .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${TripleStarDiamondEngine.formatCoins(diamonds)} D",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("zoo_balance_value")
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                            .clickable {
                                diamonds += CrazyZooEngine.FREE_REFILL_AMOUNT
                                CrazyZooEngine.saveDiamonds(context, diamonds)
                                roundNote = "+25K Free Virtual Diamonds!"
                            }
                            .testTag("zoo_refill_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add free diamonds", tint = PureWhite, modifier = Modifier.size(16.dp))
                    }
                }

                Column {
                    Text(
                        text = "Today",
                        color = Color(0xFFD8B4FE),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "+${TripleStarDiamondEngine.formatCompact(todayWon)}",
                        color = Color(0xFFFDE68A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(Modifier.weight(1f))

                // Recent winners strip with real circular animal portraits + "NEW" badge
                Box(contentAlignment = Alignment.TopEnd) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF2E1065))
                            .border(1.dp, Color(0xFFA855F7), RoundedCornerShape(14.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        history.take(5).forEach { a ->
                            Image(
                                painter = painterResource(a.imageRes),
                                contentDescription = a.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color(0xFFFDE68A), CircleShape)
                            )
                        }
                    }
                    Text(
                        text = "New",
                        color = PureWhite,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFF5722))
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                }
            }

            if (phase != ZooPhase.RESULT) {
                // Step hint strip (exact match to video!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("1. Select amount", color = Color(0xFFE9D5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("2. Select animal", color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // 2x4 Grid of 8 Cute Animals!
                val rows = ZooAnimal.entries.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    rows.forEach { rowAnimals ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowAnimals.forEach { animal ->
                                val idx = ZooAnimal.entries.indexOf(animal)
                                val isCursor = highlightedIndex == idx
                                val betOnThis = placedBets[animal] ?: 0L
                                ZooAnimalCard(
                                    animal = animal,
                                    betAmount = betOnThis,
                                    isHighlighted = isCursor,
                                    modifier = Modifier.weight(1f),
                                    onClick = { placeBet(animal) }
                                )
                            }
                        }
                    }
                }
            } else {
                // Winner Reveal + "Big winners in this round" Podium (matches 00:29 of video!)
                ZooResultPodiumCard(
                    winner = roundWinner ?: ZooAnimal.MONKEY,
                    staked = roundTotalStaked,
                    won = roundWonAmount,
                    podium = roundPodium
                )
            }

            if (!roundNote.isNullOrBlank()) {
                Text(
                    text = roundNote.orEmpty(),
                    color = Color(0xFFFDE68A),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Bottom Amount Console: Auto | 💎 10 | 💎 500 | 💎 5000 | Customized Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isAutoOn) Color(0xFF16A34A) else Color(0xFF9333EA))
                        .border(1.5.dp, if (isAutoOn) Color(0xFF86EFAC) else PureWhite.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .clickable { isAutoOn = !isAutoOn }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                        .testTag("zoo_auto_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAutoOn) "ON" else "Auto",
                        color = PureWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp
                    )
                }

                CrazyZooEngine.quickAmounts.forEach { amt ->
                    val selected = selectedChip == amt
                    val chipBg = when (amt) {
                        10L -> Color(0xFF38BDF8)
                        500L -> Color(0xFF2563EB)
                        else -> Color(0xFF0F766E)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(chipBg)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color(0xFFFFEA00) else PureWhite.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { selectedChip = amt }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("zoo_chip_$amt"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$amt D",
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF6D28D9))
                        .border(1.dp, Color(0xFFD8B4FE), RoundedCornerShape(18.dp))
                        .clickable {
                            customInput = selectedChip.toString()
                            showCustomDialog = true
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("zoo_custom_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Custom\nAmount",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!dockedInRoom) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Free virtual diamonds only • Entertainment game, no real money.",
                    color = Color(0xFFD8B4FE),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (dockedInRoom) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.BottomCenter
        ) {
            panelContent()
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            panelContent()
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Custom Virtual Amount", fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { ch -> customInput = ch.filter { it.isDigit() }.take(7) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    placeholder = { Text("Ex: 250") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customInput.toLongOrNull() ?: 10L
                        selectedChip = parsed.coerceIn(1L, 100_000L)
                        showCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) { Text("Set", color = PureWhite, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            title = { Text("Crazy Zoo Rules", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "1. Choose a free virtual diamond amount (10, 500, 5000, or Custom).\n" +
                        "2. Tap any of the 8 animals before the timer hits 0.\n" +
                        "3. The glowing highlight spins around and picks 1 winner:\n" +
                        "   • Rabbit / Cat / Dog / Monkey: 1:5\n" +
                        "   • Dolphin: 1:10  • Panda: 1:15\n" +
                        "   • Eagle: 1:25    • Lion: 1:45\n\n" +
                        "Entertainment only — all diamonds are free virtual points with no real-money value.",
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
private fun ZooAnimalCard(
    animal: ZooAnimal,
    betAmount: Long,
    isHighlighted: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(targetValue = if (isHighlighted) 1.07f else 1f, label = "zoo_scale")
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isHighlighted) Color(0xFFFFFDE7) else animal.cardTopColor)
            .border(
                width = if (isHighlighted) 3.dp else if (betAmount > 0L) 2.5.dp else 1.dp,
                color = if (isHighlighted) Color(0xFFFFEA00) else if (betAmount > 0L) Color(0xFF38BDF8) else Color(0xFFC4B5FD),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .testTag("zoo_animal_${animal.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(animal.imageRes),
                    contentDescription = animal.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (isHighlighted) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFDE7).copy(alpha = 0.30f))
                    )
                }

                if (animal.hotBadge != null && betAmount == 0L) {
                    Text(
                        text = animal.hotBadge,
                        color = PureWhite,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(bottomStart = 6.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFEA580C), Color(0xFFEC4899))))
                            .padding(horizontal = 5.dp, vertical = 1.5.dp)
                    )
                }

                if (betAmount > 0L) {
                    Text(
                        text = TripleStarDiamondEngine.formatCompact(betAmount),
                        color = PureWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(bottomStart = 8.dp))
                            .background(Color(0xFFD97706))
                            .border(1.dp, Color(0xFFFFF59D), RoundedCornerShape(bottomStart = 8.dp))
                            .padding(horizontal = 5.dp, vertical = 1.5.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(animal.barColor)
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = animal.multiplierText,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

@Composable
private fun ZooResultPodiumCard(
    winner: ZooAnimal,
    staked: Long,
    won: Long,
    podium: List<ZooRoundWinner>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF3B0764).copy(alpha = 0.85f))
            .border(1.5.dp, Color(0xFFC084FC), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (won > 0L) "You Won +${TripleStarDiamondEngine.formatCoins(won)} Diamonds!"
            else if (staked > 0L) "Sorry, you didn't win a prize"
            else "Round Winner!",
            color = if (won > 0L) Color(0xFFFFEA00) else PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("zoo_result_headline")
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF6D28D9)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(winner.imageRes),
                    contentDescription = winner.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFFFEA00), CircleShape)
                )
                Text(
                    text = "${winner.label} (${winner.multiplierText})",
                    color = Color(0xFFFDE68A),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
        Text(
            text = "Big winners in this round",
            color = Color(0xFFE9D5FF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            podium.forEachIndexed { idx, entry ->
                val isCenter = idx == 1
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "#${if (isCenter) 1 else if (idx == 0) 2 else 3}",
                        color = Color(0xFFFFEA00),
                        fontSize = if (isCenter) 12.sp else 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isCenter) 56.dp else 44.dp)
                            .clip(CircleShape)
                            .background(if (isCenter) Color(0xFF9333EA) else Color(0xFF4C1D95))
                            .border(
                                width = if (isCenter) 3.dp else 2.dp,
                                color = if (isCenter) Color(0xFFFFEA00) else Color(0xFFE2E8F0),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = entry.name.take(1).uppercase(),
                            color = PureWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = if (isCenter) 20.sp else 16.sp
                        )
                    }
                    Text(
                        text = entry.name,
                        color = PureWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${TripleStarDiamondEngine.formatCompact(entry.score)} D",
                        color = Color(0xFF7DD3FC),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

/**
 * Home tab featured card banner for Crazy Zoo using generated carnival artwork.
 */
@Composable
fun CrazyZooBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.crazy_zoo_banner_1798112993946),
            contentDescription = "Crazy Zoo 8-Animal Game Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.70f))
                    )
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
                    text = "CRAZY ZOO",
                    style = TextStyle(
                        color = Color(0xFFFFF59D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        shadow = Shadow(Color(0xFF9333EA), Offset.Zero, 12f)
                    )
                )
                Text(
                    text = "8 Animals • 1:5 to 1:45 • Free Diamonds",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFA855F7), Color(0xFFEC4899))))
                    .border(1.5.dp, PureWhite, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("PLAY", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
        }
    }
}
