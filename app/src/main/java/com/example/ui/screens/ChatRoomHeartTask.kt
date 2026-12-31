package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private val HEART_LEVEL_TARGETS = listOf(20_000, 80_000, 240_000, 600_000, 1_400_000)

fun computeHeartLevel(points: Int): Int {
    return when {
        points >= 1_400_000 -> 5
        points >= 600_000 -> 4
        points >= 240_000 -> 3
        points >= 80_000 -> 2
        else -> 1
    }
}

fun heartLevelTarget(level: Int): Int =
    HEART_LEVEL_TARGETS.getOrElse((level - 1).coerceIn(0, HEART_LEVEL_TARGETS.lastIndex)) { 20_000 }

/**
 * Compact dark pill matching video frame 00:00: [💗 Lv. 1 Heart]
 */
@Composable
fun RoomHeartLevelPill(
    level: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .background(Color.Black.copy(alpha = 0.64f))
            .border(1.5.dp, Color(0xFFFF80AB).copy(alpha = 0.65f), RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag("room_heart_level_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        GlossyHeartCanvas(
            active = true,
            modifier = Modifier.size(23.dp)
        )
        Text(
            text = "Lv. $level Heart",
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.5.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Custom 3D glossy pink-magenta heart matching the video exactly (or silver-gray when inactive).
 */
@Composable
private fun GlossyHeartCanvas(
    active: Boolean,
    modifier: Modifier = Modifier,
    levelLabel: String? = null
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.50f, h * 0.88f)
                cubicTo(w * 0.08f, h * 0.58f, w * 0.02f, h * 0.24f, w * 0.28f, h * 0.14f)
                cubicTo(w * 0.41f, h * 0.09f, w * 0.48f, h * 0.20f, w * 0.50f, h * 0.27f)
                cubicTo(w * 0.52f, h * 0.20f, w * 0.59f, h * 0.09f, w * 0.72f, h * 0.14f)
                cubicTo(w * 0.98f, h * 0.24f, w * 0.92f, h * 0.58f, w * 0.50f, h * 0.88f)
                close()
            }
            val brush = if (active) {
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFA3C7), Color(0xFFFF3A82), Color(0xFFD81B60)),
                    start = Offset(w * 0.2f, h * 0.08f),
                    end = Offset(w * 0.85f, h * 0.92f)
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF)),
                    start = Offset(w * 0.2f, h * 0.08f),
                    end = Offset(w * 0.85f, h * 0.92f)
                )
            }
            drawPath(path = path, brush = brush)

            // Soft glossy white top-left sheen
            drawCircle(
                color = PureWhite.copy(alpha = if (active) 0.55f else 0.35f),
                radius = w * 0.085f,
                center = Offset(w * 0.29f, h * 0.31f)
            )
            drawCircle(
                color = PureWhite.copy(alpha = if (active) 0.35f else 0.20f),
                radius = w * 0.042f,
                center = Offset(w * 0.36f, h * 0.24f)
            )
        }
        if (levelLabel != null) {
            Text(
                text = levelLabel,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                modifier = Modifier.offset(y = (-1).dp)
            )
        }
    }
}

/**
 * Glossy Golden Smash Egg drawn with rich golden shading matching the video.
 */
@Composable
private fun GlossyGoldenEgg(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val eggPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.80f, h * 0.08f, w * 0.92f, h * 0.52f, w * 0.86f, h * 0.74f)
            cubicTo(w * 0.80f, h * 0.92f, w * 0.66f, h * 0.96f, w * 0.50f, h * 0.96f)
            cubicTo(w * 0.34f, h * 0.96f, w * 0.20f, h * 0.92f, w * 0.14f, h * 0.74f)
            cubicTo(w * 0.08f, h * 0.52f, w * 0.20f, h * 0.08f, w * 0.50f, h * 0.08f)
            close()
        }
        // Soft ground glow shadow
        drawOval(
            color = Color(0xFFF59E0B).copy(alpha = 0.25f),
            topLeft = Offset(w * 0.18f, h * 0.88f),
            size = Size(w * 0.64f, h * 0.11f)
        )
        drawPath(
            path = eggPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF7B2),
                    Color(0xFFFACC15),
                    Color(0xFFF59E0B),
                    Color(0xFFB45309)
                ),
                center = Offset(w * 0.38f, h * 0.32f),
                radius = w * 0.75f
            )
        )
        // Bright highlight sheen
        drawOval(
            color = PureWhite.copy(alpha = 0.62f),
            topLeft = Offset(w * 0.28f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.26f)
        )
    }
}

/**
 * Exact Chat Room Heart Task Bottom Sheet matching video 00:01–00:25:
 * - Orange→Hot-Pink gradient header bar ("Chat Room Heart Task" + X)
 * - Mini "received" marquee strip right under header
 * - "Instructions >" link (opens exact purple Chat Room Daily Task guide)
 * - Floating dark tooltip "You still have 🔨 ×N" with downward pointer arrow above Golden Egg
 * - Tilted Rocket Rush | Floating Glossy 3D Pink Heart (Lv. 1 ❤ 1 Heart) | Glossy Golden Egg
 * - Progress bar with coral bubble value pill floating RIGHT AT the fill position
 * - Exact peach→pink gradient SEND GIFT button
 * - Daily Task | Weekly Task tabs with orange underline & exact Hammer / Heart Gift task rows
 */
@Composable
fun ChatRoomHeartTaskSheet(
    heartPoints: Int,
    hammerCount: Int,
    diamondsGiftedToday: Int,
    isFollowingHost: Boolean,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSendGift: () -> Unit,
    onClaimHeartPoints: (Int, String) -> Unit,
    onEarnHammer: (String) -> Unit,
    onSmashEgg: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    val level = computeHeartLevel(heartPoints)
    val targetPoints = heartLevelTarget(level)
    val rawRatio = (heartPoints.toFloat() / targetPoints.toFloat()).coerceIn(0.03f, 1f)
    val progressFraction by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = tween(durationMillis = 450),
        label = "heart_task_progress"
    )
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Daily Task, 1 = Weekly Task
    var showInstructions by remember { mutableStateOf(false) }
    val claimedMap = remember { mutableStateMapOf<String, Boolean>() }

    // Subtle floating heart pulse matching video
    val infinite = rememberInfiniteTransition(label = "heart_float")
    val heartScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "heartScale"
    )
    val miniFloatY by infinite.animateFloat(
        initialValue = 4f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "miniFloatY"
    )

    BackHandler {
        if (showInstructions) showInstructions = false else onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(90f)
            .background(Color.Black.copy(alpha = 0.52f))
            .clickable(onClick = onDismiss)
            .testTag("heart_task_sheet_backdrop"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .testTag("chat_room_heart_task_sheet")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. Exact Coral-Orange to Hot-Pink Gradient Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF8833), Color(0xFFFF2F7D))
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isHindi) "चैट रूम हार्ट टास्क" else "Chat Room Heart Task",
                        color = PureWhite,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(48.dp)
                            .testTag("heart_task_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = PureWhite
                        )
                    }
                }

                // 2. Scrollable White Sheet Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 14.dp)
                ) {
                    // Subtle live "received" marquee strip + Instructions > link (matching 00:02–00:04)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_player_avatar_1797738287552),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = "received",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.sp
                            )
                            GlossyHeartCanvas(active = true, modifier = Modifier.size(13.dp))
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { showInstructions = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("heart_task_instructions_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "निर्देश" else "Instructions",
                                color = Color(0xFF374151),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // 3. Showcase Row: Rocket | Floating 3D Heart | Golden Egg (with floating tooltip above Egg!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        // Floating dark tooltip with triangle pointer RIGHT ABOVE Golden Egg
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 2.dp)
                                .zIndex(2f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF23252C))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Hammers left",
                                    color = PureWhite,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "×$hammerCount",
                                    color = Color(0xFFFDE047),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Canvas(modifier = Modifier.size(width = 12.dp, height = 6.dp)) {
                                val tri = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width / 2f, size.height)
                                    close()
                                }
                                drawPath(tri, color = Color(0xFF23252C))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 34.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Tilted Rocket Rush (no boxy frame!)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFFE4E6), Color.Transparent)
                                        )
                                    )
                                    .clickable { showInstructions = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "RUSH",
                                    color = Color(0xFFE11D48),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    modifier = Modifier.rotate(8f)
                                )
                            }

                            // Center: Big Glossy 3D Heart + floating tiny hearts
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.size(width = 132.dp, height = 104.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Ambient soft pink glow
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFFF4D8D).copy(alpha = 0.20f),
                                                    Color.Transparent
                                                ),
                                                radius = size.minDimension * 0.56f
                                            ),
                                            radius = size.minDimension * 0.56f
                                        )
                                    }
                                    // Orbiting mini hearts matching video animation
                                    GlossyHeartCanvas(
                                        active = true,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .offset(x = 12.dp, y = miniFloatY.dp - 8.dp)
                                            .size(16.dp)
                                            .rotate(-18f)
                                    )
                                    GlossyHeartCanvas(
                                        active = true,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-16).dp, y = (12 + miniFloatY * 0.5f).dp)
                                            .size(14.dp)
                                            .rotate(14f)
                                    )
                                    GlossyHeartCanvas(
                                        active = true,
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .offset(x = 2.dp, y = (miniFloatY * 0.3f).dp)
                                            .size(11.dp)
                                    )
                                    // Main Big Heart
                                    GlossyHeartCanvas(
                                        active = true,
                                        modifier = Modifier.size((92 * heartScale).dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Lv.",
                                        color = Color(0xFF1F2430),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    GlossyHeartCanvas(active = true, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "$level Heart",
                                        color = Color(0xFF1F2430),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            // Right: Glossy Golden Egg (exact video shape!)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(64.dp)
                                    .clickable(onClick = onSmashEgg)
                                    .testTag("heart_task_smash_egg"),
                                contentAlignment = Alignment.Center
                            ) {
                                GlossyGoldenEgg(modifier = Modifier.size(width = 48.dp, height = 58.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4. Progress Bar (0 ---- [286 pill at fill tip!] ---- 20,000)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0", color = Color(0xFF6B7280), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "%,d".format(targetPoints),
                                color = Color(0xFF6B7280),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val barMaxW = maxWidth
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color(0xFFE5E7EB))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressFraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFFFFB074), Color(0xFFFF4D8D))
                                                )
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                val pillOffset: Dp = (barMaxW * progressFraction - 18.dp).coerceIn(0.dp, barMaxW - 44.dp)
                                Box(
                                    modifier = Modifier
                                        .offset(x = pillOffset)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color(0xFFFF884D))
                                        .padding(horizontal = 7.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "%,d".format(heartPoints),
                                        color = PureWhite,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isHindi) {
                            "टास्क जल्दी पूरा करने के लिए ज्यादा वैल्यू के गिफ्ट भेजें"
                        } else {
                            "Send gifts with high value to complete task more quickly"
                        },
                        color = Color(0xFF9CA3AF),
                        fontFamily = fontFamily,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5. Exact peach-to-pink SEND GIFT button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFFB366), Color(0xFFFF6D8A))
                                )
                            )
                            .clickable(onClick = onSendGift)
                            .testTag("heart_task_send_gift_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isHindi) "गिफ्ट भेजें" else "SEND GIFT",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 6. Tabs: Daily Task | Weekly Task
                    Row(modifier = Modifier.fillMaxWidth()) {
                        HeartTaskTabItem(
                            label = if (isHindi) "दैनिक टास्क" else "Daily Task",
                            selected = selectedTab == 0,
                            testTag = "heart_tab_daily",
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        HeartTaskTabItem(
                            label = if (isHindi) "साप्ताहिक टास्क" else "Weekly Task",
                            selected = selectedTab == 1,
                            testTag = "heart_tab_weekly",
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    Spacer(modifier = Modifier.height(6.dp))

                    if (selectedTab == 0) {
                        val giftDone = diamondsGiftedToday >= 200
                        val stayDone = claimedMap["daily_stay_5"] == true
                        val subDone = (if (giftDone) 1 else 0) + (if (stayDone) 1 else 0)

                        SectionLabel(if (isHindi) "हैमर टास्क" else "Hammer task")
                        ExactTaskRowItem(
                            isHammer = true,
                            badge = "×1",
                            title = if (isHindi) "हैमर पाने के लिए नीचे के 2 टास्क पूरे करें" else "Complete the following 2 tasks to get hammers",
                            subtitle = if (isHindi) "पूर्ण $subDone/2" else "Completed $subDone/2",
                            buttonText = when {
                                claimedMap["daily_hammer_combo"] == true -> if (isHindi) "मिला" else "Claimed"
                                subDone >= 2 -> if (isHindi) "लें +1" else "Claim"
                                else -> if (isHindi) "अपूर्ण" else "Incomplete"
                            },
                            style = when {
                                claimedMap["daily_hammer_combo"] == true -> TaskBtnStyle.DONE
                                subDone >= 2 -> TaskBtnStyle.PINK
                                else -> TaskBtnStyle.GRAY
                            },
                            onAction = {
                                if (subDone >= 2 && claimedMap["daily_hammer_combo"] != true) {
                                    claimedMap["daily_hammer_combo"] = true
                                    onEarnHammer(if (isHindi) "+1 हैमर मिला!" else "+1 Hammer earned!")
                                }
                            }
                        )
                        ExactTaskRowItem(
                            isHammer = false,
                            badge = "×1",
                            title = if (isHindi) "200 डायमंड या अधिक के गिफ्ट भेजें" else "Task: send gifts worth greater or equal than 200 diamonds",
                            subtitle = if (diamondsGiftedToday > 0) "${diamondsGiftedToday.coerceAtMost(200)}/200 D" else null,
                            buttonText = when {
                                claimedMap["daily_gift_200"] == true -> if (isHindi) "मिला" else "Claimed"
                                giftDone -> if (isHindi) "लें +1" else "Claim"
                                else -> if (isHindi) "गिफ्ट भेजें" else "SEND GIFT"
                            },
                            style = if (claimedMap["daily_gift_200"] == true) TaskBtnStyle.DONE else TaskBtnStyle.PINK,
                            onAction = {
                                if (giftDone && claimedMap["daily_gift_200"] != true) {
                                    claimedMap["daily_gift_200"] = true
                                    onClaimHeartPoints(500, if (isHindi) "+500 हार्ट पॉइंट्स मिले!" else "+500 Heart points!")
                                } else {
                                    onSendGift()
                                }
                            }
                        )
                        ExactTaskRowItem(
                            isHammer = false,
                            badge = "×1",
                            title = if (isHindi) "रूम में 5 मिनट तक रुकें" else "Stay in the room for 5 mins",
                            buttonText = if (stayDone) (if (isHindi) "मिला" else "Claimed") else (if (isHindi) "अपूर्ण" else "Incomplete"),
                            style = if (stayDone) TaskBtnStyle.DONE else TaskBtnStyle.GRAY,
                            onAction = {
                                if (!stayDone) {
                                    claimedMap["daily_stay_5"] = true
                                    onClaimHeartPoints(200, if (isHindi) "+200 हार्ट पॉइंट्स!" else "+200 Heart points!")
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        SectionLabel(if (isHindi) "हार्ट गिफ्ट टास्क" else "Heart Gift Task")

                        ExactTaskRowItem(
                            isHammer = false,
                            badge = "×1",
                            title = if (isHindi) "होस्ट को फॉलो करें और रूम में 3 मिनट रुकें" else "Follow the host and stay in the room for 3 mins",
                            buttonText = if (claimedMap["heart_follow_3"] == true) "Claimed" else "Incomplete",
                            style = when {
                                claimedMap["heart_follow_3"] == true -> TaskBtnStyle.DONE
                                isFollowingHost -> TaskBtnStyle.PINK
                                else -> TaskBtnStyle.GRAY
                            },
                            onAction = {
                                if (isFollowingHost && claimedMap["heart_follow_3"] != true) {
                                    claimedMap["heart_follow_3"] = true
                                    onClaimHeartPoints(300, "+300 Heart points!")
                                }
                            }
                        )
                        val followClaimed = claimedMap["heart_follow"] == true
                        ExactTaskRowItem(
                            isHammer = false,
                            badge = "×1",
                            title = if (isHindi) "होस्ट को फॉलो करें" else "Follow the host",
                            buttonText = when {
                                followClaimed -> if (isHindi) "मिला" else "Claimed"
                                isFollowingHost -> if (isHindi) "लें +1" else "Claim"
                                else -> if (isHindi) "अपूर्ण" else "Incomplete"
                            },
                            style = when {
                                followClaimed -> TaskBtnStyle.DONE
                                isFollowingHost -> TaskBtnStyle.PINK
                                else -> TaskBtnStyle.GRAY
                            },
                            onAction = {
                                if (isFollowingHost && !followClaimed) {
                                    claimedMap["heart_follow"] = true
                                    onClaimHeartPoints(400, if (isHindi) "फॉलो टास्क पूरा (+400)!" else "Follow task claimed (+400)!")
                                }
                            }
                        )
                        ExactTaskRowItem(
                            isHammer = false,
                            badge = "×2",
                            title = if (isHindi) "होस्ट को फॉलो करें और रूम में 30 मिनट रुकें" else "Follow the host and stay in the room for 30 mins",
                            buttonText = if (isHindi) "अपूर्ण" else "Incomplete",
                            style = TaskBtnStyle.GRAY,
                            onAction = {}
                        )
                    } else {
                        // Exact Weekly Task rows from video 00:10–00:20
                        listOf(
                            "×5" to "\"Stay in a room you followed for 30 mins\" for 3 days in total",
                            "×10" to "\"Stay in a room you followed for 30 mins\" for 5 days in total",
                            "×20" to "\"Stay in a room you followed for 30 mins\" for 7 days in total"
                        ).forEach { (badge, text) ->
                            ExactTaskRowItem(
                                isHammer = false,
                                badge = badge,
                                title = text,
                                buttonText = if (isHindi) "अपूर्ण" else "Incomplete",
                                style = TaskBtnStyle.GRAY,
                                onAction = {}
                            )
                        }
                    }
                }
            }
        }
    }

    if (showInstructions) {
        ChatRoomDailyTaskGuideScreen(
            heartPoints = heartPoints,
            level = level,
            isHindi = isHindi,
            onBack = { showInstructions = false }
        )
    }
}

private enum class TaskBtnStyle { PINK, GRAY, DONE }

@Composable
private fun HeartTaskTabItem(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF1F2430) else Color(0xFF9CA3AF),
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(if (selected) Color(0xFFFF7A30) else Color.Transparent)
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color(0xFF9CA3AF),
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun ExactTaskRowItem(
    isHammer: Boolean,
    badge: String,
    title: String,
    subtitle: String? = null,
    buttonText: String,
    style: TaskBtnStyle,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Exact video square rounded pink-soft box with bottom-center badge ×1/×5/×10/×20
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            if (isHammer) listOf(Color(0xFFFFF7ED), Color(0xFFFFEDD5))
                            else listOf(Color(0xFFFFF1F2), Color(0xFFFFE4E6))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isHammer) {
                    Text("H", color = Color(0xFFB45309), fontSize = 20.sp, fontWeight = FontWeight.Black)
                } else {
                    GlossyHeartCanvas(
                        active = true,
                        modifier = Modifier
                            .size(30.dp)
                            .offset(y = (-2).dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFFF5277))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badge,
                    color = PureWhite,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 9.sp
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color(0xFF1F2430),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.5.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50.dp))
                .background(
                    when (style) {
                        TaskBtnStyle.PINK -> Color(0xFFFF6B81)
                        TaskBtnStyle.GRAY -> Color(0xFFF3F4F6)
                        TaskBtnStyle.DONE -> Color(0xFFDCFCE7)
                    }
                )
                .clickable(enabled = style == TaskBtnStyle.PINK, onClick = onAction)
                .padding(horizontal = 13.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buttonText,
                color = when (style) {
                    TaskBtnStyle.PINK -> PureWhite
                    TaskBtnStyle.GRAY -> Color(0xFF9CA3AF)
                    TaskBtnStyle.DONE -> Color(0xFF166534)
                },
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Exact Full-Screen Purple "Chat Room Daily Task" Guide matching video 00:26–00:42!
 */
@Composable
fun ChatRoomDailyTaskGuideScreen(
    heartPoints: Int,
    level: Int,
    isHindi: Boolean,
    onBack: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    var rewardsTab by remember { mutableIntStateOf(0) } // 0 = Chat Room Heart Task, 1 = Chat Room Chest Task

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(98f)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4C1D95), Color(0xFF6D28D9), Color(0xFF7E22CE), Color(0xFF581C87))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("chat_room_daily_task_guide")
    ) {
        // White Top Bar matching video 00:27
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(PureWhite)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1F2430))
            }
            Text(
                text = if (isHindi) "चैट रूम दैनिक टास्क" else "Chat Room Daily Task",
                color = Color(0xFF1F2430),
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.HelpOutline,
                contentDescription = null,
                tint = Color(0xFF374151),
                modifier = Modifier.padding(end = 14.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Neon Saturn-ring starry Hero Banner matching video 00:27
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Glowing cyan-pink planet ring behind text
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF22D3EE).copy(alpha = 0.7f), Color(0xFFF472B6).copy(alpha = 0.75f))
                        ),
                        topLeft = Offset(w * 0.14f, h * 0.24f),
                        size = Size(w * 0.72f, h * 0.56f),
                        style = Stroke(width = 10f)
                    )
                    drawCircle(
                        color = Color(0xFF38BDF8).copy(alpha = 0.65f),
                        radius = 4f,
                        center = Offset(w * 0.12f, h * 0.20f)
                    )
                    drawCircle(
                        color = Color(0xFFFDE047).copy(alpha = 0.75f),
                        radius = 5f,
                        center = Offset(w * 0.88f, h * 0.26f)
                    )
                    drawCircle(
                        color = Color(0xFFF472B6).copy(alpha = 0.70f),
                        radius = 4f,
                        center = Offset(w * 0.80f, h * 0.80f)
                    )
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.70f),
                        radius = 3f,
                        center = Offset(w * 0.20f, h * 0.76f)
                    )
                }
                Text(
                    text = "Chat Room Daily\nTask",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 31.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Card 1: 01 Chat Room Heart Task + 02 Chat Room Chest Task (exact video card!)
                OverlappingGuideCard(badge = "01 Chat Room Heart Task") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (lv in 1..5) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (lv <= level) Color(0xFFFFF1F2) else Color(0xFFF9FAFB))
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Lv $lv\nHeart",
                                    color = if (lv <= level) Color(0xFFFF2E7A) else Color(0xFF9CA3AF),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                GlossyHeartCanvas(
                                    active = lv <= level,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    // Inner Heart Progress Preview box matching video 00:27
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDF2F8))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Lv.", fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF1F2430))
                            GlossyHeartCanvas(active = true, modifier = Modifier.size(14.dp))
                            Text("$level Heart", fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF1F2430))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFE5E7EB))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((heartPoints.toFloat() / heartLevelTarget(level).toFloat()).coerceIn(0.08f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFFFFB074), Color(0xFFFF2E7A)))
                                    )
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0", color = Color(0xFF6B7280), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFFFF7A30))
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text("%,d".format(heartPoints), color = PureWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                            }
                            Text("%,d".format(heartLevelTarget(level)), color = Color(0xFF6B7280), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF3B82F6)))
                                )
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text("02 Chat Room Chest Task", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuideChestBox("Bronze\nChest", Color(0xFFD97706), "LV 1")
                        Text(">", color = Color(0xFF9CA3AF), fontWeight = FontWeight.Black, fontSize = 16.sp)
                        GuideChestBox("Silver\nChest", Color(0xFF64748B), "LV 2")
                        Text(">", color = Color(0xFF9CA3AF), fontWeight = FontWeight.Black, fontSize = 16.sp)
                        GuideChestBox("Golden\nChest", Color(0xFFEAB308), "LV 3")
                    }

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFFFF5277))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("TIP", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }
                        Text(
                            text = "After the Heart task reached Lv. 5, chest task will be unlocked. Complete the task to get corresponding rewards.",
                            color = Color(0xFF4B5563),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Card 2: Rocket Rush
                OverlappingGuideCard(badge = "Rocket Rush") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFE4E6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("RUSH", color = Color(0xFFE11D48), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                        Text(
                            text = "Send gifts during the rocket rush time to get 1.X Charisma boost. The more gifts you send, the higher chance you will win a prize after the rocket finishes rushing.",
                            color = Color(0xFF374151),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Card 3: Smash Eggs
                OverlappingGuideCard(badge = "Smash Eggs") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlossyGoldenEgg(modifier = Modifier.size(width = 46.dp, height = 56.dp))
                        Text(
                            text = "Complete particular tasks to get hammers every day. Use hammers to smash golden eggs and have a chance to get rare prizes.",
                            color = Color(0xFF374151),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Card 4: Heart Gift
                OverlappingGuideCard(badge = "Heart Gift") {
                    Text("Heart Gift Task", color = Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    ExactTaskRowItem(
                        isHammer = false, badge = "×1",
                        title = "Follow the host and stay in the room for 3 mins",
                        buttonText = "Incomplete", style = TaskBtnStyle.GRAY, onAction = {}
                    )
                    ExactTaskRowItem(
                        isHammer = false, badge = "×1",
                        title = "Follow the host",
                        buttonText = "Incomplete", style = TaskBtnStyle.GRAY, onAction = {}
                    )
                    ExactTaskRowItem(
                        isHammer = false, badge = "×2",
                        title = "Follow the host and stay in the room for 30 mins",
                        buttonText = "Incomplete", style = TaskBtnStyle.GRAY, onAction = {}
                    )
                }

                // Card 5: HAPPY TIME (exact dark purple chest showcase + reward table!)
                OverlappingGuideCard(badge = "HAPPY TIME") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF2E1065), Color(0xFF4C1D95), Color(0xFF1E1B4B))
                                )
                            )
                            .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text("30s", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(13.dp))
                                            Text("9,900", color = Color(0xFFFDE047), fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                                Text("X", color = PureWhite.copy(alpha = 0.65f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("HAPPY TIME", color = PureWhite, fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                Text("+10", color = Color(0xFFFDE047), fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 26.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    Text(
                        text = "After you complete every level of the chest tasks, the game \"Happy Time\" will start. Join the game to get random rewards.",
                        color = Color(0xFF4B5563),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    GuideTableHeader("Chest", "Charisma", "Chest Task Reward")
                    GuideRewardRow("Bronze", "1,400,000", "200~100000")
                    GuideRewardRow("Silver", "2,000,000", "200~1000000")
                    GuideRewardRow("Gold", "3,000,000", "200~2000000")
                }

                // Card 6: Host Rewards (exact 2 tabs + Lv.1..Lv.5 table matching 00:34!)
                OverlappingGuideCard(badge = "Host Rewards") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF3F4F6))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Chat Room Heart Task", "Chat Room Chest Task").forEachIndexed { idx, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (rewardsTab == idx) PureWhite else Color.Transparent)
                                    .clickable { rewardsTab = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = if (rewardsTab == idx) Color(0xFF1F2430) else Color(0xFF6B7280),
                                    fontWeight = if (rewardsTab == idx) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Text(
                        text = "Daily task is for the user on seat number 1. Complete different tasks so the user on seat number 1 will get different reward. Corresponding rewards will be sent at 00:00 every day.",
                        color = Color(0xFF6B7280),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )

                    if (rewardsTab == 0) {
                        GuideTableHeader("Heart", "Charisma", "Heart Task Reward")
                        HostHeartRewardRow("Lv1", "20,000", rewardText = "Badge", isCoin = false, isFrame = false)
                        HostHeartRewardRow("Lv2", "80,000", rewardText = "2000", isCoin = true, isFrame = false)
                        HostHeartRewardRow("Lv3", "240,000", rewardText = "1 days", isCoin = false, isFrame = true)
                        HostHeartRewardRow("Lv4", "600,000", rewardText = "1 days", isCoin = false, isFrame = true)
                        HostHeartRewardRow("Lv5", "1,400,000", rewardText = "1 days", isCoin = false, isFrame = true)
                    } else {
                        GuideTableHeader("Chest", "Charisma", "Chest Task Reward")
                        GuideRewardRow("Bronze", "1,400,000", "200~100000")
                        GuideRewardRow("Silver", "2,000,000", "200~1000000")
                        GuideRewardRow("Gold", "3,000,000", "200~2000000")
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlappingGuideCard(
    badge: String,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
        ) {
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 24.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
        }
        // Centered overlapping purple-blue pill banner
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(50.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF4338CA), Color(0xFF7C3AED), Color(0xFF3B82F6))
                    )
                )
                .border(1.5.dp, Color(0xFFC4B5FD), RoundedCornerShape(50.dp))
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text(
                text = badge,
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun GuideChestBox(label: String, tint: Color, badgeText: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.14f))
                .border(1.5.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(badgeText, color = tint, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color(0xFF374151),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GuideTableHeader(c1: String, c2: String, c3: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF3F4F6))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(c1, color = Color(0xFF6B7280), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, modifier = Modifier.weight(0.9f))
        Text(c2, color = Color(0xFF6B7280), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(c3, color = Color(0xFF6B7280), fontWeight = FontWeight.Bold, fontSize = 11.5.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
    }
}

@Composable
private fun GuideRewardRow(c1: String, c2: String, c3: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(c1, color = Color(0xFF374151), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
        Text(c2, color = Color(0xFF1F2430), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(c3, color = Color(0xFF1F2430), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
    }
}

@Composable
private fun HostHeartRewardRow(
    lv: String,
    charisma: String,
    rewardText: String,
    isCoin: Boolean,
    isFrame: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(0.9f), contentAlignment = Alignment.CenterStart) {
            GlossyHeartCanvas(
                active = true,
                levelLabel = lv,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = charisma,
            color = Color(0xFF1F2430),
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier.weight(1.1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when {
                    isCoin -> Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFACC15))
                            .border(2.dp, Color(0xFFB45309), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("C", color = Color(0xFF78350F), fontSize = 11.sp, fontWeight = FontWeight.Black) }
                    isFrame -> Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color(0xFF38BDF8), CircleShape)
                            .background(Color(0xFFE0F2FE))
                    )
                    else -> Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7))
                            .border(2.dp, Color(0xFFF59E0B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("B", color = Color(0xFFB45309), fontSize = 11.sp, fontWeight = FontWeight.Black) }
                }
                Text(rewardText, color = Color(0xFF4B5563), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
