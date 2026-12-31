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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val UNIFORM_CARD_HEIGHT = 204.dp
private val UNIFORM_FOOTER_HEIGHT = 60.dp

/**
 * Uniform full-width featured game card matching user's exact spec:
 * 1. Full-width wide card
 * 2. Large game banner photo/illustration on top
 * 3. Bold game title overlaid on top of the photo
 * 4. Short tagline below on the left (e.g., बोलो + खेलो)
 * 5. Identical bright yellow PLAY pill button at bottom-right
 * 6. Exact same height (204.dp) on every single card!
 */
@Composable
fun UniformFeaturedGameCard(
    title: String,
    subtitle: String,
    isHindi: Boolean,
    footerColorStart: Color,
    footerColorEnd: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bannerResId: Int? = null,
    bannerContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val bodyFont = brandFontFamily(isHindi)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(UNIFORM_CARD_HEIGHT)
            .shadow(6.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .border(2.dp, ClubYellow, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        // TOP: Large full-bleed game photo/artwork with bold overlaid title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(footerColorStart)
        ) {
            if (bannerResId != null) {
                Image(
                    painter = painterResource(id = bannerResId),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (bannerContent != null) {
                bannerContent()
            }

            // Crisp dark gradient scrim along bottom edge so title is always bold & legible
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )

            // Large bold game name overlaid on top of the photo
            Text(
                text = title,
                color = PureWhite,
                style = TextStyle(
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 21.sp,
                    letterSpacing = 0.4.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        offset = Offset(0f, 3f),
                        blurRadius = 8f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        // BOTTOM: Uniform footer strip with short tagline (left) + identical yellow PLAY button (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(UNIFORM_FOOTER_HEIGHT)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(footerColorStart, footerColorEnd)
                    )
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subtitle,
                color = PureWhite.copy(alpha = 0.96f),
                fontFamily = bodyFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            )

            // Identical bright yellow PLAY button on every single card
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(38.dp)
                    .shadow(3.dp, RoundedCornerShape(50.dp))
                    .clip(RoundedCornerShape(50.dp))
                    .background(ClubYellow),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PLAY",
                    color = InkBlack,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

/**
 * Rich custom hero banner for Bhed Yudh:
 * Lush sunny green 5-lane meadow battlefield with CuteSheepSprite squads!
 */
@Composable
fun BhedYudhBannerArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF66BB6A), Color(0xFF43A047), Color(0xFF1B5E20))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 5 bright meadow lanes
            val laneW = size.width / 5f
            for (i in 0 until 5) {
                val laneColor = if (i % 2 == 0) Color(0xFF7CB342) else Color(0xFF558B2F)
                drawRect(
                    color = laneColor.copy(alpha = 0.7f),
                    topLeft = Offset(i * laneW, 0f),
                    size = Size(laneW, size.height)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(i * laneW, 0f),
                    end = Offset(i * laneW, size.height),
                    strokeWidth = 3f
                )
            }
            // Golden clash glow in center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEE58).copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(size.width * 0.56f, size.height * 0.44f),
                    radius = size.minDimension * 0.65f
                ),
                center = Offset(size.width * 0.56f, size.height * 0.44f),
                radius = size.minDimension * 0.65f
            )
        }

        // Facing sheep squads in the center battlefield
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CuteSheepSprite(skinId = "bhed", isEnemy = false, size = 62.dp, facingDown = false)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFFFFEE58))
                    .border(2.dp, Color(0xFFBF360C), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "VS",
                    color = Color(0xFFBF360C),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
            CuteSheepSprite(skinId = "bhed", isEnemy = true, size = 62.dp, facingDown = true)
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
                .offset(x = 0.dp)
        ) {
            CuteSheepSprite(skinId = "bhed", isEnemy = true, size = 44.dp, facingDown = true)
        }
    }
}

/**
 * Rich custom hero banner for Carrom Party Room:
 * Starry sky-blue halftone backdrop + caramel wooden Carrom board + red Queen & coins!
 */
@Composable
fun CarromBannerArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0284C7), Color(0xFF0EA5E9), Color(0xFF38BDF8))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Diagonal comic dots
            for (gx in 0..10) {
                for (gy in 0..5) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = 4.5f,
                        center = Offset(gx * (size.width / 10f), gy * (size.height / 5f))
                    )
                }
            }
            // Caramel wooden carrom board on right side
            val bs = size.minDimension * 1.15f
            val bx = size.width * 0.50f
            val by = -size.height * 0.12f
            rotate(degrees = -9f, pivot = Offset(bx + bs / 2f, by + bs / 2f)) {
                drawRoundRect(Color(0xFF5D2E0C), Offset(bx, by), Size(bs, bs), CornerRadius(24f, 24f))
                drawRoundRect(Color(0xFFF6DEB0), Offset(bx + 14f, by + 14f), Size(bs - 28f, bs - 28f), CornerRadius(16f, 16f))
                // Corner pockets
                val p = 26f
                listOf(
                    Offset(bx + p, by + p),
                    Offset(bx + bs - p, by + p),
                    Offset(bx + p, by + bs - p),
                    Offset(bx + bs - p, by + bs - p)
                ).forEach { pt ->
                    drawCircle(Color(0xFFF97316), 16f, pt)
                    drawCircle(Color(0xFF1A1A1A), 12f, pt)
                }
                // Red center circle
                val ctr = Offset(bx + bs / 2f, by + bs / 2f)
                drawCircle(Color(0xFFDC2626), bs * 0.16f, ctr, style = Stroke(width = 5f))
                drawCircle(Color(0xFFDC2626), bs * 0.08f, ctr)
                // White & black carrom coins
                drawCircle(Color(0xFFFFFFFF), 15f, Offset(ctr.x - 26f, ctr.y - 10f))
                drawCircle(Color(0xFF94A3B8), 15f, Offset(ctr.x - 26f, ctr.y - 10f), style = Stroke(3f))
                drawCircle(Color(0xFF111827), 15f, Offset(ctr.x + 24f, ctr.y + 8f))
                drawCircle(Color(0xFF6B7280), 15f, Offset(ctr.x + 24f, ctr.y + 8f), style = Stroke(3f))
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarBubble(R.drawable.img_khwaish_avatar_1797768513415, Color(0xFFFFEE58))
            Spacer(modifier = Modifier.width(6.dp))
            AvatarBubble(R.drawable.img_player_avatar_1797738287552, Color(0xFFFB923C))
        }
    }
}

/**
 * Rich custom hero banner for Domino 4 Player:
 * Emerald green felt table + glossy white red-pip domino tiles!
 */
@Composable
fun DominoBannerArt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF009B64), Color(0xFF006B43), Color(0xFF004D30))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle table arc
            drawArc(
                color = Color(0xFFFFD54F).copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(size.width * 0.06f, size.height * 0.08f),
                size = Size(size.width * 0.88f, size.height * 1.4f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // 3 angled crisp white domino tiles with red pips
            val tiles = listOf(
                Triple(size.width * 0.48f, size.height * 0.16f, -18f),
                Triple(size.width * 0.62f, size.height * 0.20f, 6f),
                Triple(size.width * 0.76f, size.height * 0.24f, 22f)
            )
            tiles.forEachIndexed { idx, (tx, ty, deg) ->
                val tw = 58f
                val th = 108f
                rotate(degrees = deg, pivot = Offset(tx + tw / 2f, ty + th / 2f)) {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.28f),
                        topLeft = Offset(tx + 5f, ty + 7f),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(tx, ty),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFFCBD5E1),
                        topLeft = Offset(tx, ty),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2.5f)
                    )
                    drawLine(
                        color = Color(0xFF94A3B8),
                        start = Offset(tx + 8f, ty + th / 2f),
                        end = Offset(tx + tw - 8f, ty + th / 2f),
                        strokeWidth = 3f
                    )
                    val pipColor = if (idx == 1) Color(0xFFD32F2F) else Color(0xFF1E293B)
                    drawCircle(pipColor, 6.5f, Offset(tx + tw * 0.30f, ty + th * 0.20f))
                    drawCircle(pipColor, 6.5f, Offset(tx + tw * 0.70f, ty + th * 0.34f))
                    drawCircle(Color(0xFFD32F2F), 6.5f, Offset(tx + tw * 0.50f, ty + th * 0.75f))
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 16.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(ClubYellow)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "BET: 4K",
                color = InkBlack,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AvatarBubble(@DrawableRes resId: Int, ringColor: Color) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .border(2.5.dp, ringColor, CircleShape)
    )
}
