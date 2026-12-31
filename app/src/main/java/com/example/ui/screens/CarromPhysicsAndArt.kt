package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

internal enum class PuckKind(val points: Int) {
    WHITE(10),
    BLACK(10),
    QUEEN(50),
    STRIKER(0)
}

internal data class CarromPuck(
    val id: Int,
    val kind: PuckKind,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float = 0.032f,
    var pocketed: Boolean = false
)

internal const val BOARD_MIN = 0.075f
internal const val BOARD_MAX = 0.925f
internal const val POCKET_RADIUS = 0.056f
internal val CARROM_POCKETS = listOf(
    Offset(BOARD_MIN + 0.016f, BOARD_MIN + 0.016f),
    Offset(BOARD_MAX - 0.016f, BOARD_MIN + 0.016f),
    Offset(BOARD_MIN + 0.016f, BOARD_MAX - 0.016f),
    Offset(BOARD_MAX - 0.016f, BOARD_MAX - 0.016f)
)
internal const val PLAYER_BASELINE_Y = 0.79f
internal const val BOT_BASELINE_Y = 0.21f

internal fun createInitialCarromPucks(): MutableList<CarromPuck> {
    val list = mutableListOf<CarromPuck>()
    var id = 1
    // Red Queen dead-center
    list.add(CarromPuck(id++, PuckKind.QUEEN, 0.50f, 0.50f, radius = 0.033f))
    // Alternating ring of black & white carrom men
    val ring1 = 0.072f
    for (i in 0 until 6) {
        val a = i * (2.0 * PI / 6.0)
        val kind = if (i % 2 == 0) PuckKind.WHITE else PuckKind.BLACK
        list.add(
            CarromPuck(
                id = id++,
                kind = kind,
                x = 0.50f + (cos(a) * ring1).toFloat(),
                y = 0.50f + (sin(a) * ring1).toFloat(),
                radius = 0.031f
            )
        )
    }
    // Outer ring
    val ring2 = 0.14f
    for (i in 0 until 6) {
        val a = i * (2.0 * PI / 6.0) + PI / 6.0
        val kind = if (i % 2 == 0) PuckKind.BLACK else PuckKind.WHITE
        list.add(
            CarromPuck(
                id = id++,
                kind = kind,
                x = 0.50f + (cos(a) * ring2).toFloat(),
                y = 0.50f + (sin(a) * ring2).toFloat(),
                radius = 0.031f
            )
        )
    }
    // Ivory red-flower Striker on bottom baseline
    list.add(CarromPuck(id = 999, kind = PuckKind.STRIKER, x = 0.50f, y = PLAYER_BASELINE_Y, radius = 0.041f))
    return list
}

internal fun anyPuckMoving(pucks: List<CarromPuck>): Boolean =
    pucks.any { !it.pocketed && hypot(it.vx, it.vy) > 0.028f }

internal fun stepCarromPhysics(
    pucks: List<CarromPuck>,
    dt: Float,
    onPocketed: (CarromPuck) -> Unit
) {
    val friction = (1f - 1.95f * dt).coerceIn(0.80f, 0.99f)
    for (p in pucks) {
        if (p.pocketed) continue
        p.x += p.vx * dt
        p.y += p.vy * dt
        p.vx *= friction
        p.vy *= friction
        if (hypot(p.vx, p.vy) < 0.020f) {
            p.vx = 0f
            p.vy = 0f
        }
        val minX = BOARD_MIN + p.radius
        val maxX = BOARD_MAX - p.radius
        val minY = BOARD_MIN + p.radius
        val maxY = BOARD_MAX - p.radius
        if (p.x < minX) { p.x = minX; p.vx = -p.vx * 0.80f }
        if (p.x > maxX) { p.x = maxX; p.vx = -p.vx * 0.80f }
        if (p.y < minY) { p.y = minY; p.vy = -p.vy * 0.80f }
        if (p.y > maxY) { p.y = maxY; p.vy = -p.vy * 0.80f }
    }
    for (i in pucks.indices) {
        val a = pucks[i]
        if (a.pocketed) continue
        for (j in i + 1 until pucks.size) {
            val b = pucks[j]
            if (b.pocketed) continue
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = sqrt(dx * dx + dy * dy)
            val minDist = a.radius + b.radius
            if (dist > 0.0001f && dist < minDist) {
                val nx = dx / dist
                val ny = dy / dist
                val overlap = (minDist - dist) * 0.5f
                a.x -= nx * overlap
                a.y -= ny * overlap
                b.x += nx * overlap
                b.y += ny * overlap
                val rvx = b.vx - a.vx
                val rvy = b.vy - a.vy
                val velAlongNormal = rvx * nx + rvy * ny
                if (velAlongNormal < 0f) {
                    val imp = -(1f + 0.88f) * velAlongNormal * 0.5f
                    a.vx -= imp * nx
                    a.vy -= imp * ny
                    b.vx += imp * nx
                    b.vy += imp * ny
                }
            }
        }
    }
    for (p in pucks) {
        if (p.pocketed) continue
        for (pkt in CARROM_POCKETS) {
            if (hypot(p.x - pkt.x, p.y - pkt.y) < POCKET_RADIUS) {
                p.pocketed = true
                p.vx = 0f
                p.vy = 0f
                onPocketed(p)
                break
            }
        }
    }
}

/**
 * Bright vibrant sky-blue & cyan comic halftone background matching the uploaded
 * Google Play screenshot with halftone dots on top-left and cyan firework bursts!
 */
@Composable
internal fun CarromStarryBackground(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "carrom_sky")
    val spark by inf.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "spark"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width; val h = size.height

        // Bright tropical cyan-blue gradient matching screenshot!
        drawRect(
            Brush.linearGradient(
                colors = listOf(Color(0xFF0091EA), Color(0xFF29B6F6), Color(0xFF81D4FA), Color(0xFF00B8D4)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Comic halftone blue polka-dot grid in top-left corner
        val step = w * 0.052f
        for (row in 0..8) {
            for (col in 0..9) {
                val dist = row + col
                if (dist > 10) continue
                val r = ((11 - dist) / 11f) * (step * 0.36f)
                drawCircle(
                    color = Color(0xFF4FC3F7).copy(alpha = 0.52f),
                    radius = r,
                    center = Offset(col * step + step * 0.4f, row * step + step * 0.3f)
                )
            }
        }

        // Delicate cyan firework starbursts on left & right sides
        drawCyanBurst(Offset(w * 0.02f, h * 0.33f), w * 0.16f, spark * 0.55f)
        drawCyanBurst(Offset(w * 0.96f, h * 0.28f), w * 0.20f, spark * 0.52f)
        drawCyanBurst(Offset(w * 0.93f, h * 0.72f), w * 0.14f, spark * 0.45f)

        // Subtle glowing white lens bokeh dots
        val bokeh = listOf(
            0.90f to 0.08f to 6f,
            0.14f to 0.44f to 9f,
            0.06f to 0.53f to 16f,
            0.88f to 0.16f to 5f,
            0.26f to 0.10f to 4f
        )
        bokeh.forEach { (pos, rad) ->
            drawCircle(Color.White.copy(alpha = spark * 0.65f), rad, Offset(w * pos.first, h * pos.second))
        }
    }
}

private fun DrawScope.drawCyanBurst(center: Offset, radius: Float, alpha: Float) {
    val rays = 14
    for (i in 0 until rays) {
        val a = (2.0 * PI * i) / rays
        val start = Offset(center.x + (cos(a) * radius * 0.22f).toFloat(), center.y + (sin(a) * radius * 0.22f).toFloat())
        val end = Offset(center.x + (cos(a) * radius).toFloat(), center.y + (sin(a) * radius).toFloat())
        drawLine(Color(0xFFE0F7FA).copy(alpha = alpha), start, end, strokeWidth = 4f, cap = StrokeCap.Round)
    }
}

/**
 * Exact warm tan-brown Carrom Board matching the screenshot:
 * - Rich brown wooden corners with bright orange pocket rims
 * - Smooth caramel-tan wood deck with orange inner corner circles & baselines
 * - Subtle bold white-gold italic CARROM + lightning swoosh + red center ring when idle
 * - Crisp playable black/white carrom men, red Queen, ornate flower Striker
 * - Two tilted floating 3D pucks (white left, black right!)
 */
@Composable
internal fun CarromBoardCanvas(
    pucks: List<CarromPuck>,
    textMeasurer: TextMeasurer,
    aimStart: Offset?,
    aimCurrent: Offset?,
    showHeroLogo: Boolean,
    floatingPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f
        fun px(nx: Float) = ox + nx * s
        fun py(ny: Float) = oy + ny * s

        // Outer mahogany rounded frame with subtle warm rim
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4E2311), Color(0xFF2F1207))),
            topLeft = Offset(ox - 4f, oy - 4f),
            size = Size(s + 8f, s + 8f),
            cornerRadius = CornerRadius(s * 0.065f, s * 0.065f)
        )

        // Bright orange corner L-trim wrapping the 4 pockets (just like screenshot!)
        CARROM_POCKETS.forEach { pkt ->
            val pc = Offset(px(pkt.x), py(pkt.y))
            drawCircle(Color(0xFFFF6D00), s * (POCKET_RADIUS + 0.020f), pc)
        }

        // Smooth warm caramel-tan wood deck
        val innerMin = BOARD_MIN * s
        val innerSize = (BOARD_MAX - BOARD_MIN) * s
        drawRoundRect(
            brush = Brush.radialGradient(
                listOf(Color(0xFFE7BD91), Color(0xFFD2A171), Color(0xFFB77F4D)),
                center = Offset(px(0.5f), py(0.5f)),
                radius = innerSize * 0.80f
            ),
            topLeft = Offset(ox + innerMin, oy + innerMin),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(s * 0.025f, s * 0.025f)
        )

        // Subtle inner board square hairline
        drawRoundRect(
            color = Color(0xFF6D3B1D).copy(alpha = 0.55f),
            topLeft = Offset(px(BOARD_MIN + 0.01f), py(BOARD_MIN + 0.01f)),
            size = Size((BOARD_MAX - BOARD_MIN - 0.02f) * s, (BOARD_MAX - BOARD_MIN - 0.02f) * s),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f),
            style = Stroke(width = 2.5f)
        )

        // 4 Black corner pockets
        CARROM_POCKETS.forEach { pkt ->
            val pc = Offset(px(pkt.x), py(pkt.y))
            drawCircle(Color(0xFF0A0A0A), s * POCKET_RADIUS, pc)
            drawCircle(Color(0xFF3E2723), s * POCKET_RADIUS, pc, style = Stroke(width = 2f))
        }

        // Corner diagonal arrow guides
        val diagPairs = listOf(
            Offset(0.17f, 0.17f) to Offset(0.36f, 0.36f),
            Offset(0.83f, 0.17f) to Offset(0.64f, 0.36f),
            Offset(0.17f, 0.83f) to Offset(0.36f, 0.64f),
            Offset(0.83f, 0.83f) to Offset(0.64f, 0.64f)
        )
        diagPairs.forEach { (a, b) ->
            drawLine(Color(0xFF5D3014).copy(alpha = 0.55f), Offset(px(a.x), py(a.y)), Offset(px(b.x), py(b.y)), strokeWidth = 2.5f)
        }

        // Bottom & Top baseline tracks with solid orange end circles (matching screenshot!)
        listOf(PLAYER_BASELINE_Y, BOT_BASELINE_Y).forEach { by ->
            val th = 0.045f * s
            drawRoundRect(
                color = Color(0xFF5D3014).copy(alpha = 0.62f),
                topLeft = Offset(px(0.21f), py(by) - th / 2f),
                size = Size(0.58f * s, th),
                cornerRadius = CornerRadius(th / 2f, th / 2f),
                style = Stroke(width = 2.2f)
            )
            drawCircle(Color(0xFFD97706), 0.024f * s, Offset(px(0.21f), py(by)))
            drawCircle(Color(0xFF6D3B1D), 0.024f * s, Offset(px(0.21f), py(by)), style = Stroke(width = 1.8f))
            drawCircle(Color(0xFFD97706), 0.024f * s, Offset(px(0.79f), py(by)))
            drawCircle(Color(0xFF6D3B1D), 0.024f * s, Offset(px(0.79f), py(by)), style = Stroke(width = 1.8f))
        }

        // Side vertical baseline tracks for authentic 4-sided Carrom board look
        listOf(0.21f, 0.79f).forEach { bx ->
            val tw = 0.042f * s
            drawRoundRect(
                color = Color(0xFF5D3014).copy(alpha = 0.45f),
                topLeft = Offset(px(bx) - tw / 2f, py(0.24f)),
                size = Size(tw, 0.52f * s),
                cornerRadius = CornerRadius(tw / 2f, tw / 2f),
                style = Stroke(width = 2f)
            )
        }

        // Dramatic Center Red Ring
        drawCircle(Color(0xFFDC2626).copy(alpha = if (showHeroLogo) 0.90f else 0.55f), s * 0.145f, Offset(px(0.5f), py(0.5f)), style = Stroke(width = if (showHeroLogo) 10f else 4f))
        drawCircle(Color(0xFFF59E0B).copy(alpha = 0.65f), s * 0.115f, Offset(px(0.5f), py(0.5f)), style = Stroke(width = 2.5f))

        // White-gold italic "CARROM" hero splash emblem across center (fades softly once shooting starts!)
        if (showHeroLogo) {
            drawLine(
                color = Color(0xFFFACC15).copy(alpha = 0.9f),
                start = Offset(px(0.06f), py(0.54f)),
                end = Offset(px(0.94f), py(0.46f)),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            rotate(degrees = -5f, pivot = Offset(px(0.5f), py(0.49f))) {
                val style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF59D), Color(0xFFF59E0B))),
                    fontSize = (s * 0.105f / density).sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.sp
                )
                val m = textMeasurer.measure("CARROM", style = style)
                drawText(m, topLeft = Offset(px(0.5f) - m.size.width / 2f + 2f, py(0.32f) - m.size.height / 2f + 3f), alpha = 0.85f)
            }
        }

        // Aim slingshot dotted guide line
        val striker = pucks.firstOrNull { it.kind == PuckKind.STRIKER && !it.pocketed }
        if (striker != null && aimStart != null && aimCurrent != null) {
            val dx = aimStart.x - aimCurrent.x
            val dy = aimStart.y - aimCurrent.y
            val mag = hypot(dx, dy).coerceAtMost(s * 0.36f)
            if (mag > 8f) {
                val ux = dx / hypot(dx, dy)
                val uy = dy / hypot(dx, dy)
                val sx = px(striker.x)
                val sy = py(striker.y)
                drawLine(
                    color = Color.White.copy(alpha = 0.95f),
                    start = Offset(sx, sy),
                    end = Offset(sx + ux * mag * 2f, sy + uy * mag * 2f),
                    strokeWidth = 5.5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
                drawCircle(Color(0xFFFDE047), s * striker.radius + 7f, Offset(sx, sy), style = Stroke(width = 3.5f))
            }
        }

        // Playable Carrom Men, Queen, and ornate Striker
        pucks.forEach { p ->
            if (p.pocketed) return@forEach
            val c = Offset(px(p.x), py(p.y))
            val r = p.radius * s
            drawCircle(Color.Black.copy(alpha = 0.28f), r, Offset(c.x + 2f, c.y + 3f))
            when (p.kind) {
                PuckKind.WHITE -> {
                    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFE7D6BE)), c, r), r, c)
                    drawCircle(Color(0xFF92400E), r, c, style = Stroke(width = 1.6f))
                    drawCircle(Color(0xFFC29B61), r * 0.56f, c, style = Stroke(width = 1.4f))
                }
                PuckKind.BLACK -> {
                    drawCircle(Brush.radialGradient(listOf(Color(0xFF4B5563), Color(0xFF111827)), c, r), r, c)
                    drawCircle(Color.Black, r, c, style = Stroke(width = 1.6f))
                    drawCircle(Color(0xFF9CA3AF), r * 0.56f, c, style = Stroke(width = 1.4f))
                }
                PuckKind.QUEEN -> {
                    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFDC2626), Color(0xFF7F1D1D)), c, r), r, c)
                    drawCircle(Color(0xFFFDE047), r, c, style = Stroke(width = 2.2f))
                    drawCircle(Color(0xFFFDE047), r * 0.52f, c, style = Stroke(width = 1.8f))
                }
                PuckKind.STRIKER -> {
                    // Ornate ivory striker with glowing gold rim & red star-petal ring matching screenshot!
                    drawCircle(Color(0xFFFACC15), r + 3f, c)
                    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFFF8E1), Color(0xFFE2E8F0)), c, r), r, c)
                    drawCircle(Color(0xFFDC2626), r * 0.72f, c, style = Stroke(width = 2.2f))
                    for (k in 0 until 8) {
                        val a = k * PI / 4.0
                        drawCircle(Color(0xFFDC2626), r * 0.14f, Offset(c.x + (cos(a) * r * 0.36f).toFloat(), c.y + (sin(a) * r * 0.36f).toFloat()))
                    }
                    drawCircle(Color(0xFFF59E0B), r * 0.18f, c)
                }
            }
        }

        // Two dramatic flying 3D pucks overlapping left & right sides (white left, black right!)
        val floatY = sin(floatingPhase * 2f * PI.toFloat()) * 7f
        val leftFly = Offset(ox - 10f, oy + s * 0.25f + floatY)
        rotate(-18f, leftFly) {
            drawOval(Color.Black.copy(alpha = 0.22f), Offset(leftFly.x - 16f, leftFly.y - 8f), Size(32f, 22f))
            drawOval(Brush.verticalGradient(listOf(Color.White, Color(0xFFD6D3D1))), Offset(leftFly.x - 17f, leftFly.y - 12f), Size(34f, 24f))
            drawOval(Color(0xFF78716C), Offset(leftFly.x - 12f, leftFly.y - 8f), Size(24f, 16f), style = Stroke(width = 1.6f))
        }
        val rightFly = Offset(ox + s + 8f, oy + s * 0.76f - floatY)
        rotate(16f, rightFly) {
            drawOval(Color.Black.copy(alpha = 0.28f), Offset(rightFly.x - 16f, rightFly.y - 8f), Size(32f, 22f))
            drawOval(Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF0F172A))), Offset(rightFly.x - 17f, rightFly.y - 12f), Size(34f, 24f))
            drawOval(Color(0xFF94A3B8), Offset(rightFly.x - 12f, rightFly.y - 8f), Size(24f, 16f), style = Stroke(width = 1.6f))
        }
    }
}
