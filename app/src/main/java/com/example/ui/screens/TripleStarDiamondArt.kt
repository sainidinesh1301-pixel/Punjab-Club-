package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ornate Vegas-style casino symbols rendered on curved white mechanical drum reels.
 */
@Composable
fun VegasReelSymbolView(
    symbol: DiamondSlotSymbol,
    isCenterRow: Boolean,
    isWinning: Boolean,
    theme: DiamondSlotTheme,
    dimFactor: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isCenterRow) 78.dp else 54.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (isWinning) {
                    Brush.radialGradient(
                        listOf(Color(0xFFFFFDE7), Color(0xFFFFE082).copy(alpha = 0.7f), Color.Transparent)
                    )
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when (symbol) {
            DiamondSlotSymbol.BAR_SINGLE -> VegasBarPlate(lines = 1, accent = Color(0xFF1F2937), rim = Color(0xFFD1D5DB), isCenter = isCenterRow, alpha = dimFactor)
            DiamondSlotSymbol.BAR_DOUBLE -> VegasBarPlate(lines = 2, accent = Color(0xFF4A148C), rim = Color(0xFFE1BEE7), isCenter = isCenterRow, alpha = dimFactor)
            DiamondSlotSymbol.BAR_TRIPLE -> VegasBarPlate(lines = 3, accent = Color(0xFF7F1D1D), rim = Color(0xFFFDE68A), isCenter = isCenterRow, alpha = dimFactor)
            DiamondSlotSymbol.RED_SEVEN -> VegasLuckySeven(isCenter = isCenterRow, alpha = dimFactor)
            DiamondSlotSymbol.GEM_MEDALLION -> VegasMedallionEmblem(
                topText = "TRIPLE",
                centerText = "3X",
                bottomText = "TIMES WIN",
                outerColor = Color(0xFFD81B60),
                innerColor = Color(0xFF880E4F),
                ringColor = Color(0xFFFDE68A),
                isCenter = isCenterRow,
                alpha = dimFactor
            )
            DiamondSlotSymbol.DIAMOND_WILD -> VegasMedallionEmblem(
                topText = "DIAMOND",
                centerText = "5X",
                bottomText = "RICHES",
                outerColor = Color(0xFF0284C7),
                innerColor = Color(0xFF0C4A6E),
                ringColor = Color(0xFFE0F2FE),
                isCenter = isCenterRow,
                alpha = dimFactor
            )
            DiamondSlotSymbol.GOLD_JACKPOT -> VegasMedallionEmblem(
                topText = "TEN TIMES",
                centerText = "10X",
                bottomText = "PAY",
                outerColor = Color(0xFFD97706),
                innerColor = Color(0xFF78350F),
                ringColor = Color(0xFFFFF59D),
                isCenter = isCenterRow,
                alpha = dimFactor
            )
        }

        if (isWinning) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.5.dp, theme.cabinetBorder, RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
private fun VegasLuckySeven(isCenter: Boolean, alpha: Float) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = "7",
            style = TextStyle(
                color = Color(0xFF1F0000).copy(alpha = alpha),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = if (isCenter) 56.sp else 40.sp,
                drawStyle = Stroke(width = 10f)
            )
        )
        Text(
            text = "7",
            style = TextStyle(
                color = Color(0xFFFFD54F).copy(alpha = alpha),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = if (isCenter) 56.sp else 40.sp,
                drawStyle = Stroke(width = 5f)
            )
        )
        Text(
            text = "7",
            style = TextStyle(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFF5252).copy(alpha = alpha), Color(0xFFDC2626).copy(alpha = alpha), Color(0xFF7F1D1D).copy(alpha = alpha))
                ),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = if (isCenter) 56.sp else 40.sp,
                shadow = Shadow(Color.Black.copy(alpha = 0.55f * alpha), Offset(3f, 4f), 6f)
            )
        )
    }
}

@Composable
private fun VegasBarPlate(
    lines: Int,
    accent: Color,
    rim: Color,
    isCenter: Boolean,
    alpha: Float
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(lines) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(
                        when {
                            lines == 1 -> if (isCenter) 30.dp else 22.dp
                            lines == 2 -> if (isCenter) 22.dp else 16.dp
                            else -> if (isCenter) 17.dp else 13.dp
                        }
                    )
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = alpha), accent.copy(alpha = alpha), Color.Black.copy(alpha = alpha))
                        )
                    )
                    .border(1.5.dp, rim.copy(alpha = alpha), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BAR",
                    color = PureWhite.copy(alpha = alpha),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = when {
                        lines == 1 -> if (isCenter) 17.sp else 12.sp
                        lines == 2 -> if (isCenter) 12.sp else 9.sp
                        else -> if (isCenter) 10.sp else 7.5.sp
                    },
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

@Composable
private fun VegasMedallionEmblem(
    topText: String,
    centerText: String,
    bottomText: String,
    outerColor: Color,
    innerColor: Color,
    ringColor: Color,
    isCenter: Boolean,
    alpha: Float
) {
    val diameter = if (isCenter) 72.dp else 50.dp
    Box(
        modifier = Modifier
            .size(diameter)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(outerColor.copy(alpha = alpha), innerColor.copy(alpha = alpha))
                )
            )
            .border(if (isCenter) 3.dp else 2.dp, ringColor.copy(alpha = alpha), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Dotted ornamental casino inner ring
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val r = (size.minDimension / 2f) - 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(PureWhite.copy(alpha = 0.55f * alpha), radius = r, center = c, style = Stroke(1.5f))
            val dots = 12
            for (i in 0 until dots) {
                val angle = (i * 2.0 * PI / dots)
                val dx = c.x + (r * 0.85f * cos(angle)).toFloat()
                val dy = c.y + (r * 0.85f * sin(angle)).toFloat()
                drawCircle(ringColor.copy(alpha = 0.85f * alpha), radius = 1.8f, center = Offset(dx, dy))
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isCenter) {
                Text(
                    text = topText,
                    color = Color(0xFFFFF59D).copy(alpha = alpha),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 6.5.sp,
                    maxLines = 1,
                    lineHeight = 7.sp
                )
            }
            Text(
                text = centerText,
                style = TextStyle(
                    color = PureWhite.copy(alpha = alpha),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = if (isCenter) 21.sp else 15.sp,
                    shadow = Shadow(ringColor.copy(alpha = alpha), Offset.Zero, 10f)
                ),
                textAlign = TextAlign.Center
            )
            if (isCenter) {
                Text(
                    text = bottomText,
                    color = PureWhite.copy(alpha = 0.92f * alpha),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 6.sp,
                    maxLines = 1,
                    lineHeight = 6.5.sp
                )
            }
        }
    }
}

/**
 * 3x3 top vertical bonus LED bar seen directly above the TRIPLE STAR DIAMOND marquee canopy.
 */
@Composable
fun ArcadeLedMeter(glowAlpha: Float, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1A0707))
            .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(3) { col ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(4) { row ->
                    val on = ((row + col) % 2 == 0) || glowAlpha > 0.72f
                    Box(
                        modifier = Modifier
                            .size(width = 9.dp, height = 3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (on) {
                                    if (row == 0) Color(0xFFFF1744) else Color(0xFFFFEA00)
                                } else Color(0xFF4B1E1E)
                            )
                    )
                }
            }
        }
    }
}

/**
 * Glossy 3D Home Screen banner using generated key art.
 */
@Composable
fun TripleStarDiamondBannerArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.tsd_home_banner_1798111945876),
            contentDescription = "Triple Star Diamond 3-Reel Game Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f))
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
                    text = "TRIPLE STAR DIAMOND",
                    style = TextStyle(
                        color = Color(0xFFFFF59D),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        shadow = Shadow(Color(0xFFFF1744), Offset.Zero, 10f)
                    )
                )
                Text(
                    text = "25X • 35X • 50X • 100X • Free Coins",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))))
                    .border(1.5.dp, PureWhite, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "SPIN",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }
    }
}

/**
 * Helper to draw a glossy tilted 3D gold casino coin or cyan diamond particle on Canvas.
 */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlossyCoinOrGem(
    x: Float,
    y: Float,
    r: Float,
    tilt: Float,
    isGem: Boolean
) {
    if (isGem) {
        val path = Path().apply {
            moveTo(x, y - r)
            lineTo(x + r * 0.95f, y - r * 0.15f)
            lineTo(x, y + r * 1.05f)
            lineTo(x - r * 0.95f, y - r * 0.15f)
            close()
        }
        drawPath(path, Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0369A1)), Offset(x - r, y - r), Offset(x + r, y + r)))
        drawPath(path, PureWhite, style = Stroke(2f))
    } else {
        val rx = (r * (0.55f + 0.45f * kotlin.math.abs(cos(tilt)))).coerceAtLeast(r * 0.35f)
        // Edge thickness rim
        drawOval(
            color = Color(0xFFB45309),
            topLeft = Offset(x - rx + 2f, y - r + 2.5f),
            size = androidx.compose.ui.geometry.Size(rx * 2f, r * 2f)
        )
        // Face
        drawOval(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFF59E0B)),
                Offset(x - rx, y - r),
                Offset(x + rx, y + r)
            ),
            topLeft = Offset(x - rx, y - r),
            size = androidx.compose.ui.geometry.Size(rx * 2f, r * 2f)
        )
        // Inner embossed ring
        drawOval(
            color = Color(0xFFD97706),
            topLeft = Offset(x - rx * 0.68f, y - r * 0.68f),
            size = androidx.compose.ui.geometry.Size(rx * 1.36f, r * 1.36f),
            style = Stroke(1.8f)
        )
    }
}
