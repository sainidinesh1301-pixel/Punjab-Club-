package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class AnimalTileKind(
    val label: String,
    val bgTop: Color,
    val bgBottom: Color,
    val rimColor: Color
) {
    DOG("कुत्ता", Color(0xFFFFCA28), Color(0xFFF59E0B), Color(0xFFFFF3C4)),      // Yellow-Gold
    PANDA("पांडा", Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFFBFDBFE)),    // Blue
    LION("शेर", Color(0xFFFF9800), Color(0xFFE65100), Color(0xFFFFE0B2)),       // Amber-Yellow
    DOLPHIN("डॉल्फिन", Color(0xFF29B6F6), Color(0xFF0277BD), Color(0xFFB3E5FC)), // Sky Blue
    SHEEP("भेड़", Color(0xFF4ADE80), Color(0xFF15803D), Color(0xFFBBF7D0)),     // Green
    RABBIT("खरगोश", Color(0xFF7986CB), Color(0xFF3949AB), Color(0xFFC5CAE9)),   // Blue-Purple
    CAT("बिल्ली", Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFFECACA)),     // Red
    GOAT("बकरी", Color(0xFF22C55E), Color(0xFF166534), Color(0xFFBBF7D0)),      // Green
    WILD("वाइल्ड", Color(0xFFFFE082), Color(0xFF6A1B9A), Color(0xFFFFF59D))     // Glowing Rainbow WILD
}

/**
 * Full-screen twilight night sky with purple mountain silhouette, glowing horizon
 * aura, stars, and animated fireworks matching the Hago Animal Pop video.
 */
@Composable
internal fun AnimalPopNightBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "sky_fx")
    val fwPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "fwPhase"
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep twilight sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF14072A),
                    0.35f to Color(0xFF281154),
                    0.68f to Color(0xFF3F1D6E),
                    0.85f to Color(0xFF25124B),
                    1.0f to Color(0xFF13092D)
                )
            )
        )

        // Subtle center stage radial glow behind the 6x6 board
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4F46E5).copy(alpha = 0.36f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.49f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, h * 0.49f)
        )

        // Distant stars
        val stars = listOf(
            0.08f to 0.08f, 0.22f to 0.05f, 0.41f to 0.11f, 0.67f to 0.06f, 0.85f to 0.09f,
            0.12f to 0.18f, 0.91f to 0.17f, 0.06f to 0.34f, 0.95f to 0.31f, 0.18f to 0.76f,
            0.78f to 0.72f, 0.52f to 0.14f, 0.33f to 0.22f, 0.74f to 0.21f
        )
        stars.forEachIndexed { idx, (sx, sy) ->
            val alpha = if (idx % 2 == 0) twinkle else 1.3f - twinkle
            drawCircle(
                color = Color(0xFFFFF5C2).copy(alpha = alpha.coerceIn(0.2f, 0.95f)),
                radius = if (idx % 3 == 0) 3.2f else 2f,
                center = Offset(w * sx, h * sy)
            )
        }

        // Animated firework burst (left horizon)
        drawFirework(
            center = Offset(w * 0.14f, h * 0.71f),
            radius = w * (0.04f + 0.09f * fwPhase),
            alpha = (1f - fwPhase).coerceIn(0f, 1f) * 0.85f,
            colorA = Color(0xFFFFC107),
            colorB = Color(0xFFFF4081)
        )

        // Animated firework burst (right sky, offset phase)
        val p2 = (fwPhase + 0.48f) % 1f
        drawFirework(
            center = Offset(w * 0.87f, h * 0.74f),
            radius = w * (0.03f + 0.08f * p2),
            alpha = (1f - p2).coerceIn(0f, 1f) * 0.8f,
            colorA = Color(0xFF38BDF8),
            colorB = Color(0xFFFDE047)
        )

        // Warm sunset pink-purple hill glow near bottom
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFF7B1FA2).copy(alpha = 0.22f), Color.Transparent),
                startY = h * 0.72f,
                endY = h * 0.88f
            ),
            topLeft = Offset(0f, h * 0.72f),
            size = Size(w, h * 0.16f)
        )

        // Back mountain silhouette
        val hillPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.82f)
            lineTo(w * 0.16f, h * 0.77f)
            lineTo(w * 0.34f, h * 0.81f)
            lineTo(w * 0.56f, h * 0.76f)
            lineTo(w * 0.78f, h * 0.80f)
            lineTo(w * 0.92f, h * 0.77f)
            lineTo(w, h * 0.82f)
            lineTo(w, h)
            close()
        }
        drawPath(hillPath, color = Color(0xFF1D0B3A))

        // Foreground festival roofline / bushes silhouette
        val forePath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.86f)
            lineTo(w * 0.10f, h * 0.84f)
            lineTo(w * 0.25f, h * 0.87f)
            lineTo(w * 0.48f, h * 0.845f)
            lineTo(w * 0.72f, h * 0.86f)
            lineTo(w * 0.88f, h * 0.835f)
            lineTo(w, h * 0.86f)
            lineTo(w, h)
            close()
        }
        drawPath(forePath, color = Color(0xFF120628))
    }
}

private fun DrawScope.drawFirework(
    center: Offset,
    radius: Float,
    alpha: Float,
    colorA: Color,
    colorB: Color
) {
    if (alpha <= 0.04f) return
    val rays = 14
    for (i in 0 until rays) {
        val angle = (2.0 * PI * i) / rays
        val start = Offset(
            center.x + (cos(angle) * radius * 0.32f).toFloat(),
            center.y + (sin(angle) * radius * 0.32f).toFloat()
        )
        val end = Offset(
            center.x + (cos(angle) * radius).toFloat(),
            center.y + (sin(angle) * radius).toFloat()
        )
        val c = if (i % 2 == 0) colorA else colorB
        drawLine(
            color = c.copy(alpha = alpha),
            start = start,
            end = end,
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 2.6f,
            center = end
        )
    }
}

/** Faceted cyan/blue diamond crystal icon matching Hago's balance & TOTAL WIN jewel. */
@Composable
internal fun CrystalDiamondIcon(
    size: Dp = 20.dp,
    primary: Color = Color(0xFF38BDF8),
    highlight: Color = Color(0xFFE0F2FE),
    deep: Color = Color(0xFF0369A1),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val topLeft = Offset(w * 0.24f, h * 0.14f)
        val topRight = Offset(w * 0.76f, h * 0.14f)
        val midLeft = Offset(w * 0.06f, h * 0.39f)
        val midRight = Offset(w * 0.94f, h * 0.39f)
        val bottom = Offset(w * 0.50f, h * 0.92f)

        val outer = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(bottom.x, bottom.y)
            lineTo(midLeft.x, midLeft.y)
            close()
        }
        drawPath(outer, color = primary)

        val crown = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(midLeft.x, midLeft.y)
            close()
        }
        drawPath(crown, color = highlight.copy(alpha = 0.7f))

        val facetLeft = Path().apply {
            moveTo(midLeft.x, midLeft.y)
            lineTo(w * 0.35f, h * 0.39f)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(facetLeft, color = deep.copy(alpha = 0.65f))

        val facetRight = Path().apply {
            moveTo(midRight.x, midRight.y)
            lineTo(w * 0.65f, h * 0.39f)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(facetRight, color = deep.copy(alpha = 0.45f))

        drawPath(outer, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.06f))
    }
}

/**
 * Cute cartoon animal tile artwork drawn directly with crisp Compose Canvas vectors
 * so every animal closely mirrors Hago's Animal Pop icons (no boxy emoji mismatch).
 */
@Composable
internal fun AnimalArtworkTile(
    kind: AnimalTileKind,
    multiplier: Int?,
    hasChest: Boolean,
    isPopping: Boolean,
    isMatchedGlow: Boolean,
    wildPulse: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .border(
                width = when {
                    isPopping || isMatchedGlow -> 2.5.dp
                    kind == AnimalTileKind.WILD -> 2.dp
                    else -> 1.5.dp
                },
                color = when {
                    isPopping -> Color.White
                    isMatchedGlow -> Color(0xFF7DD3FC)
                    else -> kind.rimColor.copy(alpha = 0.85f)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .background(
                brush = when {
                    isPopping -> Brush.radialGradient(
                        listOf(Color.White, Color(0xFFFFF59D), Color(0xFF38BDF8))
                    )
                    isMatchedGlow -> Brush.verticalGradient(
                        listOf(Color(0xFFE0F2FE), kind.bgTop, kind.bgBottom)
                    )
                    kind == AnimalTileKind.WILD -> Brush.radialGradient(
                        listOf(Color(0xFF4A148C), Color(0xFF2E1065), Color(0xFF1A0B3B))
                    )
                    else -> Brush.verticalGradient(listOf(kind.bgTop, kind.bgBottom))
                },
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (kind == AnimalTileKind.WILD) {
            WildCrestArtwork(wildPulse = wildPulse, modifier = Modifier.fillMaxSize(0.95f))
        } else {
            Canvas(modifier = Modifier.fillMaxSize(0.84f)) {
                // Glossy top arc inside every colored square tile
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isMatchedGlow) 0.45f else 0.2f),
                    topLeft = Offset(0f, -size.height * 0.04f),
                    size = Size(size.width, size.height * 0.42f),
                    cornerRadius = CornerRadius(size.width * 0.2f, size.width * 0.2f)
                )

                when (kind) {
                    AnimalTileKind.LION -> drawLionFace()
                    AnimalTileKind.DOLPHIN -> drawDolphinFace()
                    AnimalTileKind.DOG -> drawDogFace()
                    AnimalTileKind.SHEEP -> drawSheepFace()
                    AnimalTileKind.RABBIT -> drawRabbitFace()
                    AnimalTileKind.PANDA -> drawPandaFace()
                    AnimalTileKind.CAT -> drawCatFace()
                    AnimalTileKind.GOAT -> drawGoatFace()
                    AnimalTileKind.WILD -> Unit
                }
            }
        }

        // Sparkling white star burst flash on popping cells
        if (isPopping) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.56f
                for (i in 0 until 8) {
                    val ang = i * PI / 4.0
                    val end = Offset(c.x + (cos(ang) * r).toFloat(), c.y + (sin(ang) * r).toFloat())
                    drawLine(
                        color = if (i % 2 == 0) Color.White else Color(0xFFFFF176),
                        start = c,
                        end = end,
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(color = Color.White, radius = size.minDimension * 0.22f, center = c)
            }
        }

        // Corner multiplier badge (2x, 3x, 4x) matching video tiles
        if (multiplier != null && multiplier >= 2 && !isPopping) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            if (multiplier >= 3) listOf(Color(0xFFFFD54F), Color(0xFFEF6C00))
                            else listOf(Color(0xFF81C784), Color(0xFF2E7D32))
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .border(0.8.dp, Color.White, RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "${multiplier}x",
                    color = Color.White,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.sp,
                    lineHeight = 9.sp
                )
            }
        }

        // Mini treasure chest icon on special tiles (matching Hago video!)
        if (hasChest && multiplier == null && !isPopping) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .size(13.dp)
                    .background(Color(0xFF6D4C41), RoundedCornerShape(3.dp))
                    .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 5.dp, height = 3.dp)
                        .background(Color(0xFFFFEB3B), RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

@Composable
private fun WildCrestArtwork(wildPulse: Float, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.52f

            // Rainbow feathered peacock petals fanning out behind WILD
            val petalColors = listOf(
                Color(0xFFFF1744),
                Color(0xFFFF9100),
                Color(0xFFFFEA00),
                Color(0xFF00E676),
                Color(0xFF00B0FF),
                Color(0xFFD500F9)
            )
            petalColors.forEachIndexed { idx, color ->
                val angleDeg = -72f + idx * 28.8f
                rotate(degrees = angleDeg, pivot = Offset(cx, cy + h * 0.12f)) {
                    drawOval(
                        color = color,
                        topLeft = Offset(cx - w * 0.11f, h * 0.04f),
                        size = Size(w * 0.22f, h * 0.56f * wildPulse.coerceIn(0.95f, 1.05f))
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = w * 0.045f,
                        center = Offset(cx, h * 0.18f)
                    )
                }
            }

            // Golden crest center badge
            drawCircle(
                color = Color(0xFFFFD54F),
                radius = w * 0.22f,
                center = Offset(cx, cy + h * 0.04f)
            )
            drawCircle(
                color = Color(0xFFFFF8E1),
                radius = w * 0.15f,
                center = Offset(cx, cy + h * 0.04f)
            )
        }

        // Bold crisp WILD label tucked below the crest
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFEE58), Color(0xFFF57F17))),
                    RoundedCornerShape(5.dp)
                )
                .border(1.dp, Color.White, RoundedCornerShape(5.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "WILD",
                color = Color(0xFF3E2723),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawLionFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.52f
    // Mane petals
    for (i in 0 until 10) {
        val a = i * 2.0 * PI / 10.0
        drawCircle(
            color = Color(0xFFBF360C),
            radius = w * 0.16f,
            center = Offset(cx + (cos(a) * w * 0.28f).toFloat(), cy + (sin(a) * h * 0.28f).toFloat())
        )
    }
    // Ears
    drawCircle(Color(0xFFFFB74D), w * 0.12f, Offset(cx - w * 0.24f, cy - h * 0.22f))
    drawCircle(Color(0xFFFFB74D), w * 0.12f, Offset(cx + w * 0.24f, cy - h * 0.22f))
    // Head
    drawCircle(Color(0xFFFFCA28), w * 0.28f, Offset(cx, cy))
    // Snout
    drawOval(Color(0xFFFFF3E0), Offset(cx - w * 0.16f, cy + h * 0.02f), Size(w * 0.32f, h * 0.21f))
    // Eyes
    drawCircle(Color(0xFF3E2723), w * 0.055f, Offset(cx - w * 0.11f, cy - h * 0.04f))
    drawCircle(Color(0xFF3E2723), w * 0.055f, Offset(cx + w * 0.11f, cy - h * 0.04f))
    drawCircle(Color.White, w * 0.02f, Offset(cx - w * 0.125f, cy - h * 0.06f))
    drawCircle(Color.White, w * 0.02f, Offset(cx + w * 0.095f, cy - h * 0.06f))
    // Nose & smile
    drawCircle(Color(0xFF4E342E), w * 0.055f, Offset(cx, cy + h * 0.07f))
    drawArc(
        color = Color(0xFF4E342E), startAngle = 15f, sweepAngle = 150f, useCenter = false,
        topLeft = Offset(cx - w * 0.09f, cy + h * 0.08f), size = Size(w * 0.18f, h * 0.1f),
        style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawDolphinFace() {
    val w = size.width; val h = size.height
    val body = Path().apply {
        moveTo(w * 0.16f, h * 0.72f)
        cubicTo(w * 0.12f, h * 0.32f, w * 0.45f, h * 0.10f, w * 0.76f, h * 0.32f)
        cubicTo(w * 0.90f, h * 0.42f, w * 0.94f, h * 0.56f, w * 0.80f, h * 0.60f)
        cubicTo(w * 0.66f, h * 0.64f, w * 0.46f, h * 0.72f, w * 0.32f, h * 0.84f)
        close()
    }
    drawPath(body, color = Color(0xFF0288D1))
    // White belly arc
    drawOval(Color(0xFFE1F5FE), Offset(w * 0.34f, h * 0.44f), Size(w * 0.48f, h * 0.25f))
    // Dorsal fin
    val fin = Path().apply {
        moveTo(w * 0.34f, h * 0.26f)
        lineTo(w * 0.48f, h * 0.10f)
        lineTo(w * 0.55f, h * 0.25f)
        close()
    }
    drawPath(fin, color = Color(0xFF01579B))
    // Tail fluke
    drawCircle(Color(0xFF0288D1), w * 0.11f, Offset(w * 0.16f, h * 0.76f))
    drawCircle(Color(0xFF0288D1), w * 0.09f, Offset(w * 0.27f, h * 0.82f))
    // Eye & sparkle
    drawCircle(Color(0xFF0D47A1), w * 0.055f, Offset(w * 0.66f, h * 0.40f))
    drawCircle(Color.White, w * 0.022f, Offset(w * 0.64f, h * 0.38f))
    // Smile
    drawLine(Color(0xFF01579B), Offset(w * 0.72f, h * 0.54f), Offset(w * 0.86f, h * 0.50f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
}

private fun DrawScope.drawDogFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.52f
    // Floppy ears
    drawOval(Color(0xFF8D6E63), Offset(cx - w * 0.40f, cy - h * 0.20f), Size(w * 0.24f, h * 0.44f))
    drawOval(Color(0xFF8D6E63), Offset(cx + w * 0.16f, cy - h * 0.20f), Size(w * 0.24f, h * 0.44f))
    // Face
    drawCircle(Color(0xFFFFF8E1), w * 0.30f, Offset(cx, cy))
    // Muzzle
    drawOval(Color(0xFFD7CCC8), Offset(cx - w * 0.18f, cy + h * 0.01f), Size(w * 0.36f, h * 0.24f))
    // Eyes
    drawCircle(Color(0xFF212121), w * 0.055f, Offset(cx - w * 0.12f, cy - h * 0.06f))
    drawCircle(Color(0xFF212121), w * 0.055f, Offset(cx + w * 0.12f, cy - h * 0.06f))
    drawCircle(Color.White, w * 0.02f, Offset(cx - w * 0.135f, cy - h * 0.08f))
    drawCircle(Color.White, w * 0.02f, Offset(cx + w * 0.105f, cy - h * 0.08f))
    // Nose + cute tongue
    drawOval(Color(0xFF3E2723), Offset(cx - w * 0.075f, cy + h * 0.02f), Size(w * 0.15f, h * 0.10f))
    drawOval(Color(0xFFFF4081), Offset(cx - w * 0.055f, cy + h * 0.14f), Size(w * 0.11f, h * 0.10f))
}

private fun DrawScope.drawSheepFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.50f
    // Fluffy wool cloud
    val wool = listOf(
        0f to -0.26f, -0.20f to -0.18f, 0.20f to -0.18f,
        -0.28f to 0.02f, 0.28f to 0.02f, -0.18f to 0.22f, 0.18f to 0.22f
    )
    wool.forEach { (ox, oy) ->
        drawCircle(Color(0xFFFFFDE7), w * 0.16f, Offset(cx + ox * w, cy + oy * h))
    }
    // Inner warm face
    drawOval(Color(0xFFFFCCBC), Offset(cx - w * 0.22f, cy - h * 0.14f), Size(w * 0.44f, h * 0.40f))
    // Eyes
    drawCircle(Color(0xFF3E2723), w * 0.05f, Offset(cx - w * 0.10f, cy - h * 0.01f))
    drawCircle(Color(0xFF3E2723), w * 0.05f, Offset(cx + w * 0.10f, cy - h * 0.01f))
    // Rosy cheeks & smile
    drawCircle(Color(0xFFFF8A80).copy(alpha = 0.7f), w * 0.055f, Offset(cx - w * 0.14f, cy + h * 0.09f))
    drawCircle(Color(0xFFFF8A80).copy(alpha = 0.7f), w * 0.055f, Offset(cx + w * 0.14f, cy + h * 0.09f))
    drawArc(
        color = Color(0xFF6D4C41), startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(cx - w * 0.07f, cy + h * 0.08f), size = Size(w * 0.14f, h * 0.08f),
        style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawRabbitFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.60f
    // Tall ears
    drawOval(Color.White, Offset(cx - w * 0.27f, h * 0.04f), Size(w * 0.20f, h * 0.48f))
    drawOval(Color.White, Offset(cx + w * 0.07f, h * 0.04f), Size(w * 0.20f, h * 0.48f))
    drawOval(Color(0xFFF48FB1), Offset(cx - w * 0.21f, h * 0.11f), Size(w * 0.10f, h * 0.30f))
    drawOval(Color(0xFFF48FB1), Offset(cx + w * 0.11f, h * 0.11f), Size(w * 0.10f, h * 0.30f))
    // Head
    drawOval(Color.White, Offset(cx - w * 0.32f, cy - h * 0.24f), Size(w * 0.64f, h * 0.50f))
    // Eyes
    drawCircle(Color(0xFF283593), w * 0.055f, Offset(cx - w * 0.12f, cy - h * 0.04f))
    drawCircle(Color(0xFF283593), w * 0.055f, Offset(cx + w * 0.12f, cy - h * 0.04f))
    drawCircle(Color.White, w * 0.022f, Offset(cx - w * 0.135f, cy - h * 0.06f))
    drawCircle(Color.White, w * 0.022f, Offset(cx + w * 0.105f, cy - h * 0.06f))
    // Pink nose + cheeks
    drawOval(Color(0xFFEC407A), Offset(cx - w * 0.055f, cy + h * 0.04f), Size(w * 0.11f, h * 0.075f))
    drawCircle(Color(0xFFF8BBD0), w * 0.06f, Offset(cx - w * 0.20f, cy + h * 0.07f))
    drawCircle(Color(0xFFF8BBD0), w * 0.06f, Offset(cx + w * 0.20f, cy + h * 0.07f))
}

private fun DrawScope.drawPandaFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.54f
    // Black round ears
    drawCircle(Color(0xFF1A1A2E), w * 0.14f, Offset(cx - w * 0.25f, cy - h * 0.24f))
    drawCircle(Color(0xFF1A1A2E), w * 0.14f, Offset(cx + w * 0.25f, cy - h * 0.24f))
    // White face
    drawOval(Color.White, Offset(cx - w * 0.34f, cy - h * 0.26f), Size(w * 0.68f, h * 0.56f))
    // Eye patches
    drawOval(Color(0xFF1A1A2E), Offset(cx - w * 0.24f, cy - h * 0.10f), Size(w * 0.19f, h * 0.22f))
    drawOval(Color(0xFF1A1A2E), Offset(cx + w * 0.05f, cy - h * 0.10f), Size(w * 0.19f, h * 0.22f))
    // Sparkling eyes
    drawCircle(Color.White, w * 0.045f, Offset(cx - w * 0.13f, cy - h * 0.01f))
    drawCircle(Color.White, w * 0.045f, Offset(cx + w * 0.13f, cy - h * 0.01f))
    drawCircle(Color(0xFF1A1A2E), w * 0.025f, Offset(cx - w * 0.12f, cy))
    drawCircle(Color(0xFF1A1A2E), w * 0.025f, Offset(cx + w * 0.12f, cy))
    // Nose + smile
    drawOval(Color(0xFF1A1A2E), Offset(cx - w * 0.06f, cy + h * 0.09f), Size(w * 0.12f, h * 0.08f))
    drawArc(
        color = Color(0xFF3E2723), startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(cx - w * 0.08f, cy + h * 0.14f), size = Size(w * 0.16f, h * 0.08f),
        style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawCatFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.56f
    // Pointed ears
    val leftEar = Path().apply {
        moveTo(cx - w * 0.30f, cy - h * 0.06f)
        lineTo(cx - w * 0.28f, h * 0.10f)
        lineTo(cx - w * 0.06f, cy - h * 0.22f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + w * 0.30f, cy - h * 0.06f)
        lineTo(cx + w * 0.28f, h * 0.10f)
        lineTo(cx + w * 0.06f, cy - h * 0.22f)
        close()
    }
    drawPath(leftEar, Color(0xFFFFF8E1))
    drawPath(rightEar, Color(0xFFFFF8E1))
    // Head
    drawOval(Color(0xFFFFF8E1), Offset(cx - w * 0.32f, cy - h * 0.24f), Size(w * 0.64f, h * 0.52f))
    // Cute tabby forehead stripes
    drawLine(Color(0xFFFF8A65), Offset(cx, cy - h * 0.22f), Offset(cx, cy - h * 0.10f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF8A65), Offset(cx - w * 0.10f, cy - h * 0.20f), Offset(cx - w * 0.08f, cy - h * 0.11f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF8A65), Offset(cx + w * 0.10f, cy - h * 0.20f), Offset(cx + w * 0.08f, cy - h * 0.11f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
    // Eyes
    drawCircle(Color(0xFF212121), w * 0.055f, Offset(cx - w * 0.12f, cy - h * 0.02f))
    drawCircle(Color(0xFF212121), w * 0.055f, Offset(cx + w * 0.12f, cy - h * 0.02f))
    drawCircle(Color.White, w * 0.022f, Offset(cx - w * 0.135f, cy - h * 0.04f))
    drawCircle(Color.White, w * 0.022f, Offset(cx + w * 0.105f, cy - h * 0.04f))
    // Pink nose & whiskers
    drawOval(Color(0xFFEC407A), Offset(cx - w * 0.05f, cy + h * 0.06f), Size(w * 0.10f, h * 0.07f))
    drawLine(Color(0xFF8D6E63), Offset(cx - w * 0.20f, cy + h * 0.07f), Offset(cx - w * 0.36f, cy + h * 0.04f), strokeWidth = w * 0.024f, cap = StrokeCap.Round)
    drawLine(Color(0xFF8D6E63), Offset(cx + w * 0.20f, cy + h * 0.07f), Offset(cx + w * 0.36f, cy + h * 0.04f), strokeWidth = w * 0.024f, cap = StrokeCap.Round)
}

private fun DrawScope.drawGoatFace() {
    val w = size.width; val h = size.height
    val cx = w / 2f; val cy = h * 0.56f
    // Curved golden horns
    drawArc(
        color = Color(0xFFD7CCC8), startAngle = 150f, sweepAngle = 110f, useCenter = false,
        topLeft = Offset(cx - w * 0.32f, h * 0.06f), size = Size(w * 0.26f, h * 0.34f),
        style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFD7CCC8), startAngle = -80f, sweepAngle = 110f, useCenter = false,
        topLeft = Offset(cx + w * 0.06f, h * 0.06f), size = Size(w * 0.26f, h * 0.34f),
        style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
    )
    // Ears
    drawOval(Color(0xFFFFF3E0), Offset(cx - w * 0.38f, cy - h * 0.14f), Size(w * 0.22f, h * 0.14f))
    drawOval(Color(0xFFFFF3E0), Offset(cx + w * 0.16f, cy - h * 0.14f), Size(w * 0.22f, h * 0.14f))
    // Head
    drawOval(Color(0xFFFFF3E0), Offset(cx - w * 0.28f, cy - h * 0.24f), Size(w * 0.56f, h * 0.54f))
    // Eyes
    drawCircle(Color(0xFF3E2723), w * 0.055f, Offset(cx - w * 0.11f, cy - h * 0.03f))
    drawCircle(Color(0xFF3E2723), w * 0.055f, Offset(cx + w * 0.11f, cy - h * 0.03f))
    // Snout + cute goat beard
    drawOval(Color(0xFFFFCCBC), Offset(cx - w * 0.14f, cy + h * 0.08f), Size(w * 0.28f, h * 0.16f))
    drawCircle(Color(0xFF5D4037), w * 0.045f, Offset(cx, cy + h * 0.13f))
    val beard = Path().apply {
        moveTo(cx - w * 0.08f, cy + h * 0.27f)
        lineTo(cx, cy + h * 0.40f)
        lineTo(cx + w * 0.08f, cy + h * 0.27f)
        close()
    }
    drawPath(beard, Color(0xFFFFECB3))
}
