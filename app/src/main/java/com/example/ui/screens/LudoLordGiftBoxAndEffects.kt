package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.components.GoldCoinIcon
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Floating white Emoji Gift Box popup opened when tapping another player's DP on Ludo Lord.
 * Modeled after the reference screenshot: target DP + Name + ID + Lv.6 header,
 * 2x3 interactive gift grid (Like, Safed Ketli Chai, Gulab, Tamatar, Bell, Chappal),
 * and transparent cost summary footer.
 */
@Composable
fun LudoEmojiGiftBoxPopup(
    target: LudoLordSeatGuest,
    chappalCostForTarget: Int,
    onSelectGift: (LudoLordThrowable) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    // Exact 6 items in the exact 2x3 order circled in the user's screenshot
    val items = LudoLordThrowable.entries
    val rows = remember(items) { items.chunked(3) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.22f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .zIndex(80f)
            .testTag("ludo_emoji_gift_box_backdrop"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 26.dp)
                .widthIn(max = 295.dp)
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // Consume clicks inside popup card
                )
                .testTag("ludo_emoji_gift_box"),
            shape = RoundedCornerShape(18.dp),
            color = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .border(1.5.dp, Color(0xFFDDE3EC), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top close button row (Header name, DP, ID removed as requested)
                Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("ludo_gift_box_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Gift Box",
                            tint = Color(0xFF64748B)
                        )
                    }
                }

                // Exact 2 x 3 White Square Grid (ThumbsUp, Chai, Rose / Tomato, Alarm Bell, Blue Chappal)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { item ->
                                val isChappalPaidCost = item == LudoLordThrowable.CHAPPAL && chappalCostForTarget > 0
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PureWhite)
                                        .border(1.5.dp, Color(0xFFD6DBE2), RoundedCornerShape(10.dp))
                                        .clickable { onSelectGift(item) }
                                        .padding(6.dp)
                                        .testTag("ludo_gift_box_item_${item.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LudoThrowableIconCanvas(
                                        throwable = item,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    if (isChappalPaidCost) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .clip(RoundedCornerShape(50.dp))
                                                .background(Color(0xFFFEF3C7))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "$chappalCostForTarget",
                                                color = Color(0xFFB45309),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 8.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom footer line matching screenshot ("Sending an emoji will cost [coin] 25")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (chappalCostForTarget > 0) {
                        Text(
                            text = "Sending an emoji will cost ",
                            color = Color(0xFF334155),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        GoldCoinIcon(size = 14.dp)
                        Text(
                            text = " $chappalCostForTarget",
                            color = Color(0xFF111827),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Is ID par sabhi Emoji FREE hain!",
                            color = Color(0xFF15803D),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Overlay covering the entire Ludo board + corner DP area so every gift flies directly
 * from Seat 0's DP onto the target player's DP, then plays rich animated artwork on their DP.
 *
 * @param progress normalized 0f..1f across flight (0f..0.42f) + DP impact (0.42f..1.0f).
 */
@Composable
fun LudoGiftFlightAndDpImpactOverlay(
    throwable: LudoLordThrowable,
    startCenter: Offset,
    endCenter: Offset,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val flightEnd = 0.42f
    Box(modifier = modifier) {
        if (progress <= flightEnd) {
            val t = (progress / flightEnd).coerceIn(0f, 1f)
            // Smooth parabolic arc across the board toward the target DP
            val arcLift = -sin(t * PI.toFloat()) * 110f
            val curX = startCenter.x + (endCenter.x - startCenter.x) * t
            val curY = startCenter.y + (endCenter.y - startCenter.y) * t + arcLift
            val spin = when (throwable) {
                LudoLordThrowable.CHAPPAL -> t * 720f
                LudoLordThrowable.TAMATAR -> t * 540f
                LudoLordThrowable.ROSE -> sin(t * 14f) * 18f
                LudoLordThrowable.CHAI -> -18f * t
                LudoLordThrowable.BELL -> sin(t * 24f) * 16f
                LudoLordThrowable.THUMBS_UP -> -10f + t * 10f
            }

            // Sparkle motion trail behind projectile
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (step in 1..4) {
                    val tt = (t - step * 0.06f).coerceAtLeast(0f)
                    val tx = startCenter.x + (endCenter.x - startCenter.x) * tt
                    val ty = startCenter.y + (endCenter.y - startCenter.y) * tt - sin(tt * PI.toFloat()) * 110f
                    val alpha = (1f - step * 0.22f) * 0.7f
                    drawCircle(
                        color = ClubYellow.copy(alpha = alpha),
                        radius = (8f - step * 1.3f).coerceAtLeast(2f),
                        center = Offset(tx, ty)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (curX - 28.dp.toPx()).roundToInt(),
                            y = (curY - 28.dp.toPx()).roundToInt()
                        )
                    }
                    .size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                if (throwable == LudoLordThrowable.CHAI) {
                    SafedKetliCanvas(
                        tiltDegrees = spin,
                        pourFraction = 0f,
                        modifier = Modifier.size(56.dp)
                    )
                } else {
                    LudoThrowableIconCanvas(
                        throwable = throwable,
                        rotationDegrees = spin,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        } else {
            val impactT = ((progress - flightEnd) / (1f - flightEnd)).coerceIn(0f, 1f)
            // Render rich impact artwork centered directly over target DP
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (endCenter.x - 62.dp.toPx()).roundToInt(),
                            y = (endCenter.y - 62.dp.toPx()).roundToInt()
                        )
                    }
                    .size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                when (throwable) {
                    LudoLordThrowable.CHAI -> {
                        SafedKetliPouringChaiImpact(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LudoLordThrowable.CHAPPAL -> {
                        ChappalImpactCanvas(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LudoLordThrowable.TAMATAR -> {
                        TomatoSplatImpactCanvas(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LudoLordThrowable.ROSE -> {
                        RosePetalsImpactCanvas(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LudoLordThrowable.BELL -> {
                        BellRingImpactCanvas(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LudoLordThrowable.THUMBS_UP -> {
                        ThumbsUpImpactCanvas(
                            impactProgress = impactT,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Custom crisp Canvas icons for all 6 emoji gifts inside the Gift Box & flying overlay.
 */
@Composable
fun LudoThrowableIconCanvas(
    throwable: LudoLordThrowable,
    rotationDegrees: Float = 0f,
    modifier: Modifier = Modifier
) {
    when (throwable) {
        LudoLordThrowable.CHAI -> SafedKetliWithCupPreview(modifier = modifier)
        LudoLordThrowable.CHAPPAL -> BlueChappalCanvas(rotationDegrees = rotationDegrees, modifier = modifier)
        LudoLordThrowable.TAMATAR -> TomatoCanvas(rotationDegrees = rotationDegrees, modifier = modifier)
        LudoLordThrowable.ROSE -> RedRoseCanvas(rotationDegrees = rotationDegrees, modifier = modifier)
        LudoLordThrowable.BELL -> GoldenBellCanvas(rotationDegrees = rotationDegrees, modifier = modifier)
        LudoLordThrowable.THUMBS_UP -> ThumbsUpCanvas(rotationDegrees = rotationDegrees, modifier = modifier)
    }
}

@Composable
private fun SafedKetliWithCupPreview(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Mini white kettle at top-right with darker crisp outline so it stands out on white tiles
        drawWhiteKettle(
            cx = w * 0.62f,
            cy = h * 0.36f,
            scale = minOf(w, h) * 0.31f,
            tiltDeg = -26f
        )
        // Golden chai pour line into cup
        drawLine(
            color = Color(0xFFD97706),
            start = Offset(w * 0.38f, h * 0.42f),
            end = Offset(w * 0.28f, h * 0.62f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
        // Saucer (with crisp slate outline matching screenshot teacup) + Cup
        drawOval(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(w * 0.06f, h * 0.76f),
            size = Size(w * 0.48f, h * 0.16f)
        )
        drawOval(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.06f, h * 0.76f),
            size = Size(w * 0.48f, h * 0.16f),
            style = Stroke(width = 1.6f)
        )
        // Cup handle
        drawArc(
            color = Color(0xFF475569),
            startAngle = -70f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.62f),
            size = Size(w * 0.12f, h * 0.14f),
            style = Stroke(width = 2.0f, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.14f, h * 0.59f),
            size = Size(w * 0.30f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(w * 0.14f, h * 0.59f),
            size = Size(w * 0.30f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
            style = Stroke(width = 2.0f)
        )
        drawOval(
            color = Color(0xFFC27834),
            topLeft = Offset(w * 0.17f, h * 0.60f),
            size = Size(w * 0.24f, h * 0.075f)
        )
    }
}

@Composable
private fun SafedKetliCanvas(
    tiltDegrees: Float,
    pourFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawWhiteKettle(
            cx = size.width * 0.52f,
            cy = size.height * 0.52f,
            scale = size.minDimension * 0.42f,
            tiltDeg = tiltDegrees
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWhiteKettle(
    cx: Float,
    cy: Float,
    scale: Float,
    tiltDeg: Float
) {
    rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
        // Curved Handle (right side)
        drawArc(
            color = Color(0xFFF8FAFC),
            startAngle = -65f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + scale * 0.32f, cy - scale * 0.42f),
            size = Size(scale * 0.72f, scale * 0.88f),
            style = Stroke(width = scale * 0.18f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF94A3B8),
            startAngle = -65f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + scale * 0.32f, cy - scale * 0.42f),
            size = Size(scale * 0.72f, scale * 0.88f),
            style = Stroke(width = 1.8f, cap = StrokeCap.Round)
        )

        // Spout (left side pointing upward-left before tilt, downward-left when tilted)
        val spout = Path().apply {
            moveTo(cx - scale * 0.55f, cy + scale * 0.18f)
            lineTo(cx - scale * 1.12f, cy - scale * 0.32f)
            lineTo(cx - scale * 0.96f, cy - scale * 0.44f)
            lineTo(cx - scale * 0.44f, cy - scale * 0.12f)
            close()
        }
        drawPath(spout, PureWhite)
        drawPath(spout, Color(0xFF94A3B8), style = Stroke(width = 1.8f, join = StrokeJoin.Round))

        // White Porcelain Kettle Body
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(PureWhite, Color(0xFFE2E8F0)),
                center = Offset(cx - scale * 0.18f, cy - scale * 0.15f),
                radius = scale * 1.0f
            ),
            topLeft = Offset(cx - scale * 0.68f, cy - scale * 0.48f),
            size = Size(scale * 1.36f, scale * 1.06f)
        )
        drawOval(
            color = Color(0xFF94A3B8),
            topLeft = Offset(cx - scale * 0.68f, cy - scale * 0.48f),
            size = Size(scale * 1.36f, scale * 1.06f),
            style = Stroke(width = 2.0f)
        )

        // Kettle Lid + Knob
        drawOval(
            color = PureWhite,
            topLeft = Offset(cx - scale * 0.38f, cy - scale * 0.62f),
            size = Size(scale * 0.76f, scale * 0.28f)
        )
        drawOval(
            color = Color(0xFF94A3B8),
            topLeft = Offset(cx - scale * 0.38f, cy - scale * 0.62f),
            size = Size(scale * 0.76f, scale * 0.28f),
            style = Stroke(width = 1.6f)
        )
        drawCircle(
            color = Color(0xFFCBD5E1),
            radius = scale * 0.12f,
            center = Offset(cx, cy - scale * 0.68f)
        )
    }
}

/**
 * Rich animated artwork directly over the target player's DP:
 * White kettle (safed ketli) tilted above, golden chai stream falling into a white cup, plus rising steam.
 */
@Composable
private fun SafedKetliPouringChaiImpact(
    impactProgress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val fadeAlpha = if (impactProgress > 0.85f) ((1f - impactProgress) / 0.15f).coerceIn(0f, 1f) else 1f
        val pourWiggle = sin(impactProgress * 22f) * 3.5f

        // 1. White Porcelain Kettle hovering upper-right above DP, tilted pouring downward-left
        val kettleCenterX = w * 0.68f
        val kettleCenterY = h * 0.28f
        drawWhiteKettle(
            cx = kettleCenterX,
            cy = kettleCenterY,
            scale = w * 0.22f,
            tiltDeg = -32f + sin(impactProgress * 12f) * 4f
        )

        // 2. Animated Golden-Brown Chai Stream falling into Cup directly on target DP
        val spoutStart = Offset(w * 0.44f, h * 0.30f)
        val cupTopCenter = Offset(w * 0.44f, h * 0.66f)
        val streamProgress = (impactProgress * 2.2f).coerceIn(0f, 1f)
        val streamEndY = spoutStart.y + (cupTopCenter.y - spoutStart.y) * streamProgress

        val streamPath = Path().apply {
            moveTo(spoutStart.x, spoutStart.y)
            quadraticTo(
                spoutStart.x - 10f + pourWiggle,
                (spoutStart.y + streamEndY) * 0.5f,
                cupTopCenter.x,
                streamEndY
            )
        }
        drawPath(
            path = streamPath,
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFFF59E0B).copy(alpha = fadeAlpha),
                    Color(0xFFB45309).copy(alpha = fadeAlpha)
                )
            ),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
        )
        // Inner bright highlight on chai stream
        drawPath(
            path = streamPath,
            color = Color(0xFFFDE68A).copy(alpha = 0.75f * fadeAlpha),
            style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
        )

        // 3. White Saucer + Teacup sitting right over the target DP
        drawOval(
            color = Color(0xFFE2E8F0).copy(alpha = fadeAlpha),
            topLeft = Offset(w * 0.24f, h * 0.78f),
            size = Size(w * 0.42f, h * 0.11f)
        )
        // Cup handle
        drawArc(
            color = PureWhite.copy(alpha = fadeAlpha),
            startAngle = -70f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.53f, h * 0.64f),
            size = Size(w * 0.12f, h * 0.14f),
            style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
        )
        // White Cup Body
        drawRoundRect(
            color = PureWhite.copy(alpha = fadeAlpha),
            topLeft = Offset(w * 0.30f, h * 0.61f),
            size = Size(w * 0.28f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawRoundRect(
            color = Color(0xFF94A3B8).copy(alpha = fadeAlpha),
            topLeft = Offset(w * 0.30f, h * 0.61f),
            size = Size(w * 0.28f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
            style = Stroke(width = 1.8f)
        )
        // Warm chai surface filling inside cup
        drawOval(
            color = Color(0xFFD97706).copy(alpha = fadeAlpha),
            topLeft = Offset(w * 0.32f, h * 0.62f),
            size = Size(w * 0.24f, h * 0.075f)
        )

        // 4. Splash droplets + rising warm steam wisps
        for (i in 0..3) {
            val angle = -150f + i * 40f + sin(impactProgress * 20f + i) * 15f
            val rad = angle * PI.toFloat() / 180f
            val dist = (w * 0.09f) * (0.4f + 0.6f * sin(impactProgress * 12f + i).let { kotlin.math.abs(it) })
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = fadeAlpha * 0.9f),
                radius = 3.2f,
                center = Offset(
                    cupTopCenter.x + cos(rad) * dist,
                    cupTopCenter.y - 4f + sin(rad) * dist * 0.6f
                )
            )
        }
        for (s in -1..1) {
            val sx = cupTopCenter.x + s * (w * 0.07f)
            val sy = h * 0.56f - impactProgress * h * 0.14f
            drawArc(
                color = PureWhite.copy(alpha = fadeAlpha * 0.65f),
                startAngle = 210f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(sx - 6f, sy),
                size = Size(12f, 18f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun BlueChappalCanvas(rotationDegrees: Float = -20f, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        rotate(degrees = rotationDegrees, pivot = Offset(cx, cy)) {
            // Vivid Sky-Blue Sole (matching screenshot chappal)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.92f),
                size = Size(r * 0.88f, r * 1.84f),
                cornerRadius = CornerRadius(r * 0.44f, r * 0.44f)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.92f),
                size = Size(r * 0.88f, r * 1.84f),
                cornerRadius = CornerRadius(r * 0.44f, r * 0.44f),
                style = Stroke(width = 2.4f)
            )
            // White / Navy V-Strap
            val strap = Path().apply {
                moveTo(cx - r * 0.36f, cy + r * 0.05f)
                quadraticTo(cx, cy - r * 0.56f, cx + r * 0.36f, cy + r * 0.05f)
            }
            drawPath(strap, Color(0xFF1E3A8A), style = Stroke(width = r * 0.22f, cap = StrokeCap.Round))
            drawPath(strap, PureWhite, style = Stroke(width = r * 0.11f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun ChappalImpactCanvas(impactProgress: Float, modifier: Modifier = Modifier) {
    val fade = if (impactProgress > 0.82f) ((1f - impactProgress) / 0.18f).coerceIn(0f, 1f) else 1f
    val slapDeg = -18f + sin(impactProgress * 28f) * 14f * (1f - impactProgress)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.56f)
            val maxR = size.minDimension * 0.44f
            // Comic yellow/red impact burst
            for (i in 0 until 8) {
                val angle = i * 45f * PI.toFloat() / 180f
                val inner = maxR * 0.42f
                val outer = maxR * (0.68f + 0.32f * sin(impactProgress * PI.toFloat()))
                drawLine(
                    color = (if (i % 2 == 0) ClubYellow else Color(0xFFEF4444)).copy(alpha = fade),
                    start = Offset(c.x + cos(angle) * inner, c.y + sin(angle) * inner),
                    end = Offset(c.x + cos(angle) * outer, c.y + sin(angle) * outer),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round
                )
            }
        }
        BlueChappalCanvas(
            rotationDegrees = slapDeg,
            modifier = Modifier.size((76f * fade.coerceAtLeast(0.7f)).dp)
        )
    }
}

@Composable
private fun TomatoCanvas(rotationDegrees: Float = 0f, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        rotate(rotationDegrees, pivot = Offset(cx, cy)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF6B6B), Color(0xFFDC2626), Color(0xFF991B1B)),
                    center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                    radius = r * 1.3f
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            // Gloss shine
            drawOval(
                color = PureWhite.copy(alpha = 0.45f),
                topLeft = Offset(cx - r * 0.55f, cy - r * 0.62f),
                size = Size(r * 0.42f, r * 0.22f)
            )
            // Green calyx leaves at top
            for (i in -2..2) {
                drawLine(
                    color = Color(0xFF16A34A),
                    start = Offset(cx, cy - r * 0.85f),
                    end = Offset(cx + i * r * 0.26f, cy - r * (1.05f - kotlin.math.abs(i) * 0.08f)),
                    strokeWidth = r * 0.18f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun TomatoSplatImpactCanvas(impactProgress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val fade = if (impactProgress > 0.84f) ((1f - impactProgress) / 0.16f).coerceIn(0f, 1f) else 1f
        val cx = size.width / 2f
        val cy = size.height * 0.56f
        val r = size.minDimension * (0.28f + 0.14f * impactProgress.coerceAtMost(0.4f) / 0.4f)

        // Juicy tomato splat lobes
        for (i in 0 until 7) {
            val angle = (i * 51.4f + 12f) * PI.toFloat() / 180f
            val lobeDist = r * (0.58f + (i % 2) * 0.22f)
            drawCircle(
                color = Color(0xFFDC2626).copy(alpha = 0.92f * fade),
                radius = r * 0.42f,
                center = Offset(cx + cos(angle) * lobeDist, cy + sin(angle) * lobeDist)
            )
        }
        drawCircle(
            color = Color(0xFFEF4444).copy(alpha = 0.95f * fade),
            radius = r * 0.72f,
            center = Offset(cx, cy)
        )
        // Yellow seeds & splash droplets
        for (i in 0 until 5) {
            val angle = (i * 72f + 20f) * PI.toFloat() / 180f
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = fade),
                radius = 3.2f,
                center = Offset(cx + cos(angle) * r * 0.35f, cy + sin(angle) * r * 0.35f)
            )
            drawCircle(
                color = Color(0xFFDC2626).copy(alpha = fade),
                radius = 4.5f,
                center = Offset(cx + cos(angle) * r * 1.18f, cy + sin(angle) * r * 1.18f)
            )
        }
    }
}

@Composable
private fun RedRoseCanvas(rotationDegrees: Float = 0f, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        val r = size.minDimension * 0.26f
        rotate(rotationDegrees, pivot = Offset(cx, cy)) {
            // Green stem & leaf
            drawLine(
                color = Color(0xFF15803D),
                start = Offset(cx, cy + r * 0.6f),
                end = Offset(cx, size.height * 0.88f),
                strokeWidth = r * 0.26f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = Color(0xFF22C55E),
                topLeft = Offset(cx + r * 0.05f, cy + r * 0.85f),
                size = Size(r * 0.8f, r * 0.4f)
            )
            // Crimson Rose Petals
            drawCircle(Color(0xFF991B1B), r * 1.05f, Offset(cx, cy))
            drawCircle(Color(0xFFDC2626), r * 0.85f, Offset(cx - r * 0.22f, cy - r * 0.1f))
            drawCircle(Color(0xFFEF4444), r * 0.82f, Offset(cx + r * 0.22f, cy - r * 0.05f))
            drawCircle(Color(0xFFF43F5E), r * 0.60f, Offset(cx, cy - r * 0.20f))
            drawArc(
                color = Color(0xFFFECDD3),
                startAngle = 15f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.35f, cy - r * 0.40f),
                size = Size(r * 0.7f, r * 0.55f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun RosePetalsImpactCanvas(impactProgress: Float, modifier: Modifier = Modifier) {
    val fade = if (impactProgress > 0.82f) ((1f - impactProgress) / 0.18f).coerceIn(0f, 1f) else 1f
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f
            val spread = size.minDimension * 0.42f * impactProgress
            for (i in 0 until 7) {
                val angle = (i * 51.4f + impactProgress * 90f) * PI.toFloat() / 180f
                val px = cx + cos(angle) * (16f + spread)
                val py = cy + sin(angle) * (16f + spread) - impactProgress * 14f
                drawOval(
                    color = (if (i % 2 == 0) Color(0xFFE11D48) else Color(0xFFFB7185)).copy(alpha = fade),
                    topLeft = Offset(px - 6f, py - 4f),
                    size = Size(12f, 8f)
                )
            }
        }
        RedRoseCanvas(
            rotationDegrees = sin(impactProgress * 10f) * 12f,
            modifier = Modifier.size((66f * (0.9f + 0.2f * sin(impactProgress * PI.toFloat()))).dp)
        )
    }
}

@Composable
private fun GoldenBellCanvas(rotationDegrees: Float = 0f, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        rotate(rotationDegrees, pivot = Offset(cx, cy - r * 0.5f)) {
            // Top dome & twin alarm bells
            drawCircle(Color(0xFFF59E0B), r * 0.34f, Offset(cx - r * 0.65f, cy - r * 0.72f))
            drawCircle(Color(0xFFF59E0B), r * 0.34f, Offset(cx + r * 0.65f, cy - r * 0.72f))
            // Yellow clock/bell face
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
                radius = r * 0.85f,
                center = Offset(cx, cy)
            )
            drawCircle(Color(0xFF92400E), r * 0.85f, Offset(cx, cy), style = Stroke(width = 2.6f))
            drawCircle(PureWhite, r * 0.60f, Offset(cx, cy))
            // Hands
            drawLine(Color(0xFF1E293B), Offset(cx, cy), Offset(cx, cy - r * 0.38f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(cx, cy), Offset(cx + r * 0.30f, cy + r * 0.14f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun BellRingImpactCanvas(impactProgress: Float, modifier: Modifier = Modifier) {
    val fade = if (impactProgress > 0.84f) ((1f - impactProgress) / 0.16f).coerceIn(0f, 1f) else 1f
    val shake = sin(impactProgress * 44f) * 18f
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.54f
            val ringR = size.minDimension * 0.38f
            // Sound wave arcs left & right
            for (side in listOf(-1f, 1f)) {
                val startAng = if (side < 0) 140f else -40f
                drawArc(
                    color = ClubYellow.copy(alpha = fade),
                    startAngle = startAng,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + side * ringR * 0.55f - 18f, cy - 22f),
                    size = Size(36f, 44f),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
            }
        }
        GoldenBellCanvas(
            rotationDegrees = shake,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun ThumbsUpCanvas(rotationDegrees: Float = 0f, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        rotate(rotationDegrees, pivot = Offset(cx, cy)) {
            // Cuff (blue)
            drawRoundRect(
                color = Color(0xFF2563EB),
                topLeft = Offset(cx - r * 0.82f, cy - r * 0.18f),
                size = Size(r * 0.42f, r * 0.88f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
            )
            // Fist body (warm white / cream with crisp outline)
            drawRoundRect(
                color = PureWhite,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.24f),
                size = Size(r * 1.12f, r * 0.94f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
            )
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.24f),
                size = Size(r * 1.12f, r * 0.94f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = Stroke(width = 2.4f)
            )
            // Raised Thumb
            val thumb = Path().apply {
                moveTo(cx - r * 0.22f, cy - r * 0.22f)
                quadraticTo(cx - r * 0.16f, cy - r * 0.98f, cx + r * 0.16f, cy - r * 0.92f)
                quadraticTo(cx + r * 0.32f, cy - r * 0.82f, cx + r * 0.22f, cy - r * 0.22f)
                close()
            }
            drawPath(thumb, PureWhite)
            drawPath(thumb, Color(0xFF334155), style = Stroke(width = 2.4f, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun ThumbsUpImpactCanvas(impactProgress: Float, modifier: Modifier = Modifier) {
    val fade = if (impactProgress > 0.84f) ((1f - impactProgress) / 0.16f).coerceIn(0f, 1f) else 1f
    val popScale = 0.85f + 0.35f * sin(impactProgress * PI.toFloat())
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.54f
            val maxR = size.minDimension * 0.44f
            for (i in 0 until 6) {
                val ang = (i * 60f + impactProgress * 45f) * PI.toFloat() / 180f
                val dist = maxR * (0.55f + 0.4f * impactProgress)
                drawCircle(
                    color = ClubYellow.copy(alpha = fade),
                    radius = 4.5f,
                    center = Offset(cx + cos(ang) * dist, cy + sin(ang) * dist)
                )
            }
        }
        ThumbsUpCanvas(
            rotationDegrees = -8f + sin(impactProgress * 12f) * 8f,
            modifier = Modifier.size((62f * popScale).dp)
        )
    }
}
