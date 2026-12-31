package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlin.math.cos
import kotlin.math.sin

object BhedPalette {
    val WoodOuter = Color(0xFF6B3A18)
    val WoodMid = Color(0xFF8C4E22)
    val WoodDark = Color(0xFF4C250B)
    val WoodBorder = Color(0xFFD69A43)
    val SkyTop = Color(0xFF42B8F4)
    val SkyBottom = Color(0xFF9CE1FC)
    val HillLight = Color(0xFF85CB33)
    val HillDark = Color(0xFF6CB224)
    val LaneLight = Color(0xFF7BC12E)
    val LaneDark = Color(0xFF67AD22)
    val RibbonYellowTop = Color(0xFFFFE44D)
    val RibbonYellowBottom = Color(0xFFF6A800)
    val RibbonShadow = Color(0xFFC97800)
    val HpGreenTop = Color(0xFF7BE331)
    val HpGreenBottom = Color(0xFF49A415)
    val HpOrangeTop = Color(0xFFFFB22E)
    val HpOrangeBottom = Color(0xFFE07100)
}

/**
 * Hand-crafted Hago-style fluffy cartoon sheep sprite.
 * Supports all 9 skin IDs ("bhed", "sher", "bandar", "kutta", "billi", "hathi", "bakri", "murga", "suar"),
 * enemy black wool, pushing squash, surrender white flag, and sleepy Zzz face.
 */
@Composable
fun CuteSheepSprite(
    skinId: String,
    isEnemy: Boolean,
    size: Dp,
    facingDown: Boolean = isEnemy,
    isStunned: Boolean = false,
    showWhiteFlag: Boolean = false,
    bobOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.52f + bobOffset * h * 0.04f

        // Soft grass ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.24f),
            topLeft = Offset(cx - w * 0.36f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.16f)
        )

        // Pick palette per skin / enemy
        val woolMain: Color
        val woolShade: Color
        val faceColor: Color
        val hornColor: Color
        val earColor: Color
        val accentColor: Color?

        if (isEnemy) {
            woolMain = Color(0xFF2B2B30)
            woolShade = Color(0xFF151519)
            faceColor = Color(0xFFF3D1B0)
            hornColor = Color(0xFF9C8B7A)
            earColor = Color(0xFF3E3E46)
            accentColor = null
        } else {
            when (skinId) {
                "sher" -> { // Crimson/gold armored ram
                    woolMain = Color(0xFF9E2B25)
                    woolShade = Color(0xFF5D120F)
                    faceColor = Color(0xFFF3C6A5)
                    hornColor = Color(0xFFFFCA28)
                    earColor = Color(0xFF7B1B17)
                    accentColor = Color(0xFFFFD54F)
                }
                "bandar" -> { // Pastel rainbow cotton-candy sheep
                    woolMain = Color(0xFFF7A8D8)
                    woolShade = Color(0xFFD673B3)
                    faceColor = Color(0xFFFFDFC4)
                    hornColor = Color(0xFF5BC8F7)
                    earColor = Color(0xFFFFE57F)
                    accentColor = Color(0xFF81D4FA)
                }
                "kutta" -> { // Aqua sea-wave sheep
                    woolMain = Color(0xFF42B4E6)
                    woolShade = Color(0xFF1C7CA8)
                    faceColor = Color(0xFFE0F7FA)
                    hornColor = Color(0xFF00E5FF)
                    earColor = Color(0xFF2196F3)
                    accentColor = Color(0xFFFFAB91)
                }
                "billi" -> { // Cute panda/bear fluffy sheep
                    woolMain = Color(0xFFEDE0D0)
                    woolShade = Color(0xFFBBA790)
                    faceColor = Color(0xFF6B4C35)
                    hornColor = Color(0xFFD7CCC8)
                    earColor = Color(0xFF4E342E)
                    accentColor = Color(0xFFFFCDD2)
                }
                "hathi" -> { // Teal horned orc/buffalo sheep
                    woolMain = Color(0xFF2E8696)
                    woolShade = Color(0xFF185662)
                    faceColor = Color(0xFF54B6C4)
                    hornColor = Color(0xFFF5F5F5)
                    earColor = Color(0xFF1C6B79)
                    accentColor = Color(0xFFFFCC80)
                }
                "bakri" -> { // Royal knight crown sheep
                    woolMain = Color(0xFF3965B8)
                    woolShade = Color(0xFF1D3E82)
                    faceColor = Color(0xFFE8F0FE)
                    hornColor = Color(0xFFFFD54F)
                    earColor = Color(0xFF284B91)
                    accentColor = Color(0xFFFFC107)
                }
                "murga" -> { // Electric blue & red warrior sheep
                    woolMain = Color(0xFF3C53B5)
                    woolShade = Color(0xFF1E2B72)
                    faceColor = Color(0xFF8FA7FF)
                    hornColor = Color(0xFFFF5252)
                    earColor = Color(0xFF283A8C)
                    accentColor = Color(0xFFFFEB3B)
                }
                "suar" -> { // Shadow/silver unicorn horned sheep
                    woolMain = Color(0xFF607089)
                    woolShade = Color(0xFF2B3545)
                    faceColor = Color(0xFFCFD8DC)
                    hornColor = Color(0xFFE1F5FE)
                    earColor = Color(0xFF455A64)
                    accentColor = Color(0xFF90CAF9)
                }
                else -> { // Default "bhed" — iconic Hago fluffy cream-white sheep!
                    woolMain = Color(0xFFFAF6EE)
                    woolShade = Color(0xFFDCD3C2)
                    faceColor = Color(0xFFF3C8A8)
                    hornColor = Color(0xFFB38E6D)
                    earColor = Color(0xFFE6C0A2)
                    accentColor = Color(0xFFF48FB1)
                }
            }
        }

        // White surrender flag stuck on side when pushed back!
        if (showWhiteFlag) {
            val poleX = cx + w * 0.34f
            val poleTopY = cy - h * 0.30f
            drawLine(
                color = Color(0xFF6D4C41),
                start = Offset(poleX, cy + h * 0.08f),
                end = Offset(poleX, poleTopY),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )
            val flagPath = Path().apply {
                moveTo(poleX, poleTopY)
                lineTo(poleX + w * 0.24f, poleTopY + h * 0.05f)
                lineTo(poleX + w * 0.20f, poleTopY + h * 0.20f)
                lineTo(poleX, poleTopY + h * 0.16f)
                close()
            }
            drawPath(flagPath, Color.White)
            drawPath(flagPath, Color(0xFF90A4AE), style = Stroke(width = 1.6f))
        }

        // Tiny hooves
        val hoofY = if (facingDown) cy + h * 0.22f else cy - h * 0.22f
        val hoofColor = Color(0xFF3E2723)
        drawCircle(hoofColor, radius = w * 0.075f, center = Offset(cx - w * 0.17f, cy + h * 0.26f))
        drawCircle(hoofColor, radius = w * 0.075f, center = Offset(cx + w * 0.17f, cy + h * 0.26f))
        drawCircle(hoofColor, radius = w * 0.065f, center = Offset(cx - w * 0.20f, hoofY * 0.96f))
        drawCircle(hoofColor, radius = w * 0.065f, center = Offset(cx + w * 0.20f, hoofY * 0.96f))

        // Fluffy scalloped wool cloud body
        val outlineColor = Color(0xFF2B1C12)
        val puffs = 9
        val puffOrbitX = w * 0.24f
        val puffOrbitY = h * 0.21f
        val puffR = w * 0.165f
        // Outline pass
        for (i in 0 until puffs) {
            val ang = (Math.PI * 2.0 * i) / puffs
            val px = cx + (cos(ang) * puffOrbitX).toFloat()
            val py = cy + (sin(ang) * puffOrbitY).toFloat()
            drawCircle(outlineColor, radius = puffR + w * 0.032f, center = Offset(px, py))
        }
        // Shade pass
        drawOval(
            color = woolShade,
            topLeft = Offset(cx - w * 0.36f, cy - h * 0.30f),
            size = Size(w * 0.72f, h * 0.62f)
        )
        // Bright wool puffs
        for (i in 0 until puffs) {
            val ang = (Math.PI * 2.0 * i) / puffs
            val px = cx + (cos(ang) * puffOrbitX).toFloat()
            val py = cy + (sin(ang) * puffOrbitY).toFloat() - h * 0.015f
            val puffColor = if (skinId == "bandar" && !isEnemy) {
                when (i % 3) {
                    0 -> Color(0xFFF48FB1)
                    1 -> Color(0xFF81D4FA)
                    else -> Color(0xFFFFF176)
                }
            } else {
                woolMain
            }
            drawCircle(puffColor, radius = puffR, center = Offset(px, py))
        }
        // Center wool dome
        drawOval(
            color = if (skinId == "bandar" && !isEnemy) Color(0xFFFFC1E3) else woolMain,
            topLeft = Offset(cx - w * 0.27f, cy - h * 0.24f),
            size = Size(w * 0.54f, h * 0.46f)
        )

        // Face position depends on facing direction slightly
        val faceY = if (facingDown) cy + h * 0.09f else cy - h * 0.06f

        // Ears
        drawOval(
            color = outlineColor,
            topLeft = Offset(cx - w * 0.33f, faceY - h * 0.09f),
            size = Size(w * 0.20f, h * 0.14f)
        )
        drawOval(
            color = earColor,
            topLeft = Offset(cx - w * 0.31f, faceY - h * 0.075f),
            size = Size(w * 0.16f, h * 0.11f)
        )
        drawOval(
            color = outlineColor,
            topLeft = Offset(cx + w * 0.13f, faceY - h * 0.09f),
            size = Size(w * 0.20f, h * 0.14f)
        )
        drawOval(
            color = earColor,
            topLeft = Offset(cx + w * 0.15f, faceY - h * 0.075f),
            size = Size(w * 0.16f, h * 0.11f)
        )

        // Curly horns / Crown / Unicorn horn per skin!
        if (!isEnemy && skinId == "bakri") {
            drawCrown(cx, faceY - h * 0.22f, w * 0.30f, h * 0.16f, Color(0xFFFFCA28))
        } else if (!isEnemy && skinId == "suar") {
            val horn = Path().apply {
                moveTo(cx - w * 0.055f, faceY - h * 0.16f)
                lineTo(cx, faceY - h * 0.40f)
                lineTo(cx + w * 0.055f, faceY - h * 0.16f)
                close()
            }
            drawPath(horn, hornColor)
            drawPath(horn, outlineColor, style = Stroke(width = w * 0.024f))
        } else {
            // Left & right curved ram horns
            val lh = Path().apply {
                moveTo(cx - w * 0.12f, faceY - h * 0.14f)
                cubicTo(cx - w * 0.32f, faceY - h * 0.36f, cx - w * 0.42f, faceY - h * 0.10f, cx - w * 0.24f, faceY - h * 0.05f)
            }
            val rh = Path().apply {
                moveTo(cx + w * 0.12f, faceY - h * 0.14f)
                cubicTo(cx + w * 0.32f, faceY - h * 0.36f, cx + w * 0.42f, faceY - h * 0.10f, cx + w * 0.24f, faceY - h * 0.05f)
            }
            drawPath(lh, outlineColor, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
            drawPath(lh, hornColor, style = Stroke(width = w * 0.072f, cap = StrokeCap.Round))
            drawPath(rh, outlineColor, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
            drawPath(rh, hornColor, style = Stroke(width = w * 0.072f, cap = StrokeCap.Round))
        }

        // Cute rounded head
        drawOval(
            color = outlineColor,
            topLeft = Offset(cx - w * 0.21f, faceY - h * 0.18f),
            size = Size(w * 0.42f, h * 0.34f)
        )
        drawOval(
            color = faceColor,
            topLeft = Offset(cx - w * 0.185f, faceY - h * 0.155f),
            size = Size(w * 0.37f, h * 0.29f)
        )

        // Forehead fluff tuft / gem accent
        if (accentColor != null && !isEnemy && (skinId == "sher" || skinId == "murga")) {
            drawCircle(accentColor, radius = w * 0.055f, center = Offset(cx, faceY - h * 0.11f))
            drawCircle(outlineColor, radius = w * 0.055f, center = Offset(cx, faceY - h * 0.11f), style = Stroke(1.8f))
        } else {
            drawCircle(woolMain, radius = w * 0.085f, center = Offset(cx - w * 0.07f, faceY - h * 0.145f))
            drawCircle(woolMain, radius = w * 0.095f, center = Offset(cx + w * 0.02f, faceY - h * 0.165f))
            drawCircle(woolMain, radius = w * 0.075f, center = Offset(cx + w * 0.09f, faceY - h * 0.14f))
        }

        // Eyes & expression
        val eyeY = faceY - h * 0.01f
        if (isStunned) {
            // Dizzy/sleepy closed U-eyes
            drawLine(outlineColor, Offset(cx - w * 0.11f, eyeY), Offset(cx - w * 0.04f, eyeY + h * 0.02f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
            drawLine(outlineColor, Offset(cx + w * 0.04f, eyeY + h * 0.02f), Offset(cx + w * 0.11f, eyeY), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
        } else {
            drawCircle(Color(0xFF1F1612), radius = w * 0.042f, center = Offset(cx - w * 0.08f, eyeY))
            drawCircle(Color(0xFF1F1612), radius = w * 0.042f, center = Offset(cx + w * 0.08f, eyeY))
            drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx - w * 0.092f, eyeY - h * 0.014f))
            drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx + w * 0.068f, eyeY - h * 0.014f))
            if (isEnemy || skinId == "sher") {
                // Determined cute eyebrows
                drawLine(outlineColor, Offset(cx - w * 0.125f, eyeY - h * 0.065f), Offset(cx - w * 0.04f, eyeY - h * 0.038f), strokeWidth = w * 0.028f, cap = StrokeCap.Round)
                drawLine(outlineColor, Offset(cx + w * 0.04f, eyeY - h * 0.038f), Offset(cx + w * 0.125f, eyeY - h * 0.065f), strokeWidth = w * 0.028f, cap = StrokeCap.Round)
            }
        }

        // Rosy cheeks
        drawOval(
            color = Color(0xFFFF8A80).copy(alpha = 0.52f),
            topLeft = Offset(cx - w * 0.15f, eyeY + h * 0.028f),
            size = Size(w * 0.07f, h * 0.042f)
        )
        drawOval(
            color = Color(0xFFFF8A80).copy(alpha = 0.52f),
            topLeft = Offset(cx + w * 0.08f, eyeY + h * 0.028f),
            size = Size(w * 0.07f, h * 0.042f)
        )

        // Little cute smile / Y-snout
        drawLine(
            color = Color(0xFF5D4037),
            start = Offset(cx - w * 0.032f, faceY + h * 0.055f),
            end = Offset(cx, faceY + h * 0.078f),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF5D4037),
            start = Offset(cx, faceY + h * 0.078f),
            end = Offset(cx + w * 0.032f, faceY + h * 0.055f),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCrown(cx: Float, topY: Float, cw: Float, ch: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - cw * 0.5f, topY + ch)
        lineTo(cx - cw * 0.55f, topY + ch * 0.15f)
        lineTo(cx - cw * 0.2f, topY + ch * 0.58f)
        lineTo(cx, topY)
        lineTo(cx + cw * 0.2f, topY + ch * 0.58f)
        lineTo(cx + cw * 0.55f, topY + ch * 0.15f)
        lineTo(cx + cw * 0.5f, topY + ch)
        close()
    }
    drawPath(path, color)
    drawPath(path, Color(0xFF6D4C41), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
}

/**
 * Exact curved golden-yellow ribbon header reading "SKIN SHOP".
 */
@Composable
fun SkinShopRibbonBanner(
    title: String = "SKIN SHOP",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(268.dp)
            .height(58.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Left folded tail
            val leftTail = Path().apply {
                moveTo(w * 0.02f, h * 0.28f)
                lineTo(w * 0.22f, h * 0.20f)
                lineTo(w * 0.20f, h * 0.88f)
                lineTo(w * 0.02f, h * 0.78f)
                lineTo(w * 0.09f, h * 0.53f)
                close()
            }
            drawPath(leftTail, BhedPalette.RibbonShadow)
            drawPath(leftTail, Color(0xFF7B4400), style = Stroke(2.2f, join = StrokeJoin.Round))

            // Right folded tail
            val rightTail = Path().apply {
                moveTo(w * 0.98f, h * 0.28f)
                lineTo(w * 0.78f, h * 0.20f)
                lineTo(w * 0.80f, h * 0.88f)
                lineTo(w * 0.98f, h * 0.78f)
                lineTo(w * 0.91f, h * 0.53f)
                close()
            }
            drawPath(rightTail, BhedPalette.RibbonShadow)
            drawPath(rightTail, Color(0xFF7B4400), style = Stroke(2.2f, join = StrokeJoin.Round))

            // Main curved yellow center banner
            val body = Path().apply {
                moveTo(w * 0.14f, h * 0.16f)
                quadraticTo(w * 0.50f, -h * 0.04f, w * 0.86f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.76f)
                quadraticTo(w * 0.50f, h * 0.58f, w * 0.16f, h * 0.76f)
                close()
            }
            drawPath(
                body,
                Brush.verticalGradient(
                    listOf(BhedPalette.RibbonYellowTop, BhedPalette.RibbonYellowBottom)
                )
            )
            drawPath(body, Color(0xFF8C5300), style = Stroke(2.8f, join = StrokeJoin.Round))
            // Inner glossy top highlight
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(w * 0.20f, h * 0.21f),
                end = Offset(w * 0.80f, h * 0.21f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
        Text(
            text = title,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 21.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

/**
 * Cute red-and-white striped Hago shop stall button icon.
 */
@Composable
fun MiniShopStallIcon(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SHOP",
            color = Color(0xFFE53935),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            letterSpacing = 0.6.sp
        )
        Canvas(modifier = Modifier.size(width = 46.dp, height = 34.dp)) {
            val w = size.width
            val h = size.height
            // Stall body
            drawRoundRect(
                color = Color(0xFFFFF3E0),
                topLeft = Offset(w * 0.12f, h * 0.34f),
                size = Size(w * 0.76f, h * 0.62f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFF8D6E63),
                topLeft = Offset(w * 0.12f, h * 0.34f),
                size = Size(w * 0.76f, h * 0.62f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(2.2f)
            )
            // Little door
            drawRoundRect(
                color = Color(0xFF6D4C41),
                topLeft = Offset(w * 0.24f, h * 0.56f),
                size = Size(w * 0.22f, h * 0.40f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Window
            drawRoundRect(
                color = Color(0xFF81D4FA),
                topLeft = Offset(w * 0.54f, h * 0.56f),
                size = Size(w * 0.24f, h * 0.24f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRoundRect(
                color = Color(0xFF8D6E63),
                topLeft = Offset(w * 0.54f, h * 0.56f),
                size = Size(w * 0.24f, h * 0.24f),
                cornerRadius = CornerRadius(3f, 3f),
                style = Stroke(1.8f)
            )
            // Red & white striped awning!
            val stripes = 5
            val sw = (w * 0.92f) / stripes
            val ax = w * 0.04f
            for (i in 0 until stripes) {
                val c = if (i % 2 == 0) Color(0xFFE53935) else PureWhite
                drawRect(
                    color = c,
                    topLeft = Offset(ax + i * sw, h * 0.06f),
                    size = Size(sw, h * 0.28f)
                )
                drawCircle(
                    color = c,
                    radius = sw * 0.5f,
                    center = Offset(ax + i * sw + sw * 0.5f, h * 0.34f)
                )
            }
            drawRoundRect(
                color = Color(0xFFB71C1C),
                topLeft = Offset(ax, h * 0.06f),
                size = Size(w * 0.92f, h * 0.28f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(1.8f)
            )
        }
    }
}
