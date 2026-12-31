package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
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

private const val BET_PER_PLAYER_K = 4
private const val TOTAL_POT_K = 16
private const val TURN_DURATION_SEC = 6

@Composable
fun DominoGameScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 4-Player exact roster matching screenshot + Hindi brief
    var players by remember {
        mutableStateOf(
            listOf(
                DominoPlayerState(
                    seat = DominoSeat.BOTTOM_ME,
                    name = "You",
                    coinsDisplay = "1.41M",
                    coinsK = 1410,
                    level = 26,
                    isFemale = true,
                    avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
                    ringColor = ClubYellow
                ),
                DominoPlayerState(
                    seat = DominoSeat.LEFT,
                    name = "jaxer m...",
                    coinsDisplay = "800K",
                    coinsK = 800,
                    level = 26,
                    isFemale = false,
                    avatarRes = R.drawable.img_player_avatar_1797738287552,
                    ringColor = Color(0xFF38BDF8)
                ),
                DominoPlayerState(
                    seat = DominoSeat.TOP,
                    name = "Nazar...",
                    coinsDisplay = "750K",
                    coinsK = 750,
                    level = 29,
                    isFemale = true,
                    isSmileyBot = true,
                    ringColor = Color(0xFF4ADE80)
                ),
                DominoPlayerState(
                    seat = DominoSeat.RIGHT,
                    name = "Lizbet...",
                    coinsDisplay = "1.01M",
                    coinsK = 1010,
                    level = 23,
                    isFemale = true,
                    letterAvatar = "L",
                    ringColor = Color(0xFFCBD5E1)
                )
            )
        )
    }

    val chain = remember { mutableStateListOf<DominoTile>() }
    val chainListState = rememberLazyListState()
    var activeSeatIdx by remember { mutableIntStateOf(2) } // Nazar starts first -> 6, 5, 4...
    var turnTimerSec by remember { mutableIntStateOf(TURN_DURATION_SEC) }
    var micOn by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var winnerPlayer by remember { mutableStateOf<DominoPlayerState?>(null) }
    var consecutivePasses by remember { mutableIntStateOf(0) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var roundKey by remember { mutableIntStateOf(0) }

    // Deal 7-7-7-7 tiles at start of every round and auto-open one starting chain tile
    LaunchedEffect(roundKey) {
        val deck = createDoubleSixDeck()
        val p0 = deck.subList(0, 7)
        val p1 = deck.subList(7, 14)
        val p2 = deck.subList(14, 21)
        val p3 = deck.subList(21, 28)

        chain.clear()
        consecutivePasses = 0
        winnerPlayer = null

        // Place initial opening tiles cleanly so the green table shows white red-dot dominoes immediately!
        // Start with Nazar (6 left), jaxer (6 left), Lizbet (5 left) matching the screenshot feel, while
        // giving every player a real dealt hand from the 28-tile deck!
        val openingNazar = p2.firstOrNull { it.a == 0 && it.b == 0 } ?: p2.first()
        val remNazar = p2.toMutableList().apply { remove(openingNazar) }
        chain.add(openingNazar)

        var remJaxer = p1.toMutableList()
        var remLizbet = p3.toMutableList()
        // Try matching 1 tile each onto the chain naturally if available so counts show 6 / 6 / 5!
        val leftEnd0 = chain.first().a
        val rightEnd0 = chain.last().b
        val jMatch = remJaxer.firstOrNull { it.matches(leftEnd0) || it.matches(rightEnd0) }
        if (jMatch != null) {
            remJaxer.remove(jMatch)
            if (jMatch.matches(rightEnd0)) chain.add(jMatch.orientedForRight(rightEnd0))
            else chain.add(0, jMatch.orientedForLeft(leftEnd0))
        }
        val rEnd1 = chain.last().b
        val lEnd1 = chain.first().a
        val liz1 = remLizbet.firstOrNull { it.matches(lEnd1) || it.matches(rEnd1) }
        if (liz1 != null) {
            remLizbet.remove(liz1)
            if (liz1.matches(rEnd1)) chain.add(liz1.orientedForRight(rEnd1))
            else chain.add(0, liz1.orientedForLeft(lEnd1))
        }
        val rEnd2 = chain.last().b
        val lEnd2 = chain.first().a
        val liz2 = remLizbet.firstOrNull { it.matches(lEnd2) || it.matches(rEnd2) }
        if (liz2 != null) {
            remLizbet.remove(liz2)
            if (liz2.matches(rEnd2)) chain.add(liz2.orientedForRight(rEnd2))
            else chain.add(0, liz2.orientedForLeft(lEnd2))
        }

        players = players.mapIndexed { idx, p ->
            when (idx) {
                0 -> p.copy(hand = p0)
                1 -> p.copy(hand = remJaxer)
                2 -> p.copy(hand = remNazar)
                else -> p.copy(hand = remLizbet)
            }
        }
        activeSeatIdx = 0 // Player's turn right after opening tiles!
        turnTimerSec = TURN_DURATION_SEC
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(1700L)
            toastMessage = null
        }
    }

    LaunchedEffect(chain.size) {
        if (chain.isNotEmpty()) {
            chainListState.animateScrollToItem(chain.lastIndex)
        }
    }

    fun awardWinner(winner: DominoPlayerState) {
        winnerPlayer = winner
        players = players.map { p ->
            if (p.seat == winner.seat) p.copy(coinsK = p.coinsK + TOTAL_POT_K)
            else p.copy(coinsK = (p.coinsK - BET_PER_PLAYER_K).coerceAtLeast(0))
        }
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun checkBlockedWin() {
        val best = players.minByOrNull { it.hand.sumOf { t -> t.pipSum } } ?: players.first()
        awardWinner(best)
    }

    fun playTile(playerIdx: Int, tile: DominoTile): Boolean {
        if (winnerPlayer != null) return false
        val player = players[playerIdx]
        if (chain.isEmpty()) {
            chain.add(tile)
        } else {
            val leftEnd = chain.first().a
            val rightEnd = chain.last().b
            when {
                tile.matches(rightEnd) -> chain.add(tile.orientedForRight(rightEnd))
                tile.matches(leftEnd) -> chain.add(0, tile.orientedForLeft(leftEnd))
                else -> {
                    toastMessage = if (isHindi) "नंबर मिलना चाहिए: $leftEnd या $rightEnd" else "Must match $leftEnd or $rightEnd"
                    return false
                }
            }
        }

        val updatedHand = player.hand.filterNot { it.id == tile.id }
        players = players.mapIndexed { i, p -> if (i == playerIdx) p.copy(hand = updatedHand) else p }
        consecutivePasses = 0
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        if (updatedHand.isEmpty()) {
            awardWinner(players[playerIdx])
        } else {
            activeSeatIdx = (playerIdx + 1) % 4
            turnTimerSec = TURN_DURATION_SEC
        }
        return true
    }

    fun passTurn(playerIdx: Int) {
        if (winnerPlayer != null) return
        val name = players[playerIdx].name
        toastMessage = if (isHindi) "$name ने PASS किया" else "$name passed"
        consecutivePasses += 1
        if (consecutivePasses >= 4) {
            checkBlockedWin()
        } else {
            activeSeatIdx = (playerIdx + 1) % 4
            turnTimerSec = TURN_DURATION_SEC
        }
    }

    // Live 6 -> 5 -> 4 -> 3 -> 2 -> 1 -> 0 turn timer + smart bot moves
    LaunchedEffect(activeSeatIdx, roundKey, winnerPlayer == null) {
        if (winnerPlayer != null) return@LaunchedEffect
        val isBot = activeSeatIdx != 0
        val botActAt = if (isBot) (3..5).random() else -1
        for (sec in TURN_DURATION_SEC downTo 0) {
            if (winnerPlayer != null) return@LaunchedEffect
            turnTimerSec = sec
            if (isBot && sec == botActAt) {
                val p = players[activeSeatIdx]
                val lEnd = chain.firstOrNull()?.a
                val rEnd = chain.lastOrNull()?.b
                val move = if (lEnd == null || rEnd == null) p.hand.firstOrNull()
                else p.hand.firstOrNull { it.matches(lEnd) || it.matches(rEnd) }
                if (move != null) playTile(activeSeatIdx, move) else passTurn(activeSeatIdx)
                return@LaunchedEffect
            }
            delay(1000L)
        }
        // Timeout auto-play for player so match never stalls!
        val p = players[activeSeatIdx]
        val lEnd = chain.firstOrNull()?.a
        val rEnd = chain.lastOrNull()?.b
        val move = if (lEnd == null || rEnd == null) p.hand.firstOrNull()
        else p.hand.firstOrNull { it.matches(lEnd) || it.matches(rEnd) }
        if (move != null) playTile(activeSeatIdx, move) else passTurn(activeSeatIdx)
    }

    val me = players[0]
    val leftBot = players[1]
    val topBot = players[2]
    val rightBot = players[3]
    val leftEnd = chain.firstOrNull()?.a
    val rightEnd = chain.lastOrNull()?.b
    val myPlayableIds = remember(me.hand, leftEnd, rightEnd, activeSeatIdx) {
        if (activeSeatIdx != 0 || leftEnd == null || rightEnd == null) emptySet()
        else me.hand.filter { it.matches(leftEnd) || it.matches(rightEnd) }.map { it.id }.toSet()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("domino_game_screen")
    ) {
        // 1. Full emerald green felt table with HAGO watermark & curved dark stitched rim (NO ADS!)
        DominoFeltTableBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(top = topInset + 6.dp, bottom = bottomInset + 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 2. TOP BAR: Back + Red 3s clock  |  ? + Mic + BET: 4K
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .testTag("domino_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                            contentDescription = "Back",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp).padding(start = 4.dp)
                        )
                    }

                    // Top-left red alarm clock timer badge (shows 3s or live turn countdown!)
                    DominoAlarmBadge(seconds = if (turnTimerSec in 1..3) turnTimerSec else 3)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { showRulesDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                                .testTag("domino_help_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = "Rules",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                micOn = !micOn
                                toastMessage = if (micOn) "Mic ON" else "Mic OFF"
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (micOn) Color(0xFF16A34A) else Color.Black.copy(alpha = 0.28f))
                                .testTag("domino_mic_btn")
                        ) {
                            Icon(
                                imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                contentDescription = "Mic",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Yellow BET: 4K label right beneath top-right icons
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(top = 4.dp, end = 4.dp)
                    ) {
                        Text(
                            text = "BET:",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            lineHeight = 14.sp
                        )
                        Text(
                            text = "4K",
                            color = Color(0xFFFFB300),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.testTag("domino_bet_label")
                        )
                    }
                }
            }

            // 3. TOP PLAYER: Nazar... (750K, Lv 29, blue count badge 6, alarm clock, red gift)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeSeatIdx == 2) {
                    DominoAlarmBadge(seconds = turnTimerSec, modifier = Modifier.padding(end = 10.dp))
                } else {
                    Spacer(modifier = Modifier.width(40.dp))
                }
                DominoPlayerBadge(
                    player = topBot,
                    isActiveTurn = activeSeatIdx == 2,
                    turnSeconds = turnTimerSec,
                    onGiftClick = { toastMessage = "Gift sent to Nazar...!" }
                )
                DominoCountBadge(count = topBot.hand.size, modifier = Modifier.padding(start = 10.dp))
            }

            // 4. MIDDLE ROW: Left Player (jaxer m...) | White Red-Dot Domino Chain | Right Player (Lizbet...)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DominoCountBadge(count = leftBot.hand.size, modifier = Modifier.padding(bottom = 6.dp))
                    DominoPlayerBadge(
                        player = leftBot,
                        isActiveTurn = activeSeatIdx == 1,
                        turnSeconds = turnTimerSec,
                        onGiftClick = { toastMessage = "Gift sent to jaxer m...!" }
                    )
                }

                // Center Domino Chain over the HAGO watermark
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(148.dp)
                        .padding(horizontal = 6.dp)
                        .testTag("domino_board_chain"),
                    contentAlignment = Alignment.Center
                ) {
                    if (chain.isEmpty()) {
                        Text(
                            text = if (isHindi) "पहली गोटी लगाओ" else "Place first tile",
                            color = PureWhite.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    } else {
                        LazyRow(
                            state = chainListState,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            items(chain, key = { it.id }) { t ->
                                if (t.isDouble) {
                                    DominoTileView(
                                        tile = t,
                                        horizontal = false,
                                        width = 24.dp,
                                        height = 48.dp,
                                        isPlayable = true
                                    )
                                } else {
                                    DominoTileView(
                                        tile = t,
                                        horizontal = true,
                                        width = 48.dp,
                                        height = 24.dp,
                                        isPlayable = true
                                    )
                                }
                            }
                        }
                    }

                    // Crisp open end indicators (match X or Y)
                    if (leftEnd != null && rightEnd != null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Ends: $leftEnd  |  $rightEnd",
                                color = ClubYellow,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "POT: ${TOTAL_POT_K}K",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DominoCountBadge(count = rightBot.hand.size, modifier = Modifier.padding(bottom = 6.dp))
                    DominoPlayerBadge(
                        player = rightBot,
                        isActiveTurn = activeSeatIdx == 3,
                        turnSeconds = turnTimerSec,
                        onGiftClick = { toastMessage = "Gift sent to Lizbet...!" }
                    )
                }
            }

            // 5. BOTTOM: My Large Domino Hand + PASS (if stuck) + My Profile Badge (NO Paytm Ad Banner!)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // My Turn status pill / PASS action when no match
                AnimatedVisibility(visible = activeSeatIdx == 0 && winnerPlayer == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DominoAlarmBadge(seconds = turnTimerSec, modifier = Modifier.size(24.dp))
                            Text(
                                text = if (isHindi) "आपकी बारी" else "Your Turn",
                                color = ClubYellow,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                        if (myPlayableIds.isEmpty() && chain.isNotEmpty()) {
                            Button(
                                onClick = { passTurn(0) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEF4444),
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(50.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier.height(48.dp).testTag("domino_pass_btn")
                            ) {
                                Text("PASS", fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // My Domino Tiles Row (4 large featured dominoes right in center, scrollable if more remain!)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("domino_player_hand"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    items(me.hand, key = { it.id }) { tile ->
                        val playable = activeSeatIdx == 0 && tile.id in myPlayableIds
                        DominoTileView(
                            tile = tile,
                            horizontal = false,
                            width = 52.dp,
                            height = 92.dp,
                            isPlayable = playable,
                            isHighlighted = playable,
                            onClick = if (playable) ({ playTile(0, tile) }) else null
                        )
                    }
                }

                // Bottom Me avatar: girl photo + Dealer D + thumb medal + ♀26 + 1.41M coins
                DominoPlayerBadge(
                    player = me,
                    isActiveTurn = activeSeatIdx == 0,
                    turnSeconds = turnTimerSec,
                    showDealerD = true
                )
            }
        }

        // Transient Toast Pill
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.9f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(toastMessage.orEmpty(), color = ClubYellow, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
        }

        // Winner Overlay (awards full 16K BET pot!)
        if (winnerPlayer != null) {
            val w = winnerPlayer!!
            val iWon = w.seat == DominoSeat.BOTTOM_ME
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .testTag("domino_winner_dialog"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF064E3B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .border(3.dp, ClubYellow, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (iWon) "YOU WIN!" else "${w.name} WINS!",
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp
                        )
                        Text(
                            text = "+${TOTAL_POT_K}K Coins",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isHindi) "नया बैलेंस: ${formatCoinK(players.first { it.seat == w.seat }.coinsK)}"
                            else "New balance: ${formatCoinK(players.first { it.seat == w.seat }.coinsK)}",
                            color = PureWhite.copy(alpha = 0.85f),
                            fontFamily = fontFamily,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Exit", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { roundKey += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF064E3B)),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.weight(1.2f).height(48.dp).testTag("domino_play_again_btn")
                            ) {
                                Text("Play Again", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        // ? Rules Dialog
        if (showRulesDialog) {
            AlertDialog(
                onDismissRequest = { showRulesDialog = false },
                containerColor = Color(0xFF064E3B),
                title = {
                    Text("Domino Rules (4 Player)", color = ClubYellow, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
                },
                text = {
                    Text(
                        text = "• Sabko 7-7 gotiyan milti hain.\n• Apni baari par matching number wali safed goti dabao (6 se 6, 5 se 5).\n• Har baari ke liye 6 second ka timer chalta hai.\n• Jiski gotiyan pehle khatam hongi, wo BET pot ke saare 16K coins jeetega!",
                        color = PureWhite.copy(alpha = 0.92f),
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showRulesDialog = false }, modifier = Modifier.height(48.dp)) {
                        Text("OK", color = ClubYellow, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
