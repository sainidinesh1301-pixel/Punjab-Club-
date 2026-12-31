package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.audio.RoomMusicController
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

data class LiveStreamCard(
    val id: String,
    val hostName: String,
    val roomTitle: String,
    val viewerCount: Int,
    val coverRes: Int,
    val avatarRes: Int
)

private data class LiveChatEntry(
    val id: Int,
    val sender: String,
    val text: String,
    val isGift: Boolean = false,
    val stickerEmoji: String? = null,
    val stickerResId: Int? = null,
    val stickerGifPath: String? = null,
    val isVipEmoji: Boolean = false,
    val expiresAtMillis: Long? = null
)

private data class LiveSeatSlot(
    val number: Int,
    val isLocked: Boolean = false,
    val occupantName: String? = null,
    val occupantId: String? = null,
    val avatarRes: Int? = null,
    val isMuted: Boolean = false,
    val isAdmin: Boolean = false
)

private val LiveBg = Color(0xFFFFFFFF)
private val LiveRed = Color(0xFFFF2E55)
private val LiveGreen = Color(0xFF22C55E)
private val LiveTextDark = Color(0xFF141824)
private val LiveTextMuted = Color(0xFF6B7280)

val sampleLiveStreams = listOf(
    LiveStreamCard("live_khwaish", "Khwaish", "Holi Dance Live", 58, R.drawable.img_khwaish_holi_dance_1797768514090, R.drawable.img_khwaish_avatar_1797768513415),
    LiveStreamCard("live_simran", "Simran Kaur", "Amritsar Night", 51, R.drawable.img_golden_temple, R.drawable.img_clay_luna_avatar_1797745380585),
    LiveStreamCard("live_aman", "Aman Gill", "Punjab Club Party", 55, R.drawable.img_punjab_club_sher_hero, R.drawable.img_player_avatar_1797738287552),
    LiveStreamCard("live_harpreet", "Harpreet", "Bhed Yudh Live", 112, R.drawable.img_opponent_tiger_1797738288025, R.drawable.img_opponent_tiger_1797738288025),
    LiveStreamCard("live_neha", "Neha Rani", "Punjabi Beats", 43, R.drawable.img_khwaish_avatar_1797768513415, R.drawable.img_khwaish_avatar_1797768513415),
    LiveStreamCard("live_rohan", "Rohan Verma", "Ludo Masti Night", 76, R.drawable.img_opponent_fox_1797738286452, R.drawable.img_opponent_fox_1797738286452),
    LiveStreamCard("live_vikram", "Vikramjeet", "Chill & Chat", 29, R.drawable.img_opponent_panda_1797738286384, R.drawable.img_opponent_panda_1797738286384),
    LiveStreamCard("live_anjali", "Anjali Verma", "Festive Vibes", 64, R.drawable.img_clay_luna_avatar_1797745380585, R.drawable.img_clay_luna_avatar_1797745380585),
    LiveStreamCard("live_rajveer", "Rajveer Singh", "Knife Hit Challenge", 88, R.drawable.img_player_avatar_1797738287552, R.drawable.img_player_avatar_1797738287552),
    LiveStreamCard("live_kajal", "Kajal Sharma", "Late Night Songs", 37, R.drawable.img_golden_temple, R.drawable.img_khwaish_avatar_1797768513415)
)

@Composable
fun LiveGridScreen(
    isHindi: Boolean,
    playerName: String,
    onOpenRoom: (LiveStreamCard) -> Unit,
    onOpenCreator: () -> Unit = {},
    extraLiveStreams: List<LiveStreamCard> = emptyList(),
    partyTabContent: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var activeTopTab by remember { mutableIntStateOf(0) } // 0 = लाइव, 1 = पार्टी
    var selectedRegionIdx by remember { mutableIntStateOf(0) }
    val regions = listOf("वैश्विक", "India", "Punjab")
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showRankingDialog by remember { mutableStateOf(false) }

    val filteredStreams = remember(searchQuery, selectedRegionIdx, extraLiveStreams) {
        val clean = searchQuery.trim().lowercase()
        val combined = extraLiveStreams + sampleLiveStreams
        val base = if (clean.isEmpty()) combined else {
            combined.filter {
                it.hostName.lowercase().contains(clean) || it.roomTitle.lowercase().contains(clean)
            }
        }
        when (selectedRegionIdx) {
            1 -> base.take(8)
            2 -> base.filter { it.hostName.contains("Simran") || it.hostName.contains("Aman") || it.hostName.contains("Harpreet") || it.hostName.contains("Khwaish") || it.hostName.contains("Rajveer") || it.id.startsWith("custom_") }
            else -> base
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LiveBg)
            .testTag("live_grid_screen")
    ) {
        // Header: लाइव | पार्टी on LEFT, Live Chat Room + Search + Trophy on RIGHT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LiveBg)
                .padding(top = topInset + 8.dp, bottom = 4.dp, start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val topTabs = listOf(
                    Triple(0, "लाइव", "live_header_tab_live"),
                    Triple(1, "पार्टी", "live_header_tab_party")
                )
                topTabs.forEach { (idx, label, tag) ->
                    val isSelected = activeTopTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { activeTopTab = idx }
                            .padding(vertical = 4.dp)
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) LiveTextDark else Color(0xFF9CA3AF),
                            fontFamily = fontFamily,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            fontSize = if (isSelected) 20.sp else 18.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (isSelected) ClubYellow else Color.Transparent)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .clickable { onOpenCreator() }
                        .padding(horizontal = 2.dp, vertical = 6.dp)
                        .testTag("live_chat_room_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF28E096), Color(0xFF14BFA6))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Live Chat Room",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                IconButton(
                    onClick = {
                        showSearchBar = !showSearchBar
                        if (!showSearchBar) searchQuery = ""
                    },
                    modifier = Modifier.testTag("live_search_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Live",
                        tint = LiveTextDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = { showRankingDialog = true },
                    modifier = Modifier.testTag("live_trophy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Top Hosts",
                        tint = LiveTextDark,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        if (showSearchBar && activeTopTab == 0) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Live host khoje...", fontFamily = fontFamily, fontSize = 13.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ClubYellow,
                    unfocusedBorderColor = Color(0xFFD5D9E4),
                    focusedTextColor = LiveTextDark,
                    unfocusedTextColor = LiveTextDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("live_search_input")
            )
        }

        if (activeTopTab == 1) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                partyTabContent()
            }
        } else {
            // Filter chips row matching screenshot: 🔥 Recommend | वैश्विक ▾
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFB300), Color(0xFFFFD54F))
                            )
                        )
                        .clickable {
                            selectedRegionIdx = 0
                            searchQuery = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("live_chip_recommend"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Recommend",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFFF3F4F8))
                        .clickable {
                            selectedRegionIdx = (selectedRegionIdx + 1) % regions.size
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("live_chip_region"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = regions[selectedRegionIdx],
                        color = Color(0xFF4B5563),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // 2-2 Column Scrollable Live Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("live_grid"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredStreams, key = { it.id }) { stream ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.76f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF141824))
                        .clickable { onOpenRoom(stream) }
                        .testTag("live_card_${stream.id}")
                ) {
                    Image(
                        painter = painterResource(id = stream.coverRes),
                        contentDescription = stream.hostName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top gradient for crisp badges
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                                )
                            )
                    )

                    // Top-LEFT red LIVE badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(LiveRed)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PureWhite)
                        )
                        Text(
                            text = "LIVE",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.5.sp
                        )
                    }

                    // Top-RIGHT viewer count pill (58, 51, 55...)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Viewers",
                            tint = PureWhite,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${stream.viewerCount}",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("live_viewers_${stream.id}")
                        )
                    }

                    // Bottom gradient scrim with host name + room title
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(74.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stream.hostName,
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stream.roomTitle,
                            color = PureWhite.copy(alpha = 0.85f),
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Warm golden फेमिली ग्रूप्स banner card spanning 2 columns (exact screenshot touch!)
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFF3D1), Color(0xFFF6D98F))
                            )
                        )
                        .clickable { activeTopTab = 1 }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "फेमिली ग्रूप्स",
                            color = LiveTextDark,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "अपने दोस्तों के साथ पार्टी रूम बनाएं!",
                            color = Color(0xFF6B5326),
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            R.drawable.img_khwaish_avatar_1797768513415,
                            R.drawable.img_clay_luna_avatar_1797745380585,
                            R.drawable.img_player_avatar_1797738287552
                        ).forEach { res ->
                            Image(
                                painter = painterResource(id = res),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, PureWhite, RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }
            }
        }
        }

        // Exact safety banner pinned at the bottom: "18+ Only, Safe Live"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF6F7FB))
                .border(1.dp, Color(0xFFE7E9F0))
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("live_safe_banner"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = LiveGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "18+ Only, Safe Live",
                color = LiveTextDark,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }

    // Top Live Hosts Trophy Dialog
    if (showRankingDialog) {
        AlertDialog(
            onDismissRequest = { showRankingDialog = false },
            containerColor = LiveBg,
            title = {
                Text(
                    text = "टॉप लाइव होस्ट",
                    color = LiveTextDark,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleLiveStreams.sortedByDescending { it.viewerCount }.take(5).forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${idx + 1}. ${s.hostName}",
                                color = LiveTextDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "${s.viewerCount} viewers",
                                color = LiveRed,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showRankingDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("बंद करें", color = LiveTextDark, fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiveRoomScreen(
    stream: LiveStreamCard,
    playerName: String,
    isHindi: Boolean,
    onBack: () -> Unit,
    initialIsPkActive: Boolean = true,
    showSeatsOverlay: Boolean = false,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val listState = rememberLazyListState()
    val voiceEngine = remember(context) { VoiceChangerAudioEngine(context) }
    DisposableEffect(voiceEngine) {
        onDispose { voiceEngine.release() }
    }

    var micOn by remember { mutableStateOf(false) }
    var voiceMode by remember { mutableStateOf(VoiceChangerMode.ORIGINAL) }
    var showVoiceChangerSheet by remember { mutableStateOf(false) }
    var showCommentInput by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var activeBigSticker by remember(stream.id) { mutableStateOf<ActiveBigSticker?>(null) }
    LaunchedEffect(activeBigSticker?.id) {
        val current = activeBigSticker
        if (current != null) {
            delay(current.durationMs)
            activeBigSticker = null
        }
    }
    var showGiftSheet by remember { mutableStateOf(false) }
    var giftSheetInitialTab by remember { mutableIntStateOf(0) }
    var giftSheetInitialSeat by remember { mutableIntStateOf(2) }
    var activeGiftShow by remember { mutableStateOf<ActiveGiftShow?>(null) }
    var activeSeatHitShow by remember { mutableStateOf<ActiveSeatHitShow?>(null) }
    var showPkBattleModal by remember { mutableStateOf(false) }
    var activeProfileTarget by remember { mutableStateOf<SeatProfileTarget?>(null) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showFullProfileScreen by remember { mutableStateOf(false) }
    var showDailyPackDialog by remember { mutableStateOf(false) }
    var showQuickPlusSheet by remember { mutableStateOf(false) }
    var showSeatLayoutSheet by remember { mutableStateOf(false) }
    var showLudoGame by remember { mutableStateOf(false) }
    var showTripleStarGame by remember { mutableStateOf(false) }
    var showCrazyZooGame by remember { mutableStateOf(false) }
    var showMagicLampGame by remember { mutableStateOf(false) }
    var showAnimalPopGame by remember { mutableStateOf(false) }
    var showCatOrDogGame by remember { mutableStateOf(false) }
    var showGreedyProGame by remember { mutableStateOf(false) }
    var showZooJackpotGame by remember { mutableStateOf(false) }
    var showSheepPuzzlesGame by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showInfoNotice by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var inviteTargetSeatNumber by remember(stream.id) { mutableStateOf<Int?>(null) }
    var dynamicSeatsOverlay by remember(stream.id, showSeatsOverlay) { mutableStateOf(showSeatsOverlay) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var showChannelScreen by remember { mutableStateOf(false) }
    var showEditTitleDialog by remember { mutableStateOf(false) }
    var liveTitle by remember(stream.id) { mutableStateOf(stream.roomTitle) }
    var draftTitle by remember(stream.id) { mutableStateOf(stream.roomTitle) }
    var roomAnnouncement by remember(stream.id) { mutableStateOf("") }
    var notificationAttemptsLeft by remember(stream.id) { mutableIntStateOf(3) }
    val liveThemeKey = "live_${stream.id}"
    var activeBgId by remember(stream.id) {
        mutableStateOf(RoomBackgroundStore.loadActiveBgId(context, liveThemeKey))
    }
    var activeCustomTheme by remember(stream.id) {
        mutableStateOf(
            RoomBackgroundStore.resolveUploadedById(context, activeBgId)?.let {
                RoomBackgroundStore.toCustomThemeItem(it)
            }
        )
    }
    var activeThemeIndex by remember(stream.id) {
        mutableIntStateOf(ThemeAdminAccess.loadRoomThemeIndex(context, liveThemeKey))
    }
    var allSeatsLocked by remember(stream.id) { mutableStateOf(false) }
    var safeModeEnabled by remember(stream.id) { mutableStateOf(true) }
    var queueEnabled by remember(stream.id) { mutableStateOf(false) }
    val musicController = remember(stream.id) { RoomMusicController(context.applicationContext) }
    DisposableEffect(stream.id) { onDispose { musicController.stopPlayback() } }
    var showMusicPlayerBar by remember(stream.id) { mutableStateOf(false) }
    var showMusicPlaylistScreen by remember(stream.id) { mutableStateOf(false) }
    var showAddMusicScreen by remember(stream.id) { mutableStateOf(false) }
    val musicEnabled = musicController.isPlaying
    var counterValue by remember(stream.id) { mutableIntStateOf(0) }
    val userProfile by UserProfileStore.observe(context).collectAsState()
    val myUserId = userProfile.userId.ifBlank { OWNER_USER_ID }
    val pendingRoomRequests by IdInviteStore.observePendingRequests().collectAsState()
    val acceptedJoins by IdInviteStore.observeAcceptedJoins().collectAsState()
    var selectedLiveSeatIdx by remember(stream.id) { mutableIntStateOf(-1) }
    val liveSeats = remember(stream.id) {
        val hostIdClean = IdInviteStore.resolveUserIdByName(stream.hostName)
            ?: if (UserProfileStore.isSelfUser(stream.hostName, playerName.ifBlank { "You" }, userProfile.nickname)) {
                myUserId
            } else {
                OWNER_USER_ID
            }
        mutableStateListOf(
            LiveSeatSlot(1, isLocked = false, occupantName = stream.hostName, occupantId = hostIdClean, avatarRes = stream.avatarRes),
            LiveSeatSlot(2),
            LiveSeatSlot(3),
            LiveSeatSlot(4),
            LiveSeatSlot(5),
            LiveSeatSlot(6),
            LiveSeatSlot(7),
            LiveSeatSlot(8)
        )
    }
    var sentGiftsCount by remember(stream.id) { mutableIntStateOf(0) }
    var isPkActive by remember(stream.id) { mutableStateOf(initialIsPkActive) }
    var isHostFollowed by remember(stream.id) { mutableStateOf(false) }
    var isChallengerFollowed by remember(stream.id) { mutableStateOf(false) }
    var pkTeamAScore by remember(stream.id) { mutableIntStateOf(0) }
    var pkTeamBScore by remember(stream.id) { mutableIntStateOf(0) }
    var pkSecondsLeft by remember(stream.id) { mutableIntStateOf(75) }
    var pkPunishmentIdx by remember(stream.id) { mutableIntStateOf(0) }
    val pkPunishments = remember {
        listOf(
            "Losing side: sing a song wit..",
            "Losing side: dance 30 sec..",
            "Losing side: mimicry challenge"
        )
    }
    var liveElapsedSeconds by remember(stream.id) { mutableIntStateOf(21 * 3600 + 40 * 60 + 35) }
    val challengerName = "Simran Kaur"
    val challengerAvatarRes = R.drawable.img_khwaish_avatar_1797768513415
    val challengerCoverRes = remember(stream.coverRes) {
        if (stream.coverRes != R.drawable.img_khwaish_holi_dance_1797768514090) {
            R.drawable.img_khwaish_holi_dance_1797768514090
        } else {
            R.drawable.img_clay_luna_avatar_1797745380585
        }
    }
    var draftMessage by remember { mutableStateOf("") }
    var toastMsg by remember { mutableStateOf<String?>(null) }
    val myName = playerName.ifBlank { "You" }
    val verifiedOwner by RoomBackgroundStore.observeVerifiedOwner(context).collectAsState()
    LaunchedEffect(showEmojiBar, showChannelScreen) {
        RoomBackgroundStore.loadVerifiedOwnerName(context)
    }
    val canManageThemes = verifiedOwner != null || ThemeAdminAccess.canManageThemes(myName)
    val blockedUserNames = remember(stream.id) { mutableStateListOf<String>() }
    val chatFocusRequester = remember { FocusRequester() }
    val isRoomAdmin by remember(stream.id) { mutableStateOf(true) }

    LaunchedEffect(stream.id) {
        while (true) {
            delay(1000L)
            liveElapsedSeconds += 1
            if (isPkActive) {
                pkSecondsLeft = if (pkSecondsLeft > 0) pkSecondsLeft - 1 else 59
            }
        }
    }

    LaunchedEffect(showCommentInput) {
        if (showCommentInput) {
            delay(80L)
            runCatching { chatFocusRequester.requestFocus() }
        }
    }
    fun adminOnlyNotice() {
        toastMsg = if (isHindi) "सिर्फ एडमिन (${stream.hostName}) ही इसे खोल सकता है!" else "Only Admin (${stream.hostName}) can open this!"
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micOn = true
            voiceEngine.startLiveMic(voiceMode)
            toastMsg = if (isHindi) "माइक चालू • ${voiceMode.labelEn}" else "Mic ON • ${voiceMode.labelEn}"
        } else {
            toastMsg = if (isHindi) "लाइव माइक के लिए परमिशन दें" else "Allow Mic permission for live voice FX"
        }
    }

    val chatEntries = remember(stream.id) {
        mutableStateListOf(
            LiveChatEntry(1, "Notice", "any violating content, please report it directly. Thank you for your understanding and support!"),
            LiveChatEntry(2, stream.hostName, "@$challengerName"),
            LiveChatEntry(3, "System", "Welcome to live streaming room!")
        )
    }
    var nextChatId by remember(stream.id) { mutableIntStateOf(4) }
    var nextBigStickerId by remember(stream.id) { mutableLongStateOf(1L) }

    LaunchedEffect(chatEntries.size) {
        if (chatEntries.isNotEmpty()) {
            runCatching {
                listState.animateScrollToItem((chatEntries.size - 1).coerceAtLeast(0))
            }
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2000L)
            toastMsg = null
        }
    }

    LaunchedEffect(acceptedJoins, stream.id) {
        val joinsForRoom = acceptedJoins.filter { it.roomId == stream.id }
        joinsForRoom.forEach { req ->
            val existingIdx = liveSeats.indexOfFirst { it.occupantId == req.toUserId }
            val chosenIdx = when {
                existingIdx >= 0 -> existingIdx
                req.targetSeatNumber != null -> {
                    val requested = liveSeats.indexOfFirst { it.number == req.targetSeatNumber && it.occupantName == null }
                    if (requested >= 1) requested else -1
                }
                else -> -1
            }.let { idx ->
                if (idx >= 0) idx
                else {
                    (1 until liveSeats.size).firstOrNull { !liveSeats[it].isLocked && liveSeats[it].occupantName == null }
                        ?: (1 until liveSeats.size).firstOrNull { liveSeats[it].occupantName == null }
                        ?: -1
                }
            }
            if (chosenIdx in liveSeats.indices) {
                val targetSeat = liveSeats[chosenIdx]
                liveSeats[chosenIdx] = targetSeat.copy(
                    isLocked = false,
                    occupantName = req.toUserName,
                    occupantId = req.toUserId,
                    avatarRes = req.toAvatarRes,
                    isMuted = false
                )
                if (!isPkActive) {
                    dynamicSeatsOverlay = true
                }
                chatEntries.add(
                    LiveChatEntry(
                        id = nextChatId++,
                        sender = req.toUserName,
                        text = "${req.toUserName} (ID: ${req.toUserId}) ne Seat #${targetSeat.number} join ki aur My Friends me save ho gaye!",
                        isGift = true
                    )
                )
                toastMsg = "${req.toUserName} (ID: ${req.toUserId}) Seat #${targetSeat.number} par aa gaye!"
            }
            inviteTargetSeatNumber = null
            IdInviteStore.consumeAcceptedJoin(req.requestId)
        }
    }

    val infinite = rememberInfiniteTransition(label = "live_room_motion")
    val roomZoom by infinite.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "roomZoom"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A12))
            .testTag("live_room_screen")
    ) {
        if (isPkActive) {
            // Exact Ice-Blue (left) vs Fiery-Red (right) elemental PK backdrop
            LiveBroadcastPkElementalBackdrop()
        } else {
            // Single full-screen Live Broadcast room when PK is removed!
            Box(modifier = Modifier.fillMaxSize().testTag("live_single_room_backdrop")) {
                Image(
                    painter = painterResource(id = stream.coverRes),
                    contentDescription = stream.hostName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = roomZoom
                            scaleY = roomZoom
                        }
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.62f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                            )
                        )
                )
            }
        }

        // Live Room Background (uploaded Photo/GIF or selected ready-made background from My background)
        val customLiveBg = activeCustomTheme
        val catalogLiveBg = ROOM_BG_CATALOG.firstOrNull { it.id == activeBgId }
        val liveTheme = PARTY_ROOM_THEMES.getOrElse(activeThemeIndex) { PARTY_ROOM_THEMES.first() }
        if (customLiveBg != null) {
            CustomRoomThemeBackdrop(theme = customLiveBg, modifier = Modifier.fillMaxSize())
        } else if (catalogLiveBg != null && activeBgId != "among_us") {
            RoomBgFullBackdrop(item = catalogLiveBg, modifier = Modifier.fillMaxSize())
        } else if (activeThemeIndex > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                liveTheme.top.copy(alpha = 0.45f),
                                liveTheme.mid.copy(alpha = 0.30f),
                                liveTheme.bottom.copy(alpha = 0.50f)
                            )
                        )
                    )
            )
        }

        val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val elapsedHrs = (liveElapsedSeconds / 3600) % 24
        val elapsedMins = (liveElapsedSeconds / 60) % 60
        val elapsedSecs = liveElapsedSeconds % 60
        val elapsedText = String.format("%02d:%02d:%02d", elapsedHrs, elapsedMins, elapsedSecs)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topInset, bottom = navBottomInset)
        ) {
            // 1. Top Header Bar (← | Host Pill + Yellow '+' Follow | Top Gifters | Viewers | ≡)
            LiveBroadcastTopHeader(
                hostName = stream.hostName,
                hostAvatarRes = stream.avatarRes,
                viewerCount = stream.viewerCount,
                isHostFollowed = isHostFollowed,
                isHindi = isHindi,
                onBack = onBack,
                onFollowHost = {
                    isHostFollowed = !isHostFollowed
                    toastMsg = if (isHostFollowed) {
                        if (isHindi) "${stream.hostName} को फॉलो किया!" else "Following ${stream.hostName}!"
                    } else {
                        if (isHindi) "अनफॉलो किया" else "Unfollowed"
                    }
                },
                onHostClick = {
                    activeProfileTarget = SeatProfileTarget(
                        seatNumber = 1,
                        userName = stream.hostName,
                        avatarRes = stream.avatarRes,
                        isAdmin = true,
                        isHost = true
                    )
                },
                onGifterClick = { name, res ->
                    activeProfileTarget = SeatProfileTarget(
                        seatNumber = null,
                        userName = name,
                        avatarRes = res
                    )
                },
                onOpenMenu = { showChannelScreen = true },
                bigSticker = activeBigSticker
            )

            // 2. Sub-Header Strip (No.6 | Live Timer | Billboard | Goal 0/1 ✈️)
            LiveBroadcastSubHeader(
                elapsedTimeText = elapsedText,
                sentGiftsCount = sentGiftsCount,
                isHindi = isHindi,
                onOpenBillboard = {
                    if (isRoomAdmin) showAnnouncementDialog = true else adminOnlyNotice()
                },
                onOpenGiftGoal = {
                    giftSheetInitialTab = 0
                    showGiftSheet = true
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 3. When PK is ON -> 50/50 split dual-camera PK stage.
            //    When PK is OFF / Live Board mode -> shows custom Board Title + interactive 8-Seat stage!
            if (isPkActive) {
                LiveBroadcastSplitPkStage(
                    hostName = stream.hostName,
                    hostAvatarRes = stream.avatarRes,
                    hostCoverRes = stream.coverRes,
                    challengerName = challengerName,
                    challengerAvatarRes = challengerAvatarRes,
                    challengerCoverRes = challengerCoverRes,
                    isChallengerFollowed = isChallengerFollowed,
                    teamAScore = pkTeamAScore,
                    teamBScore = pkTeamBScore,
                    countdownSeconds = pkSecondsLeft,
                    zoomScale = roomZoom,
                    isHindi = isHindi,
                    punishmentText = pkPunishments[pkPunishmentIdx % pkPunishments.size],
                    onHostClick = {
                        activeProfileTarget = SeatProfileTarget(
                            seatNumber = 1,
                            userName = stream.hostName,
                            avatarRes = stream.avatarRes,
                            isAdmin = true,
                            isHost = true
                        )
                    },
                    onChallengerClick = {
                        activeProfileTarget = SeatProfileTarget(
                            seatNumber = null,
                            userName = challengerName,
                            avatarRes = challengerAvatarRes
                        )
                    },
                    onFollowChallenger = {
                        isChallengerFollowed = !isChallengerFollowed
                        toastMsg = if (isChallengerFollowed) {
                            if (isHindi) "$challengerName को फॉलो किया!" else "Following $challengerName!"
                        } else {
                            if (isHindi) "अनफॉलो किया" else "Unfollowed"
                        }
                    },
                    onOpenInvite = { showInviteSheet = true },
                    onOpenPkModal = { showPkBattleModal = true },
                    onBoostTeamA = {
                        giftSheetInitialTab = 0
                        showGiftSheet = true
                    },
                    onPunishmentClick = {
                        pkPunishmentIdx = (pkPunishmentIdx + 1) % pkPunishments.size
                        toastMsg = pkPunishments[pkPunishmentIdx]
                    },
                    onEndPk = {
                        isPkActive = false
                        toastMsg = if (isHindi) "PK हट गया — अब सिर्फ 1 लाइव ब्रॉडकास्ट रूम है!" else "PK ended — Single live room active!"
                        chatEntries.add(
                            LiveChatEntry(
                                id = nextChatId++,
                                sender = "System",
                                text = if (isHindi) "PK बंद किया गया • अब 1 ही लाइव ब्रॉडकास्ट रूम चालू है" else "PK ended • Solo Live Broadcast room active"
                            )
                        )
                    }
                )
            } else if (dynamicSeatsOverlay) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.Black.copy(alpha = 0.44f))
                            .border(1.dp, Color(0xFF4BE39E).copy(alpha = 0.70f), RoundedCornerShape(50.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF28E096))
                        )
                        Text(
                            text = "LIVE BOARD • $liveTitle",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("live_board_title_pill")
                        )
                    }

                    // 2x4 Interactive Seats inside Live Board room
                    liveSeats.chunked(4).forEach { rowSeats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowSeats.forEach { seat ->
                                val idx = seat.number - 1
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            if (seat.occupantName != null) {
                                                activeProfileTarget = SeatProfileTarget(
                                                    seatNumber = seat.number,
                                                    userName = seat.occupantName,
                                                    avatarRes = seat.avatarRes ?: stream.avatarRes,
                                                    isSeatLocked = seat.isLocked,
                                                    isMuted = seat.isMuted,
                                                    isAdmin = seat.isAdmin || seat.number == 1,
                                                    isHost = seat.number == 1,
                                                    userId = seat.occupantId
                                                )
                                            } else {
                                                selectedLiveSeatIdx = idx
                                            }
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("live_board_seat_${seat.number}")
                                ) {
                                    val currentBigSticker = activeBigSticker
                                    val bigStickerSeatNumber = currentBigSticker?.let { big ->
                                        liveSeats.firstOrNull { it.occupantName == big.senderName }?.number ?: 1
                                    }
                                    Box(
                                        modifier = Modifier.size(54.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (seat.occupantName != null) Color.Black.copy(alpha = 0.45f)
                                                    else Color.White.copy(alpha = 0.14f)
                                                )
                                                .border(
                                                    width = if (seat.number == 1) 2.dp else 1.2.dp,
                                                    color = when {
                                                        seat.number == 1 -> ClubYellow
                                                        seat.isLocked -> Color(0xFFFF6B6B)
                                                        else -> Color.White.copy(alpha = 0.45f)
                                                    },
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (seat.occupantName != null) {
                                                Image(
                                                    painter = painterResource(id = seat.avatarRes ?: stream.avatarRes),
                                                    contentDescription = seat.occupantName,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                                )
                                            } else if (seat.isLocked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Locked seat",
                                                    tint = Color(0xFFFF9E9E),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Join seat ${seat.number}",
                                                    tint = PureWhite.copy(alpha = 0.85f),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        if (seat.number == bigStickerSeatNumber && currentBigSticker != null) {
                                            SeatDpBigStickerOverlay(sticker = currentBigSticker)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = seat.occupantName ?: "${seat.number}",
                                        color = PureWhite.copy(alpha = 0.90f),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (seat.occupantName != null && !seat.occupantId.isNullOrBlank()) {
                                        Text(
                                            text = "ID: ${seat.occupantId}",
                                            color = ClubYellow,
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Middle Area: Live Chat stream (Left) + Floating Promo Stack (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("live_room_chat_list"),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom)
                ) {
                    items(chatEntries, key = { it.id }) { entry ->
                        if (entry.stickerResId != null || !entry.stickerEmoji.isNullOrBlank() || !entry.stickerGifPath.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black.copy(alpha = 0.36f))
                                    .then(
                                        if (entry.isVipEmoji) {
                                            Modifier.border(1.2.dp, Color(0xFFFBBF24), RoundedCornerShape(14.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        val matchingSeat = liveSeats.find { it.occupantName == entry.sender }
                                        activeProfileTarget = SeatProfileTarget(
                                            seatNumber = matchingSeat?.number,
                                            userName = entry.sender,
                                            avatarRes = matchingSeat?.avatarRes ?: stream.avatarRes,
                                            isSeatLocked = matchingSeat?.isLocked ?: false,
                                            isMuted = matchingSeat?.isMuted ?: false,
                                            isAdmin = matchingSeat?.isAdmin ?: (entry.sender == stream.hostName),
                                            isHost = entry.sender == stream.hostName
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (entry.isVipEmoji) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFFF59E0B), Color(0xFFFFD54F))
                                                    )
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "VIP",
                                                color = Color(0xFF422006),
                                                fontFamily = PoppinsFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 9.5.sp,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.sender,
                                        color = Color(0xFF7DD3FC),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                if (!entry.stickerGifPath.isNullOrBlank()) {
                                    AnimatedGifStickerImage(
                                        filePath = entry.stickerGifPath,
                                        contentDescription = entry.text,
                                        size = 74.dp
                                    )
                                } else if (entry.stickerResId != null) {
                                    Image(
                                        painter = painterResource(id = entry.stickerResId),
                                        contentDescription = entry.text,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(70.dp)
                                    )
                                } else if (!entry.stickerEmoji.isNullOrBlank()) {
                                    Text(
                                        text = entry.stickerEmoji,
                                        fontSize = 46.sp,
                                        fontFamily = FontFamily.Default,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            entry.isGift -> Color(0xFFFF2E55).copy(alpha = 0.78f)
                                            entry.sender == "Notice" -> Color.Black.copy(alpha = 0.24f)
                                            entry.sender == "System" -> Color.Transparent
                                            else -> Color.Black.copy(alpha = 0.34f)
                                        }
                                    )
                                    .clickable(enabled = entry.sender != "System" && entry.sender != "Notice") {
                                        val matchingSeat = liveSeats.find { it.occupantName == entry.sender }
                                        activeProfileTarget = SeatProfileTarget(
                                            seatNumber = matchingSeat?.number,
                                            userName = entry.sender,
                                            avatarRes = matchingSeat?.avatarRes ?: stream.avatarRes,
                                            isSeatLocked = matchingSeat?.isLocked ?: false,
                                            isMuted = matchingSeat?.isMuted ?: false,
                                            isAdmin = matchingSeat?.isAdmin ?: (entry.sender == stream.hostName),
                                            isHost = entry.sender == stream.hostName
                                        )
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (entry.sender != "System" && entry.sender != "Notice") {
                                        Text(
                                            text = "${entry.sender}:",
                                            color = if (entry.isGift) PureWhite else Color(0xFF7DD3FC),
                                            fontFamily = PoppinsFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        text = entry.text,
                                        color = when (entry.sender) {
                                            "Notice" -> Color(0xFFFDE68A)
                                            "System" -> Color(0xFFE0F2FE)
                                            else -> PureWhite
                                        },
                                        fontFamily = fontFamily,
                                        fontSize = if (entry.sender == "Notice") 12.5.sp else 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Right-side floating mini promo widgets (PK LIVE 2026, PK Clash, Lucky Gift)
                LiveBroadcastPromoStack(
                    onOpenPkModal = {
                        if (!isPkActive) {
                            isPkActive = true
                            pkSecondsLeft = 59
                            toastMsg = if (isHindi) "PK बैटल चालू!" else "PK Battle started!"
                        } else {
                            showPkBattleModal = true
                        }
                    },
                    onOpenGiftSheet = {
                        giftSheetInitialTab = 0
                        showGiftSheet = true
                    },
                    onOpenDailyPack = { showDailyPackDialog = true }
                )
            }

            // Clean white pill chat box (no emoji panel!) with cyan #00C9FF Send arrow
            if (showCommentInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50.dp))
                            .background(PureWhite)
                            .padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { draftMessage = it },
                            placeholder = {
                                Text(
                                    "Send a message...",
                                    color = Color(0xFF9CA3AF),
                                    fontFamily = fontFamily,
                                    fontSize = 15.sp
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF1F2430),
                                unfocusedTextColor = Color(0xFF1F2430),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                cursorColor = Color(0xFF00C9FF)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(chatFocusRequester)
                                .testTag("live_comment_input")
                        )
                        IconButton(
                            onClick = {
                                showCommentInput = false
                                showEmojiBar = true
                            },
                            modifier = Modifier.testTag("live_comment_emoji_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                                contentDescription = "Emojis and stickers",
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val clean = draftMessage.trim()
                                if (clean.isNotEmpty()) {
                                    chatEntries.add(
                                        LiveChatEntry(
                                            id = nextChatId++,
                                            sender = playerName.ifBlank { "You" },
                                            text = clean
                                        )
                                    )
                                    draftMessage = ""
                                    showCommentInput = false
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00C9FF))
                                .testTag("live_comment_send")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = PureWhite)
                        }
                    }
                }
            }

            // 5. Clean Bottom Action Bar matching screenshot (+ | 💬 | 🔗 PK | ↪ | ⊞ | 🎤 | 😊 | 🎁)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.30f))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Quick "+" button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { showQuickPlusSheet = true }
                        .testTag("live_btn_plus"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Quick Actions",
                        tint = PureWhite,
                        modifier = Modifier.size(21.dp)
                    )
                }

                // Chat button (💬)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { showCommentInput = !showCommentInput }
                        .testTag("live_btn_comment"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Chat",
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // PK Link button (🔗)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPkActive) Color(0xFFEC4899).copy(alpha = 0.45f)
                            else Color.Black.copy(alpha = 0.56f)
                        )
                        .clickable {
                            if (!isPkActive) {
                                isPkActive = true
                                pkSecondsLeft = 75
                                toastMsg = if (isHindi) "PK बैटल चालू!" else "PK Battle started!"
                            } else {
                                showPkBattleModal = true
                            }
                        }
                        .testTag("live_btn_pk_link"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = "PK Battle",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Share / Invite button (↪)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { showInviteSheet = true }
                        .testTag("live_room_top_share"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Reply,
                        contentDescription = "Share Invite",
                        tint = PureWhite,
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer { scaleX = -1f }
                    )
                }

                // 4-Grid Games & Room Tools button (⊞)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { showSettingsSheet = true }
                        .testTag("live_bottom_settings"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Games and Room Tools",
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Mic / Voice Changer button (🎤)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(if (micOn) LiveGreen else Color.Black.copy(alpha = 0.56f))
                        .combinedClickable(
                            onClick = {
                                if (micOn) {
                                    micOn = false
                                    voiceEngine.stopLiveMic()
                                    liveSeats.indices.firstOrNull { liveSeats[it].occupantName == myName || it == 0 }?.let { idx ->
                                        liveSeats[idx] = liveSeats[idx].copy(isMuted = true)
                                    }
                                    toastMsg = if (isHindi) "माइक बंद (Mute)" else "Mic Muted"
                                } else {
                                    liveSeats.indices.firstOrNull { liveSeats[it].occupantName == myName || it == 0 }?.let { idx ->
                                        liveSeats[idx] = liveSeats[idx].copy(isMuted = false)
                                    }
                                    if (voiceEngine.hasMicPermission()) {
                                        micOn = true
                                        voiceEngine.startLiveMic(voiceMode)
                                        toastMsg = if (isHindi) "माइक खुल गया (Unmuted)!" else "Mic ON (Unmuted)!"
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onLongClick = {
                                showVoiceChangerSheet = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                        .testTag("live_btn_mic"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = if (micOn) "Mute Mic" else "Unmute Mic",
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                    if (voiceMode != VoiceChangerMode.ORIGINAL) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(voiceMode.badgeColor)
                                .border(1.dp, PureWhite, CircleShape)
                        )
                    }
                }

                // Emoji & Sticker Panel button (😊)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable {
                            showCommentInput = false
                            showEmojiBar = !showEmojiBar
                        }
                        .testTag("live_btn_emoji"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Emojis and stickers",
                        tint = Color(0xFFFCD34D),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Gift Box button (🎁)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(39.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFFACC15)))
                        )
                        .border(1.2.dp, PureWhite.copy(alpha = 0.85f), CircleShape)
                        .clickable {
                            giftSheetInitialTab = 0
                            showGiftSheet = true
                        }
                        .testTag("live_btn_gift"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Gift",
                        tint = PureWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Full-screen Party / Data / Settings overlay placed BELOW modals & toast so overlays float on top
        if (showChannelScreen) {
            PartyChannelAndSettingsScreen(
                roomTitle = liveTitle,
                hostName = stream.hostName,
                hostAvatarRes = stream.avatarRes,
                onlineCount = stream.viewerCount,
                billboardText = roomAnnouncement,
                activeThemeIndex = activeThemeIndex,
                giftCount = sentGiftsCount,
                allSeatsLocked = allSeatsLocked,
                isHindi = isHindi,
                isAdmin = isRoomAdmin,
                canManageThemes = canManageThemes,
                onBack = { showChannelScreen = false },
                onOpenEditTitle = {
                    if (isRoomAdmin) {
                        draftTitle = liveTitle
                        showEditTitleDialog = true
                    } else adminOnlyNotice()
                },
                onOpenBillboard = {
                    if (isRoomAdmin) showAnnouncementDialog = true else adminOnlyNotice()
                },
                onSelectTheme = { idx ->
                    activeCustomTheme = null
                    activeThemeIndex = idx
                    ThemeAdminAccess.saveRoomThemeIndex(context, liveThemeKey, idx)
                },
                roomKey = liveThemeKey,
                currentUserName = myName,
                selectedBgId = activeBgId,
                onSelectReadyBg = { item ->
                    activeBgId = item.id
                    activeCustomTheme = null
                    activeThemeIndex = item.mappedThemeIndex
                    RoomBackgroundStore.saveActiveBgId(context, liveThemeKey, item.id)
                    ThemeAdminAccess.saveRoomThemeIndex(context, liveThemeKey, item.mappedThemeIndex)
                },
                onSelectUploadedBg = { uploaded ->
                    val customItem = RoomBackgroundStore.toCustomThemeItem(uploaded)
                    activeBgId = uploaded.id
                    activeCustomTheme = customItem
                    RoomBackgroundStore.saveActiveBgId(context, liveThemeKey, uploaded.id)
                },
                onOpenInvite = { showInviteSheet = true },
                onToggleAllSeatsLock = { locked ->
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                    } else {
                        allSeatsLocked = locked
                        for (i in 1 until liveSeats.size) {
                            liveSeats[i] = liveSeats[i].copy(
                                isLocked = locked,
                                occupantName = if (locked) null else liveSeats[i].occupantName,
                                avatarRes = if (locked) null else liveSeats[i].avatarRes
                            )
                        }
                        toastMsg = if (locked) "सभी 7 सीटें लॉक" else "सभी सीटें अनलॉक"
                    }
                },
                onClearChat = {
                    chatEntries.clear()
                    toastMsg = if (isHindi) "लाइव चैट साफ कर दी गई" else "Live chat cleared"
                },
                onCloseRoom = {
                    showChannelScreen = false
                    onBack()
                },
                onNotify = { toastMsg = it }
            )
        }

        // Transient Toast
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF1A237E).copy(alpha = 0.94f))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Punjab Club Gifting & Seat Hit Sheet
        if (showGiftSheet) {
            ClubGiftAndHitSheet(
                isHindi = isHindi,
                senderName = myName,
                seatCount = liveSeats.size,
                initialTab = giftSheetInitialTab,
                initialSeat = giftSheetInitialSeat,
                onDismiss = { showGiftSheet = false },
                onSendGift = { gift, targetSeat ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = "$myName ne Seat $targetSeat wale ko ${gift.name} bheja!",
                            isGift = true
                        )
                    )
                    if (gift.price > 0) {
                        sentGiftsCount += 1
                        pkTeamAScore += gift.price
                    }
                    showGiftSheet = false
                    activeGiftShow = ActiveGiftShow(
                        id = System.currentTimeMillis(),
                        gift = gift,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onHitSeat = { hit, targetSeat ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = "$myName ne Seat $targetSeat wale ko ${hit.label} mara!",
                            isGift = true
                        )
                    )
                    showGiftSheet = false
                    activeSeatHitShow = ActiveSeatHitShow(
                        id = System.currentTimeMillis(),
                        item = hit,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onOpenPkBattle = {
                    showGiftSheet = false
                    showPkBattleModal = true
                }
            )
        }

        if (showInviteSheet) {
            PartyInviteSheet(
                roomTitle = liveTitle,
                isHindi = isHindi,
                onDismiss = {
                    inviteTargetSeatNumber = null
                    showInviteSheet = false
                },
                onNotify = { toastMsg = it },
                onShareToRoomChat = { msg ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = playerName.ifBlank { "You" },
                            text = msg,
                            isGift = true
                        )
                    )
                    showInviteSheet = false
                },
                roomId = stream.id,
                targetSeatNumber = inviteTargetSeatNumber,
                onInviteRequestSent = { showInviteSheet = false }
            )
        }

        if (showAnnouncementDialog) {
            PartyAnnouncementDialog(
                initialText = roomAnnouncement,
                attemptsLeft = notificationAttemptsLeft,
                onDismiss = { showAnnouncementDialog = false },
                onSave = { text, notifyMembers ->
                    roomAnnouncement = text
                    if (notifyMembers && notificationAttemptsLeft > 0) {
                        notificationAttemptsLeft -= 1
                    }
                    showAnnouncementDialog = false
                    if (text.isNotBlank()) {
                        chatEntries.add(
                            LiveChatEntry(
                                id = nextChatId++,
                                sender = if (isHindi) "घोषणा" else "Notice",
                                text = text,
                                isGift = true
                            )
                        )
                    }
                    toastMsg = if (notifyMembers) {
                        if (isHindi) "घोषणा सेव हुई और नोटिफिकेशन भेजा!" else "Saved & notified viewers!"
                    } else {
                        if (isHindi) "घोषणा सेव हो गई" else "Announcement saved"
                    }
                }
            )
        }

        if (showEditTitleDialog) {
            AlertDialog(
                onDismissRequest = { showEditTitleDialog = false },
                containerColor = Color(0xFF16192B),
                title = {
                    Text(
                        text = if (isHindi) "लाइव नाम बदलें" else "Edit Live Title",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                },
                text = {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { if (it.length <= 36) draftTitle = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = ClubYellow,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("live_edit_title_input")
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val clean = draftTitle.trim()
                            if (clean.isNotEmpty()) {
                                liveTitle = clean
                                toastMsg = if (isHindi) "लाइव नाम अपडेट हुआ!" else "Live title updated!"
                            }
                            showEditTitleDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF111827)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isHindi) "सेव करें" else "Save", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditTitleDialog = false }, modifier = Modifier.height(48.dp)) {
                        Text(if (isHindi) "रद्द करें" else "Cancel", color = Color.White.copy(alpha = 0.78f))
                    }
                }
            )
        }

        if (showVoiceChangerSheet) {
            VoiceChangerSheet(
                selectedMode = voiceMode,
                micOn = micOn,
                isHindi = isHindi,
                onSelectMode = { mode ->
                    voiceMode = mode
                    voiceEngine.updateMode(mode)
                    voiceEngine.playPreview(mode)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toastMsg = if (isHindi) "${mode.labelEn} (${mode.labelHi}) आवाज़ चालू!" else "${mode.labelEn} voice active!"
                },
                onTestVoice = {
                    voiceEngine.playPreview(voiceMode)
                    toastMsg = "${voiceMode.labelEn} voice preview"
                },
                onToggleLiveMic = {
                    if (micOn) {
                        micOn = false
                        voiceEngine.stopLiveMic()
                        toastMsg = if (isHindi) "माइक बंद" else "Mic OFF"
                    } else if (voiceEngine.hasMicPermission()) {
                        micOn = true
                        voiceEngine.startLiveMic(voiceMode)
                        toastMsg = if (isHindi) "माइक चालू • ${voiceMode.labelEn}" else "Mic ON • ${voiceMode.labelEn}"
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onDismiss = { showVoiceChangerSheet = false }
            )
        }

        if (showQuickPlusSheet) {
            PartyPlusToolsSheet(
                isHindi = isHindi,
                queueEnabled = queueEnabled,
                musicEnabled = musicEnabled,
                allSeatsLocked = allSeatsLocked,
                safeModeEnabled = safeModeEnabled,
                activeThemeIndex = activeThemeIndex,
                counterValue = counterValue,
                currentSeatCount = 8,
                onDismiss = { showQuickPlusSheet = false },
                onOpenSeatLayoutPicker = {
                    toastMsg = if (isHindi) "लाइव रूम में 8 सीटें ही फिक्स हैं" else "Live Room is fixed at 8 seats"
                },
                onToggleQueue = {
                    queueEnabled = !queueEnabled
                    toastMsg = if (queueEnabled) "कतार चालू" else "कतार बंद"
                },
                onToggleMusic = {
                    showMusicPlayerBar = true
                },
                onToggleAllSeatsLock = { checked ->
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                    } else {
                        allSeatsLocked = checked
                        for (i in 1 until liveSeats.size) {
                            liveSeats[i] = liveSeats[i].copy(
                                isLocked = checked,
                                occupantName = if (checked) null else liveSeats[i].occupantName,
                                avatarRes = if (checked) null else liveSeats[i].avatarRes
                            )
                        }
                        toastMsg = if (checked) "सभी सीटें लॉक" else "सभी सीटें खुल गईं"
                    }
                },
                onToggleSafeMode = { safeModeEnabled = it },
                onSelectTheme = { idx ->
                    if (!canManageThemes) return@PartyPlusToolsSheet
                    activeThemeIndex = idx
                    ThemeAdminAccess.saveRoomThemeIndex(context, liveThemeKey, idx)
                    val th = PARTY_ROOM_THEMES[idx]
                    toastMsg = "थीम: ${if (isHindi) th.labelHi else th.labelEn}"
                },
                onApplyTemplate = { title ->
                    liveTitle = title
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = "Template",
                            text = if (isHindi) "नया लाइव टेम्पलेट: $title" else "Template applied: $title",
                            isGift = true
                        )
                    )
                    toastMsg = "$title शुरू!"
                },
                onEditRoomName = {
                    draftTitle = liveTitle
                    showEditTitleDialog = true
                },
                onOpenRules = { showInfoNotice = true },
                onClearChat = {
                    chatEntries.clear()
                    chatEntries.add(LiveChatEntry(nextChatId++, "Safety", if (isHindi) "चैट साफ़ हो गई।" else "Chat cleared."))
                    toastMsg = if (isHindi) "चैट साफ़ हो गई" else "Chat cleared"
                },
                onLeaveRoom = onBack,
                onPostEvent = { text, isGift ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = playerName.ifBlank { "You" },
                            text = text,
                            isGift = isGift
                        )
                    )
                },
                onUpdateCounter = { counterValue = it },
                canManageThemes = canManageThemes
            )
        }

        // Compact dark seat popup menu (आमंत्रण, लॉक/अनलॉक, बैठें/बदलें) matching video
        if (selectedLiveSeatIdx in liveSeats.indices) {
            val seat = liveSeats[selectedLiveSeatIdx]
            val isAlreadySeated = liveSeats.any { it.occupantName == myName }
            CompactSeatPopupMenu(
                seatNumber = seat.number,
                isLocked = seat.isLocked,
                isUserAlreadySeated = isAlreadySeated,
                canToggleLock = isRoomAdmin,
                isHindi = isHindi,
                onDismiss = { selectedLiveSeatIdx = -1 },
                onInvite = {
                    inviteTargetSeatNumber = seat.number
                    selectedLiveSeatIdx = -1
                    showInviteSheet = true
                },
                onToggleLock = {
                    if (!isRoomAdmin) {
                        adminOnlyNotice()
                        selectedLiveSeatIdx = -1
                        return@CompactSeatPopupMenu
                    }
                    val newLock = !seat.isLocked
                    liveSeats[selectedLiveSeatIdx] = seat.copy(
                        isLocked = newLock,
                        occupantName = if (newLock) null else seat.occupantName,
                        occupantId = if (newLock) null else seat.occupantId,
                        avatarRes = if (newLock) null else seat.avatarRes,
                        isMuted = false
                    )
                    toastMsg = if (newLock) "सीट क्र.${seat.number} लॉक" else "सीट क्र.${seat.number} अनलॉक"
                    selectedLiveSeatIdx = -1
                },
                onSitOrSwitch = {
                    val oldIdx = liveSeats.indexOfFirst { it.occupantName == myName }
                    if (oldIdx >= 0 && oldIdx != selectedLiveSeatIdx) {
                        liveSeats[oldIdx] = liveSeats[oldIdx].copy(
                            occupantName = null,
                            occupantId = null,
                            avatarRes = null,
                            isMuted = false
                        )
                    }
                    liveSeats[selectedLiveSeatIdx] = seat.copy(
                        isLocked = false,
                        occupantName = myName,
                        occupantId = myUserId,
                        avatarRes = userProfile.avatarRes
                    )
                    toastMsg = if (oldIdx >= 0 && oldIdx != selectedLiveSeatIdx) {
                        if (isHindi) "सीट क्र.${seat.number} पर बदल गए!" else "Switched to Seat ${seat.number}!"
                    } else {
                        if (isHindi) "सीट क्र.${seat.number} पर बैठ गए!" else "Seated on Seat ${seat.number}!"
                    }
                    selectedLiveSeatIdx = -1
                }
            )
        }

        // Golden Chest -> Daily Gift Pack Dialog
        if (showDailyPackDialog) {
            AlertDialog(
                onDismissRequest = { showDailyPackDialog = false },
                containerColor = Color(0xFF2B180C),
                title = {
                    Text(
                        text = if (isHindi) "दैनिक उपहार पैक" else "Daily Gift Pack",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = if (isHindi) "लाइव रूम में आज का बोनस गिफ्ट और रोज़ स्टिकर पाएं।" else "Claim today's live room rose and celebration sticker!",
                        color = PureWhite.copy(alpha = 0.90f),
                        fontFamily = fontFamily,
                        fontSize = 13.5.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDailyPackDialog = false
                            sentGiftsCount += 1
                            chatEntries.add(
                                LiveChatEntry(
                                    id = nextChatId++,
                                    sender = playerName.ifBlank { "You" },
                                    text = if (isHindi) "दैनिक उपहार पैक प्राप्त किया!" else "Claimed Daily Gift Pack!",
                                    isGift = true
                                )
                            )
                            toastMsg = if (isHindi) "बधाई हो! गिफ्ट पैक मिल गया" else "Daily Gift Pack claimed!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE17D38)),
                        modifier = Modifier.height(48.dp)
                    ) { Text(if (isHindi) "पैक खोलें" else "Claim Pack", fontWeight = FontWeight.Black, color = PureWhite) }
                },
                dismissButton = {
                    TextButton(onClick = { showDailyPackDialog = false }, modifier = Modifier.height(48.dp)) {
                        Text(if (isHindi) "बंद करें" else "Close", color = PureWhite.copy(alpha = 0.78f))
                    }
                }
            )
        }

        // 4-Square Grid -> Tools & Gameplay + New Gameplay Sheet
        if (showSettingsSheet) {
            RoomGameplayToolsSheet(
                isHindi = isHindi,
                isRoomAdmin = isRoomAdmin,
                onDismiss = { showSettingsSheet = false },
                onOpenLudo = { showLudoGame = true },
                onOpenCrazyZoo = { showCrazyZooGame = true },
                onOpenTripleStar = { showTripleStarGame = true },
                onOpenMagicLamp = { showMagicLampGame = true },
                onOpenAnimalPop = { showAnimalPopGame = true },
                onOpenCatOrDog = { showCatOrDogGame = true },
                onOpenGreedyPro = { showGreedyProGame = true },
                onOpenZooJackpot = { showZooJackpotGame = true },
                onOpenBhedYudh = { showSheepPuzzlesGame = true },
                onTriggerTool = { _, chatText ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = playerName.ifBlank { "You" },
                            text = chatText,
                            isGift = true
                        )
                    )
                },
                adminSettingsContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "माइक रिक्वेस्ट लॉक करें" else "Lock Mic Requests",
                            color = PureWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = allSeatsLocked,
                            onCheckedChange = {
                                allSeatsLocked = it
                                toastMsg = if (it) "Mic requests locked" else "Mic requests unlocked"
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = ClubYellow)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "सेफ़्टी मोड" else "Safe Live Mode",
                            color = PureWhite,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = safeModeEnabled,
                            onCheckedChange = { safeModeEnabled = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = LiveGreen)
                        )
                    }
                    Button(
                        onClick = {
                            showSettingsSheet = false
                            showChannelScreen = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE17D38)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(if (isHindi) "पूरी रूम सेटिंग खोलें" else "Open Full Room Settings", fontWeight = FontWeight.Bold, color = PureWhite) }
                }
            )
        }

        // Community Safety Rules Dialog
        if (showInfoNotice) {
            AlertDialog(
                onDismissRequest = { showInfoNotice = false },
                containerColor = Color(0xFF2B180C),
                title = {
                    Text(
                        text = if (isHindi) "सुरक्षा नियम" else "Safety Rules",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Text(
                        text = if (isHindi) {
                            "1. सिर्फ सकारात्मक और सुरक्षित बातें करें।\n2. कोई भी गलत, जुआ, स्पैम या अवैध कंटेंट सख्त मना है।"
                        } else {
                            "1. Keep live audio and chat positive and safe.\n2. Illegal, gambling, or spam content is strictly prohibited."
                        },
                        color = PureWhite.copy(alpha = 0.90f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showInfoNotice = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ClubYellow, contentColor = Color(0xFF111827)),
                        modifier = Modifier.height(48.dp)
                    ) { Text("OK", fontWeight = FontWeight.Black) }
                }
            )
        }

        // Full-screen Gift & Seat Hit Animations
        FullScreenGiftAnimationOverlay(
            show = activeGiftShow,
            onFinished = { activeGiftShow = null }
        )
        FullScreenSeatHitOverlay(
            show = activeSeatHitShow,
            onFinished = { activeSeatHitShow = null }
        )

        if (showPkBattleModal) {
            PkBattleModal(
                isHindi = isHindi,
                teamAName = myName,
                teamBName = stream.hostName.ifBlank { "Guest User" },
                onDismiss = { showPkBattleModal = false },
                onPostEvent = { msg ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = msg,
                            isGift = true
                        )
                    )
                }
            )
        }

        // User Profile Card (opens on ANY occupied seat / ID / chat sender click!)
        activeProfileTarget?.let { target ->
            UserSeatProfileSheet(
                target = target,
                isHindi = isHindi,
                currentUserName = myName,
                onDismiss = { activeProfileTarget = null },
                onEditProfile = {
                    activeProfileTarget = null
                    showEditProfileScreen = true
                },
                onViewFullProfile = {
                    activeProfileTarget = null
                    showFullProfileScreen = true
                },
                onMentionInChat = { mention ->
                    draftMessage = mention
                    activeProfileTarget = null
                    showCommentInput = true
                },
                onOpenChat = { user ->
                    draftMessage = "@${user.userName} "
                    activeProfileTarget = null
                    showCommentInput = true
                },
                onOpenGiftForUser = { user ->
                    giftSheetInitialSeat = user.seatNumber ?: 2
                    giftSheetInitialTab = 0
                    activeProfileTarget = null
                    showGiftSheet = true
                },
                onOpenSeatHitForUser = { user ->
                    giftSheetInitialSeat = user.seatNumber ?: 2
                    giftSheetInitialTab = 1
                    activeProfileTarget = null
                    showGiftSheet = true
                },
                onLeaveAndLock = { user ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = liveSeats[sIdx]
                        if (s.isLocked) {
                            liveSeats[sIdx] = s.copy(isLocked = false)
                            toastMsg = if (isHindi) "सीट क्र.${s.number} अनलॉक हो गई" else "Seat ${s.number} unlocked"
                        } else {
                            liveSeats[sIdx] = s.copy(
                                isLocked = true,
                                occupantName = if (s.number == 1) s.occupantName else null,
                                avatarRes = if (s.number == 1) s.avatarRes else null,
                                isMuted = false
                            )
                            toastMsg = if (isHindi) "सीट क्र.${s.number} छोड़कर लॉक कर दी गई!" else "Seat ${s.number} left & locked!"
                        }
                    }
                    activeProfileTarget = null
                },
                onLeaveSeat = { user ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = liveSeats[sIdx]
                        liveSeats[sIdx] = s.copy(occupantName = null, avatarRes = null, isMuted = false)
                        toastMsg = if (isHindi) "${user.userName} ने सीट क्र.${s.number} छोड़ दी!" else "${user.userName} left Seat ${s.number}!"
                    }
                    activeProfileTarget = null
                },
                onToggleAdmin = { user ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    val newAdmin = !user.isAdmin
                    if (sIdx >= 0) {
                        liveSeats[sIdx] = liveSeats[sIdx].copy(isAdmin = newAdmin)
                    }
                    activeProfileTarget = user.copy(isAdmin = newAdmin)
                    toastMsg = if (newAdmin) {
                        "${user.userName} को एडमिन बनाया गया!"
                    } else {
                        "एडमिन पद हटा दिया गया (${user.userName})"
                    }
                },
                onToggleMute = { user ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    val newMuted = !user.isMuted
                    if (sIdx >= 0) {
                        liveSeats[sIdx] = liveSeats[sIdx].copy(isMuted = newMuted)
                    }
                    activeProfileTarget = user.copy(isMuted = newMuted)
                    toastMsg = if (newMuted) {
                        "${user.userName} का माइक बंद कर दिया गया!"
                    } else {
                        "${user.userName} का माइक चालू कर दिया गया!"
                    }
                },
                onMuteDuration = { user, duration ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        liveSeats[sIdx] = liveSeats[sIdx].copy(isMuted = true)
                    }
                    activeProfileTarget = user.copy(isMuted = true)
                    toastMsg = if (isHindi) "${user.userName} को $duration के लिए मूक किया गया!" else "${user.userName} muted for $duration!"
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = "System",
                            text = "${user.userName} ko $duration ke liye mute kar diya gaya!"
                        )
                    )
                },
                onBlockUser = { user ->
                    val sIdx = user.seatNumber?.let { n -> liveSeats.indexOfFirst { it.number == n } } ?: -1
                    if (sIdx >= 0) {
                        val s = liveSeats[sIdx]
                        if (s.number != 1) {
                            liveSeats[sIdx] = s.copy(occupantName = null, avatarRes = null, isMuted = false, isAdmin = false)
                        }
                    }
                    if (!blockedUserNames.contains(user.userName)) {
                        blockedUserNames.add(user.userName)
                    }
                    toastMsg = if (isHindi) "${user.userName} को ब्लॉक करके रूम से हटा दिया गया!" else "${user.userName} blocked & removed from room!"
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = "System",
                            text = "${user.userName} ko block karke room se nikal diya gaya!"
                        )
                    )
                    activeProfileTarget = null
                },
                onReportUser = { user, reason ->
                    toastMsg = if (isHindi) "रिपोर्ट दर्ज की गई: $reason (${user.userName})" else "Report submitted: $reason (${user.userName})"
                }
            )
        }

        if (showFullProfileScreen) {
            BackHandler { showFullProfileScreen = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(92f)
            ) {
                MeProfileHubScreen(
                    isHindi = isHindi,
                    playerName = myName,
                    onSetLanguage = {},
                    onLogout = {
                        showFullProfileScreen = false
                        onBack()
                    },
                    onBack = { showFullProfileScreen = false }
                )
            }
        }

        if (showEditProfileScreen) {
            val savedProfile by UserProfileStore.observe(context).collectAsState()
            EditProfileScreen(
                isHindi = isHindi,
                initialProfile = savedProfile,
                onBack = { showEditProfileScreen = false },
                onSaved = { updated ->
                    showEditProfileScreen = false
                    val sIdx = liveSeats.indexOfFirst {
                        UserProfileStore.isSelfUser(it.occupantName.orEmpty(), myName, updated.nickname)
                    }
                    if (sIdx >= 0) {
                        liveSeats[sIdx] = liveSeats[sIdx].copy(
                            occupantName = updated.nickname,
                            avatarRes = updated.avatarRes
                        )
                    }
                    toastMsg = if (isHindi) "प्रोफाइल सेव हो गई!" else "Profile saved!"
                }
            )
        }

        if (showEmojiBar) {
            FullEmojiStickerPanelSheet(
                isHindi = isHindi,
                senderName = myName,
                isOwner = canManageThemes,
                draftMessage = draftMessage,
                onDraftChange = { draftMessage = it },
                onSendMessage = { msg ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = msg
                        )
                    )
                },
                onSendGift = { gift, targetSeat ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = "ने ${gift.name} सीट क्र.$targetSeat को भेजा!",
                            isGift = true
                        )
                    )
                    showEmojiBar = false
                    activeGiftShow = ActiveGiftShow(
                        id = System.currentTimeMillis(),
                        gift = gift,
                        senderName = myName,
                        targetSeat = targetSeat
                    )
                },
                onDismiss = { showEmojiBar = false },
                onOpenGiftPack = { showDailyPackDialog = true },
                onJoinRoom = { isHostFollowed = true },
                onSendBigSticker = { emoji, label, drawableRes ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerEmoji = emoji.ifBlank { null },
                            stickerResId = drawableRes
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = emoji,
                        label = label,
                        senderName = myName,
                        drawableRes = drawableRes
                    )
                    showEmojiBar = false
                },
                onSendEmoji = { emoji, label, isVip ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerEmoji = emoji.ifBlank { null },
                            isVipEmoji = isVip
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = emoji,
                        label = label,
                        senderName = myName,
                        isVip = isVip
                    )
                    showEmojiBar = false
                },
                onSendGifEmoji = { gifPath, label ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = label,
                            stickerGifPath = gifPath
                        )
                    )
                    activeBigSticker = ActiveBigSticker(
                        id = nextBigStickerId++,
                        emoji = "",
                        label = label,
                        senderName = myName,
                        gifFilePath = gifPath
                    )
                    showEmojiBar = false
                }
            )
        }

        if (showTripleStarGame) {
            TripleStarDiamondGameOverlay(
                onClose = { showTripleStarGame = false }
            )
        }

        val switchRoomGame: (RoomMiniGame) -> Unit = { target ->
            showLudoGame = (target == RoomMiniGame.LUDO_LORD)
            showZooJackpotGame = (target == RoomMiniGame.ZOO_JACKPOT)
            showGreedyProGame = (target == RoomMiniGame.GREEDY_PRO)
            showCatOrDogGame = (target == RoomMiniGame.CAT_OR_DOG)
            showAnimalPopGame = (target == RoomMiniGame.ANIMAL_POP)
            showMagicLampGame = (target == RoomMiniGame.MAGIC_LAMP)
            showCrazyZooGame = (target == RoomMiniGame.CRAZY_ZOO)
            showTripleStarGame = (target == RoomMiniGame.TRIPLE_STAR)
        }

        if (showLudoGame) {
            LudoLordOverlayScreen(
                playerName = myName,
                isHindi = isHindi,
                dockedInRoom = true,
                onClose = { showLudoGame = false },
                onSwitchGame = switchRoomGame,
                onWinReward = { winAmount ->
                    chatEntries.add(
                        LiveChatEntry(
                            id = nextChatId++,
                            sender = myName,
                            text = "LUDO LORD me Jeet Haasil Ki! +${TripleStarDiamondEngine.formatCoins(winAmount.toLong())} Coins!",
                            isGift = true
                        )
                    )
                }
            )
        }

        if (showCrazyZooGame) {
            CrazyZooGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showCrazyZooGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showMagicLampGame) {
            MagicLampGameOverlay(
                dockedInRoom = true,
                onClose = { showMagicLampGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showAnimalPopGame) {
            AnimalPopGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showAnimalPopGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showCatOrDogGame) {
            CatOrDogGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showCatOrDogGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showGreedyProGame) {
            GreedyProGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showGreedyProGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showZooJackpotGame) {
            ZooJackpotGameOverlay(
                playerName = myName,
                dockedInRoom = true,
                onClose = { showZooJackpotGame = false },
                onSwitchGame = switchRoomGame
            )
        }

        if (showSheepPuzzlesGame) {
            SheepPuzzlesChatRoomScreen(
                isHindi = isHindi,
                playerName = myName,
                coins = ClubRoomDemoWallet.coins.toInt(),
                onBack = { showSheepPuzzlesGame = false }
            )
        }

        // Live Room Music Indicator Pill when playing with bar minimized
        if (musicController.isPlaying && !showMusicPlayerBar && !showMusicPlaylistScreen && !showAddMusicScreen) {
            val activeTitle = musicController.currentTrack?.title ?: "Room Music"
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topInset + 54.dp, end = 12.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xD910B981))
                    .border(1.dp, PureWhite.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                    .clickable { showMusicPlayerBar = true }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("live_music_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = activeTitle,
                    color = PureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(105.dp)
                )
            }
        }

        // Bottom Room Music Player Overlay
        if (showMusicPlayerBar && !showMusicPlaylistScreen && !showAddMusicScreen) {
            RoomMusicBottomBar(
                controller = musicController,
                onDismiss = { showMusicPlayerBar = false },
                onOpenPlaylist = { showMusicPlaylistScreen = true },
                onOpenAddMusic = { showAddMusicScreen = true }
            )
        }

        // Green Full-Screen Playlist Screen
        if (showMusicPlaylistScreen && !showAddMusicScreen) {
            RoomMusicPlaylistScreen(
                controller = musicController,
                onBack = { showMusicPlaylistScreen = false },
                onOpenAddMusic = { showAddMusicScreen = true }
            )
        }

        // Green Full-Screen Add Music Phone Scanner Screen
        if (showAddMusicScreen) {
            RoomAddMusicScreen(
                controller = musicController,
                onBack = { showAddMusicScreen = false },
                onTracksAdded = { added ->
                    showAddMusicScreen = false
                    showMusicPlaylistScreen = true
                    if (added.isNotEmpty()) {
                        chatEntries.add(
                            LiveChatEntry(
                                id = nextChatId++,
                                sender = myName,
                                text = "ने रूम प्लेलिस्ट में ${added.size} गाना जोड़ा — सब सुन सकते हैं!",
                                isGift = true
                            )
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun LiveTopCircleBtn(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    flipHorizontal: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = PureWhite,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { if (flipHorizontal) scaleX = -1f }
        )
    }
}

@Composable
private fun LiveSeatTile(
    seat: LiveSeatSlot,
    isHost: Boolean,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("live_seat_${seat.number}")
    ) {
        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center
        ) {
            if (seat.occupantName != null && seat.avatarRes != null) {
                Image(
                    painter = painterResource(id = seat.avatarRes),
                    contentDescription = seat.occupantName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .border(if (isHost) 2.5.dp else 2.dp, if (isHost) PureWhite else ClubYellow, CircleShape)
                )
                if (seat.isMuted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .border(1.5.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MicOff,
                            contentDescription = "Muted",
                            tint = PureWhite,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            } else if (seat.isLocked) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.36f))
                        .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Open seat",
                        tint = PureWhite.copy(alpha = 0.88f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (isHost && seat.occupantName != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = PureWhite, modifier = Modifier.size(9.dp))
                }
                Text(
                    text = seat.occupantName,
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = seat.occupantName ?: if (isHindi) "क्र.${seat.number}" else "NO.${seat.number}",
                color = PureWhite.copy(alpha = 0.92f),
                fontFamily = brandFontFamily(isHindi),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (seat.occupantName != null && !seat.occupantId.isNullOrBlank()) {
            Text(
                text = "ID: ${seat.occupantId}",
                color = ClubYellow,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LiveActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    bgColor: Color,
    testTag: String,
    badgeColor: Color? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                        .border(1.5.dp, PureWhite, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
