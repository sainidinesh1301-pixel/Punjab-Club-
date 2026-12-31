package com.example.ui.screens

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.GlossyDieCanvas
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.LudoPawnCanvas
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun LudoLordLuckyWheelDialog(
    state: LudoLordState,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rotationAnim = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var lastWonText by remember { mutableStateOf<String?>(null) }
    val slices = LudoLordCatalog.wheelSlices
    val paidSpinCost = 50

    Dialog(onDismissRequest = { if (!spinning) onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ludo_lord_lucky_wheel_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF10194E)
        ) {
            Column(
                modifier = Modifier
                    .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LUCKY WHEEL",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    IconButton(
                        onClick = { if (!spinning) onDismiss() },
                        modifier = Modifier.testTag("ludo_wheel_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }

                Text(
                    text = if (state.freeWheelSpinsLeft > 0) {
                        "Aaj ke Free Spins bache: ${state.freeWheelSpinsLeft}"
                    } else {
                        "Free spins khatam • Extra Spin: $paidSpinCost Coins"
                    },
                    color = Color(0xFFD8E4FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier.size(236.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(220.dp)
                            .rotate(rotationAnim.value)
                    ) {
                        val diameter = size.minDimension
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val sweep = 360f / slices.size
                        slices.forEachIndexed { index, slice ->
                            val startAngle = -90f + index * sweep
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(diameter, diameter)
                            )
                            drawArc(
                                color = PureWhite.copy(alpha = 0.65f),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                style = Stroke(width = 2.5f)
                            )
                            val midDeg = startAngle + sweep / 2f
                            val midRad = midDeg * PI / 180.0
                            val tx = center.x + (cos(midRad) * radius * 0.62f).toFloat()
                            val ty = center.y + (sin(midRad) * radius * 0.62f).toFloat()
                            val paint = Paint().apply {
                                color = android.graphics.Color.WHITE
                                textSize = radius * 0.17f
                                isFakeBoldText = true
                                textAlign = Paint.Align.CENTER
                                setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                slice.label,
                                tx,
                                ty + paint.textSize * 0.35f,
                                paint
                            )
                        }
                        drawCircle(
                            color = ClubYellow,
                            radius = radius,
                            center = center,
                            style = Stroke(width = 8f)
                        )
                        drawCircle(
                            color = Color(0xFF0A144A),
                            radius = radius * 0.19f,
                            center = center
                        )
                        drawCircle(
                            color = ClubYellow,
                            radius = radius * 0.19f,
                            center = center,
                            style = Stroke(width = 4f)
                        )
                    }

                    // Top pointer arrow
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(28.dp)
                    ) {
                        val p = Path().apply {
                            moveTo(size.width * 0.15f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width / 2f, size.height)
                            close()
                        }
                        drawPath(p, ClubYellow)
                    }
                }

                if (lastWonText != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = lastWonText!!,
                        color = Color(0xFF4ADE80),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (spinning) return@Button
                        if (!LudoLordStore.consumeWheelSpin(context, paidSpinCost)) {
                            onFeedback("Extra Spin ke liye $paidSpinCost Coins chahiye!")
                            return@Button
                        }
                        spinning = true
                        lastWonText = null
                        val chosenIdx = Random.nextInt(slices.size)
                        val sweep = 360f / slices.size
                        // Center of chosen slice moves to top (-90 deg) when rotation puts (index*sweep + sweep/2) at 0
                        val targetSliceAngle = 360f - (chosenIdx * sweep + sweep / 2f)
                        val baseCycles = (rotationAnim.value / 360f).toInt() * 360f + 1800f
                        val finalRotation = baseCycles + targetSliceAngle
                        scope.launch {
                            rotationAnim.animateTo(
                                targetValue = finalRotation,
                                animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing)
                            )
                            val reward = slices[chosenIdx].rewardCoins
                            LudoLordStore.awardWheelCoins(reward)
                            val msg = "Lucky Wheel se +$reward Coins mile!"
                            lastWonText = msg
                            onFeedback(msg)
                            spinning = false
                        }
                    },
                    enabled = !spinning,
                    colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ludo_wheel_spin_btn")
                ) {
                    Text(
                        text = when {
                            spinning -> "Spinning..."
                            state.freeWheelSpinsLeft > 0 -> "FREE SPIN (${state.freeWheelSpinsLeft})"
                            else -> "SPIN NOW ($paidSpinCost Coins)"
                        },
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LudoLordTasksDialog(
    state: LudoLordState,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ludo_lord_tasks_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF10194E)
        ) {
            Column(
                modifier = Modifier
                    .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LUDO LORD TASKS",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ludo_tasks_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LudoLordCatalog.tasks.forEach { task ->
                        val prog = (state.taskProgress[task.id] ?: 0).coerceAtMost(task.targetCount)
                        val claimed = task.id in state.claimedTaskIds
                        val ready = prog >= task.targetCount && !claimed
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1A2878))
                                .border(
                                    1.2.dp,
                                    if (ready) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GoldCoinIcon(size = 14.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+${task.rewardCoins} Coins • $prog/${task.targetCount}",
                                        color = ClubYellow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { prog.toFloat() / task.targetCount.toFloat() },
                                    color = if (ready || claimed) Color(0xFF4ADE80) else ClubYellow,
                                    trackColor = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                )
                            }

                            Button(
                                onClick = {
                                    if (LudoLordStore.claimTaskReward(context, task)) {
                                        onFeedback("Task reward +${task.rewardCoins} Coins mile!")
                                    }
                                },
                                enabled = ready,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (claimed) Color(0xFF334155) else Color(0xFF22C55E),
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("ludo_task_claim_${task.id}")
                            ) {
                                Text(
                                    text = when {
                                        claimed -> "Done"
                                        ready -> "Claim"
                                        else -> "$prog/${task.targetCount}"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LudoLordCustomizeDialog(
    state: LudoLordState,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val tabs = listOf("PAWNS", "DICES", "BOARDS")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ludo_lord_customize_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF10194E)
        ) {
            Column(
                modifier = Modifier
                    .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PAWNS • DICES • BOARDS",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.5.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ludo_customize_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val active = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) ClubYellow else Color(0xFF1E2D84))
                                .clickable { selectedTab = index }
                                .testTag("ludo_shop_tab_${title.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (active) InkBlack else PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 390.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> LudoLordCatalog.pawns.forEach { pawn ->
                            val owned = pawn.id in state.ownedPawnIds || pawn.priceCoins == 0
                            val equipped = state.equippedPawnId == pawn.id
                            ShopCustomizeRow(
                                name = pawn.name,
                                owned = owned,
                                equipped = equipped,
                                priceCoins = pawn.priceCoins,
                                testTag = "ludo_pawn_item_${pawn.id}",
                                preview = {
                                    LudoPawnCanvas(color = pawn.accent, style = pawn.style, size = 40.dp)
                                },
                                onClick = {
                                    onFeedback(LudoLordStore.selectOrBuyPawn(context, pawn))
                                }
                            )
                        }

                        1 -> LudoLordCatalog.dices.forEach { dice ->
                            val owned = dice.id in state.ownedDiceIds || dice.priceCoins == 0
                            val equipped = state.equippedDiceId == dice.id
                            ShopCustomizeRow(
                                name = dice.name,
                                owned = owned,
                                equipped = equipped,
                                priceCoins = dice.priceCoins,
                                testTag = "ludo_dice_item_${dice.id}",
                                preview = {
                                    GlossyDieCanvas(
                                        value = 6,
                                        size = 40.dp,
                                        baseTopColor = dice.topColor,
                                        baseBottomColor = dice.bottomColor,
                                        borderColor = dice.borderColor,
                                        pipColor = dice.pipColor
                                    )
                                },
                                onClick = {
                                    onFeedback(LudoLordStore.selectOrBuyDice(context, dice))
                                }
                            )
                        }

                        else -> LudoLordCatalog.boards.forEach { board ->
                            val owned = board.id in state.ownedBoardIds || board.priceCoins == 0
                            val equipped = state.equippedBoardId == board.id
                            ShopCustomizeRow(
                                name = board.name,
                                owned = owned,
                                equipped = equipped,
                                priceCoins = board.priceCoins,
                                testTag = "ludo_board_item_${board.id}",
                                preview = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(board.trackBg)
                                            .border(2.5.dp, board.frameColor, RoundedCornerShape(10.dp))
                                            .padding(4.dp)
                                    ) {
                                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Box(Modifier.weight(1f).fillMaxSize().background(board.redColor))
                                                Box(Modifier.weight(1f).fillMaxSize().background(board.greenColor))
                                            }
                                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Box(Modifier.weight(1f).fillMaxSize().background(board.blueColor))
                                                Box(Modifier.weight(1f).fillMaxSize().background(board.yellowColor))
                                            }
                                        }
                                    }
                                },
                                onClick = {
                                    onFeedback(LudoLordStore.selectOrBuyBoard(context, board))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCustomizeRow(
    name: String,
    owned: Boolean,
    equipped: Boolean,
    priceCoins: Int,
    testTag: String,
    preview: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1A2878))
            .border(
                width = if (equipped) 2.dp else 1.dp,
                color = if (equipped) ClubYellow else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        preview()
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = when {
                    equipped -> "Equipped"
                    owned -> "Owned"
                    else -> "$priceCoins Coins"
                },
                color = if (equipped) Color(0xFF4ADE80) else ClubYellow,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    equipped -> Color(0xFF22C55E)
                    owned -> Color(0xFF38BDF8)
                    else -> ClubYellow
                },
                contentColor = if (equipped) PureWhite else InkBlack
            ),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag(testTag)
        ) {
            Text(
                text = when {
                    equipped -> "Using"
                    owned -> "Equip"
                    else -> "Buy"
                },
                fontWeight = FontWeight.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun LudoLordTeamUpDialog(
    state: LudoLordState,
    savedFriends: List<SavedFriendEntry>,
    myUserId: String,
    myName: String,
    onDismiss: () -> Unit,
    onStartMatch: (LudoLordPlayMode) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var pickingForSeat by remember { mutableStateOf<Int?>(null) }
    var inviteIdInput by remember { mutableStateOf("") }
    var inviteError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ludo_lord_team_up_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF10194E)
        ) {
            Column(
                modifier = Modifier
                    .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TEAM UP & INVITE",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ludo_team_up_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }

                // Format chips: 4P Classic / Team Up 2v2 / 2P Duel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LudoLordTeamFormat.entries.forEach { format ->
                        val selected = state.teamFormat == format
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) ClubYellow else Color(0xFF1B2B85))
                                .clickable { LudoLordStore.setTeamFormat(format) }
                                .padding(horizontal = 4.dp)
                                .testTag("ludo_format_${format.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = format.label,
                                color = if (selected) InkBlack else PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4 Team / Opponent Seats
                val seatLabels = listOf(
                    "Seat 1 • Blue (You)",
                    "Seat 2 • Red",
                    if (state.teamFormat == LudoLordTeamFormat.TEAM_UP_2V2) "Seat 3 • Green (Partner)" else "Seat 3 • Green",
                    "Seat 4 • Yellow"
                )
                state.teamSeats.forEachIndexed { idx, seat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1A2878))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(seat.avatarRes),
                            contentDescription = seat.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(2.dp, ClubYellow, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = seat.name,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${seatLabels[idx]} • ID: ${seat.userId}",
                                color = Color(0xFFB6C6FF),
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx > 0) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (seat.isInvitedFriend) Color(0xFF16A34A) else Color(0xFF2563EB))
                                    .clickable { pickingForSeat = idx; inviteError = null }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("ludo_invite_seat_$idx"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (seat.isInvitedFriend) Icons.Rounded.CheckCircle else Icons.Rounded.PersonAdd,
                                    contentDescription = "Invite",
                                    tint = PureWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (seat.isInvitedFriend) "Invited" else "Invite",
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                if (pickingForSeat != null) {
                    val targetSeat = pickingForSeat!!
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A1240))
                            .border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Seat ${targetSeat + 1} ke liye ID Number dalo ya Friend chuno:",
                            color = ClubYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inviteIdInput,
                                onValueChange = { inviteIdInput = it; inviteError = null },
                                placeholder = { Text("User ID (e.g. 712041)", fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    focusedBorderColor = ClubYellow,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ludo_team_id_input")
                            )
                            Button(
                                onClick = {
                                    when (
                                        val result = IdInviteStore.sendInviteById(
                                            context = context,
                                            roomId = "ludo_lord_team_$myUserId",
                                            roomTitle = "Ludo Lord Team Up",
                                            rawTargetId = inviteIdInput
                                        )
                                    ) {
                                        is IdInviteResult.Sent -> {
                                            val req = result.request
                                            LudoLordStore.assignUserByIdToSeat(
                                                context = context,
                                                seatIndex = targetSeat,
                                                targetUser = ClubIdDirectoryUser(
                                                    userId = req.toUserId,
                                                    name = req.toUserName,
                                                    avatarRes = req.toAvatarRes,
                                                    isOnline = req.toIsOnline
                                                )
                                            )
                                            onFeedback("${req.toUserName} (ID: ${req.toUserId}) ko Team Up Invite bheja!")
                                            inviteIdInput = ""
                                            pickingForSeat = null
                                        }
                                        is IdInviteResult.NotFound -> {
                                            inviteError = result.message
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E), contentColor = PureWhite),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("ludo_team_send_id_invite")
                            ) {
                                Text("Invite", fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                        if (inviteError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(inviteError!!, color = Color(0xFFFCA5A5), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        if (savedFriends.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("My Friends (1-Tap Add):", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            savedFriends.take(4).forEach { friend ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF172554))
                                        .clickable {
                                            LudoLordStore.assignFriendToSeat(context, targetSeat, friend)
                                            onFeedback("${friend.name} (ID: ${friend.userId}) Team me jud gaye!")
                                            pickingForSeat = null
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${friend.name} (${friend.userId})", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("+ Add", color = Color(0xFF4ADE80), fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onDismiss()
                        onStartMatch(LudoLordPlayMode.ONLINE)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = InkBlack),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ludo_team_up_play_btn")
                ) {
                    Text(
                        text = "PLAY ${state.teamFormat.label.uppercase()}",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
