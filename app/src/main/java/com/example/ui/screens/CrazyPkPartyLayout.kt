package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

data class CrazyPkSeatMember(
    val seatNumber: Int,
    val name: String,
    val avatarRes: Int,
    val diamondScore: Int,
    val isRedTeam: Boolean,
    val isAdmin: Boolean = false,
    val isOccupied: Boolean = true
)

/**
 * Red Team: 6 seats total — Seat #1 IS the Red Admin!
 */
fun defaultCrazyPkRedSeats(adminName: String = "Host", adminAvatar: Int = R.drawable.img_player_avatar_1797738287552): List<CrazyPkSeatMember> = listOf(
    CrazyPkSeatMember(1, adminName, adminAvatar, 334, isRedTeam = true, isAdmin = true),
    CrazyPkSeatMember(2, "Kabir", R.drawable.img_opponent_tiger_1797738288025, 378, isRedTeam = true),
    CrazyPkSeatMember(3, "Aman", R.drawable.img_opponent_fox_1797738286452, 28, isRedTeam = true),
    CrazyPkSeatMember(4, "Riya", R.drawable.img_khwaish_avatar_1797768513415, 19, isRedTeam = true),
    CrazyPkSeatMember(5, "Simran", R.drawable.img_clay_luna_avatar_1797745380585, 37, isRedTeam = true),
    CrazyPkSeatMember(6, "Neha", R.drawable.img_khwaish_holi_dance_1797768514090, 7, isRedTeam = true)
)

/**
 * Blue Team: 6 seats total — Seat #1 IS the Blue Admin!
 */
fun defaultCrazyPkBlueSeats(adminName: String = "Simran Kaur", adminAvatar: Int = R.drawable.img_khwaish_avatar_1797768513415): List<CrazyPkSeatMember> = listOf(
    CrazyPkSeatMember(1, adminName, adminAvatar, 223, isRedTeam = false, isAdmin = true),
    CrazyPkSeatMember(2, "Meera", R.drawable.img_clay_luna_avatar_1797745380585, 43, isRedTeam = false),
    CrazyPkSeatMember(3, "Rohan", R.drawable.img_opponent_panda_1797738286384, 118, isRedTeam = false),
    CrazyPkSeatMember(4, "Vikram", R.drawable.img_player_avatar_1797738287552, 18, isRedTeam = false),
    CrazyPkSeatMember(5, "Anjali", R.drawable.img_khwaish_holi_dance_1797768514090, 32, isRedTeam = false),
    CrazyPkSeatMember(6, "Harpreet", R.drawable.img_opponent_tiger_1797738288025, 13, isRedTeam = false)
)

/**
 * Full-screen Fire-Red vs Lightning-Blue elemental background shown as soon as Crazy PK opens!
 */
@Composable
fun PartyCrazyPkRoomBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF4C0519),
                    0.46f to Color(0xFF1F0A1A),
                    0.54f to Color(0xFF0A1638),
                    1.0f to Color(0xFF032347)
                )
            )
        )

        // Left Fire glow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFEA580C).copy(alpha = 0.44f), Color.Transparent),
                center = Offset(w * 0.16f, h * 0.34f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.16f, h * 0.34f)
        )

        // Right Electric-Blue glow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF0EA5E9).copy(alpha = 0.46f), Color.Transparent),
                center = Offset(w * 0.84f, h * 0.34f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.84f, h * 0.34f)
        )

        // Subtle lightning bolts on blue right side
        val bolt = Path().apply {
            moveTo(w * 0.78f, h * 0.08f)
            lineTo(w * 0.72f, h * 0.22f)
            lineTo(w * 0.79f, h * 0.24f)
            lineTo(w * 0.70f, h * 0.42f)
        }
        drawPath(bolt, color = Color(0xFF7DD3FC).copy(alpha = 0.22f), style = Stroke(width = 4f))

        // Top & bottom vignette for sharp readability
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black.copy(alpha = 0.58f),
                    0.22f to Color.Transparent,
                    0.75f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.72f)
                )
            ),
            size = Size(w, h)
        )
    }
}

/**
 * Clean 6v6 Crazy PK Battle Board (NO extra 2 top seats!):
 * - Red Team: 6 seats (2x3 grid), Seat #1 IS Admin 1 (gold crown + ADMIN tag)
 * - Blue Team: 6 seats (2x3 grid), Seat #1 IS Admin 2 (blue crown + ADMIN tag)
 * - Center floating glowing PK emblem + Start / Countdown pill
 * - Bottom Red vs Blue Diamond Progress Bar with Lv.9 Ready tags
 */
@Composable
fun PartyRoomCrazyPkArena(
    redSeats: List<CrazyPkSeatMember>,
    blueSeats: List<CrazyPkSeatMember>,
    isRunning: Boolean,
    countdownSeconds: Int,
    isHindi: Boolean,
    onStartOrReset: () -> Unit,
    onSeatClick: (CrazyPkSeatMember) -> Unit,
    onExitPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val redTotal = redSeats.sumOf { it.diamondScore }
    val blueTotal = blueSeats.sumOf { it.diamondScore }
    val sum = (redTotal + blueTotal).coerceAtLeast(1)
    val ratio by animateFloatAsState(
        targetValue = (redTotal.toFloat() / sum.toFloat()).coerceIn(0.18f, 0.82f),
        animationSpec = tween(420),
        label = "crazy_pk_ratio"
    )
    val pulse = rememberInfiniteTransition(label = "crazy_pk_pulse")
    val swordScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pk_sword_scale"
    )

    val mins = (countdownSeconds / 60).coerceAtLeast(0)
    val secs = (countdownSeconds % 60).coerceAtLeast(0)
    val timerText = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF5A0A14).copy(alpha = 0.92f),
                        Color(0xFF1F0A1A).copy(alpha = 0.90f),
                        Color(0xFF0A2454).copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .padding(top = 8.dp, bottom = 10.dp, start = 6.dp, end = 6.dp)
            .testTag("party_crazy_pk_arena")
    ) {
        // Header strip: "Crazy PK Battle • 6v6" + prominent red Back/Exit button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Crazy PK • 6v6",
                    color = Color(0xFFFEF08A),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isHindi) "क्र.1 = एडमिन" else "NO.1 = ADMIN",
                        color = PureWhite.copy(alpha = 0.90f),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFDC2626))
                    .border(1.dp, Color(0xFFFDE047), RoundedCornerShape(50.dp))
                    .clickable(onClick = onExitPk)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("party_crazy_pk_exit"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Back / Close PK", tint = PureWhite, modifier = Modifier.size(14.dp))
                Text(
                    text = if (isHindi) "बैक • बंद" else "Back • Exit",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 1. PURE 6v6 GRIDS (Seat #1 of Red = Admin 1 | Seat #1 of Blue = Admin 2!)
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LEFT: 6 RED SEATS (2x3)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    redSeats.chunked(3).forEach { rowSeats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowSeats.forEach { seat ->
                                CrazyPkMemberCard(
                                    seat = seat,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSeatClick(seat) }
                                )
                            }
                        }
                    }
                }

                // RIGHT: 6 BLUE SEATS (2x3)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    blueSeats.chunked(3).forEach { rowSeats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowSeats.forEach { seat ->
                                CrazyPkMemberCard(
                                    seat = seat,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSeatClick(seat) }
                                )
                            }
                        }
                    }
                }
            }

            // Center Floating 3D PK Crossed-Swords Emblem between the two 6-seat grids
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-8).dp)
                    .size(54.dp)
                    .scale(swordScale),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(color = Color.Black.copy(alpha = 0.65f), radius = size.minDimension * 0.44f)
                    drawCircle(
                        color = Color(0xFF38BDF8),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 3f)
                    )
                    drawLine(
                        color = Color(0xFF60A5FA),
                        start = Offset(cx - 14.dp.toPx(), cy - 12.dp.toPx()),
                        end = Offset(cx + 14.dp.toPx(), cy + 12.dp.toPx()),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFB7185),
                        start = Offset(cx + 14.dp.toPx(), cy - 12.dp.toPx()),
                        end = Offset(cx - 14.dp.toPx(), cy + 12.dp.toPx()),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("P", color = Color(0xFFF472B6), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text("K", color = Color(0xFF38BDF8), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }

            // Center Bottom Overlapping Start / Countdown Pill Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 12.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (isRunning) listOf(Color(0xFFDC2626), Color(0xFF1D4ED8))
                            else listOf(Color(0xFF1D4ED8), Color(0xFF0EA5E9))
                        )
                    )
                    .border(1.5.dp, Color(0xFFFEF08A), RoundedCornerShape(50.dp))
                    .clickable(onClick = onStartOrReset)
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .testTag("crazy_pk_start_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isRunning) timerText else "Start",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. RED-VS-BLUE DIAMOND PROGRESS BAR (Lv.9 Ready)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(50.dp))
            ) {
                val splitX = size.width * ratio
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFF97316))),
                    size = Size(splitX, size.height)
                )
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF2563EB))),
                    topLeft = Offset(splitX, 0f),
                    size = Size(size.width - splitX, size.height)
                )
                drawRect(
                    color = PureWhite,
                    topLeft = Offset((splitX - 2f).coerceAtLeast(0f), 0f),
                    size = Size(4f, size.height)
                )
            }
            CrazyDiamondChip(
                color = Color(0xFFEF4444),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(22.dp)
            )
            CrazyDiamondChip(
                color = Color(0xFF0EA5E9),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(22.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lv.9 • Ready • ${redTotal}k",
                color = Color(0xFFFCA5A5),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            )
            Text(
                text = if (isHindi) "टीम बनाम टीम" else "Team vs Team",
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            )
            Text(
                text = "${blueTotal}k • Ready • Lv.9",
                color = Color(0xFF7DD3FC),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CrazyPkMemberCard(
    seat: CrazyPkSeatMember,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = when {
        seat.isAdmin -> Color(0xFFFDE047)
        seat.isRedTeam -> Color(0xFFF97316)
        else -> Color(0xFF38BDF8)
    }
    val bgTop = if (seat.isRedTeam) Color(0xFF7F1D1D) else Color(0xFF1E3A8A)
    val bgBot = if (seat.isRedTeam) Color(0xFF450A0A) else Color(0xFF0C1D42)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
            .border(if (seat.isAdmin) 2.dp else 1.2.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(top = 5.dp, bottom = 5.dp, start = 2.dp, end = 2.dp)
            .testTag(if (seat.isAdmin) "crazy_pk_admin_${if (seat.isRedTeam) "red" else "blue"}" else "crazy_pk_seat_${seat.seatNumber}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (seat.isOccupied) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = seat.avatarRes),
                        contentDescription = seat.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.2.dp, if (seat.isAdmin) Color(0xFFFDE047) else PureWhite.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    )
                    // Seat number pill top-left
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-3).dp, y = (-3).dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (seat.isAdmin) Color(0xFFFACC15) else Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = if (seat.isAdmin) "1" else "${seat.seatNumber}",
                            color = if (seat.isAdmin) Color(0xFF1F2430) else PureWhite,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (seat.isAdmin) "ADMIN" else seat.name,
                    color = if (seat.isAdmin) Color(0xFFFEF08A) else PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = if (seat.isAdmin) FontWeight.Black else FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${seat.diamondScore}k",
                    color = if (seat.isRedTeam) Color(0xFFFDE68A) else Color(0xFF7DD3FC),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    maxLines = 1
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Join Seat", tint = PureWhite.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "NO.${seat.seatNumber}",
                    color = PureWhite.copy(alpha = 0.75f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CrazyDiamondChip(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx, size.height * 0.08f)
            lineTo(size.width * 0.92f, cy)
            lineTo(cx, size.height * 0.92f)
            lineTo(size.width * 0.08f, cy)
            close()
        }
        drawPath(path, color = color)
        drawPath(path, color = PureWhite, style = Stroke(width = 1.6f))
    }
}
