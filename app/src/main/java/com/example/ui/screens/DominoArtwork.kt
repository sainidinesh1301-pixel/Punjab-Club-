package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

internal data class DominoTile(
    val id: Int,
    val a: Int,
    val b: Int
) {
    val isDouble: Boolean get() = a == b
    val pipSum: Int get() = a + b
    fun matches(endValue: Int): Boolean = a == endValue || b == endValue
    fun orientedForRight(rightEnd: Int): DominoTile = if (a == rightEnd) this else DominoTile(id, b, a)
    fun orientedForLeft(leftEnd: Int): DominoTile = if (b == leftEnd) this else DominoTile(id, b, a)
}

internal enum class DominoSeat { BOTTOM_ME, LEFT, TOP, RIGHT }

internal data class DominoPlayerState(
    val seat: DominoSeat,
    val name: String,
    val coinsDisplay: String,
    val coinsK: Int,
    val level: Int,
    val isFemale: Boolean,
    val avatarRes: Int? = null,
    val isSmileyBot: Boolean = false,
    val letterAvatar: String? = null,
    val hand: List<DominoTile> = emptyList(),
    val ringColor: Color = ClubYellow
)

internal fun createDoubleSixDeck(): List<DominoTile> {
    val list = mutableListOf<DominoTile>()
    var id = 1
    for (i in 0..6) {
        for (j in i..6) {
            list.add(DominoTile(id = id++, a = i, b = j))
        }
    }
    return list.shuffled()
}

internal fun formatCoinK(k: Int): String = when {
    k >= 1000 -> {
        val m = k / 1000.0
        if (m % 1.0 == 0.0) "${m.toInt()}M" else String.format("%.2fM", m)
    }
    else -> "${k}K"
}

/**
 * Full-screen emerald green Domino felt table matching the uploaded Hago Dominoes screenshot:
 * - Soft radial emerald felt glow
 * - Thin inner oval/rounded rail border
 * - Subtle "HAGO" watermark centered on the felt
 * - Dark curved bottom rail with gold stitching and glowing cyan spotlights
 */
@Composable
internal fun DominoFeltTableBackground(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Rich emerald table felt gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF009B64), Color(0xFF007A4E), Color(0xFF005939)),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = h * 0.72f
                )
            )

            // Outer oval felt rail line
            val padX = w * 0.045f
            val padTop = h * 0.04f
            val padBot = h * 0.14f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(padX, padTop),
                size = Size(w - padX * 2f, h - padTop - padBot),
                cornerRadius = CornerRadius(w * 0.42f, w * 0.30f),
                style = Stroke(width = 3.5f)
            )

            // Subtle cyan rim lights along bottom corners
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.855f),
                    radius = w * 0.18f
                ),
                radius = w * 0.18f,
                center = Offset(w * 0.12f, h * 0.855f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.855f),
                    radius = w * 0.18f
                ),
                radius = w * 0.18f,
                center = Offset(w * 0.88f, h * 0.855f)
            )

            // Curved dark casino rim along bottom edge
            val rimPath = Path().apply {
                moveTo(0f, h * 0.83f)
                quadraticTo(w * 0.5f, h * 0.94f, w, h * 0.83f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(rimPath, color = Color(0xFF1F242D))

            // Dashed gold leather stitch line
            val stitchPath = Path().apply {
                moveTo(0f, h * 0.85f)
                quadraticTo(w * 0.5f, h * 0.96f, w, h * 0.85f)
            }
            drawPath(
                path = stitchPath,
                color = Color(0xFFFFD54F).copy(alpha = 0.65f),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }

        // Subtle Punjab Club watermark behind the center domino chain
        Text(
            text = "Punjab Club",
            color = Color(0xFF003F28).copy(alpha = 0.36f),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-42).dp)
        )
    }
}

/**
 * Crisp Domino tile with classic red dots (and dark red pips when dimmed/unplayable).
 */
@Composable
internal fun DominoTileView(
    tile: DominoTile,
    horizontal: Boolean,
    width: Dp,
    height: Dp,
    isPlayable: Boolean = true,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val bgTop = if (isPlayable) Color(0xFFFFFFFF) else Color(0xFF525860)
    val bgBottom = if (isPlayable) Color(0xFFE7EBEF) else Color(0xFF3E444B)
    val borderColor = when {
        isHighlighted -> ClubYellow
        isPlayable -> Color(0xFFBDC7D1)
        else -> Color(0xFF2E3339)
    }
    val pipColor = if (isPlayable) Color(0xFFD32F2F) else Color(0xFF8E1B1B)
    val dividerColor = if (isPlayable) Color(0xFF475569) else Color(0xFF22272C)

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .shadow(if (isPlayable) 5.dp else 1.dp, RoundedCornerShape(5.dp))
            .clip(RoundedCornerShape(5.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(if (isHighlighted) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(5.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .alpha(if (isPlayable) 1f else 0.9f)
    ) {
        if (horizontal) {
            Row(modifier = Modifier.fillMaxSize()) {
                DominoHalfPips(tile.a, pipColor, Modifier.weight(1f).fillMaxSize())
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .fillMaxSize()
                        .padding(vertical = 3.dp)
                        .background(dividerColor)
                )
                DominoHalfPips(tile.b, pipColor, Modifier.weight(1f).fillMaxSize())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                DominoHalfPips(tile.a, pipColor, Modifier.weight(1f).fillMaxSize())
                Box(
                    modifier = Modifier
                        .height(1.5.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp)
                        .background(dividerColor)
                )
                DominoHalfPips(tile.b, pipColor, Modifier.weight(1f).fillMaxSize())
            }
        }
    }
}

@Composable
private fun DominoHalfPips(value: Int, pipColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.padding(3.dp)) {
        val r = (size.minDimension * 0.135f).coerceAtLeast(2.2f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val lx = size.width * 0.22f
        val rx = size.width * 0.78f
        val ty = size.height * 0.22f
        val by = size.height * 0.78f

        val pts = when (value) {
            1 -> listOf(Offset(cx, cy))
            2 -> listOf(Offset(lx, ty), Offset(rx, by))
            3 -> listOf(Offset(lx, ty), Offset(cx, cy), Offset(rx, by))
            4 -> listOf(Offset(lx, ty), Offset(rx, ty), Offset(lx, by), Offset(rx, by))
            5 -> listOf(Offset(lx, ty), Offset(rx, ty), Offset(cx, cy), Offset(lx, by), Offset(rx, by))
            6 -> listOf(
                Offset(lx, ty), Offset(rx, ty),
                Offset(lx, cy), Offset(rx, cy),
                Offset(lx, by), Offset(rx, by)
            )
            else -> emptyList()
        }
        pts.forEach { pt ->
            drawCircle(color = pipColor, radius = r, center = pt)
        }
    }
}

/** Cute lime-green smiley face with glasses matching Nazar... at the top seat. */
@Composable
internal fun SmileyGlassesAvatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        drawCircle(color = Color(0xFF76FF03))
        drawCircle(color = Color(0xFFFFEA00), radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.52f))
        // Glasses frames
        drawCircle(Color.White, w * 0.14f, Offset(w * 0.36f, h * 0.45f))
        drawCircle(Color.White, w * 0.14f, Offset(w * 0.64f, h * 0.45f))
        drawCircle(Color(0xFF1B5E20), w * 0.055f, Offset(w * 0.36f, h * 0.45f))
        drawCircle(Color(0xFF1B5E20), w * 0.055f, Offset(w * 0.64f, h * 0.45f))
        drawArc(
            color = Color(0xFF33691E), startAngle = 15f, sweepAngle = 150f, useCenter = false,
            topLeft = Offset(w * 0.33f, h * 0.52f), size = Size(w * 0.34f, h * 0.22f),
            style = Stroke(width = w * 0.05f)
        )
    }
}

/** Player avatar badge with frame, gender+level pill, name, yellow coin pill, tile count, gift & optional alarm. */
@Composable
internal fun DominoPlayerBadge(
    player: DominoPlayerState,
    isActiveTurn: Boolean,
    turnSeconds: Int,
    onGiftClick: (() -> Unit)? = null,
    showDealerD: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Avatar circle with active golden turn glow
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isActiveTurn) 3.5.dp else 2.5.dp,
                        color = if (isActiveTurn) Color(0xFF67E8F9) else player.ringColor,
                        shape = CircleShape
                    )
                    .background(Color(0xFF0F2920)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    player.avatarRes != null -> Image(
                        painter = painterResource(id = player.avatarRes),
                        contentDescription = player.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                    player.isSmileyBot -> SmileyGlassesAvatar(Modifier.padding(3.dp))
                    player.letterAvatar != null -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFEA580C)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = player.letterAvatar,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp
                        )
                    }
                }
            }

            // Gold thumbs-up medal at top-right (or top-left for bottom player)
            Box(
                modifier = Modifier
                    .align(if (showDealerD) Alignment.TopStart else Alignment.TopEnd)
                    .offset(x = if (showDealerD) (-4).dp else 4.dp, y = (-4).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFB300))
                    .border(1.5.dp, PureWhite, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = PureWhite, modifier = Modifier.size(11.dp))
            }

            // Dealer "D" chip for bottom player
            if (showDealerD) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-6).dp, y = 2.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD97706))
                        .border(1.5.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("D", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }

            // Gender + Level pill (♀ 26 / ♂ 26 / ♀ 29 / ♀ 23)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = 4.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (player.isFemale) Color(0xFFEC4899) else Color(0xFF3B82F6))
                    .border(1.dp, PureWhite, RoundedCornerShape(50.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${if (player.isFemale) "F" else "M"}${player.level}",
                    color = PureWhite,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        // Name (except bottom player, keeping ultra-clean like screenshot)
        if (!showDealerD) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MicOff,
                    contentDescription = null,
                    tint = PureWhite.copy(alpha = 0.85f),
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = player.name,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Yellow coin balance pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.82f))
                .border(1.dp, ClubYellow, RoundedCornerShape(50.dp))
                .padding(horizontal = 7.dp, vertical = 1.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(ClubYellow),
                contentAlignment = Alignment.Center
            ) {
                Text("G", color = Color(0xFF92400E), fontSize = 7.sp, fontWeight = FontWeight.Black)
            }
            Text(
                text = formatCoinK(player.coinsK),
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            )
        }

        // Opponent extra row: gift box + live turn timer
        if (onGiftClick != null || isActiveTurn) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                if (onGiftClick != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onGiftClick)
                            .testTag("domino_gift_${player.seat.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "Send gift",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (isActiveTurn && !showDealerD) {
                    DominoAlarmBadge(seconds = turnSeconds)
                }
            }
        }
    }
}

/** Small blue vertical card-back badge displaying remaining domino tile count (6, 5, 4...). */
@Composable
internal fun DominoCountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 22.dp, height = 30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF2563EB))
            .border(1.5.dp, PureWhite, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$count",
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}

/** Red alarm clock countdown badge matching the Hago Dominoes screenshot. */
@Composable
internal fun DominoAlarmBadge(seconds: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color(0xFFDC2626))
            .border(2.dp, Color(0xFFFCA5A5), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Alarm,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = "$seconds",
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )
    }
}
