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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private enum class FriendCardAction {
    JOIN,   // शामिल हों (green equalizer pill + room banner)
    LIVE,   // लाइव (green equalizer pill + live banner)
    FOLLOW  // फ़ॉलो करें (yellow pill, no room banner)
}

private data class FriendItem(
    val id: String,
    val name: String,
    val avatarRes: Int,
    val age: Int,
    val isFemale: Boolean,
    val zodiacHindi: String,
    val badgeLabel: String = "गेम प्रो",
    val action: FriendCardAction,
    val roomTitle: String = "",
    val bannerRes: Int? = null,
    val viewerCount: Int = 0,
    val isOnline: Boolean = true
)

private val DostBg = Color(0xFFFFFFFF)
private val DostDivider = Color(0xFFF1F2F6)
private val DostTextPrimary = Color(0xFF141824)
private val DostTextMuted = Color(0xFF8A8F9D)
private val DostGreen = Color(0xFF1FB954)
private val DostGreenSoft = Color(0xFFEAFBF0)
private val DostYellow = Color(0xFFFFC400)
private val DostYellowText = Color(0xFFE5A400)
private val DostPinkBg = Color(0xFFFFE4EE)
private val DostPinkText = Color(0xFFEC4899)
private val DostBlueBg = Color(0xFFE0F2FE)
private val DostBlueText = Color(0xFF0284C7)

private val allClubFriends = listOf(
    FriendItem(
        id = "khwaish",
        name = "Khwaish",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        age = 24,
        isFemale = true,
        zodiacHindi = "वृश्चिक राशि",
        action = FriendCardAction.JOIN,
        roomTitle = "Holi Mein Holi Mein...",
        bannerRes = R.drawable.img_khwaish_holi_dance_1797768514090,
        viewerCount = 3,
        isOnline = true
    ),
    FriendItem(
        id = "simran",
        name = "SB^ Simran",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        age = 25,
        isFemale = true,
        zodiacHindi = "मकर राशि",
        action = FriendCardAction.LIVE,
        roomTitle = "Amritsar Night Live",
        bannerRes = R.drawable.img_golden_temple,
        viewerCount = 54,
        isOnline = true
    ),
    FriendItem(
        id = "neha",
        name = "Neha",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        age = 29,
        isFemale = true,
        zodiacHindi = "धनु राशि",
        action = FriendCardAction.JOIN,
        roomTitle = "La vida es así",
        bannerRes = R.drawable.img_punjab_club_sher_hero,
        viewerCount = 2,
        isOnline = true
    ),
    FriendItem(
        id = "snow",
        name = "snow",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        age = 28,
        isFemale = true,
        zodiacHindi = "मकर राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = true
    ),
    FriendItem(
        id = "lollipop",
        name = "lollipop",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        age = 26,
        isFemale = true,
        zodiacHindi = "वृश्चिक राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = true
    ),
    FriendItem(
        id = "deepak",
        name = "Deepak Sharma",
        avatarRes = R.drawable.img_opponent_fox_1797738286452,
        age = 29,
        isFemale = false,
        zodiacHindi = "मेष राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = false // Offline — strictly filtered out!
    ),
    FriendItem(
        id = "harpreet",
        name = "Harpreet MONI",
        avatarRes = R.drawable.img_opponent_tiger_1797738288025,
        age = 29,
        isFemale = false,
        zodiacHindi = "मेष राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = true
    ),
    FriendItem(
        id = "kajal",
        name = "LA TANA",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        age = 26,
        isFemale = true,
        zodiacHindi = "मकर राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = true
    ),
    FriendItem(
        id = "pooja",
        name = "Pooja Riyatii",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        age = 27,
        isFemale = true,
        zodiacHindi = "मेष राशि",
        action = FriendCardAction.JOIN,
        roomTitle = "FAMILIA",
        bannerRes = R.drawable.img_opponent_panda_1797738286384,
        viewerCount = 2,
        isOnline = true
    ),
    FriendItem(
        id = "aman",
        name = "Aman Agente",
        avatarRes = R.drawable.img_player_avatar_1797738287552,
        age = 31,
        isFemale = false,
        zodiacHindi = "वृश्चिक राशि",
        action = FriendCardAction.LIVE,
        roomTitle = "Punjab Club Party",
        bannerRes = R.drawable.img_punjab_club_sher_hero,
        viewerCount = 111,
        isOnline = true
    ),
    FriendItem(
        id = "rohan",
        name = "Rohan",
        avatarRes = R.drawable.img_opponent_panda_1797738286384,
        age = 28,
        isFemale = false,
        zodiacHindi = "वृश्चिक राशि",
        action = FriendCardAction.JOIN,
        roomTitle = "Música y regalos",
        bannerRes = R.drawable.img_opponent_fox_1797738286452,
        viewerCount = 4,
        isOnline = true
    ),
    FriendItem(
        id = "anjali",
        name = "Anjali",
        avatarRes = R.drawable.img_khwaish_avatar_1797768513415,
        age = 24,
        isFemale = true,
        zodiacHindi = "कन्या राशि",
        action = FriendCardAction.JOIN,
        roomTitle = "Mi Intención",
        bannerRes = R.drawable.img_golden_temple,
        viewerCount = 3,
        isOnline = true
    ),
    FriendItem(
        id = "vikram",
        name = "Vikramjeet",
        avatarRes = R.drawable.img_opponent_tiger_1797738288025,
        age = 27,
        isFemale = false,
        zodiacHindi = "तुला राशि",
        action = FriendCardAction.LIVE,
        roomTitle = "Ludo Live Room",
        bannerRes = R.drawable.img_opponent_tiger_1797738288025,
        viewerCount = 86,
        isOnline = true
    ),
    FriendItem(
        id = "rajveer",
        name = "Rajveer",
        avatarRes = R.drawable.img_player_avatar_1797738287552,
        age = 25,
        isFemale = false,
        zodiacHindi = "मकर राशि",
        action = FriendCardAction.LIVE,
        roomTitle = "Chai & Punjabi Songs",
        bannerRes = R.drawable.img_golden_temple,
        viewerCount = 62,
        isOnline = true
    ),
    FriendItem(
        id = "kiran",
        name = "Kiran Bala",
        avatarRes = R.drawable.img_clay_luna_avatar_1797745380585,
        age = 23,
        isFemale = true,
        zodiacHindi = "कर्क राशि",
        action = FriendCardAction.FOLLOW,
        isOnline = false // Offline — strictly filtered out!
    )
)

@Composable
fun OnlineFriendsSection(
    isHindi: Boolean,
    onSayHi: (String) -> Unit,
    onOpenProfile: (ClubMemberIdentity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)

    // Strictly show ONLY Online friends (offline ones never appear)
    val onlineFriends = remember { allClubFriends.filter { it.isOnline } }
    var followedLocalIds by remember { mutableStateOf(emptySet<String>()) }
    var activeRoom by remember { mutableStateOf<FriendItem?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DostBg)
            .testTag("online_friends_section")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("online_friends_list"),
            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
        ) {
            items(onlineFriends, key = { it.id }) { friend ->
                val isLocalFollowed = friend.id in followedLocalIds

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DostBg)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("online_friend_row_${friend.id}")
                ) {
                    // Top Row: Big Circle Avatar (+ green online dot) | Name, Age+Zodiac, गेम प्रो | Action Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onOpenProfile(
                                        ClubPostsStore.resolveIdentity(
                                            context = context,
                                            userIdOrName = friend.id,
                                            fallbackName = friend.name,
                                            fallbackAvatarRes = friend.avatarRes
                                        )
                                    )
                                }
                        ) {
                            Image(
                                painter = painterResource(id = friend.avatarRes),
                                contentDescription = friend.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, DostDivider, CircleShape)
                            )
                            // Green circular Online dot
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(DostGreen)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = friend.name,
                                color = DostTextPrimary,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Gender + Age tiny soft pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (friend.isFemale) DostPinkBg else DostBlueBg)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${if (friend.isFemale) "F" else "M"} ${friend.age}",
                                        color = if (friend.isFemale) DostPinkText else DostBlueText,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }

                                Text(
                                    text = ", ${friend.zodiacHindi}",
                                    color = DostTextMuted,
                                    fontFamily = fontFamily,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = friend.badgeLabel,
                                color = Color(0xFFB0B5C1),
                                fontFamily = fontFamily,
                                fontSize = 11.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Right Pill Button: शामिल हों / लाइव (green equalizer) OR फ़ॉलो करें (yellow outline)
                        when (friend.action) {
                            FriendCardAction.JOIN -> {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(DostGreenSoft)
                                        .border(1.2.dp, DostGreen.copy(alpha = 0.65f), RoundedCornerShape(50.dp))
                                        .clickable {
                                            activeRoom = friend
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("friend_join_${friend.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    EqualizerBarsIcon(color = DostGreen)
                                    Text(
                                        text = "शामिल हों",
                                        color = DostGreen,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            FriendCardAction.LIVE -> {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(DostGreenSoft)
                                        .border(1.2.dp, DostGreen.copy(alpha = 0.65f), RoundedCornerShape(50.dp))
                                        .clickable {
                                            activeRoom = friend
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("friend_live_${friend.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    EqualizerBarsIcon(color = DostGreen)
                                    Text(
                                        text = "लाइव",
                                        color = DostGreen,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            FriendCardAction.FOLLOW -> {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (isLocalFollowed) Color(0xFFF3F4F8) else PureWhite)
                                        .border(
                                            width = 1.4.dp,
                                            color = if (isLocalFollowed) Color(0xFFD5D9E4) else DostYellow,
                                            shape = RoundedCornerShape(50.dp)
                                        )
                                        .clickable {
                                            followedLocalIds = if (isLocalFollowed) {
                                                followedLocalIds - friend.id
                                            } else {
                                                followedLocalIds + friend.id
                                            }
                                            onSayHi(
                                                if (isLocalFollowed) {
                                                    "${friend.name} ko Unfollow kiya"
                                                } else {
                                                    "${friend.name} ko Follow kar liya!"
                                                }
                                            )
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("friend_follow_${friend.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isLocalFollowed) "फ़ॉलोइंग" else "फ़ॉलो करें",
                                        color = if (isLocalFollowed) DostTextMuted else DostYellowText,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    // Wide Rounded Room / Live Banner indented under name column (EXACTLY like video!)
                    if (friend.action != FriendCardAction.FOLLOW && friend.bannerRes != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 74.dp)
                                .height(98.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF141824))
                                .clickable { activeRoom = friend }
                                .testTag("friend_banner_${friend.id}")
                        ) {
                            // Subtle zoomed background fill
                            Image(
                                painter = painterResource(id = friend.bannerRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.38f)
                            )

                            // Centered sharp preview photo matching Hago's split framed live card
                            Image(
                                painter = painterResource(id = friend.bannerRes),
                                contentDescription = friend.roomTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth(0.56f)
                                    .height(98.dp)
                            )

                            // Bottom dark gradient scrim for crisp white text + viewer count
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                        )
                                    )
                            )

                            // Bottom-LEFT room title
                            Text(
                                text = friend.roomTitle,
                                color = PureWhite,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 10.dp, bottom = 8.dp, end = 64.dp)
                            )

                            // Bottom-RIGHT viewer icon + count
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Viewers",
                                    tint = PureWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${friend.viewerCount}",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = DostDivider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(start = 86.dp)
                )
            }
        }

        // Interactive Room / Live preview modal when tapping शामिल हों, लाइव, or banner
        val room = activeRoom
        if (room != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { activeRoom = null },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF14182B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (room.action == FriendCardAction.LIVE) Color(0xFFE53935) else DostGreen)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (room.action == FriendCardAction.LIVE) "● लाइव" else "● रूम",
                                    color = PureWhite,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(onClick = { activeRoom = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Image(
                            painter = painterResource(id = room.avatarRes),
                            contentDescription = room.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, DostGreen, CircleShape)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = room.name,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = room.roomTitle,
                            color = PureWhite.copy(alpha = 0.85f),
                            fontFamily = fontFamily,
                            fontSize = 13.5.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = DostYellow, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${room.viewerCount} लोग जुड़े हैं",
                                color = DostYellow,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                onSayHi("${room.name} ke room me join ho gaye!")
                                activeRoom = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DostGreen,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("room_modal_join_confirm")
                        ) {
                            Text(
                                text = "शामिल हों",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerBarsIcon(color: Color) {
    Canvas(modifier = Modifier.size(13.dp)) {
        val barWidth = size.width * 0.22f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        // 3 crisp vertical equalizer bars matching Hago's शामिल हों / लाइव icon
        drawRoundRect(
            color = color,
            topLeft = Offset(0f, size.height * 0.35f),
            size = Size(barWidth, size.height * 0.65f),
            cornerRadius = radius
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.39f, size.height * 0.12f),
            size = Size(barWidth, size.height * 0.88f),
            cornerRadius = radius
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.78f, size.height * 0.45f),
            size = Size(barWidth, size.height * 0.55f),
            cornerRadius = radius
        )
    }
}
