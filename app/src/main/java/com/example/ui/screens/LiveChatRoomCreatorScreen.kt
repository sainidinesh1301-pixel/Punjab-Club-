package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private data class CreatorRoomCategory(
    val id: String,
    val label: String,
    val ringColors: List<Color>
)

private val creatorRoomCategories = listOf(
    CreatorRoomCategory("party", "Party", listOf(Color(0xFFFF4D94), Color(0xFFA855F7))),
    CreatorRoomCategory("ludo", "Ludo", listOf(Color(0xFFFFC107), Color(0xFFFF6D00))),
    CreatorRoomCategory("teen_patti", "Teen Patti", listOf(Color(0xFFEF4444), Color(0xFFF59E0B))),
    CreatorRoomCategory("carrom", "Carrom", listOf(Color(0xFF10B981), Color(0xFF06B6D4))),
    CreatorRoomCategory("cricket", "Cricket", listOf(Color(0xFF38BDF8), Color(0xFF2563EB)))
)

@Composable
fun LiveChatRoomCreatorScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    onLaunchRoom: (boardName: String, isLiveBoard: Boolean, isPublic: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 0 = Chat Room, 1 = Live Board
    var selectedType by remember { mutableIntStateOf(0) }
    // 0 = Party, 1 = Ludo, 2 = Teen Patti, 3 = Carrom, 4 = Cricket
    var selectedCategoryIdx by remember { mutableIntStateOf(0) }
    var isPublicRoom by remember { mutableStateOf(true) }
    var boardName by remember { mutableStateOf("") }
    var showEmptyNameWarning by remember { mutableStateOf(false) }
    val nameFocusRequester = remember { FocusRequester() }

    fun submitGo() {
        val clean = boardName.trim()
        if (clean.isEmpty()) {
            showEmptyNameWarning = true
            runCatching { nameFocusRequester.requestFocus() }
        } else {
            showEmptyNameWarning = false
            onLaunchRoom(clean, selectedType == 1, isPublicRoom)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0057FF))
            .testTag("live_chat_room_creator_screen")
    ) {
        // Full-screen blue sky, sunset sun, mountains & water backdrop
        Image(
            painter = painterResource(id = R.drawable.bg_chat_sunset_hills),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle scrims so white glowing text/buttons stay crisp over sky & sunset lake
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF001C5C).copy(alpha = 0.18f),
                            0.55f to Color.Transparent,
                            0.80f to Color(0xFF061138).copy(alpha = 0.34f),
                            1.0f to Color(0xFF040B29).copy(alpha = 0.62f)
                        )
                    )
                )
        )

        // Subtle radar rings & translucent audio-wave bubbles from Photo 1 overlaid on sky
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val radarCenter = Offset(44.dp.toPx(), topInset.toPx() + 34.dp.toPx())
            listOf(42.dp, 86.dp, 138.dp, 196.dp).forEachIndexed { idx, radiusDp ->
                drawCircle(
                    color = Color.White.copy(alpha = (0.14f - idx * 0.025f).coerceAtLeast(0.04f)),
                    radius = radiusDp.toPx(),
                    center = radarCenter,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            val bubbleSmallCenter = Offset(w * 0.78f, h * 0.24f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.20f),
                topLeft = Offset(bubbleSmallCenter.x - 20.dp.toPx(), bubbleSmallCenter.y - 16.dp.toPx()),
                size = Size(40.dp.toPx(), 32.dp.toPx()),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
            listOf(-8f to 10f, 0f to 16f, 8f to 10f).forEach { (dx, barH) ->
                drawLine(
                    color = Color.White.copy(alpha = 0.75f),
                    start = Offset(bubbleSmallCenter.x + dx.dp.toPx(), bubbleSmallCenter.y - (barH / 2f).dp.toPx()),
                    end = Offset(bubbleSmallCenter.x + dx.dp.toPx(), bubbleSmallCenter.y + (barH / 2f).dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val bigBubbleCenter = Offset(w * 0.88f, h * 0.39f)
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = 74.dp.toPx(),
                center = bigBubbleCenter
            )
            listOf(-20f to 26f, 0f to 42f, 20f to 26f).forEach { (dx, barH) ->
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(bigBubbleCenter.x + dx.dp.toPx(), bigBubbleCenter.y - (barH / 2f).dp.toPx()),
                    end = Offset(bigBubbleCenter.x + dx.dp.toPx(), bigBubbleCenter.y + (barH / 2f).dp.toPx()),
                    strokeWidth = 6.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset + 6.dp, bottom = bottomInset + 14.dp)
                .imePadding()
        ) {
            // Top bar: Back Arrow + Chat Room / Live Board toggle pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("creator_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isHindi) "वापस" else "Back",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(50.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val options = listOf(
                        Triple(0, "Chat Room", Icons.Rounded.Mic),
                        Triple(1, "Live Board", Icons.Rounded.Videocam)
                    )
                    options.forEach { (idx, label, icon) ->
                        val selected = selectedType == idx
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (selected) PureWhite else Color.Transparent)
                                .clickable { selectedType = idx }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                                .testTag(if (idx == 0) "creator_tab_chat_room" else "creator_tab_live_board"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color(0xFF0055FF) else PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                color = if (selected) Color(0xFF0055FF) else PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            // Large glowing CHAT title matching Photo 1 on deep blue sky
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Text(
                    text = if (selectedType == 0) "CHAT" else "LIVE",
                    style = TextStyle(
                        color = PureWhite.copy(alpha = 0.92f),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 54.sp,
                        letterSpacing = 2.sp,
                        shadow = Shadow(
                            color = Color(0xFF60D5FF).copy(alpha = 0.85f),
                            offset = Offset(0f, 3f),
                            blurRadius = 22f
                        )
                    )
                )
                Text(
                    text = "${creatorRoomCategories[selectedCategoryIdx].label} • ${if (selectedType == 0) "Chat Room" else "Live Board"}",
                    style = TextStyle(
                        color = Color(0xFFFFF3B0),
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.45f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f
                        )
                    )
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Public pill + Board Name underline input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50.dp))
                        .clickable { isPublicRoom = !isPublicRoom }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("creator_privacy_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isPublicRoom) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isPublicRoom) "Public" else "Private",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    if (boardName.isEmpty()) {
                        Text(
                            text = if (isHindi) "यहाँ रूम का नाम लिखें..." else "Enter room name...",
                            style = TextStyle(
                                color = PureWhite.copy(alpha = 0.72f),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f
                                )
                            )
                        )
                    }
                    BasicTextField(
                        value = boardName,
                        onValueChange = {
                            boardName = it.take(32)
                            if (showEmptyNameWarning && it.isNotBlank()) {
                                showEmptyNameWarning = false
                            }
                        },
                        singleLine = true,
                        cursorBrush = SolidColor(PureWhite),
                        textStyle = TextStyle(
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.55f),
                                offset = Offset(0f, 2f),
                                blurRadius = 8f
                            )
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitGo() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(nameFocusRequester)
                            .testTag("creator_board_name_input")
                    )
                }

                HorizontalDivider(
                    thickness = 1.8.dp,
                    color = if (showEmptyNameWarning) ClubYellow else PureWhite.copy(alpha = 0.78f)
                )

                AnimatedVisibility(
                    visible = showEmptyNameWarning,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = if (isHindi) "पहले रूम का नाम लिखें" else "Please enter a room name first",
                        style = TextStyle(
                            color = ClubYellow,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.65f),
                                offset = Offset(0f, 1f),
                                blurRadius = 6f
                            )
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Big glowing circular GO button in center
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(102.dp)
                        .shadow(18.dp, CircleShape, ambientColor = PureWhite, spotColor = Color(0xFFFFD84D))
                        .clip(CircleShape)
                        .border(2.5.dp, PureWhite.copy(alpha = 0.95f), CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .clickable { submitGo() }
                        .testTag("creator_go_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GO",
                        style = TextStyle(
                            color = Color(0xFF0055FF),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 29.sp,
                            shadow = Shadow(
                                color = Color(0xFF60A5FA).copy(alpha = 0.45f),
                                offset = Offset(0f, 2f),
                                blurRadius = 8f
                            )
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Bottom 5 bright glowing text options: Party, Ludo, Teen Patti, Carrom, Cricket
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                creatorRoomCategories.forEachIndexed { idx, cat ->
                    val isSelected = selectedCategoryIdx == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedCategoryIdx = idx }
                            .padding(vertical = 4.dp)
                            .testTag("creator_cat_${cat.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .shadow(
                                    elevation = if (isSelected) 12.dp else 4.dp,
                                    shape = RoundedCornerShape(50.dp),
                                    ambientColor = if (isSelected) ClubYellow else Color.Black,
                                    spotColor = if (isSelected) PureWhite else Color.Black
                                )
                                .clip(RoundedCornerShape(50.dp))
                                .background(Brush.linearGradient(cat.ringColors))
                                .border(
                                    width = if (isSelected) 2.2.dp else 1.2.dp,
                                    color = if (isSelected) ClubYellow else PureWhite.copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(50.dp)
                                )
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.label,
                                style = TextStyle(
                                    color = if (isSelected) ClubYellow else PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.75f),
                                        offset = Offset(0f, 1.5f),
                                        blurRadius = 6f
                                    )
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (isSelected) ClubYellow else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}
