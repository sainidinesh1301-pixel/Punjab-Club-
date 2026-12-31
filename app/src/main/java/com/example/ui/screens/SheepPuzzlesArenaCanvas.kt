package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.abs
import kotlin.math.sin

internal data class ArenaUnit(
    val id: Long,
    val lane: Int, // 0..4
    var y: Float, // 0.0 (top Red leader) .. 1.0 (bottom Blue leader)
    val isBlue: Boolean, // true = Blue team going UP; false = Red team going DOWN
    val sizeTier: Int, // 0 = small, 1 = medium, 2 = giant/super
    val weight: Float,
    val baseSpeed: Float,
    var clashing: Boolean = false,
    var clashTimeMs: Int = 0,
    val phase: Float = 0f
)

internal data class LaneClash(
    val lane: Int,
    val y: Float,
    val redForce: Float,
    val blueForce: Float
)

internal data class ArenaHitPopup(
    val id: Long,
    val lane: Int,
    var y: Float,
    val text: String,
    val color: Color,
    var lifeMs: Int = 900
)

/**
 * Custom-drawn wooden picket fence divider matching the exact left sidebar separator in the video.
 */
@Composable
internal fun WoodenFenceDivider(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Horizontal rail behind pickets
        drawRoundRect(
            color = Color(0xFF7B481D),
            topLeft = Offset(0f, h * 0.34f),
            size = Size(w, h * 0.36f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        val count = 6
        val gap = w * 0.03f
        val picketW = (w - gap * (count + 1)) / count
        for (i in 0 until count) {
            val px = gap + i * (picketW + gap)
            val path = Path().apply {
                moveTo(px, h * 0.25f)
                lineTo(px + picketW * 0.5f, h * 0.04f)
                lineTo(px + picketW, h * 0.25f)
                lineTo(px + picketW, h * 0.94f)
                lineTo(px, h * 0.94f)
                close()
            }
            drawPath(path, Color(0xFFC57B32))
            drawPath(
                path = Path().apply {
                    moveTo(px + picketW * 0.5f, h * 0.04f)
                    lineTo(px + picketW, h * 0.25f)
                    lineTo(px + picketW, h * 0.94f)
                    lineTo(px + picketW * 0.5f, h * 0.94f)
                    close()
                },
                color = Color(0xFFA66021)
            )
            drawPath(path, Color(0xFF5D310D), style = Stroke(width = 1.6f, join = StrokeJoin.Round))
        }
    }
}

/**
 * Cute circular unit token preview (Red panda/sheep or Blue panda/sheep) for the left sidebar slots.
 */
@Composable
internal fun SidebarAnimalToken(
    isBlue: Boolean,
    size: Dp,
    ringColor: Color = Color(0xFF7B4A1E),
    dimmed: Boolean = false,
    progressRing: Float? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val r = this.size.minDimension / 2f
            val center = Offset(r, r)
            // Outer dark wooden circle
            drawCircle(
                color = Color(0xFF4D3416).copy(alpha = if (dimmed) 0.55f else 0.92f),
                radius = r * 0.95f,
                center = center
            )
            drawCircle(
                color = ringColor.copy(alpha = if (dimmed) 0.5f else 1f),
                radius = r * 0.92f,
                center = center,
                style = Stroke(width = r * 0.14f)
            )
            if (progressRing != null) {
                drawArc(
                    color = PureWhite,
                    startAngle = -90f,
                    sweepAngle = 360f * progressRing.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(r * 0.08f, r * 0.08f),
                    size = Size(r * 1.84f, r * 1.84f),
                    style = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
                )
            }
            // Cute face inside slot
            val headR = r * 0.50f
            val accent = if (isBlue) Color(0xFF29B6F6) else Color(0xFFD32F2F)
            val accentDark = if (isBlue) Color(0xFF0277BD) else Color(0xFF9A1818)
            val alpha = if (dimmed) 0.55f else 1f
            // Ears
            drawCircle(accent.copy(alpha = alpha), radius = headR * 0.36f, center = Offset(center.x - headR * 0.72f, center.y - headR * 0.56f))
            drawCircle(accent.copy(alpha = alpha), radius = headR * 0.36f, center = Offset(center.x + headR * 0.72f, center.y - headR * 0.56f))
            // Fluffy white head
            drawOval(
                color = PureWhite.copy(alpha = alpha),
                topLeft = Offset(center.x - headR, center.y - headR * 0.78f),
                size = Size(headR * 2f, headR * 1.62f)
            )
            // Cheek/eye patches
            drawOval(
                color = accentDark.copy(alpha = alpha),
                topLeft = Offset(center.x - headR * 0.68f, center.y - headR * 0.25f),
                size = Size(headR * 0.48f, headR * 0.56f)
            )
            drawOval(
                color = accentDark.copy(alpha = alpha),
                topLeft = Offset(center.x + headR * 0.20f, center.y - headR * 0.25f),
                size = Size(headR * 0.48f, headR * 0.56f)
            )
            // Eyes
            drawCircle(PureWhite.copy(alpha = alpha), radius = headR * 0.13f, center = Offset(center.x - headR * 0.42f, center.y))
            drawCircle(PureWhite.copy(alpha = alpha), radius = headR * 0.13f, center = Offset(center.x + headR * 0.42f, center.y))
            drawCircle(Color(0xFF1F1612).copy(alpha = alpha), radius = headR * 0.08f, center = Offset(center.x - headR * 0.42f, center.y))
            drawCircle(Color(0xFF1F1612).copy(alpha = alpha), radius = headR * 0.08f, center = Offset(center.x + headR * 0.42f, center.y))
            // Nose
            drawOval(
                color = accentDark.copy(alpha = alpha),
                topLeft = Offset(center.x - headR * 0.18f, center.y + headR * 0.22f),
                size = Size(headR * 0.36f, headR * 0.22f)
            )
        }
    }
}

/**
 * Winged Charge / Frozen / Magic power button matching the video's exact left-edge badge style.
 */
@Composable
internal fun SheepWingedPowerButton(
    label: String,
    emoji: String,
    circleColor: Color,
    active: Boolean,
    cooldownSec: Int,
    testTagLabel: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Cute white cartoon wings behind power circle
                Canvas(modifier = Modifier.size(width = 62.dp, height = 28.dp)) {
                    val w = size.width
                    val h = size.height
                    val leftWing = Path().apply {
                        moveTo(w * 0.32f, h * 0.42f)
                        quadraticTo(w * 0.02f, h * 0.12f, w * 0.04f, h * 0.56f)
                        quadraticTo(w * 0.12f, h * 0.88f, w * 0.34f, h * 0.68f)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(w * 0.68f, h * 0.42f)
                        quadraticTo(w * 0.98f, h * 0.12f, w * 0.96f, h * 0.56f)
                        quadraticTo(w * 0.88f, h * 0.88f, w * 0.66f, h * 0.68f)
                        close()
                    }
                    drawPath(leftWing, PureWhite)
                    drawPath(leftWing, Color(0xFF263238), style = Stroke(1.4f, join = StrokeJoin.Round))
                    drawPath(rightWing, PureWhite)
                    drawPath(rightWing, Color(0xFF263238), style = Stroke(1.4f, join = StrokeJoin.Round))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFFFFD54F) else circleColor)
                        .border(2.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (cooldownSec > 0 && !active) "${cooldownSec}s" else emoji,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = PureWhite
                    )
                }
            }
            Box(
                modifier = Modifier
                    .offset(y = (-5).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xD91A2A20))
                    .border(1.dp, if (active) Color(0xFFFFEB3B) else Color(0x55FFFFFF), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = label,
                    color = if (active) Color(0xFFFFEB3B) else PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Draws the 5 vertical lush meadow lanes with wavy turf dividers and grass tufts.
 */
internal fun DrawScope.drawGrassFieldBackground(laneCount: Int = 5) {
    val w = size.width
    val h = size.height
    val laneW = w / laneCount.toFloat()

    for (i in 0 until laneCount) {
        val x = i * laneW
        drawRect(
            color = if (i % 2 == 0) Color(0xFF7BC734) else Color(0xFF72BC2E),
            topLeft = Offset(x, 0f),
            size = Size(laneW, h)
        )
        // Little scattered grass tufts inside lane
        val tuftColor = Color(0xFF60A722)
        for (row in 0..7) {
            val ty = h * (0.08f + row * 0.12f) + ((i * 23) % 17)
            val tx = x + laneW * (0.28f + ((row * 37 + i * 19) % 45) / 100f)
            drawLine(tuftColor, Offset(tx - 4f, ty - 5f), Offset(tx, ty + 2f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(tuftColor, Offset(tx + 4f, ty - 5f), Offset(tx, ty + 2f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }

    // Wavy scalloped dark green lane borders matching the video
    val borderColor = Color(0xFF4B8E1C)
    val borderHighlight = Color(0xFF5FA625)
    for (i in 1 until laneCount) {
        val bx = i * laneW
        val step = 16f
        var y = 0f
        var toggle = false
        while (y < h) {
            val r = if (toggle) 5.5f else 4.2f
            drawCircle(borderColor, radius = r, center = Offset(bx, y))
            drawCircle(borderHighlight, radius = r * 0.55f, center = Offset(bx - 1f, y))
            y += step
            toggle = !toggle
        }
    }
}

/**
 * Draws the ice-boulder Frozen lane overlay exactly like the video's Frozen skill!
 */
internal fun DrawScope.drawFrozenLaneEffect(lane: Int, laneCount: Int, phase: Float) {
    if (lane !in 0 until laneCount) return
    val laneW = size.width / laneCount.toFloat()
    val x0 = lane * laneW
    val h = size.height

    // Frosty glow strip
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0x0081D4FA), Color(0xCCBBDEFB), Color(0xEEFFFFFF), Color(0xCCBBDEFB), Color(0x0081D4FA)),
            startX = x0,
            endX = x0 + laneW
        ),
        topLeft = Offset(x0, 0f),
        size = Size(laneW, h)
    )

    // Stack of 7 faceted 3D ice boulders down the lane
    val blocks = 7
    for (b in 0 until blocks) {
        val frac = ((b.toFloat() / blocks) + phase * 0.08f) % 1f
        val cy = h * (0.08f + frac * 0.84f)
        val cx = x0 + laneW * 0.5f
        val br = laneW * (if (b == blocks - 1) 0.52f else 0.38f)

        // Outer ice hexagon/octagonal gem
        val hex = Path().apply {
            moveTo(cx, cy - br * 0.92f)
            lineTo(cx + br * 0.78f, cy - br * 0.48f)
            lineTo(cx + br * 0.86f, cy + br * 0.38f)
            lineTo(cx, cy + br * 0.92f)
            lineTo(cx - br * 0.86f, cy + br * 0.38f)
            lineTo(cx - br * 0.78f, cy - br * 0.48f)
            close()
        }
        drawPath(
            hex,
            Brush.linearGradient(
                colors = listOf(Color(0xFFD6EEFF), Color(0xFF7CB6EE), Color(0xFF4F87CA)),
                start = Offset(cx - br, cy - br),
                end = Offset(cx + br, cy + br)
            )
        )
        drawPath(hex, Color(0xFF3E6BA8).copy(alpha = 0.65f), style = Stroke(2.2f, join = StrokeJoin.Round))
        // Glossy ice highlight facet
        drawOval(
            color = PureWhite.copy(alpha = 0.55f),
            topLeft = Offset(cx - br * 0.42f, cy - br * 0.62f),
            size = Size(br * 0.54f, br * 0.34f)
        )
    }
}

/**
 * Draws a cute, lively animated top-down Sheep/Panda unit (Red team running down, Blue team running up)
 * matching the exact adorable proportions and silhouettes in the user's video!
 */
internal fun DrawScope.drawArenaAnimalUnit(
    unit: ArenaUnit,
    laneCount: Int,
    chargeActive: Boolean,
    magicActive: Boolean,
    animTimeSec: Float
) {
    val laneW = size.width / laneCount.toFloat()
    val cx = unit.lane * laneW + laneW * 0.5f
    val cy = unit.y * size.height

    val sizeScale = when (unit.sizeTier) {
        2 -> 1.24f
        1 -> 1.00f
        else -> 0.80f
    } * (if (unit.isBlue && magicActive) 1.15f else 1.0f)

    val r = (laneW * 0.32f) * sizeScale
    val waddle = sin(animTimeSec * (if (unit.isBlue && chargeActive) 18f else 12f) + unit.phase)
    val bobY = abs(waddle) * r * 0.14f

    val accent = if (unit.isBlue) Color(0xFF1E9AE8) else Color(0xFFD52323)
    val accentDark = if (unit.isBlue) Color(0xFF0A5CA0) else Color(0xFF8C1111)
    val woolColor = if (unit.isBlue) Color(0xFFF6FBFF) else Color(0xFFFFFAFA)
    val woolShade = if (unit.isBlue) Color(0xFFD4ECFA) else Color(0xFFEED9D9)

    // Soft ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(cx - r * 0.85f, cy + r * 0.50f),
        size = Size(r * 1.70f, r * 0.50f)
    )

    // Golden aura if Charge or Magic is boosting Blue units
    if (unit.isBlue && (chargeActive || magicActive)) {
        drawCircle(
            color = (if (magicActive) Color(0xFFFFD54F) else Color(0xFF00E5FF)).copy(alpha = 0.32f),
            radius = r * 1.25f,
            center = Offset(cx, cy - bobY)
        )
    }

    val bodyY = cy - bobY

    // Animated waddling front & back feet
    val legShift = waddle * r * 0.22f
    drawOval(
        color = accentDark,
        topLeft = Offset(cx - r * 0.68f, bodyY + r * 0.35f + legShift),
        size = Size(r * 0.36f, r * 0.44f)
    )
    drawOval(
        color = accentDark,
        topLeft = Offset(cx + r * 0.32f, bodyY + r * 0.35f - legShift),
        size = Size(r * 0.36f, r * 0.44f)
    )
    drawOval(
        color = accentDark,
        topLeft = Offset(cx - r * 0.64f, bodyY - r * 0.62f - legShift),
        size = Size(r * 0.34f, r * 0.40f)
    )
    drawOval(
        color = accentDark,
        topLeft = Offset(cx + r * 0.30f, bodyY - r * 0.62f + legShift),
        size = Size(r * 0.34f, r * 0.40f)
    )

    // Fluffy cloud wool body
    drawOval(
        color = woolShade,
        topLeft = Offset(cx - r * 0.90f, bodyY - r * 0.78f),
        size = Size(r * 1.80f, r * 1.56f)
    )
    drawOval(
        color = woolColor,
        topLeft = Offset(cx - r * 0.84f, bodyY - r * 0.82f),
        size = Size(r * 1.68f, r * 1.38f)
    )
    drawOval(
        color = Color(0xFF2B1C12).copy(alpha = 0.35f),
        topLeft = Offset(cx - r * 0.90f, bodyY - r * 0.82f),
        size = Size(r * 1.80f, r * 1.58f),
        style = Stroke(width = 1.6f)
    )

    if (!unit.isBlue) {
        // RED TEAM (running DOWN toward viewer): Cute face looking forward/down!
        val headY = bodyY + r * 0.14f
        // Red rounded ears
        drawCircle(accent, radius = r * 0.30f, center = Offset(cx - r * 0.62f, headY - r * 0.56f))
        drawCircle(accent, radius = r * 0.30f, center = Offset(cx + r * 0.62f, headY - r * 0.56f))
        // White head dome
        drawOval(
            color = PureWhite,
            topLeft = Offset(cx - r * 0.72f, headY - r * 0.64f),
            size = Size(r * 1.44f, r * 1.24f)
        )
        drawOval(
            color = accentDark.copy(alpha = 0.4f),
            topLeft = Offset(cx - r * 0.72f, headY - r * 0.64f),
            size = Size(r * 1.44f, r * 1.24f),
            style = Stroke(1.5f)
        )
        // Red panda eye patches
        drawOval(accent, topLeft = Offset(cx - r * 0.54f, headY - r * 0.22f), size = Size(r * 0.40f, r * 0.46f))
        drawOval(accent, topLeft = Offset(cx + r * 0.14f, headY - r * 0.22f), size = Size(r * 0.40f, r * 0.46f))
        // Bright cute eyes
        drawCircle(Color(0xFF1F1612), radius = r * 0.12f, center = Offset(cx - r * 0.34f, headY + r * 0.02f))
        drawCircle(Color(0xFF1F1612), radius = r * 0.12f, center = Offset(cx + r * 0.34f, headY + r * 0.02f))
        drawCircle(PureWhite, radius = r * 0.045f, center = Offset(cx - r * 0.37f, headY - r * 0.02f))
        drawCircle(PureWhite, radius = r * 0.045f, center = Offset(cx + r * 0.31f, headY - r * 0.02f))
        // Cute nose
        drawOval(accentDark, topLeft = Offset(cx - r * 0.15f, headY + r * 0.24f), size = Size(r * 0.30f, r * 0.18f))
    } else {
        // BLUE TEAM (running UP away from viewer, exact video back-view!):
        // Blue shoulder stripe + cute blue ears at top + round fluffy blue tail at bottom!
        drawOval(
            color = accent,
            topLeft = Offset(cx - r * 0.80f, bodyY - r * 0.18f),
            size = Size(r * 1.60f, r * 0.42f)
        )
        // Ears peeking on top
        drawCircle(accent, radius = r * 0.28f, center = Offset(cx - r * 0.58f, bodyY - r * 0.72f))
        drawCircle(accent, radius = r * 0.28f, center = Offset(cx + r * 0.58f, bodyY - r * 0.72f))
        drawCircle(accentDark, radius = r * 0.14f, center = Offset(cx - r * 0.58f, bodyY - r * 0.72f))
        drawCircle(accentDark, radius = r * 0.14f, center = Offset(cx + r * 0.58f, bodyY - r * 0.72f))
        // White top of head
        drawOval(
            color = PureWhite,
            topLeft = Offset(cx - r * 0.54f, bodyY - r * 0.90f),
            size = Size(r * 1.08f, r * 0.72f)
        )
        // Cute little round tail puff at back
        drawCircle(accentDark, radius = r * 0.22f, center = Offset(cx, bodyY + r * 0.54f))
        drawCircle(PureWhite, radius = r * 0.12f, center = Offset(cx, bodyY + r * 0.52f))
    }
}

/**
 * Draws the head-on lane clash indicator matching the video (`frame_08`, `frame_15`, `frame_38`):
 * Blue & Red clash flags, tug-of-war power bar, and dizzy sleeping sheep icon!
 */
internal fun DrawScope.drawLaneClashEffect(
    clash: LaneClash,
    laneCount: Int,
    animTimeSec: Float
) {
    val laneW = size.width / laneCount.toFloat()
    val cx = clash.lane * laneW + laneW * 0.5f
    val cy = clash.y * size.height
    val pulse = 1f + 0.08f * sin(animTimeSec * 14f)

    // Tug-of-war bar right beside/above clash
    val barW = laneW * 0.68f
    val barH = 9f
    val barLeft = cx - barW * 0.5f
    val barTop = cy - laneW * 0.42f
    val total = (clash.redForce + clash.blueForce).coerceAtLeast(1f)
    val blueFrac = (clash.blueForce / total).coerceIn(0.15f, 0.85f)

    drawRoundRect(
        color = Color(0xFF1A237E).copy(alpha = 0.75f),
        topLeft = Offset(barLeft - 2f, barTop - 2f),
        size = Size(barW + 4f, barH + 4f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF29B6F6),
        topLeft = Offset(barLeft, barTop),
        size = Size(barW * blueFrac, barH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFEF5350),
        topLeft = Offset(barLeft + barW * blueFrac, barTop),
        size = Size(barW * (1f - blueFrac), barH),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Left Blue Flag + Right Red Flag
    val flagR = laneW * 0.24f * pulse
    // Blue flag
    drawLine(Color(0xFF5D4037), Offset(cx - flagR * 1.1f, cy + 10f), Offset(cx - flagR * 1.35f, cy - 18f), strokeWidth = 3f)
    val bFlag = Path().apply {
        moveTo(cx - flagR * 1.35f, cy - 18f)
        lineTo(cx - flagR * 2.15f, cy - 13f)
        lineTo(cx - flagR * 1.35f, cy - 5f)
        close()
    }
    drawPath(bFlag, Color(0xFF29B6F6))

    // Red flag
    drawLine(Color(0xFF5D4037), Offset(cx + flagR * 1.1f, cy + 10f), Offset(cx + flagR * 1.35f, cy - 18f), strokeWidth = 3f)
    val rFlag = Path().apply {
        moveTo(cx + flagR * 1.35f, cy - 18f)
        lineTo(cx + flagR * 2.15f, cy - 13f)
        lineTo(cx + flagR * 1.35f, cy - 5f)
        close()
    }
    drawPath(rFlag, Color(0xFFEF5350))

    // Center clash burst star
    drawCircle(
        color = Color(0xFFFFEE58).copy(alpha = 0.85f),
        radius = flagR * 0.58f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFFFF7043),
        radius = flagR * 0.36f,
        center = Offset(cx, cy)
    )
}
