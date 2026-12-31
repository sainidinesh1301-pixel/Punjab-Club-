package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PawnStyle
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.cos
import kotlin.math.sin

val LudoNavyTop = Color(0xFF1A2B9B)
val LudoNavyMid = Color(0xFF0E1B6E)
val LudoNavyBottom = Color(0xFF070F45)
val LudoOrangeTop = Color(0xFFFFB74D)
val LudoOrangeMid = Color(0xFFFF7A00)
val LudoOrangeBottom = Color(0xFFD84315)
val LudoGreenTop = Color(0xFF69F0AE)
val LudoGreenBottom = Color(0xFF00A152)
val LudoPurpleGlow = Color(0xFFB388FF)
val LudoCyanGlow = Color(0xFF00E5FF)

@Composable
fun LudoArcadeBackground(
    modifier: Modifier = Modifier,
    topColor: Color = LudoNavyTop,
    midColor: Color = LudoNavyMid,
    bottomColor: Color = LudoNavyBottom,
    showSunburst: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )
    ) {
        if (showSunburst) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.34f)
                val maxR = size.maxDimension * 0.95f
                val rayCount = 16
                val stepDeg = 360f / rayCount
                for (i in 0 until rayCount step 2) {
                    val startRad = Math.toRadians((i * stepDeg).toDouble())
                    val endRad = Math.toRadians(((i + 1) * stepDeg).toDouble())
                    val path = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(
                            center.x + (cos(startRad) * maxR).toFloat(),
                            center.y + (sin(startRad) * maxR).toFloat()
                        )
                        lineTo(
                            center.x + (cos(endRad) * maxR).toFloat(),
                            center.y + (sin(endRad) * maxR).toFloat()
                        )
                        close()
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.045f)
                    )
                }
                // Warm center radial halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF3F51B5).copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = center
                )
                // Decorative stars/sparkles
                val sparkles = listOf(
                    Offset(0.12f, 0.14f) to 4.5f,
                    Offset(0.88f, 0.18f) to 5f,
                    Offset(0.08f, 0.45f) to 3.5f,
                    Offset(0.92f, 0.42f) to 4f,
                    Offset(0.22f, 0.74f) to 3.5f,
                    Offset(0.82f, 0.76f) to 4.5f
                )
                sparkles.forEach { (norm, r) ->
                    drawCircle(
                        color = ClubYellow.copy(alpha = 0.55f),
                        radius = r,
                        center = Offset(size.width * norm.x, size.height * norm.y)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GoldCoinIcon(
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFE65100)),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.4f
            ),
            radius = r,
            center = c
        )
        drawCircle(
            color = Color(0xFFFFEB3B),
            radius = r * 0.76f,
            center = c,
            style = Stroke(width = r * 0.14f)
        )
        drawCircle(
            color = Color(0xFFFFFDE7).copy(alpha = 0.75f),
            radius = r * 0.26f,
            center = Offset(c.x - r * 0.28f, c.y - r * 0.28f)
        )
    }
}

@Composable
fun GlossyDieCanvas(
    value: Int,
    size: Dp = 68.dp,
    baseTopColor: Color = Color(0xFFFFFFFF),
    baseBottomColor: Color = Color(0xFFECEFF5),
    borderColor: Color = Color(0xFFD0D7E8),
    pipColor: Color = Color(0xFF1A237E),
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(1, 6)
    Canvas(
        modifier = modifier
            .size(size)
            .shadow(10.dp, RoundedCornerShape(size * 0.22f))
    ) {
        val w = this.size.width
        val h = this.size.height
        val corner = CornerRadius(w * 0.22f, h * 0.22f)

        // 3D bottom lip
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(0f, h * 0.06f),
            size = Size(w, h * 0.94f),
            cornerRadius = corner
        )
        // Main face
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(baseTopColor, baseBottomColor)),
            topLeft = Offset(0f, 0f),
            size = Size(w, h * 0.92f),
            cornerRadius = corner
        )
        // Rim highlight
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.04f, h * 0.04f),
            size = Size(w * 0.92f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.19f, h * 0.19f),
            style = Stroke(width = w * 0.04f)
        )
        // Gloss band
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
            ),
            topLeft = Offset(w * 0.08f, h * 0.06f),
            size = Size(w * 0.84f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
        )

        val l = w * 0.26f
        val m = w * 0.50f
        val r = w * 0.74f
        val t = h * 0.24f
        val c = h * 0.46f
        val b = h * 0.68f
        val pips = when (clamped) {
            1 -> listOf(Offset(m, c))
            2 -> listOf(Offset(l, t), Offset(r, b))
            3 -> listOf(Offset(l, t), Offset(m, c), Offset(r, b))
            4 -> listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b))
            5 -> listOf(Offset(l, t), Offset(r, t), Offset(m, c), Offset(l, b), Offset(r, b))
            else -> listOf(Offset(l, t), Offset(r, t), Offset(l, c), Offset(r, c), Offset(l, b), Offset(r, b))
        }
        val pipR = if (clamped == 1) w * 0.135f else w * 0.095f
        val activePipColor = if (clamped == 6) Color(0xFFD32F2F) else pipColor
        pips.forEach { p ->
            drawCircle(
                color = Color.Black.copy(alpha = 0.18f),
                radius = pipR,
                center = Offset(p.x, p.y + w * 0.02f)
            )
            drawCircle(
                color = activePipColor,
                radius = pipR,
                center = p
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = pipR * 0.32f,
                center = Offset(p.x - pipR * 0.28f, p.y - pipR * 0.28f)
            )
        }
    }
}

@Composable
fun LudoPawnCanvas(
    color: Color,
    style: PawnStyle = PawnStyle.ROYAL,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        val darker = Color(
            red = (color.red * 0.62f).coerceIn(0f, 1f),
            green = (color.green * 0.62f).coerceIn(0f, 1f),
            blue = (color.blue * 0.62f).coerceIn(0f, 1f),
            alpha = 1f
        )
        val lighter = Color(
            red = (color.red + (1f - color.red) * 0.45f).coerceIn(0f, 1f),
            green = (color.green + (1f - color.green) * 0.45f).coerceIn(0f, 1f),
            blue = (color.blue + (1f - color.blue) * 0.45f).coerceIn(0f, 1f),
            alpha = 1f
        )

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.30f),
            topLeft = Offset(w * 0.16f, h * 0.80f),
            size = Size(w * 0.68f, h * 0.16f)
        )

        // Body cone
        val body = Path().apply {
            moveTo(cx, h * 0.28f)
            cubicTo(w * 0.28f, h * 0.45f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.83f)
            lineTo(w * 0.84f, h * 0.83f)
            cubicTo(w * 0.84f, h * 0.72f, w * 0.72f, h * 0.45f, cx, h * 0.28f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.horizontalGradient(colors = listOf(lighter, color, darker))
        )
        // Base ring
        drawOval(
            color = if (style == PawnStyle.ROYAL) ClubYellow else Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.14f, h * 0.77f),
            size = Size(w * 0.72f, h * 0.12f),
            style = Stroke(width = w * 0.06f)
        )
        // White pin border / body outline
        drawPath(
            path = body,
            color = Color.White.copy(alpha = 0.75f),
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        )

        // Head sphere
        val headCenter = Offset(cx, h * 0.26f)
        val headR = w * 0.23f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lighter, color, darker),
                center = Offset(cx - headR * 0.3f, headCenter.y - headR * 0.3f),
                radius = headR * 1.5f
            ),
            radius = headR,
            center = headCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = headR,
            center = headCenter,
            style = Stroke(width = w * 0.035f)
        )

        // Gloss dot on head
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = headR * 0.28f,
            center = Offset(cx - headR * 0.35f, headCenter.y - headR * 0.35f)
        )

        // Style accent on top
        when (style) {
            PawnStyle.ROYAL -> {
                val crown = Path().apply {
                    moveTo(cx - w * 0.16f, h * 0.11f)
                    lineTo(cx - w * 0.13f, h * 0.02f)
                    lineTo(cx - w * 0.05f, h * 0.08f)
                    lineTo(cx, h * 0.00f)
                    lineTo(cx + w * 0.05f, h * 0.08f)
                    lineTo(cx + w * 0.13f, h * 0.02f)
                    lineTo(cx + w * 0.16f, h * 0.11f)
                    close()
                }
                drawPath(crown, color = ClubYellow)
            }
            PawnStyle.NEON -> {
                drawCircle(
                    color = LudoCyanGlow.copy(alpha = 0.85f),
                    radius = w * 0.30f,
                    center = headCenter,
                    style = Stroke(width = w * 0.045f)
                )
            }
            PawnStyle.CANDY -> {
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(w * 0.26f, h * 0.64f),
                    end = Offset(w * 0.74f, h * 0.56f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
            }
            PawnStyle.KNIGHT -> {
                drawLine(
                    color = ClubYellow,
                    start = Offset(cx, h * 0.42f),
                    end = Offset(cx, h * 0.72f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = ClubYellow,
                    start = Offset(w * 0.34f, h * 0.56f),
                    end = Offset(w * 0.66f, h * 0.56f),
                    strokeWidth = w * 0.07f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun PlayerAvatarCircle(
    @DrawableRes imageRes: Int = R.drawable.img_player_avatar_1797738287552,
    size: Dp = 52.dp,
    borderColor: Color = ClubYellow,
    borderWidth: Dp = 2.5.dp,
    contentDescription: String = "Player avatar",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFF1A237E))
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun GlossyGameButton(
    text: String,
    topColor: Color,
    bottomColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.7f),
    textColor: Color = PureWhite,
    height: Dp = 56.dp,
    cornerRadius: Dp = 18.dp,
    icon: ImageVector? = null,
    subtitle: String? = null,
    badgeText: String? = null,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .height(height)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .shadow(8.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(colors = listOf(topColor, bottomColor))
            )
            .border(2.dp, borderColor, RoundedCornerShape(cornerRadius))
            .clickable(onClick = onClick)
    ) {
        // Gloss highlight strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height * 0.44f)
                .align(Alignment.TopCenter)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    color = textColor,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = if (subtitle != null) 15.sp else 14.sp,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = textColor.copy(alpha = 0.9f),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 8.dp, top = 5.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFFF1744))
                    .border(1.dp, PureWhite, RoundedCornerShape(50.dp))
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badgeText,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp
                )
            }
        }
    }
}


@Composable
fun BonusCoinsDialog(
    isHindi: Boolean,
    alreadyClaimed: Boolean,
    diamonds: Int = 0,
    coins: Int = 0,
    onBuyCoinsWithDiamonds: ((diamondCost: Int, coinReward: Int) -> Unit)? = null,
    onBuyDiamondsWithCoins: ((coinCost: Int, diamondReward: Int) -> Unit)? = null,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(16.dp, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF132278)
    ) {
        Column(
            modifier = Modifier
                .border(2.5.dp, ClubYellow, RoundedCornerShape(26.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(ClubYellow.copy(alpha = 0.18f))
                    .border(2.dp, ClubYellow, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ClubYellow,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (alreadyClaimed) {
                    "Aaj ke 1000 Coins mile!"
                } else {
                    if (isHindi) "डेली फ्री कॉइन" else "DAILY FREE COINS"
                },
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 19.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoldCoinIcon(size = 24.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (alreadyClaimed) "$coins Coins" else "+1000 Free",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (alreadyClaimed) {
                    "Ek din me 1 baar • Kal phir 1000 Coins milenge"
                } else {
                    "Roz pehli baar 1000 Coins Free!"
                },
                color = Color(0xFFD5E0FF),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (!alreadyClaimed) {
                GlossyGameButton(
                    text = "CLAIM +1000",
                    topColor = LudoGreenTop,
                    bottomColor = LudoGreenBottom,
                    onClick = onClaim,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "claim_bonus_button"
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF14532D))
                        .border(1.2.dp, Color(0xFF4ADE80), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ Aaj Claimed (1/1)",
                        color = Color(0xFF86EFAC),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            if (onBuyCoinsWithDiamonds != null || onBuyDiamondsWithCoins != null) {
                Spacer(modifier = Modifier.height(14.dp))
                DiamondCoinExchangePanel(
                    diamonds = diamonds,
                    coins = coins,
                    onDiamondToCoins = { diamondAmount ->
                        if (diamonds < diamondAmount || onBuyCoinsWithDiamonds == null) {
                            false
                        } else {
                            onBuyCoinsWithDiamonds(diamondAmount, diamondAmount * COINS_PER_DIAMOND)
                            true
                        }
                    },
                    onCoinsToDiamond = { coinAmount ->
                        val rewardDiamonds = coinAmount / COINS_PER_DIAMOND
                        if (coins < coinAmount || rewardDiamonds <= 0 || onBuyDiamondsWithCoins == null) {
                            false
                        } else {
                            onBuyDiamondsWithCoins(coinAmount, rewardDiamonds)
                            true
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isHindi) "बंद करें" else "Close",
                    color = Color.White.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DailyAutoCoinsRewardDialog(
    totalCoins: Int,
    onDismiss: () -> Unit,
    onOpenExchange: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .shadow(20.dp, RoundedCornerShape(28.dp))
            .testTag("daily_free_coins_popup"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF101F6B)
    ) {
        Column(
            modifier = Modifier
                .border(2.5.dp, ClubYellow, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ClubYellow.copy(alpha = 0.22f))
                    .border(2.5.dp, ClubYellow, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                GoldCoinIcon(size = 44.dp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Aaj ke 1000 Coins mile!",
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 21.sp,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "+1,000 Coins",
                color = Color(0xFF4ADE80),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Total Coins: $totalCoins • Roz 1 baar Free!",
                color = Color(0xFFE0E7FF),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            GlossyGameButton(
                text = "OK",
                topColor = LudoGreenTop,
                bottomColor = LudoGreenBottom,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                testTag = "daily_coins_ok_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenExchange),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Diamond se Coins kharidein",
                    color = Color(0xFF7DD3FC),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
