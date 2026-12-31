package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private data class PartyRoomCardData(
    val id: String,
    val title: String,
    val hostName: String,
    val avatarRes: Int,
    val coverRes: Int,
    val memberCount: Int,
    val seatsLabel: String? = null,
    val category: String // "recommend", "family", "video"
)

private val PartyMintTop = Color(0xFF53E098)
private val PartyAquaBottom = Color(0xFF34C4B4)
private val PartyGreen = Color(0xFF1EB955)
private val PartyPurpleStart = Color(0xFFC084FC)
private val PartyPurpleEnd = Color(0xFF9333EA)

private val partyRoomCards = listOf(
    PartyRoomCardData(
        id = "party_khwaish",
        title = "Khwaish",
        hostName = "Khwaish",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        coverRes = R.drawable.img_khwaish_holi_dance_1797768514090,
        memberCount = 1,
        seatsLabel = null,
        category = "recommend"
    ),
    PartyRoomCardData(
        id = "party_simran",
        title = "Simran",
        hostName = "Simran Kaur",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        coverRes = R.drawable.img_golden_temple,
        memberCount = 1,
        seatsLabel = "3 SEATS",
        category = "video"
    ),
    PartyRoomCardData(
        id = "party_neha",
        title = "Neha",
        hostName = "Neha Rani",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        coverRes = R.drawable.img_khwaish_holi_dance_1797768514090,
        memberCount = 1,
        seatsLabel = null,
        category = "family"
    ),
    PartyRoomCardData(
        id = "party_punjab",
        title = "Punjab Family\nClub",
        hostName = "Aman Gill",
        avatarRes = R.drawable.img_player_avatar_1797738287552,
        coverRes = R.drawable.img_punjab_club_sher_hero,
        memberCount = 1,
        seatsLabel = "2 SEATS",
        category = "family"
    ),
    PartyRoomCardData(
        id = "party_harpreet",
        title = "Harpreet Crew",
        hostName = "Harpreet",
        avatarRes = R.drawable.img_opponent_tiger_1797738288025,
        coverRes = R.drawable.img_opponent_tiger_1797738288025,
        memberCount = 3,
        seatsLabel = "2 SEATS",
        category = "video"
    ),
    PartyRoomCardData(
        id = "party_rohan",
        title = "Chai & Songs",
        hostName = "Rohan Verma",
        avatarRes = R.drawable.img_opponent_panda_1797738286384,
        coverRes = R.drawable.img_golden_temple,
        memberCount = 2,
        seatsLabel = "4 SEATS",
        category = "family"
    ),
    PartyRoomCardData(
        id = "party_vikram",
        title = "Ludo Night",
        hostName = "Vikramjeet",
        avatarRes = R.drawable.img_opponent_fox_1797738286452,
        coverRes = R.drawable.img_punjab_club_sher_hero,
        memberCount = 4,
        seatsLabel = "4 SEATS",
        category = "video"
    ),
    PartyRoomCardData(
        id = "party_anjali",
        title = "Masti Room",
        hostName = "Anjali Verma",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        coverRes = R.drawable.img_khwaish_holi_dance_1797768514090,
        memberCount = 5,
        seatsLabel = "3 SEATS",
        category = "recommend"
    )
)

@Composable
fun PartyRoomsGridScreen(
    isHindi: Boolean,
    onOpenRoom: (LiveStreamCard) -> Unit,
    extraPartyRooms: List<LiveStreamCard> = emptyList(),
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    var selectedFilter by remember { mutableIntStateOf(0) } // 0 = Recommend, 1 = Family, 2 = Multi-User Video
    var showSecretCallDialog by remember { mutableStateOf(false) }

    val allRooms = remember(extraPartyRooms) {
        extraPartyRooms.map { card ->
            PartyRoomCardData(
                id = card.id,
                title = card.roomTitle,
                hostName = card.hostName,
                avatarRes = card.avatarRes,
                coverRes = card.coverRes,
                memberCount = card.viewerCount,
                seatsLabel = "8 SEATS",
                category = "recommend"
            )
        } + partyRoomCards
    }

    val filteredRooms = remember(selectedFilter, allRooms) {
        when (selectedFilter) {
            1 -> allRooms.filter { it.category == "family" }
            2 -> allRooms.filter { it.category == "video" || it.seatsLabel != null }
            else -> allRooms
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("party_grid_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Exact filter chip row from screenshot: 🔥 Recommend | Family | Multi-User Video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    0 to "Recommend",
                    1 to "Family",
                    2 to "Multi-User Video"
                )
                chips.forEach { (idx, label) ->
                    val isSelected = selectedFilter == idx
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFFB300), Color(0xFFFFD54F))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFF3F4F8), Color(0xFFF3F4F8))
                                    )
                                }
                            )
                            .clickable {
                                selectedFilter = idx
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            .padding(horizontal = if (idx == 0) 12.dp else 13.dp, vertical = 7.dp)
                            .testTag("party_chip_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) PureWhite else Color(0xFF4B5563),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            // 2-Column Vibrant Mint-Green Radar Party Room Cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("party_rooms_grid"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRooms, key = { it.id }) { room ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.84f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(PartyMintTop, PartyAquaBottom)
                                )
                            )
                            .clickable {
                                onOpenRoom(
                                    LiveStreamCard(
                                        id = room.id,
                                        hostName = room.hostName,
                                        roomTitle = room.title.replace("\n", " "),
                                        viewerCount = room.memberCount,
                                        coverRes = room.coverRes,
                                        avatarRes = room.avatarRes
                                    )
                                )
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            .testTag("party_card_${room.id}")
                    ) {
                        // Subtle concentric circular radar/sound rings behind avatar
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height * 0.42f)
                            val ringColor = Color.White.copy(alpha = 0.22f)
                            val maxR = size.minDimension * 0.62f
                            for (step in 1..4) {
                                drawCircle(
                                    color = ringColor,
                                    radius = maxR * (step / 4f),
                                    center = center,
                                    style = Stroke(width = 1.6f)
                                )
                            }
                        }

                        // Top-RIGHT dark translucent SEATS badge (e.g., "3 SEATS", "2 SEATS")
                        if (room.seatsLabel != null) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(bottomStart = 10.dp))
                                    .background(Color.Black.copy(alpha = 0.34f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventSeat,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = room.seatsLabel,
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }

                        // Floating upper-left equalizer bubble
                        PartyEqBubble(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 14.dp, top = 26.dp)
                        )

                        // Floating lower-right equalizer bubble
                        PartyEqBubble(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 8.dp, top = 46.dp)
                        )

                        // Main centered column: Circular Host Photo + White "👤 1" pill + Room Name
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Image(
                                painter = painterResource(id = room.avatarRes),
                                contentDescription = room.hostName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, PureWhite, CircleShape)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Crisp white pill showing green person icon + viewer count
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(PureWhite)
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Members",
                                    tint = PartyGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${room.memberCount}",
                                    color = PartyGreen,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = room.title,
                                color = PureWhite,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                lineHeight = 16.sp,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Exact purple right-edge floating "गुप्त कॉल" (Secret Call) button from screenshot!
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 26.dp)
                .minimumInteractiveComponentSize()
                .shadow(8.dp, RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(PartyPurpleStart, PartyPurpleEnd)
                    )
                )
                .clickable {
                    showSecretCallDialog = true
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                .padding(start = 16.dp, end = 18.dp, top = 11.dp, bottom = 11.dp)
                .testTag("party_secret_call_fab"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "गुप्त कॉल",
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "गुप्त कॉल",
                color = PureWhite,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.5.sp
            )
        }
    }

    // Secret Call matching modal
    if (showSecretCallDialog) {
        AlertDialog(
            onDismissRequest = { showSecretCallDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "गुप्त कॉल (Voice Match)",
                    color = Color(0xFF141824),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "किसी ऑनलाइन दोस्त के साथ सुरक्षित वॉइस पार्टी रूम में जुड़ने के लिए तैयार हैं?",
                    color = Color(0xFF4B5563),
                    fontFamily = fontFamily,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSecretCallDialog = false
                        val picked = partyRoomCards.first()
                        onOpenRoom(
                            LiveStreamCard(
                                id = picked.id,
                                hostName = picked.hostName,
                                roomTitle = "गुप्त वॉइस कॉल रूम",
                                viewerCount = 2,
                                coverRes = picked.coverRes,
                                avatarRes = picked.avatarRes
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PartyPurpleEnd,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("secret_call_start_btn")
                ) {
                    Text("कॉल शुरू करें", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSecretCallDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("रद्द करें", color = Color(0xFF6B7280), fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PartyEqBubble(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.80f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val w = size.width * 0.22f
            val r = CornerRadius(w / 2f, w / 2f)
            drawRoundRect(PartyGreen, Offset(0f, size.height * 0.36f), Size(w, size.height * 0.64f), r)
            drawRoundRect(PartyGreen, Offset(size.width * 0.39f, size.height * 0.10f), Size(w, size.height * 0.90f), r)
            drawRoundRect(PartyGreen, Offset(size.width * 0.78f, size.height * 0.42f), Size(w, size.height * 0.58f), r)
        }
    }
}
