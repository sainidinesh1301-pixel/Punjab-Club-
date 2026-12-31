package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

/**
 * Ice-blue (left) vs Fiery-red (right) atmospheric split backdrop
 * matching the user's exact PK Live Broadcast screenshot.
 */
@Composable
fun LiveBroadcastPkElementalBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val half = w / 2f

        // Base deep night navy/crimson split
        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF031933),
                    0.46f to Color(0xFF060E1F),
                    0.54f to Color(0xFF1F060A),
                    1.0f to Color(0xFF3A0B06)
                )
            )
        )

        // Left ice-blue radial glow + subtle shard streaks
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0EA5E9).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.14f, h * 0.62f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.14f, h * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.85f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.22f, h * 0.85f)
        )

        // Subtle ice-crystal lines on bottom-left
        val iceLines = listOf(
            Offset(0f, h * 0.78f) to Offset(w * 0.28f, h * 0.92f),
            Offset(w * 0.08f, h * 0.98f) to Offset(w * 0.24f, h * 0.74f),
            Offset(w * 0.18f, h * 0.95f) to Offset(w * 0.36f, h * 0.80f)
        )
        iceLines.forEach { (start, end) ->
            drawLine(
                color = Color(0xFF7DD3FC).copy(alpha = 0.18f),
                start = start,
                end = end,
                strokeWidth = 3f
            )
        }

        // Right fiery-red/orange radial glow + warm embers
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFEA580C).copy(alpha = 0.34f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.68f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.88f, h * 0.68f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFEF4444).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.92f),
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.92f, h * 0.92f)
        )

        val embers = listOf(
            Triple(0.84f, 0.72f, 4f), Triple(0.92f, 0.60f, 3f),
            Triple(0.76f, 0.82f, 3.5f), Triple(0.95f, 0.84f, 5f),
            Triple(0.88f, 0.90f, 3f), Triple(0.70f, 0.76f, 2.5f)
        )
        embers.forEach { (fx, fy, rad) ->
            drawCircle(
                color = Color(0xFFFDBA74).copy(alpha = 0.45f),
                radius = rad,
                center = Offset(w * fx, h * fy)
            )
        }

        // Top vignette for clean header legibility
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black.copy(alpha = 0.72f),
                    0.20f to Color.Transparent,
                    0.82f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.62f)
                )
            ),
            size = Size(w, h)
        )

        // Very subtle center seam haze
        drawLine(
            color = Color.White.copy(alpha = 0.05f),
            start = Offset(half, 0f),
            end = Offset(half, h),
            strokeWidth = 2f
        )
    }
}

/**
 * Top header matching the screenshot:
 * (←) | [Avatar Name (+ Yellow)] | 3 Top Gifter Avatars | (74) | (≡)
 */
@Composable
fun LiveBroadcastTopHeader(
    hostName: String,
    hostAvatarRes: Int,
    viewerCount: Int,
    isHostFollowed: Boolean,
    isHindi: Boolean,
    onBack: () -> Unit,
    onFollowHost: () -> Unit,
    onHostClick: () -> Unit,
    onGifterClick: (String, Int) -> Unit,
    onOpenMenu: () -> Unit,
    bigSticker: ActiveBigSticker? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dark circular back arrow
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onBack)
                .testTag("live_room_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = PureWhite,
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Host Pill with purple ring + yellow '+' Follow button
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(50.dp))
                .background(Color.Black.copy(alpha = 0.48f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50.dp))
                .padding(start = 2.dp, end = 3.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clickable(onClick = onHostClick)
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = hostAvatarRes),
                        contentDescription = hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.8.dp, Color(0xFFA855F7), CircleShape)
                    )
                    if (bigSticker != null) {
                        SeatDpBigStickerOverlay(sticker = bigSticker)
                    }
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = hostName,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isHostFollowed) Color(0xFF22C55E) else Color(0xFFFACC15))
                    .clickable(onClick = onFollowHost)
                    .testTag("live_host_follow_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isHostFollowed) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (isHindi) "फॉलो" else "Follow Host",
                    tint = if (isHostFollowed) PureWhite else Color(0xFF1F2430),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Top 3 gifter circular avatars (200 green pill, 2 purple pill, 3rd avatar)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            TopGifterMiniAvatar(
                avatarRes = R.drawable.img_player_avatar_1797738287552,
                badgeText = "200",
                badgeBg = Color(0xFF15803D),
                crownColor = Color(0xFFFFD600),
                ringColor = Color(0xFFFFD600),
                onClick = { onGifterClick("Aman", R.drawable.img_player_avatar_1797738287552) }
            )
            TopGifterMiniAvatar(
                avatarRes = R.drawable.img_opponent_tiger_1797738288025,
                badgeText = "2",
                badgeBg = Color(0xFF6B21A8),
                crownColor = Color(0xFFCBD5E1),
                ringColor = Color(0xFFE2E8F0),
                onClick = { onGifterClick("Rohan", R.drawable.img_opponent_tiger_1797738288025) }
            )
            Image(
                painter = painterResource(id = R.drawable.img_opponent_fox_1797738286452),
                contentDescription = "Viewer",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                    .clickable { onGifterClick("Rajveer", R.drawable.img_opponent_fox_1797738286452) }
            )
        }

        Spacer(modifier = Modifier.width(5.dp))

        // Viewer Count Circle (74)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                .testTag("live_room_viewer_count"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$viewerCount",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Circular Menu button (≡)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onOpenMenu)
                .testTag("live_room_top_settings"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = "Room Settings",
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TopGifterMiniAvatar(
    avatarRes: Int,
    badgeText: String,
    badgeBg: Color,
    crownColor: Color,
    ringColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(32.dp)
            .height(38.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = avatarRes),
            contentDescription = "Top gifter",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .border(1.4.dp, ringColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(50.dp))
                .background(badgeBg)
                .border(0.8.dp, crownColor, RoundedCornerShape(50.dp))
                .padding(horizontal = 4.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = badgeText,
                color = PureWhite,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 9.sp
            )
        }
    }
}

/**
 * Clean Sub-Header matching screenshot:
 * Left: Purple Hexagon Shield [6] No.6   |   Right: [📅 Billboard]
 */
@Composable
fun LiveBroadcastSubHeader(
    elapsedTimeText: String,
    sentGiftsCount: Int,
    isHindi: Boolean,
    onOpenBillboard: () -> Unit,
    onOpenGiftGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Purple hexagon rank shield + No.6
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(end = 9.dp, top = 2.dp, bottom = 2.dp, start = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier.size(21.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.48f
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val angle = Math.toRadians((60 * i - 90).toDouble())
                            val px = cx + r * kotlin.math.cos(angle).toFloat()
                            val py = cy + r * kotlin.math.sin(angle).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, color = Color(0xFFA855F7))
                    drawPath(hex, color = Color(0xFFE9D5FF), style = Stroke(width = 1.6f))
                }
                Text(
                    text = "6",
                    color = PureWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                text = "No.6",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        // Right Billboard pill button
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50.dp))
                .background(Color.Black.copy(alpha = 0.56f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50.dp))
                .clickable(onClick = onOpenBillboard)
                .padding(horizontal = 11.dp, vertical = 5.dp)
                .testTag("live_room_top_announcement"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ViewList,
                contentDescription = "Billboard",
                tint = PureWhite,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isHindi) "बिलबोर्ड" else "Billboard",
                color = PureWhite,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Exact 50/50 Dual Split PK Video Stage matching Screenshot_20261223_021910_Ola_Party_46c6c393.jpg:
 * - Left pane: Host video + 3 blue-ringed armchair seats (innermost has blue mini crown!)
 * - Right pane: Opponent video + top-right frosted Follow pill + 3 red-ringed armchair seats (innermost has red mini crown!)
 * - Bottom-center seam: Flip-clock timer [0][1] : [1][5]
 * - Full-width glowing Cyan-vs-Orange bar with 3D Blue Diamond on left & 3D Red Diamond on right
 * - Score row: Blue ★ score  |  "Losing side: sing a song wit.."  |  score ★ Red
 */
@Composable
fun LiveBroadcastSplitPkStage(
    hostName: String,
    hostAvatarRes: Int,
    hostCoverRes: Int,
    challengerName: String,
    challengerAvatarRes: Int,
    challengerCoverRes: Int,
    isChallengerFollowed: Boolean,
    teamAScore: Int,
    teamBScore: Int,
    countdownSeconds: Int,
    zoomScale: Float,
    isHindi: Boolean,
    punishmentText: String = "Losing side: sing a song wit..",
    onHostClick: () -> Unit,
    onChallengerClick: () -> Unit,
    onFollowChallenger: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenPkModal: () -> Unit,
    onEndPk: () -> Unit,
    onBoostTeamA: () -> Unit = onOpenPkModal,
    onPunishmentClick: () -> Unit = onOpenPkModal,
    modifier: Modifier = Modifier
) {
    val total = (teamAScore + teamBScore).coerceAtLeast(1)
    val rawRatio = if (teamAScore == 0 && teamBScore == 0) 0.5f else (teamAScore.toFloat() / total.toFloat()).coerceIn(0.14f, 0.86f)
    val animatedRatio by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = tween(durationMillis = 450),
        label = "pk_live_ratio"
    )
    val mins = (countdownSeconds / 60).coerceAtLeast(0)
    val secs = (countdownSeconds % 60).coerceAtLeast(0)
    val m1 = (mins / 10).toString()
    val m2 = (mins % 10).toString()
    val s1 = (secs / 10).toString()
    val s2 = (secs % 10).toString()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_split_pk_stage")
    ) {
        // 50/50 Split Dual Video Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(302.dp)
                .background(Color.Black)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // LEFT VIDEO: Host Broadcast (Blue side)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = onHostClick)
                ) {
                    Image(
                        painter = painterResource(id = hostCoverRes),
                        contentDescription = hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 0.5.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(78.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                )
                            )
                    )
                    // 3 blue-bordered sofa seats along bottom-left (3rd seat has blue crown!)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        PkSofaSeatCircle(
                            ringColor = Color(0xFF38BDF8),
                            hasCrown = false,
                            crownColor = Color(0xFF38BDF8),
                            testTag = "pk_blue_seat_1",
                            onClick = onOpenInvite
                        )
                        PkSofaSeatCircle(
                            ringColor = Color(0xFF38BDF8),
                            hasCrown = false,
                            crownColor = Color(0xFF38BDF8),
                            testTag = "pk_blue_seat_2",
                            onClick = onOpenInvite
                        )
                        PkSofaSeatCircle(
                            ringColor = Color(0xFF38BDF8),
                            hasCrown = true,
                            crownColor = Color(0xFF38BDF8),
                            glowStrong = true,
                            testTag = "pk_blue_seat_crown",
                            onClick = onHostClick
                        )
                    }
                }

                // RIGHT VIDEO: PK Opponent (Red/Orange side)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = onChallengerClick)
                ) {
                    Image(
                        painter = painterResource(id = challengerCoverRes),
                        contentDescription = challengerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 0.5.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(78.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                )
                            )
                    )

                    // Top-right frosted white Follow pill (exact match to screenshot!)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (isChallengerFollowed) Color(0xFF16A34A)
                                else Color.White.copy(alpha = 0.88f)
                            )
                            .clickable(onClick = onFollowChallenger)
                            .padding(start = 3.dp, end = 10.dp, top = 2.dp, bottom = 2.dp)
                            .testTag("live_challenger_follow_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Image(
                            painter = painterResource(id = challengerAvatarRes),
                            contentDescription = challengerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color.White, CircleShape)
                        )
                        Text(
                            text = if (isChallengerFollowed) {
                                if (isHindi) "फॉलोड" else "Followed"
                            } else {
                                if (isHindi) "फॉलो" else "Follow"
                            },
                            color = if (isChallengerFollowed) PureWhite else Color(0xFF1F2937),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    // 3 red-bordered sofa seats along bottom-right (1st/inner seat has red crown!)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        PkSofaSeatCircle(
                            ringColor = Color(0xFFEF4444),
                            hasCrown = true,
                            crownColor = Color(0xFFF97316),
                            glowStrong = true,
                            testTag = "pk_red_seat_crown",
                            onClick = onChallengerClick
                        )
                        PkSofaSeatCircle(
                            ringColor = Color(0xFFEF4444),
                            hasCrown = false,
                            crownColor = Color(0xFFF97316),
                            testTag = "pk_red_seat_2",
                            onClick = onOpenInvite
                        )
                        PkSofaSeatCircle(
                            ringColor = Color(0xFFEF4444),
                            hasCrown = false,
                            crownColor = Color(0xFFF97316),
                            testTag = "pk_red_seat_3",
                            onClick = onOpenInvite
                        )
                    }
                }
            }

            // Center crisp split line
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.22f))
            )

            // Top-center compact "✕ PK हटाएं" pill to collapse back to 1 single live room
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(50.dp))
                    .clickable(onClick = onEndPk)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
                    .testTag("live_end_pk_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = if (isHindi) "PK हटाएं" else "End PK",
                    tint = Color(0xFFFDE047),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (isHindi) "PK हटाएं" else "End PK",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                )
            }

            // Exact Bottom-Center Flip-Clock Timer: [0][1] : [1][5]
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenPkModal)
                    .testTag("live_pk_countdown_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TimerDigitBox(m1)
                TimerDigitBox(m2)
                Text(":", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 1.dp))
                TimerDigitBox(s1)
                TimerDigitBox(s2)
            }
        }

        // Exact Diamond PK Progress Bar (Cyan Left vs Orange-Red Right with 3D Blue & Red Diamonds!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clickable(onClick = onOpenPkModal)
                .testTag("live_pk_vs_bar"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .padding(horizontal = 18.dp)
            ) {
                val splitX = size.width * animatedRatio
                // Left cyan bar
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF06B6D4), Color(0xFF38BDF8)),
                        startX = 0f,
                        endX = splitX
                    ),
                    size = Size(splitX, size.height)
                )
                // Right fiery orange-red bar
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF97316), Color(0xFFDC2626)),
                        startX = splitX,
                        endX = size.width
                    ),
                    topLeft = Offset(splitX, 0f),
                    size = Size(size.width - splitX, size.height)
                )
                // Crisp glowing center line
                drawRect(
                    color = PureWhite.copy(alpha = 0.90f),
                    topLeft = Offset((splitX - 2f).coerceAtLeast(0f), 0f),
                    size = Size(4f, size.height)
                )
            }

            // Left 3D Glowing Blue Diamond
            GlowingDiamondEmblem(
                outerColor = Color(0xFF0EA5E9),
                innerLight = Color(0xFFE0F2FE),
                innerDark = Color(0xFF0284C7),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp)
                    .size(34.dp)
            )

            // Right 3D Glowing Red/Pink Diamond
            GlowingDiamondEmblem(
                outerColor = Color(0xFFFB7185),
                innerLight = Color(0xFFFFE4E6),
                innerDark = Color(0xFFE11D48),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp)
                    .size(34.dp)
            )
        }

        // Exact Score & Punishment Row: Blue ★ 0  |  [Losing side: sing a song wit..]  |  0 ★ Red
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onBoostTeamA)
                    .testTag("pk_blue_score_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = PureWhite, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = "$teamAScore",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }

            // Center dark punishment pill
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable(onClick = onPunishmentClick)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("pk_punishment_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = punishmentText,
                    color = PureWhite.copy(alpha = 0.90f),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenPkModal)
                    .testTag("pk_red_score_btn")
            ) {
                Text(
                    text = "$teamBScore",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = PureWhite, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun GlowingDiamondEmblem(
    outerColor: Color,
    innerLight: Color,
    innerDark: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Soft aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(outerColor.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(cx, cy)
        )

        // Outer diamond facet
        val outer = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.92f, cy)
            lineTo(cx, h * 0.92f)
            lineTo(w * 0.08f, cy)
            close()
        }
        drawPath(
            path = outer,
            brush = Brush.linearGradient(
                colors = listOf(innerLight, outerColor, innerDark),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        drawPath(path = outer, color = PureWhite.copy(alpha = 0.85f), style = Stroke(width = 2.2f))

        // Inner glossy facet
        val inner = Path().apply {
            moveTo(cx, h * 0.24f)
            lineTo(w * 0.74f, cy)
            lineTo(cx, h * 0.76f)
            lineTo(w * 0.26f, cy)
            close()
        }
        drawPath(
            path = inner,
            brush = Brush.verticalGradient(colors = listOf(PureWhite.copy(alpha = 0.82f), outerColor.copy(alpha = 0.5f)))
        )
    }
}

@Composable
private fun TimerDigitBox(digit: String) {
    Box(
        modifier = Modifier
            .size(width = 16.dp, height = 21.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.Black.copy(alpha = 0.68f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun PkSofaSeatCircle(
    ringColor: Color,
    hasCrown: Boolean,
    crownColor: Color,
    testTag: String,
    glowStrong: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(38.dp)
            .height(if (hasCrown) 44.dp else 38.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (hasCrown) {
            // Crisp mini colored crown vector matching screenshot
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(width = 16.dp, height = 10.dp)
            ) {
                val crown = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width * 0.16f, size.height * 0.20f)
                    lineTo(size.width * 0.50f, size.height * 0.65f)
                    lineTo(size.width * 0.50f, 0f)
                    lineTo(size.width * 0.84f, size.height * 0.65f)
                    lineTo(size.width, size.height * 0.20f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(crown, color = crownColor)
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .border(
                    width = if (glowStrong) 1.8.dp else 1.2.dp,
                    color = if (glowStrong) ringColor else ringColor.copy(alpha = 0.62f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Weekend,
                contentDescription = "PK Guest Seat",
                tint = PureWhite.copy(alpha = 0.70f),
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * Compact right-edge floating Rose gift pill matching the user's screenshot!
 */
@Composable
fun LiveBroadcastPromoStack(
    onOpenPkModal: () -> Unit,
    onOpenGiftSheet: () -> Unit,
    onOpenDailyPack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Right-edge dark floating pill with mini cover + wind + red rose
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                .background(Color.Black.copy(alpha = 0.58f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                .clickable(onClick = onOpenGiftSheet)
                .padding(horizontal = 6.dp, vertical = 5.dp)
                .testTag("live_promo_rose_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_punjab_club_sher_hero),
                contentDescription = "Rose Gift",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Text(
                text = "Gift",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        // Compact Lucky Pack button below
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))))
                .border(1.5.dp, PureWhite.copy(alpha = 0.85f), CircleShape)
                .clickable(onClick = onOpenDailyPack)
                .testTag("live_promo_lucky_pack"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Pack",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            )
        }
    }
}
